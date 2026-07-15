# HR System - huong dan hieu du an

Tai lieu nay giai thich du an theo dung code hien tai. Muc tieu la giup ban biet:

- Du an dung cong nghe gi.
- Request di qua nhung lop nao.
- Du lieu nam o dau.
- Tung API dung de lam gi.
- Nen doc code theo thu tu nao.
- Nhung diem de loi khi chay local va khi test Swagger.

## 1. Tong quan nhanh

Day la backend HR System viet bang Spring Boot.

Cong viec chinh cua he thong:

- Quan ly nhan vien.
- Dang nhap bang username/password.
- Cap access token JWT va refresh token.
- Cham cong check-in/check-out.
- Tao, huy, duyet, tu choi don di muon.
- Ghi audit log, attendance log, late request log thong qua RabbitMQ va luu log vao MongoDB.

Cong nghe chinh:

| Thanh phan | Cong nghe |
| --- | --- |
| Backend | Spring Boot 2.7.18 |
| Java config trong `pom.xml` | Java 8 |
| REST API | Spring MVC |
| Security | Spring Security + OAuth2 Resource Server + JWT tu tao |
| Database nghiep vu | MySQL |
| Query database | Spring JDBC / NamedParameterJdbcTemplate |
| Cache / blacklist token | Redis |
| Message queue | RabbitMQ |
| Log storage | MongoDB |
| API docs | Swagger / springdoc-openapi |
| Build | Maven Wrapper `mvnw.cmd` |

Thu muc goc code chinh:

```text
src/main/java/com/ledangkhoa/HrSystem
```

Endpoint local:

```text
http://localhost:8085/v1
```

Swagger:

```text
http://localhost:8085/v1/swagger-ui.html
```

## 2. Cach chay local

Local phai chay voi profile `local`, vi `application.properties` dang tro ve server remote `192.168.1.82`.

Lenh dung:

```powershell
cd D:\HR_SYSTEM\HrSystem
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Neu terminal dung lai sau logo Spring Boot thi do la binh thuong. Nghia la app dang chay foreground.

Docker local hien dang can 4 service:

```text
hr-mysql   -> localhost:3308
hr-redis   -> localhost:6380
hr-rabbit  -> localhost:5672, management localhost:15672
hr-mongo   -> localhost:27017
```

Kiem tra:

```powershell
docker ps
```

Neu da tat may va container dung lai:

```powershell
docker start hr-mysql hr-redis hr-rabbit hr-mongo
```

Tai khoan seed:

| Username | Password | Role |
| --- | --- | --- |
| `admin1` | `khoa2005` | `ADMIN` |
| `employee1` | `khoa2005` | `EMPLOYEE` |

## 3. Cau truc du an

```text
HrSystem
├── pom.xml
├── src/main/resources
│   ├── application.properties
│   ├── application-local.properties
│   └── log4j2.xml
├── src/test/resources
│   ├── schema.sql
│   └── insert_user.sql
└── src/main/java/com/ledangkhoa/HrSystem
    ├── HrSystemApplication.java
    ├── common
    ├── config
    ├── infrastructure/messaging
    ├── modules
    │   ├── auth
    │   ├── employee
    │   ├── attendance
    │   ├── late
    │   └── log
    └── scheduler/cache
```

Y nghia cac package:

| Package | Vai tro |
| --- | --- |
| `common` | response chung, exception, enum, repository base |
| `config` | Spring Security, Redis, RabbitMQ, Swagger, filter traceId |
| `modules/auth` | login, JWT, refresh token, logout |
| `modules/employee` | CRUD nhan vien |
| `modules/attendance` | check-in/check-out, xem cham cong |
| `modules/late` | don di muon |
| `modules/log` | entity/service/repository cho log |
| `infrastructure/messaging` | RabbitMQ consumers |
| `scheduler/cache` | job dinh ky cache nhan vien va danh dau vang |

## 4. Kien truc luong request

Luong REST API co ban:

```mermaid
flowchart LR
    A["Client / Swagger"] --> B["Controller"]
    B --> C["Service"]
    C --> D["DAO / Repository"]
    D --> E["MySQL"]
    C --> F["Redis"]
    C --> G["RabbitMQ"]
    G --> H["Consumer"]
    H --> I["MongoDB"]
