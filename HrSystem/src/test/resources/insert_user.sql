INSERT INTO employee (
    id, username, password, full_name, email, phone, department, role, employeeStatus, create_at
) VALUES (
             '1',
             'employee1',
             '$2a$10$RZpWE5bYtU.9ythynZ6fG.kA8nxnaHTbzyLtVDPAs7TBtAiK/JOqe',
             'Nguyen Van A',
             'employee1@gmail.com',
             '0123456789',
             'IT',
             'EMPLOYEE',
             'ACTIVE',
             CURRENT_TIMESTAMP
         );

INSERT INTO employee (
    id, username, password, full_name, email, phone, department, role, employeeStatus, create_at
) VALUES (
             '2',
             'admin1',
             '$2a$10$RZpWE5bYtU.9ythynZ6fG.kA8nxnaHTbzyLtVDPAs7TBtAiK/JOqe',
             'Tran Van B',
             'admin1@gmail.com',
             '0987654321',
             'HR',
             'ADMIN',
             'ACTIVE',
             CURRENT_TIMESTAMP
         );
