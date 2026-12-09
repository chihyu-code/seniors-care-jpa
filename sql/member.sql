CREATE TABLE employee (
    emp_id          INT             IDENTITY(1,1)   PRIMARY KEY,         
    emp_name        NVARCHAR(50)    NOT NULL UNIQUE,                     
    password        NVARCHAR(255)   NOT NULL,                            
    email           NVARCHAR(200)   NULL,                                
    role            NVARCHAR(50)    NOT NULL DEFAULT 'Employee',          
    is_active        BIT             NOT NULL DEFAULT 1,                 
    createdAt       DATE       NOT NULL DEFAULT SYSUTCDATETIME(),        
    updatedAt       DATE       NOT NULL DEFAULT SYSUTCDATETIME(),        
);

CREATE TABLE pwdReset (
      id INT IDENTITY(1,1) PRIMARY KEY,
      emp_id INT NOT NULL,
      code CHAR(6) NOT NULL,
      expires_at DATETIME2 NOT NULL,
      used BIT NOT NULL DEFAULT 0
);

CREATE TABLE emp_log (
     id          BIGINT      IDENTITY(1,1) PRIMARY KEY,
     emp_name    NVARCHAR(50)    NOT NULL UNIQUE,
     action      VARCHAR(50) NOT NULL,
     target_name NVARCHAR(50)    NOT NULL UNIQUE,
     created_at  DATETIME2   NOT NULL DEFAULT SYSUTCDATETIME()
);


CREATE TABLE member (
      member_id       INT            IDENTITY(1,1)    PRIMARY KEY,
      member_name       NVARCHAR(50)   NOT NULL,
      main_phone      VARCHAR(20)    NOT NULL          UNIQUE,
      gender          BIT            NOT NULL,
      birthday      DATE           NOT NULL,
      is_active       BIT                           DEFAULT 1,
      ban_at          DATE           NULL,
      ban_reason      NVARCHAR(MAX)  NULL,
      caregiver_name  NVARCHAR(50)   NULL,
      caregiver_phone VARCHAR(20)                      UNIQUE,
      created_at      DATETIME2                     DEFAULT SYSUTCDATETIME(),
      login_at        DATETIME2                     DEFAULT SYSUTCDATETIME()
);

CREATE TABLE phone_verification (
      id            BIGINT       IDENTITY(1,1)    PRIMARY KEY,
      member_id     INT          NOT NULL,
      otp_code      CHAR(6)      NOT NULL,
      expires_at    DATETIME2    NOT NULL,
      is_used       BIT                        DEFAULT 0,
);

SELECT * from employee