```

Vi du `GET /empl/all`:

```text
Swagger
-> EmployeeController.getAll()
-> EmployeeService.getAllEmployee()
-> EmployeeDao.findAll()
-> MySQL table employee
-> ApiResponse(code=2000, result=[...])
```

## 5. Response va error format

Moi API tra ve theo wrapper:

```java
ApiResponse<T>
```

Fields:

```json
{
  "code": 2000,
  "message": "Get all employee success",
  "traceId": "...",
  "result": {}
}
```

Code thanh cong mac dinh:

```text
2000
```

Mot so ma loi quan trong:

| Code | Message | Nghia |
| --- | --- | --- |
| `1001` | `Unauthenticated` | Chua co token, token sai, token het han |
| `2001` | `Username already exists` | Username da ton tai |
| `2002` | `Email already exists` | Email da ton tai |
| `2003` | `Phone already exists` | So dien thoai da ton tai |
| `2004` | `User doesn't exists` | Khong tim thay user |
| `3001` | `Invalid refresh token request` | Refresh token sai/het han/revoked |
| `4001` | `Late request already exists` | Da co don di muon pending trong ngay |
| `4002` | `Late request doesn't exists` | Khong co don di muon can thao tac |
| `5001` | `You have already checked in` | Da check-in hom nay |
| `5002` | `You have not checked yet` | Checkout khi chua check-in |

`traceId` duoc tao trong `TraceIdFilter`, giup doi chieu response voi log.

## 6. Database MySQL

Schema nam o:

```text
src/test/resources/schema.sql
```

Co 4 bang:

### 6.1 `employee`

Luu thong tin nhan vien va tai khoan dang nhap.

Cot chinh:

- `id`
- `username`
- `password` - BCrypt hash
- `full_name`
- `email`
- `phone`
- `department`
- `role` - `ADMIN` hoac `EMPLOYEE`
- `employeeStatus` - `ACTIVE` hoac `INACTIVE`
- `create_at`

### 6.2 `attendance`

Luu cham cong theo ngay.

Cot chinh:

- `id`
- `user_id`
- `attendance_date`
- `check_in_time`
- `check_out_time`
- `attendance_status` - `PRESENT`, `LATE`, `ABSENT`
- `created_at`
- `updated_at`

Co unique key:

```text
(user_id, attendance_date)
```

Nghia la moi user chi co mot ban ghi cham cong moi ngay.

### 6.3 `late_request`

Luu don di muon.

Cot chinh:

- `id`
- `user_id`
- `request_date`
- `reason`
- `late_request_status` - `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`
- `approved_by`
- `approved_at`
- `created_at`

### 6.4 `refresh_token`

Luu refresh token dang nhap.

Cot chinh:

- `id`
- `user_id`
- `token_hash`
- `expiry_date`
- `revoked`
- `created_at`
- `device_info`

Luu y: refresh token that khong luu plain text, chi luu SHA-256 hash.

## 7. Auth module

Package:

```text
modules/auth
```

Endpoint:

| Method | Path | Public | Chuc nang |
| --- | --- | --- | --- |
| POST | `/auth/login` | Co | Dang nhap |
| POST | `/auth/introspect` | Co | Kiem tra access token |
| POST | `/auth/refresh-token` | Co | Cap token moi |
| POST | `/auth/logout` | Can JWT | Logout |

### 7.1 Login

Controller:

```text
AuthController.login()
```

Service:

```text
AuthenticationService.login()
```

Luong xu ly:

