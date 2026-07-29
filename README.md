# HR System

![Java](https://img.shields.io/badge/Java-8-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-6DB33F)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1)
![Redis](https://img.shields.io/badge/Redis-Cache-DC382D)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Message%20Queue-FF6600)
![MongoDB](https://img.shields.io/badge/MongoDB-Log%20Storage-47A248)
![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)

Backend REST API quản lý nhân sự được xây dựng bằng **Spring Boot**. Hệ thống hỗ trợ quản lý nhân viên, xác thực JWT, chấm công, xử lý đơn đi muộn, cache bằng Redis và ghi log bất đồng bộ qua RabbitMQ vào MongoDB.

> Dự án hiện phù hợp cho mục đích học tập, demo kiến trúc backend và phát triển nội bộ. Trước khi triển khai thực tế, cần tách toàn bộ mật khẩu và khóa JWT khỏi source code.

## Mục lục

- [Chức năng chính](#chức-năng-chính)
- [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Cấu trúc dự án](#cấu-trúc-dự-án)
- [Yêu cầu môi trường](#yêu-cầu-môi-trường)
- [Cài đặt và chạy local](#cài-đặt-và-chạy-local)
- [Swagger và địa chỉ truy cập](#swagger-và-địa-chỉ-truy-cập)
- [Tài khoản mẫu](#tài-khoản-mẫu)
- [API chính](#api-chính)
- [Định dạng response](#định-dạng-response)
- [Chạy test](#chạy-test)
- [Chạy bằng Docker](#chạy-bằng-docker)
- [Tài liệu dự án](#tài-liệu-dự-án)
- [Lưu ý bảo mật](#lưu-ý-bảo-mật)

## Chức năng chính

- Đăng nhập bằng username/password.
- Cấp access token JWT và refresh token.
- Kiểm tra token, làm mới token và đăng xuất.
- Phân quyền `ADMIN` và `EMPLOYEE`.
- Quản lý nhân viên: tạo, cập nhật, xem, phân trang và xóa.
- Chấm công check-in/check-out.
- Xem lịch sử chấm công theo người dùng hoặc ngày.
- Tạo, hủy, duyệt và từ chối đơn đi muộn.
- Cache dữ liệu và trạng thái nghiệp vụ bằng Redis.
- Gửi log nghiệp vụ qua RabbitMQ.
- Lưu audit log, attendance log và late-request log trong MongoDB.
- Tự động đánh dấu vắng mặt bằng scheduler.
- Cung cấp tài liệu API bằng Swagger/OpenAPI.

## Kiến trúc hệ thống

```mermaid
flowchart LR
    Client[Client / Swagger] --> Controller
    Controller --> Service
    Service --> DAO[DAO / Repository]
    DAO --> MySQL[(MySQL)]

    Service --> Redis[(Redis)]
    Service --> RabbitMQ[RabbitMQ]
    RabbitMQ --> Consumer[Message Consumer]
    Consumer --> MongoDB[(MongoDB)]
```

Luồng request chính:

```text
Controller -> Service -> DAO/Repository -> MySQL
                      -> Redis
                      -> RabbitMQ -> Consumer -> MongoDB
```

## Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 8 |
| Framework | Spring Boot 2.7.18 |
| REST API | Spring MVC |
| Security | Spring Security, OAuth2 Resource Server, JWT |
| Database nghiệp vụ | MySQL |
| Truy cập database | Spring JDBC, NamedParameterJdbcTemplate |
| Cache / token blacklist | Redis |
| Message queue | RabbitMQ |
| Log storage | MongoDB |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Logging | Log4j2 |
| Validation | Jakarta/Bean Validation thông qua Spring Boot |
| Build tool | Maven Wrapper |
| Test | Spring Boot Test, Spring Security Test, H2 |
| Container | Docker, Docker Compose |

## Cấu trúc dự án

```text
.
├── docs/
│   └── PROJECT_WALKTHROUGH.md
├── src/
│   ├── main/
│   │   ├── java/com/ledangkhoa/HrSystem/
│   │   │   ├── common/
│   │   │   ├── config/
│   │   │   ├── infrastructure/messaging/
│   │   │   ├── modules/
│   │   │   │   ├── auth/
│   │   │   │   ├── employee/
│   │   │   │   ├── attendance/
│   │   │   │   ├── late/
│   │   │   │   └── log/
│   │   │   ├── scheduler/cache/
│   │   │   └── HrSystemApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-local.properties
│   │       └── log4j2.xml
│   └── test/
│       ├── java/
│       └── resources/
│           ├── application-test.properties
│           ├── schema.sql
│           └── insert_user.sql
├── .mvn/
├── Dockerfile
├── compose.yaml
├── mvnw
├── mvnw.cmd
└── pom.xml
```

Vai trò của các package chính:

| Package | Vai trò |
|---|---|
| `common` | Response dùng chung, exception, enum và repository nền |
| `config` | Security, Redis, RabbitMQ, Swagger và filter |
| `modules/auth` | Login, JWT, refresh token và logout |
| `modules/employee` | CRUD và phân trang nhân viên |
| `modules/attendance` | Check-in, check-out và truy vấn chấm công |
| `modules/late` | Quản lý đơn đi muộn |
| `modules/log` | Entity, service và repository log |
| `infrastructure/messaging` | Consumer nhận message từ RabbitMQ |
| `scheduler/cache` | Job định kỳ cache nhân viên và đánh dấu vắng |

## Yêu cầu môi trường

Cài đặt các thành phần sau:

- JDK 8.
- Docker Desktop hoặc các service cài trực tiếp.
- MySQL.
- Redis.
- RabbitMQ.
- MongoDB.
- Git.

Các cổng local mặc định của dự án:

| Service | Host/port |
|---|---|
| Application | `localhost:8085` |
| MySQL | `localhost:3308` |
| Redis | `localhost:6380` |
| RabbitMQ | `localhost:5672` |
| RabbitMQ Management | `localhost:15672` |
| MongoDB | `localhost:27017` |

## Cài đặt và chạy local

### 1. Clone repository

```bash
git clone https://github.com/potat0201/hr-system.git
cd hr-system
```

### 2. Khởi động các service phụ thuộc

Ứng dụng cần bốn service:

- MySQL
- Redis
- RabbitMQ
- MongoDB

Nếu các container local đã được tạo với tên tương ứng:

```bash
docker start hr-mysql hr-redis hr-rabbit hr-mongo
docker ps
```

> File `compose.yaml` hiện tại chỉ build và chạy service ứng dụng. Nó chưa khai báo đầy đủ MySQL, Redis, RabbitMQ và MongoDB.

### 3. Tạo database

Tạo database MySQL:

```sql
CREATE DATABASE hr_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Khởi tạo schema và dữ liệu mẫu bằng hai file:

```text
src/test/resources/schema.sql
src/test/resources/insert_user.sql
```

Ví dụ với MySQL CLI:

```bash
mysql -h 127.0.0.1 -P 3308 -u fresher -p hr_system < src/test/resources/schema.sql
mysql -h 127.0.0.1 -P 3308 -u fresher -p hr_system < src/test/resources/insert_user.sql
```

### 4. Cấu hình profile local

Kiểm tra và cập nhật file:

```text
src/main/resources/application-local.properties
```

Các nhóm cấu hình cần thiết:

```properties
server.port=8085
server.servlet.context-path=/v1

spring.datasource.url=jdbc:mysql://localhost:3308/hr_system
spring.datasource.username=<your-mysql-username>
spring.datasource.password=<your-mysql-password>

spring.redis.host=127.0.0.1
spring.redis.port=6380
spring.redis.password=<your-redis-password>

spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=<your-rabbitmq-username>
spring.rabbitmq.password=<your-rabbitmq-password>

spring.data.mongodb.uri=<your-mongodb-uri>

jwt.signedKey=<your-base64-jwt-signing-key>
jwt.valid-duration=900
```

Không commit mật khẩu hoặc JWT signing key thật lên Git.

### 5. Chạy ứng dụng

Windows PowerShell hoặc Command Prompt:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Linux/macOS:

```bash
chmod +x mvnw
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Build file JAR:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Chạy JAR:

```powershell
java -jar target/hr-system.jar --spring.profiles.active=local
```

## Swagger và địa chỉ truy cập

| Nội dung | URL |
|---|---|
| Base URL | `http://localhost:8085/v1` |
| Swagger UI | `http://localhost:8085/v1/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8085/v1/v3/api-docs` |

Đối với API cần xác thực:

1. Gọi API đăng nhập.
2. Copy `accessToken`.
3. Mở Swagger UI và chọn **Authorize**.
4. Nhập token theo định dạng mà Swagger yêu cầu.
5. Gọi các endpoint được phân quyền.

## Tài khoản mẫu

Dữ liệu seed có hai tài khoản dùng cho môi trường local:

| Username | Password | Role |
|---|---|---|
| `admin1` | `khoa2005` | `ADMIN` |
| `employee1` | `khoa2005` | `EMPLOYEE` |

> Chỉ sử dụng các tài khoản này cho local development. Hãy đổi hoặc xóa chúng trước khi triển khai.

## API chính

Tất cả endpoint bên dưới có tiền tố `/v1`.

### Authentication

| Method | Endpoint | Quyền | Chức năng |
|---|---|---|---|
| `POST` | `/auth/login` | Public | Đăng nhập |
| `POST` | `/auth/introspect` | Public | Kiểm tra access token |
| `POST` | `/auth/refresh-token` | Public | Cấp access token mới |
| `POST` | `/auth/logout` | Authenticated | Đăng xuất và revoke token |

Ví dụ đăng nhập:

```json
{
  "username": "admin1",
  "password": "khoa2005"
}
```

### Employee

| Method | Endpoint | Quyền | Chức năng |
|---|---|---|---|
| `POST` | `/empl/create` | `ADMIN` | Tạo nhân viên |
| `PUT` | `/empl/update?id={id}` | `ADMIN` | Cập nhật nhân viên |
| `GET` | `/empl/by-id?id={id}` | `ADMIN` | Lấy nhân viên theo ID |
| `GET` | `/empl/all` | `ADMIN` | Lấy toàn bộ nhân viên |
| `GET` | `/empl/page` | `ADMIN` | Phân trang từ MySQL |
| `GET` | `/empl/hard-page` | `ADMIN` | Phân trang qua Redis cache |
| `DELETE` | `/empl/del?employeeId={id}` | `ADMIN` | Xóa nhân viên |

Ví dụ tạo nhân viên:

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

### Attendance

| Method | Endpoint | Quyền | Chức năng |
|---|---|---|---|
| `GET` | `/attendance/check_in` | Authenticated | Check-in |
| `GET` | `/attendance/check_out` | Authenticated | Check-out |
| `POST` | `/attendance/my_attendance` | Authenticated | Xem chấm công cá nhân |
| `POST` | `/attendance/of_user?userId={id}` | `ADMIN` | Xem chấm công theo nhân viên |
| `POST` | `/attendance/of_day` | `ADMIN` | Xem chấm công theo ngày |

Ví dụ truy vấn theo khoảng ngày:

```json
{
  "from": "2026-07-01",
  "to": "2026-07-09"
}
```

### Late Request

| Method | Endpoint | Quyền | Chức năng |
|---|---|---|---|
| `POST` | `/late` | Authenticated | Tạo đơn đi muộn |
| `GET` | `/late/cancel` | Authenticated | Hủy đơn của người dùng hiện tại |
| `GET` | `/late/get-list-of-user` | Authenticated | Xem danh sách đơn cá nhân |
| `GET` | `/late/approve?userId={id}` | `ADMIN` | Duyệt đơn |
| `GET` | `/late/reject?userId={id}` | `ADMIN` | Từ chối đơn |
| `GET` | `/late/get-list-by-user` | `ADMIN` | Admin xem đơn theo nhân viên |
| `GET` | `/late/get-by-date` | `ADMIN` | Admin xem đơn theo ngày |

Ví dụ tạo đơn:

```json
{
  "reason": "Đi muộn do tắc đường"
}
```

## Định dạng response

Các API sử dụng response wrapper chung:

```json
{
  "code": 2000,
  "message": "Success",
  "traceId": "request-trace-id",
  "result": {}
}
```

Một số mã lỗi nghiệp vụ:

| Code | Ý nghĩa |
|---|---|
| `1001` | Chưa xác thực, token sai hoặc hết hạn |
| `2001` | Username đã tồn tại |
| `2002` | Email đã tồn tại |
| `2003` | Số điện thoại đã tồn tại |
| `2004` | Không tìm thấy người dùng |
| `3001` | Refresh token không hợp lệ |
| `4001` | Đơn đi muộn đã tồn tại |
| `4002` | Không tìm thấy đơn đi muộn |
| `5001` | Người dùng đã check-in |
| `5002` | Người dùng chưa check-in |

`traceId` hỗ trợ đối chiếu response với log của request.

## Chạy test

Windows:

```powershell
.\mvnw.cmd test
```

Linux/macOS:

```bash
./mvnw test
```

Compile mà không chạy test:

```powershell
.\mvnw.cmd -q -DskipTests compile
```

Test sử dụng profile và tài nguyên trong:

```text
src/test/resources/application-test.properties
src/test/resources/schema.sql
src/test/resources/insert_user.sql
```

## Chạy bằng Docker

Build và chạy bằng Docker Compose:

```bash
docker compose up --build
```

Ứng dụng được expose tại:

```text
http://localhost:8085
```

Dừng container:

```bash
docker compose down
```

Build image trực tiếp:

```bash
docker build -t hr-system .
docker run --rm -p 8085:8085 hr-system
```

> Container ứng dụng vẫn cần kết nối được tới MySQL, Redis, RabbitMQ và MongoDB. Cần bổ sung cấu hình network, hostname và credentials phù hợp với môi trường Docker.

## Scheduler

Hệ thống có các công việc định kỳ:

- `AttendanceSchedule`: chạy lúc 23:00 theo múi giờ `Asia/Ho_Chi_Minh`, đánh dấu `ABSENT` cho nhân viên chưa chấm công.
- `EmployeeSchedule`: làm mới cache phân trang nhân viên theo chu kỳ một giờ.

## Redis keys

| Key pattern | Mục đích |
|---|---|
| `employee:<id>` | Cache thông tin nhân viên |
| `employee_<page>` | Cache danh sách ID theo trang |
| `attendance:<userId>` | Trạng thái chấm công trong ngày |
| `late_request:<userId>` | Đơn đi muộn trong ngày |
| `logout:<accessToken>` | Blacklist access token |
| `revoked_user:<userId>` | Tạm chặn refresh token theo người dùng |

## RabbitMQ và MongoDB

Log nghiệp vụ được gửi bất đồng bộ qua các exchange/queue:

| Exchange | Routing key | Queue | Nội dung |
|---|---|---|---|
| `audit.exchange` | `employee.action` | `employee_action` | Thao tác nhân viên |
| `audit.exchange` | `auth.action` | `auth_action` | Login, refresh và logout |
| `late.exchange` | `late.action` | `late_action` | Thao tác đơn đi muộn |
| `attendance.exchange` | `attendance.action` | `attendance_action` | Check-in và check-out |

Consumer nhận message và lưu dữ liệu log vào MongoDB.

## Tài liệu dự án

Tài liệu phân tích chi tiết kiến trúc, luồng xử lý và thứ tự đọc code:

```text
docs/PROJECT_WALKTHROUGH.md
```

## Lưu ý bảo mật

Trước khi public hoặc deploy dự án:

- Xóa mật khẩu database, Redis, RabbitMQ và MongoDB khỏi file properties.
- Đổi ngay JWT signing key đã từng được commit.
- Sử dụng biến môi trường hoặc secret manager.
- Không commit file log, thư mục `logs/`, `${LOG_DIR}/` và `target/`.
- Không dùng tài khoản seed trong production.
- Giới hạn Swagger UI trong môi trường production.
- Cấu hình CORS theo domain cụ thể.
- Bổ sung HTTPS, rate limiting và quy trình rotation secret.
- Cân nhắc xóa secret khỏi lịch sử Git, không chỉ sửa ở commit mới.

Gợi ý `.gitignore`:

```gitignore
target/
logs/
${LOG_DIR}/
*.log
*.log.gz
.env
application-secret.properties
```

## License

Repository hiện chưa khai báo license. Hãy bổ sung file `LICENSE` nếu dự án được chia sẻ hoặc tái sử dụng.
