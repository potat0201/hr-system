CREATE TABLE employee (
                          id varchar(36) NOT NULL,
                          username varchar(100) NOT NULL,
                          password varchar(255) NOT NULL,
                          full_name varchar(150) NOT NULL,
                          email varchar(150) NOT NULL,
                          phone varchar(20),
                          department varchar(100),
                          role varchar(50) NOT NULL,
                          employeeStatus varchar(50) NOT NULL,
                          create_at timestamp DEFAULT CURRENT_TIMESTAMP,
                          PRIMARY KEY (id),
                          UNIQUE (username),
                          UNIQUE (email)
);

CREATE TABLE attendance (
                            id varchar(36) NOT NULL,
                            user_id varchar(36) NOT NULL,
                            attendance_date date NOT NULL,
                            check_in_time timestamp,
                            check_out_time timestamp,
                            attendance_status varchar(50) NOT NULL,
                            created_at timestamp NOT NULL,
                            updated_at timestamp,
                            PRIMARY KEY (id),
                            UNIQUE (user_id, attendance_date),
                            CONSTRAINT fk_attendance_user
                                FOREIGN KEY (user_id) REFERENCES employee(id) ON DELETE CASCADE
);

CREATE TABLE late_request (
                              id varchar(36) NOT NULL,
                              user_id varchar(36) NOT NULL,
                              request_date date NOT NULL,
                              reason text NOT NULL,
                              late_request_status varchar(50) NOT NULL,
                              approved_by varchar(36),
                              approved_at timestamp,
                              created_at timestamp NOT NULL,
                              PRIMARY KEY (id),
                              CONSTRAINT fk_late_user
                                  FOREIGN KEY (user_id) REFERENCES employee(id) ON DELETE CASCADE,
                              CONSTRAINT fk_late_approver
                                  FOREIGN KEY (approved_by) REFERENCES employee(id) ON DELETE SET NULL
);

CREATE TABLE refresh_token (
                               id varchar(36) NOT NULL,
                               user_id varchar(36) NOT NULL,
                               token_hash varchar(255) NOT NULL,
                               expiry_date timestamp NOT NULL,
                               revoked boolean NOT NULL DEFAULT FALSE,
                               created_at timestamp NOT NULL,
                               device_info varchar(255) NOT NULL,
                               PRIMARY KEY (id),
                               UNIQUE (token_hash)
);