```mermaid
sequenceDiagram
    participant Client
    participant AuthController
    participant AuthenticationService
    participant EmployeeDao
    participant RefreshTokenDao
    participant JwtService
    participant RabbitMQ

    Client->>AuthController: POST /auth/login
    AuthController->>AuthenticationService: login(request)
    AuthenticationService->>EmployeeDao: findByUsername(username)
    EmployeeDao-->>AuthenticationService: Employee
    AuthenticationService->>AuthenticationService: BCrypt password matches
    AuthenticationService->>RefreshTokenDao: revokeByUserId(userId)
    AuthenticationService->>JwtService: generateToken(employee)
    AuthenticationService->>RefreshTokenDao: save(hash(refreshToken))
    AuthenticationService->>RabbitMQ: push LOGIN audit log
    AuthenticationService-->>Client: accessToken, refreshToken, deviceInfo
```

JWT claims quan trong:

- `sub`: employee id
- `scope`: `ROLE_ADMIN` hoac `ROLE_EMPLOYEE`
- `exp`: het han sau `jwt.valid-duration`, local dang la 900 giay

### 7.2 Security

Config nam o:

```text
config/SecurityConfig.java
```

Public endpoints:

```text
/auth/login
/auth/introspect
/auth/refresh-token
```

Tat ca endpoint khac can JWT.

Swagger docs duoc ignore security de ban co the mo UI:

```text
/**/swagger-ui/**
/**/v3/api-docs/**
/**/swagger-ui.html
```

Phan quyen dung annotation:

```java
@PreAuthorize("hasRole('ADMIN')")
```

Vi JWT co scope `ROLE_ADMIN`, Spring se match duoc `hasRole('ADMIN')`.

### 7.3 Logout

Logout lam 2 viec:

- Luu key Redis `logout:<accessToken>` trong 15 phut.
- Revoke refresh token trong MySQL.

Khi JWT decoder chay, no check Redis. Neu thay key `logout:<token>` thi token bi tu choi.

## 8. Employee module

Package:

```text
modules/employee
```

Endpoint:

| Method | Path | Role | Chuc nang |
| --- | --- | --- | --- |
| POST | `/empl/create` | ADMIN | Tao nhan vien |
| PUT | `/empl/update?id=...` | ADMIN | Cap nhat nhan vien |
| GET | `/empl/by-id?id=...` | ADMIN | Lay nhan vien theo id |
| GET | `/empl/all` | ADMIN | Lay tat ca nhan vien |
| GET | `/empl/page` | ADMIN | Phan trang tu MySQL |
| GET | `/empl/hard-page` | ADMIN | Phan trang qua Redis cache |
| DELETE | `/empl/del?employeeId=...` | ADMIN | Xoa nhan vien |

Luong tao employee:

```text
EmployeeController.createEmployee
-> EmployeeService.createEmployee
-> check username/email/phone duplicate
-> BCrypt encode password
-> EmployeeDao.save
-> Redis set employee:<id>
-> RabbitMQ audit log CREATE_EMPLOYEE
-> MongoDB audit_logs qua consumer
```

Request body tao user:

```json
{
  "id": "3",
  "username": "testuser",
  "password": "test1234",
  "fullName": "Le Dang Test",
  "email": "testuser@gmail.com",
  "phone": "0912345678",
  "department": "IT",
  "role": "EMPLOYEE"
}
```

Validation quan trong:

- `username`: 4-50 ky tu
- `password`: toi thieu 8 ky tu, co chu va so
- `email`: dung format email
- `phone`: 9-15 chu so
- `role`: khong null, la `ADMIN` hoac `EMPLOYEE`

## 9. Attendance module

Package:

```text
modules/attendance
```

Endpoint:

| Method | Path | Role | Chuc nang |
| --- | --- | --- | --- |
| GET | `/attendance/check_in` | Authenticated | Check-in user hien tai |
| GET | `/attendance/check_out` | Authenticated | Check-out user hien tai |
| POST | `/attendance/my_attendance` | Authenticated | Xem cham cong cua minh |
| POST | `/attendance/of_user?userId=...` | ADMIN | Admin xem cham cong user |
| POST | `/attendance/of_day` | ADMIN | Admin xem cham cong theo ngay |

