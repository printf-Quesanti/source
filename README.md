# 大学成绩管理系统

> Spring Boot 3.5 + Vue 3 + MyBatis-Plus + MySQL

## 项目简介

面向高校教学场景的大学成绩管理系统，覆盖学生、教师、管理员三种角色的核心业务流程。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.5, MyBatis-Plus 3.5, Spring Security, JWT |
| 前端 | Vue 3 (Composition API), Element Plus, ECharts, Pinia |
| 数据库 | MySQL 8.0 |
| 部署 | Docker + Docker Compose |

## 快速开始

### Docker 部署（推荐）

```bash
# 1. 打包
mvn clean package -DskipTests -f pom.xml
cd frontend && npm install && npm run build && cd ..

# 2. 启动
docker-compose up -d

# 3. 访问 http://localhost:8080
```

### 本地开发

**环境要求:** JDK 21+, Node.js 18+, MySQL 8.0

```bash
# 1. 创建MySQL数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS college_grade_system DEFAULT CHARACTER SET utf8mb4;"

# 2. 启动后端
mvn spring-boot:run -f pom.xml

# 3. 启动前端
cd frontend && npm install && npm run dev
# 访问 http://localhost:5173
```

## 演示账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher | teacher123 |
| 学生 | student | student123 |

## 功能模块

### 管理员
- 📊 仪表盘（统计卡片 + 操作日志）
- 🏫 学院管理、专业管理、班级管理
- 📚 课程管理、学期管理
- 👥 用户管理（学生/教师/管理员）
- 🔗 授课安排
- 📈 全校成绩统计

### 教师
- ✏️ 成绩录入（批量录入，自动计算总评与绩点）
- 🔍 成绩查询（按课程/班级，分数分布图表）
- 📊 成绩统计分析

### 学生
- 📝 在线选课 / 退课
- 📄 成绩单（按学期汇总，GPA计算）
- 📈 GPA趋势图

## 测试数据

- 6个学院、15个专业、45+个班级
- 30名教师、500+名学生
- 68门课程（公共课+专业课）
- 2000+条成绩记录
- 首次启动自动加载测试数据

## 项目结构

```
college-grade-system/
├── pom.xml                          # Maven配置
├── Dockerfile                       # Docker镜像
├── docker-compose.yml               # Docker编排
├── src/main/java/com/example/gradesystem/
│   ├── config/                      # 配置（Security, JWT, MyBatis-Plus）
│   ├── controller/                  # REST API 控制器
│   ├── entity/                      # 数据库实体
│   ├── mapper/                      # MyBatis-Plus Mapper
│   ├── service/                     # 业务逻辑
│   ├── dto/ / vo/                   # VO/DTO 数据传输对象
│   ├── common/                      # Result, 异常处理, 分页
│   └── enums/                       # 枚举
├── src/main/resources/
│   ├── application.yml              # 应用配置
│   └── schema.sql                   # 数据库DDL
└── frontend/                        # Vue 3 前端
    ├── src/views/admin/             # 管理员页面
    ├── src/views/teacher/           # 教师页面
    ├── src/views/student/           # 学生页面
    ├── src/api/                     # API封装
    ├── src/router/                  # 路由
    └── src/stores/                  # Pinia Store
```
