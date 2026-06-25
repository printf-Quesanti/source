-- ============================================
-- 大学成绩管理系统 - 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS college_grade_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE college_grade_system;

-- 用户表
DROP TABLE IF EXISTS sys_grade_log;
DROP TABLE IF EXISTS sys_grade;
DROP TABLE IF EXISTS sys_student_course;
DROP TABLE IF EXISTS sys_teacher_course;
DROP TABLE IF EXISTS sys_course;
DROP TABLE IF EXISTS sys_class;
DROP TABLE IF EXISTS sys_major;
DROP TABLE IF EXISTS sys_college;
DROP TABLE IF EXISTS sys_semester;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT 'ADMIN, TEACHER, STUDENT',
    phone VARCHAR(20),
    email VARCHAR(100),
    status INT DEFAULT 1 COMMENT '1-正常 0-禁用',
    class_id BIGINT,
    college_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE sys_college (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    college_name VARCHAR(100) NOT NULL,
    college_code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

CREATE TABLE sys_major (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    major_name VARCHAR(100) NOT NULL,
    major_code VARCHAR(20) NOT NULL UNIQUE,
    college_id BIGINT NOT NULL,
    description VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (college_id) REFERENCES sys_college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

CREATE TABLE sys_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,
    class_code VARCHAR(20) NOT NULL UNIQUE,
    major_id BIGINT NOT NULL,
    grade_year INT NOT NULL COMMENT '入学年份',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (major_id) REFERENCES sys_major(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

CREATE TABLE sys_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    credit DECIMAL(3,1) NOT NULL,
    hours INT NOT NULL,
    course_type VARCHAR(20) NOT NULL COMMENT 'REQUIRED-必修 ELECTIVE-选修 PUBLIC-公共',
    college_id BIGINT,
    description VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (college_id) REFERENCES sys_college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

CREATE TABLE sys_semester (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    semester_name VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    is_current INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

CREATE TABLE sys_teacher_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    class_ids VARCHAR(500) COMMENT 'JSON数组，如[1,2,3]',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (teacher_id) REFERENCES sys_user(id),
    FOREIGN KEY (course_id) REFERENCES sys_course(id),
    FOREIGN KEY (semester_id) REFERENCES sys_semester(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师授课关系表';

CREATE TABLE sys_student_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    teacher_course_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT 'NORMAL-正常, DROPPED-退课',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (student_id) REFERENCES sys_user(id),
    FOREIGN KEY (teacher_course_id) REFERENCES sys_teacher_course(id),
    UNIQUE KEY uk_student_tc (student_id, teacher_course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生选课表';

CREATE TABLE sys_grade (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    teacher_course_id BIGINT NOT NULL,
    usual_score DECIMAL(5,1),
    exam_score DECIMAL(5,1),
    final_score DECIMAL(5,1),
    gpa_point DECIMAL(3,1),
    grade_status VARCHAR(20) DEFAULT 'NORMAL' COMMENT 'NORMAL-正常, RETAKE-补考, RESIT-重修',
    remarks VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    FOREIGN KEY (student_id) REFERENCES sys_user(id),
    FOREIGN KEY (teacher_course_id) REFERENCES sys_teacher_course(id),
    UNIQUE KEY uk_student_tc (student_id, teacher_course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

CREATE TABLE sys_grade_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade_id BIGINT NOT NULL,
    old_score DECIMAL(5,1),
    new_score DECIMAL(5,1),
    operator_id BIGINT NOT NULL,
    reason VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (grade_id) REFERENCES sys_grade(id),
    FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩修改日志表';

-- 索引
CREATE INDEX idx_user_role ON sys_user(role);
CREATE INDEX idx_user_class ON sys_user(class_id);
CREATE INDEX idx_user_college ON sys_user(college_id);
CREATE INDEX idx_major_college ON sys_major(college_id);
CREATE INDEX idx_class_major ON sys_class(major_id);
CREATE INDEX idx_course_college ON sys_course(college_id);
CREATE INDEX idx_course_type ON sys_course(course_type);
CREATE INDEX idx_tc_teacher ON sys_teacher_course(teacher_id);
CREATE INDEX idx_tc_semester ON sys_teacher_course(semester_id);
CREATE INDEX idx_sc_student ON sys_student_course(student_id);
CREATE INDEX idx_grade_student ON sys_grade(student_id);
CREATE INDEX idx_grade_tc ON sys_grade(teacher_course_id);
CREATE INDEX idx_grade_log_grade ON sys_grade_log(grade_id);