### 9.1 Check-in

Service:

```text
AttendanceService.checkin()
```

Luong xu ly:

```text
Lay userId tu JWT subject
-> check Redis key attendance:<userId>
-> neu da co attendance hom nay thi loi 5001
-> lay EmployeeInfo tu Redis key employee:<userId>
-> tao Attendance
-> neu gio hien tai sau 08:30 va khong co late request approved thi status = LATE
-> neu truoc 08:30 thi status = PRESENT
-> save MySQL attendance
-> save Redis attendance:<userId> TTL 1 ngay
-> push attendance log vao RabbitMQ
```

Luu y quan trong:

- Neu Redis chua co `employee:<id>`, check-in co the loi `USER_NOT_EXISTS`.
- Goi `/empl/by-id?id=1` bang admin se nap employee vao Redis.
- Khi tao employee moi, service tu nap Redis `employee:<id>`.

### 9.2 Check-out

Check-out can Redis key `attendance:<userId>` ton tai trong ngay.

Neu chua check-in:

```text
5002 - You have not checked yet
```

### 9.3 Xem attendance

Request body:

```json
{
  "from": "2026-07-09",
  "to": null
}
```

Neu `to = null`, query dung 1 ngay.

Neu co `to`, query khoang ngay:

```json
{
  "from": "2026-07-01",
  "to": "2026-07-09"
}
```

## 10. Late Request module

Package:

```text
modules/late
```

Endpoint:

| Method | Path | Role | Chuc nang |
| --- | --- | --- | --- |
| POST | `/late` | Authenticated | Tao don di muon |
| GET | `/late/cancel` | Authenticated | Huy don cua minh |
| GET | `/late/get-list-of-user` | Authenticated | Xem don cua minh |
| GET | `/late/approve?userId=...` | ADMIN | Duyet don cua user |
| GET | `/late/reject?userId=...` | ADMIN | Tu choi don cua user |
| GET | `/late/get-list-by-user` | ADMIN | Admin xem don theo user |
| GET | `/late/get-by-date` | ADMIN | Admin xem don theo ngay |

Luong tao don:

```text
LateRequestController.createLateRequest
-> LateRequestService.createLateRequest
-> lay userId tu JWT
-> check user hom nay da co don PENDING/APPROVED/REJECTED chua
-> check user da check-in hom nay chua
-> save MySQL late_request
-> save Redis late_request:<userId> TTL 1 ngay
-> push late log vao RabbitMQ
```

Body tao don:

```json
{
  "reason": "Di muon do tac duong"
}
```

Luu y test:

- Nen tao late request truoc khi check-in.
- Neu da check-in roi, tao late request se bi loi `5001`.
- Neu da co pending request trong ngay, tao lan nua se bi loi `4001`.

## 11. Redis dang duoc dung de lam gi

Redis co nhieu loai key:

| Key pattern | Du lieu | Muc dich |
| --- | --- | --- |
| `employee:<id>` | EmployeeInfo | Cache thong tin nhan vien |
| `employee_<page>` | list employee id | Cache phan trang |
| `attendance:<userId>` | Attendance | Trang thai check-in hom nay |
| `late_request:<userId>` | LateRequest | Don di muon hom nay |
| `logout:<accessToken>` | string `REVOKED` | Blacklist access token |
| `revoked_user:<userId>` | userId | Tam chan user khi refresh token sai device |

Redis templates:

- `RedisTemplate<String, String>` cho token/cache page.
- `RedisTemplate<String, EmployeeInfo>` cho employee info.
- `RedisTemplate<String, Attendance>` cho attendance.
- `RedisTemplate<String, LateRequest>` cho late request.

Config nam o:

```text
config/RedisConfig.java
```

## 12. RabbitMQ va MongoDB log

