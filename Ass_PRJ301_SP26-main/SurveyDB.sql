CREATE DATABASE SurveyDB;
GO

USE SurveyDB;
GO

CREATE TABLE [Role] (
    role_id INT PRIMARY KEY IDENTITY(1,1),
    role_name NVARCHAR(50) NOT NULL
);


CREATE TABLE [User] (
    user_id INT PRIMARY KEY IDENTITY(1,1),
    email NVARCHAR(100) UNIQUE NOT NULL,
    password NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(100),
    phone NVARCHAR(20),
    is_active BIT DEFAULT 1,
    role_id INT DEFAULT 2 REFERENCES [Role](role_id),
    created_at DATETIME DEFAULT GETDATE()
);

CREATE TABLE Survey (
    survey_id INT PRIMARY KEY IDENTITY(1,1),
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX),
    creator_id INT REFERENCES [User](user_id),
    is_public BIT DEFAULT 1,
    is_hidden BIT DEFAULT 0,
    start_date DATETIME,
    end_date DATETIME,
    status BIT DEFAULT 1,
    approval_status INT DEFAULT 1,
    rejection_reason NVARCHAR(500) NULL,
    short_link NVARCHAR(20) UNIQUE,
    created_at DATETIME DEFAULT GETDATE()
);

CREATE TABLE Question (
    question_id INT PRIMARY KEY IDENTITY(1,1),
    survey_id INT REFERENCES Survey(survey_id) ON DELETE CASCADE,
    content NVARCHAR(500) NOT NULL,
    question_type INT NOT NULL,
    display_order INT DEFAULT 0,
    is_required BIT DEFAULT 1
);

CREATE TABLE [Option] (
    option_id INT PRIMARY KEY IDENTITY(1,1),
    question_id INT REFERENCES Question(question_id) ON DELETE CASCADE,
    option_text NVARCHAR(500) NOT NULL,
    display_order INT DEFAULT 0
);

CREATE TABLE Response (
    response_id INT PRIMARY KEY IDENTITY(1,1),
    survey_id INT REFERENCES Survey(survey_id),
    user_id INT REFERENCES [User](user_id),
    submitted_at DATETIME DEFAULT GETDATE()
);

CREATE TABLE ResponseDetail (
    detail_id INT PRIMARY KEY IDENTITY(1,1),
    response_id INT REFERENCES Response(response_id) ON DELETE CASCADE,
    question_id INT REFERENCES Question(question_id),
    answer_text NVARCHAR(MAX),
    option_id INT REFERENCES [Option](option_id)
);

CREATE TABLE [Report] (
    report_id INT IDENTITY(1,1) PRIMARY KEY,
    survey_id INT NOT NULL,
    user_id INT NOT NULL,
    reason NVARCHAR(500) NOT NULL,
    status INT DEFAULT 0,
    admin_id INT NULL,
    processed_at DATETIME NULL,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (survey_id) REFERENCES Survey(survey_id),
    FOREIGN KEY (user_id) REFERENCES [User](user_id)
);

INSERT INTO [Role] (role_name) VALUES (N'Admin'), (N'User'), (N'Survey Creator');

INSERT INTO [User] (email, password, full_name, role_id, is_active) VALUES
    ('admin@gmail.com', 'Admin@123', N'Admin Default', 1, 1),
    ('creator@gmail.com', 'Creator@123', N'Survey Creator', 3, 1),
    ('user@gmail.com', 'User@123', N'User Default', 2, 1);