RabbitMQ config:

```text
config/RabbitMQConfig.java
```

Exchange/queue:

| Exchange | Routing key | Queue | Log |
| --- | --- | --- | --- |
| `audit.exchange` | `employee.action` | `employee_action` | Create/update/delete employee |
| `audit.exchange` | `auth.action` | `auth_action` | Login/refresh/logout |
| `late.exchange` | `late.action` | `late_action` | Late request action |
| `attendance.exchange` | `attendance.action` | `attendance_action` | Check-in/check-out |

Luong log:

```mermaid
flowchart LR
    A["Business Service"] --> B["Log service"]
    B --> C["RabbitMQ exchange"]
    C --> D["Queue"]
    D --> E["RabbitListener consumer"]
    E --> F["MongoRepository"]
    F --> G["MongoDB collection"]
```

MongoDB collections:

| Entity | Collection |
| --- | --- |
| `AuditLogs` | `audit_logs` |
| `LateRequestLogs` | `late_request_logs` |
| `AttendanceLogs` | Mac dinh theo ten class |

## 13. Scheduler

Package:

```text
scheduler/cache
```

### 13.1 `AttendanceSchedule`

Cron:

```text
0 0 23 * * *
```

Moi ngay luc 23:00 Asia/Ho_Chi_Minh:

- Quet tat ca employee.
- Neu user khong co Redis key `attendance:<id>` thi tao attendance status `ABSENT`.

### 13.2 `EmployeeSchedule`

Fixed rate:

```text
3600000 ms = 1 gio
```

Muc dich:

- Cache danh sach employee theo trang vao Redis key `employee_<page>`.

## 14. Cach test Swagger theo thu tu de it loi

### Buoc 1: login admin

```http
POST /auth/login
```

```json
{
  "username": "admin1",
  "password": "khoa2005"
}
```

Copy `accessToken`, bam `Authorize`, dan token.

### Buoc 2: test employee

```http
GET /empl/all
GET /empl/by-id?id=1
GET /empl/page?page=1&limit=10&sortBy=id
```

Tao user:

```http
POST /empl/create
```

```json
{
  "id": "3",
  "username": "testuser",
  "password": "test1234",
  "fullName": "Le Dang Test",
  "email": "testuser@gmail.com",
  "phone": "0912345678",
  "department": "IT",
  "role": "EMPLOYEE"
}
```

### Buoc 3: login employee

```json
{
  "username": "employee1",
  "password": "khoa2005"
}
```

Authorize lai bang token employee.

### Buoc 4: test late request truoc check-in

```http
POST /late
```

```json
{
  "reason": "Di muon do tac duong"
}
```

```http
GET /late/get-list-of-user?page=1&limit=10
```

### Buoc 5: test attendance

```http
GET /attendance/check_in
GET /attendance/check_out
```

Xem attendance cua minh:

```http
POST /attendance/my_attendance
```

```json
{
  "from": "2026-07-09",
  "to": null
}
```

### Buoc 6: test admin query

Login lai admin, Authorize lai.

```http
POST /attendance/of_user?userId=1
POST /attendance/of_day
GET /late/get-list-by-user?page=1&limit=10&userId=1
GET /late/get-by-date?page=1&limit=10&date=2026-07-09
```

## 15. Nen doc code theo thu tu nao

Neu moi hoc du an, doc theo thu tu nay:

1. `pom.xml`
   - Biet dependency nao dang duoc dung.

2. `src/main/resources/application-local.properties`
   - Biet local ket noi MySQL/Redis/Rabbit/Mongo nhu the nao.

3. `HrSystemApplication.java`
   - Entry point cua app.

4. `config/SecurityConfig.java`
   - Hieu endpoint nao public, endpoint nao can JWT.

5. `common/response/ApiResponse.java`
   - Hieu response format.

6. `common/exception/ErrorCode.java` va `GlobalExceptionHandler.java`
   - Hieu loi duoc tra ve nhu the nao.

7. `modules/auth/controller/AuthController.java`
   - Bat dau tu login.

8. `modules/auth/service/AuthenticationService.java`
   - Hieu login, refresh, logout.

9. `modules/auth/service/JwtService.java`
   - Hieu token gom claim gi.

10. `modules/employee/controller/EmployeeController.java`
    - Hieu CRUD employee.

11. `modules/employee/service/EmployeeService.java`
    - Hieu validation nghiep vu, cache Redis, audit log.

12. `modules/attendance/service/AttendanceService.java`
    - Hieu check-in/check-out.

13. `modules/late/service/LateRequestService.java`
    - Hieu don di muon.

14. `config/RabbitMQConfig.java` + `infrastructure/messaging/*`
    - Hieu async log.

15. `scheduler/cache/*`
    - Hieu job dinh ky.

## 16. Nhung diem can chu y trong code hien tai

Day la cac diem nen biet khi doc va test:

1. Phai chay profile `local`

Neu khong, app se dung `application.properties` va tro ve host remote `192.168.1.82`.

2. `/empl/*`, `/attendance/*`, `/late/*` can JWT

Neu Swagger curl khong co header:

```text
Authorization: Bearer ...
```

thi request se bi `401`.

3. Page index trong code bat dau tu 1 cho query MySQL

Trong `BaseRepository.findAllPaging`, neu `page > 0` thi offset = `(page - 1) * limit`.

Nen test:

```text
page = 1
```

4. Check-in phu thuoc Redis

Check-in can `employee:<id>` trong Redis. Neu gap loi user not exists khi check-in, goi admin API:

```text
GET /empl/by-id?id=1
```

de nap cache employee.

5. Late request nen test truoc check-in

Da check-in roi thi tao late request hom nay se bi loi.

6. `compose.yaml` hien chi build app

File compose mac dinh chua khai bao MySQL/Redis/Rabbit/Mongo. Local setup hien tai dang dung container tao thu cong.

7. Logging config nen duoc kiem tra them neu log file khong sinh ra

`log4j2.xml` co dau hieu con dong config thua/loi format. App hien van chay, nhung neu can dung log file nghiem tuc thi nen review lai file nay.

8. Co mot so bug/diem can cai thien nho

- `EmployeeController.updateEmployee` dang goi `employeeService.updateEmployee` hai lan.
- `LateRequestService.approveRequest` push log action/status dang de `REJECT/REJECTED` thay vi `APPROVE/APPROVED`.
- `EmployeeSchedule` sort column dang la `"fullname"` trong khi DB column la `full_name`.
- Mot vai comment tieng Viet trong code bi loi encoding.

## 17. Cach tu debug khi API loi

### Neu loi 401

Kiem tra:

- Da login chua?
- Da bam Authorize chua?
- Curl trong Swagger co `Authorization: Bearer ...` khong?
- Token co bi logout/het han khong?

### Neu loi 403

Kiem tra:

- Dang dung token `admin1` hay `employee1`?
- Endpoint co `@PreAuthorize("hasRole('ADMIN')")` khong?

### Neu loi duplicate

Kiem tra MySQL:

```powershell
docker exec -i hr-mysql mysql -ufresher -p123456 hr_system -e "select id, username, email, phone from employee;"
```

### Neu RabbitMQ/Mongo log khong co

Kiem tra:

```powershell
docker ps
```

Mo RabbitMQ management:

```text
http://localhost:15672
```

Login:

```text
admin / 123456
```

Kiem tra MongoDB:

```powershell
docker exec -it hr-mongo mongosh -u admin -p 123456 --authenticationDatabase admin
```

## 18. Mot cau tom tat kien truc

Du an nay la Spring Boot REST API cho HR System: MySQL luu du lieu nghiep vu, Redis luu cache va token blacklist, RabbitMQ lam hang doi log bat dong bo, MongoDB luu log, Spring Security bao ve API bang JWT, Swagger dung de test endpoint.

