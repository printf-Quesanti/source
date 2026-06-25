package com.example.gradesystem.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClassMapper classMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final TeacherCourseMapper tcMapper;
    private final StudentCourseMapper scMapper;
    private final GradeMapper gradeMapper;
    private final PasswordEncoder passwordEncoder;

    private final Random rand = new Random(42);

    public DataInitializer(UserMapper userMapper, CollegeMapper collegeMapper,
                           MajorMapper majorMapper, ClassMapper classMapper,
                           CourseMapper courseMapper, SemesterMapper semesterMapper,
                           TeacherCourseMapper tcMapper, StudentCourseMapper scMapper,
                           GradeMapper gradeMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.collegeMapper = collegeMapper;
        this.majorMapper = majorMapper;
        this.classMapper = classMapper;
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.tcMapper = tcMapper;
        this.scMapper = scMapper;
        this.gradeMapper = gradeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 已有数据跳过
        if (userMapper.selectCount(null) > 0) return;

        System.out.println("===== 开始初始化测试数据 =====");

        // 1. 创建学期
        List<Semester> semesters = createSemesters();

        // 2. 创建学院
        List<College> colleges = createColleges();

        // 3. 创建专业
        List<Major> majors = createMajors(colleges);

        // 4. 创建班级
        List<Clazz> classes = createClasses(majors);

        // 5. 创建课程
        List<Course> courses = createCourses(colleges);

        // 6. 创建用户（管理员、教师、学生）
        Map<String, List<User>> users = createUsers(colleges, classes);

        // 7. 创建授课安排
        List<TeacherCourse> teacherCourses = createTeacherCourses(users, courses, semesters, classes);

        // 8. 学生选课
        createStudentCourses(users, teacherCourses, classes);

        // 9. 录入成绩
        createGrades(users, teacherCourses);

        System.out.println("===== 测试数据初始化完成 =====");
        System.out.println("管理员: admin / admin123");
        System.out.println("教师: teacher / teacher123");
        System.out.println("学生: student / student123");
        System.out.println("学院: " + collegeMapper.selectCount(null) + " 个");
        System.out.println("专业: " + majorMapper.selectCount(null) + " 个");
        System.out.println("班级: " + classMapper.selectCount(null) + " 个");
        System.out.println("课程: " + courseMapper.selectCount(null) + " 门");
        System.out.println("学生: " + userMapper.selectCount(null) + " 人");
    }

    private List<Semester> createSemesters() {
        String[][] data = {
            {"2023-2024-1", "2023-09-01", "2024-01-15"},
            {"2023-2024-2", "2024-02-20", "2024-07-05"},
            {"2024-2025-1", "2024-09-01", "2025-01-15"},
            {"2024-2025-2", "2025-02-20", "2025-07-05"},
            {"2025-2026-1", "2025-09-01", "2026-01-15"}
        };
        List<Semester> list = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            Semester s = new Semester();
            s.setSemesterName(data[i][0]);
            s.setStartDate(LocalDate.parse(data[i][1]));
            s.setEndDate(LocalDate.parse(data[i][2]));
            s.setIsCurrent(i == data.length - 1 ? 1 : 0);
            semesterMapper.insert(s);
            list.add(s);
        }
        return list;
    }

    private List<College> createColleges() {
        String[][] data = {
            {"计算机科学与技术学院", "CS"},
            {"数学与统计学院", "MATH"},
            {"物理与电子工程学院", "PHYS"},
            {"外国语学院", "FL"},
            {"经济与管理学院", "EM"},
            {"文学院", "LIT"}
        };
        List<College> list = new ArrayList<>();
        for (String[] d : data) {
            College c = new College();
            c.setCollegeName(d[0]);
            c.setCollegeCode(d[1]);
            collegeMapper.insert(c);
            list.add(c);
        }
        return list;
    }

    private List<Major> createMajors(List<College> colleges) {
        String[][] data = {
            {"CS"}, {"计算机科学与技术", "CST"}, {"软件工程", "SE"}, {"人工智能", "AI"},
            {"MATH"}, {"数学与应用数学", "MAM"}, {"信息与计算科学", "ICS"}, {"统计学", "STAT"},
            {"PHYS"}, {"物理学", "PHY"}, {"电子信息工程", "EIE"},
            {"FL"}, {"英语", "ENG"}, {"日语", "JPN"},
            {"EM"}, {"工商管理", "BA"}, {"会计学", "ACC"}, {"金融学", "FIN"},
            {"LIT"}, {"汉语言文学", "CL"}, {"新闻传播学", "JOUR"}
        };
        List<Major> list = new ArrayList<>();
        College currentCollege = null;
        for (String[] d : data) {
            if (d.length == 1) {
                String code = d[0];
                currentCollege = colleges.stream().filter(c -> c.getCollegeCode().equals(code)).findFirst().orElse(null);
                continue;
            }
            if (currentCollege == null) continue;
            Major m = new Major();
            m.setMajorName(d[0]);
            m.setMajorCode(d[1]);
            m.setCollegeId(currentCollege.getId());
            majorMapper.insert(m);
            list.add(m);
        }
        return list;
    }

    private List<Clazz> createClasses(List<Major> majors) {
        List<Clazz> list = new ArrayList<>();
        for (Major m : majors) {
            for (int year = 2022; year <= 2025; year++) {
                for (int seq = 1; seq <= (rand.nextBoolean() ? 2 : 1); seq++) {
                    Clazz c = new Clazz();
                    c.setClassName(m.getMajorName() + year + "级" + seq + "班");
                    c.setClassCode(m.getMajorCode() + year + "0" + seq);
                    c.setMajorId(m.getId());
                    c.setGradeYear(year);
                    classMapper.insert(c);
                    list.add(c);
                }
            }
        }
        return list;
    }

    private List<Course> createCourses(List<College> colleges) {
        List<Course> list = new ArrayList<>();
        // 公共课
        String[][] publicCourses = {
            {"大学英语I", "ENG001", "4", "64", "PUBLIC"},
            {"大学英语II", "ENG002", "4", "64", "PUBLIC"},
            {"大学体育I", "PE001", "1", "32", "PUBLIC"},
            {"大学体育II", "PE002", "1", "32", "PUBLIC"},
            {"思想政治理论", "POL001", "3", "48", "PUBLIC"},
            {"马克思主义基本原理", "POL002", "3", "48", "PUBLIC"},
            {"形势与政策", "POL003", "1", "16", "PUBLIC"},
            {"军事理论", "MIL001", "2", "32", "PUBLIC"},
            {"大学生心理健康", "PSY001", "2", "32", "PUBLIC"},
            {"创新创业基础", "INN001", "2", "32", "PUBLIC"},
        };

        for (String[] d : publicCourses) {
            list.add(createCourse(d[0], d[1], d[2], d[3], d[4], null));
        }

        // 各学院专业课
        Map<String, String[][]> majorCourses = new LinkedHashMap<>();
        majorCourses.put("CS", new String[][]{
            {"程序设计基础", "CS101", "4", "64", "REQUIRED"},
            {"数据结构", "CS102", "4", "64", "REQUIRED"},
            {"操作系统", "CS201", "4", "64", "REQUIRED"},
            {"计算机网络", "CS202", "4", "64", "REQUIRED"},
            {"数据库原理", "CS203", "3", "48", "REQUIRED"},
            {"Java程序设计", "CS204", "3", "48", "REQUIRED"},
            {"软件工程", "CS301", "3", "48", "REQUIRED"},
            {"人工智能导论", "CS302", "3", "48", "REQUIRED"},
            {"编译原理", "CS303", "3", "48", "ELECTIVE"},
            {"Python数据分析", "CS304", "2", "32", "ELECTIVE"},
            {"Web前端开发", "CS305", "2", "32", "ELECTIVE"},
            {"Linux系统管理", "CS306", "2", "32", "ELECTIVE"},
            {"机器学习", "CS401", "3", "48", "ELECTIVE"},
        });
        majorCourses.put("MATH", new String[][]{
            {"数学分析", "MATH101", "5", "80", "REQUIRED"},
            {"高等代数", "MATH102", "5", "80", "REQUIRED"},
            {"概率论", "MATH201", "4", "64", "REQUIRED"},
            {"数理统计", "MATH202", "4", "64", "REQUIRED"},
            {"常微分方程", "MATH301", "3", "48", "REQUIRED"},
            {"数值分析", "MATH302", "3", "48", "ELECTIVE"},
            {"运筹学", "MATH303", "3", "48", "ELECTIVE"},
            {"数学建模", "MATH401", "3", "48", "ELECTIVE"},
        });
        majorCourses.put("PHYS", new String[][]{
            {"力学", "PHY101", "4", "64", "REQUIRED"},
            {"电磁学", "PHY102", "4", "64", "REQUIRED"},
            {"量子力学", "PHY201", "4", "64", "REQUIRED"},
            {"固体物理", "PHY202", "3", "48", "REQUIRED"},
            {"模拟电路", "PHY301", "3", "48", "REQUIRED"},
            {"数字电路", "PHY302", "3", "48", "REQUIRED"},
            {"信号与系统", "PHY303", "3", "48", "ELECTIVE"},
            {"嵌入式系统", "PHY401", "3", "48", "ELECTIVE"},
        });
        majorCourses.put("FL", new String[][]{
            {"综合英语", "ENG101", "6", "96", "REQUIRED"},
            {"英语写作", "ENG102", "3", "48", "REQUIRED"},
            {"英语听力", "ENG201", "2", "32", "REQUIRED"},
            {"英国文学", "ENG202", "3", "48", "REQUIRED"},
            {"翻译理论与实践", "ENG301", "3", "48", "REQUIRED"},
            {"日语基础", "JPN101", "6", "96", "REQUIRED"},
            {"日语语法", "JPN201", "3", "48", "REQUIRED"},
            {"日本文学", "JPN301", "3", "48", "ELECTIVE"},
        });
        majorCourses.put("EM", new String[][]{
            {"微观经济学", "EM101", "3", "48", "REQUIRED"},
            {"宏观经济学", "EM102", "3", "48", "REQUIRED"},
            {"管理学原理", "EM201", "3", "48", "REQUIRED"},
            {"市场营销", "EM202", "3", "48", "REQUIRED"},
            {"基础会计", "EM203", "4", "64", "REQUIRED"},
            {"财务管理", "EM301", "3", "48", "REQUIRED"},
            {"人力资源管理", "EM302", "3", "48", "ELECTIVE"},
            {"国际贸易", "EM303", "3", "48", "ELECTIVE"},
        });
        majorCourses.put("LIT", new String[][]{
            {"现代汉语", "LIT101", "3", "48", "REQUIRED"},
            {"古代汉语", "LIT102", "3", "48", "REQUIRED"},
            {"中国古代文学", "LIT201", "4", "64", "REQUIRED"},
            {"中国现当代文学", "LIT202", "4", "64", "REQUIRED"},
            {"写作学", "LIT301", "3", "48", "REQUIRED"},
            {"新闻学概论", "JOUR101", "3", "48", "REQUIRED"},
            {"传播学", "JOUR201", "3", "48", "REQUIRED"},
            {"新闻采访与写作", "JOUR301", "3", "48", "REQUIRED"},
            {"新媒体概论", "JOUR302", "2", "32", "ELECTIVE"},
        });

        for (Map.Entry<String, String[][]> entry : majorCourses.entrySet()) {
            College college = colleges.stream()
                    .filter(c -> c.getCollegeCode().equals(entry.getKey())).findFirst().orElse(null);
            for (String[] d : entry.getValue()) {
                list.add(createCourse(d[0], d[1], d[2], d[3], d[4], college));
            }
        }

        return list;
    }

    private Course createCourse(String name, String code, String credit, String hours, String type, College college) {
        Course c = new Course();
        c.setCourseName(name);
        c.setCourseCode(code);
        c.setCredit(new BigDecimal(credit));
        c.setHours(Integer.parseInt(hours));
        c.setCourseType(type);
        c.setCollegeId(college != null ? college.getId() : null);
        courseMapper.insert(c);
        return c;
    }

    private Map<String, List<User>> createUsers(List<College> colleges, List<Clazz> classes) {
        Map<String, List<User>> result = new HashMap<>();
        String pwd = passwordEncoder.encode("123456");

        // 管理员
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setRole("ADMIN");
        admin.setStatus(1);
        admin.setCollegeId(colleges.get(0).getId());
        userMapper.insert(admin);

        // 教师 - 每学院5人
        List<User> teachers = new ArrayList<>();
        String[] surnames = {"张", "王", "李", "赵", "陈", "刘", "黄", "周", "吴", "郑",
                "钱", "孙", "杨", "朱", "马", "胡", "林", "何", "高", "罗",
                "郭", "梁", "宋", "唐", "韩", "曹", "许", "邓", "冯", "彭"};
        String[] givenNames = {"建国", "伟", "芳", "娜", "秀英", "敏", "静", "丽", "强", "磊",
                "洋", "勇", "艳", "杰", "军", "明", "华", "平", "文", "峰"};

        int tIdx = 0;
        for (College college : colleges) {
            for (int i = 0; i < 5; i++) {
                User t = new User();
                String realName = surnames[tIdx % surnames.length] + givenNames[(tIdx + i) % givenNames.length];
                // 第一个教师用 teacher 账号
                if (tIdx == 0 && i == 0) {
                    t.setUsername("teacher");
                    t.setPassword(passwordEncoder.encode("teacher123"));
                } else {
                    t.setUsername("t" + String.format("%03d", tIdx + i));
                    t.setPassword(pwd);
                }
                t.setRealName(realName);
                t.setRole("TEACHER");
                t.setStatus(1);
                t.setCollegeId(college.getId());
                t.setPhone("138" + String.format("%08d", rand.nextInt(100000000)));
                t.setEmail("teacher" + (tIdx + i) + "@university.edu.cn");
                userMapper.insert(t);
                teachers.add(t);
            }
            tIdx += 5;
        }

        // 学生 - 每班级8-12人
        List<User> students = new ArrayList<>();
        int sIdx = 0;
        Map<Long, List<Clazz>> majorClasses = classes.stream()
                .collect(Collectors.groupingBy(Clazz::getMajorId));

        for (Clazz clazz : classes) {
            int count = 8 + rand.nextInt(5); // 8-12人
            for (int i = 0; i < count; i++) {
                User s = new User();
                String realName = surnames[(sIdx + i) % surnames.length] + givenNames[(sIdx * 3 + i) % givenNames.length];
                // 第一个学生用 student 账号
                if (sIdx == 0 && i == 0) {
                    s.setUsername("student");
                    s.setPassword(passwordEncoder.encode("student123"));
                } else {
                    s.setUsername("s" + String.format("%04d", sIdx + i));
                    s.setPassword(pwd);
                }
                s.setRealName(realName);
                s.setRole("STUDENT");
                s.setStatus(1);
                s.setClassId(clazz.getId());
                s.setCollegeId(findCollegeId(clazz));
                s.setPhone("139" + String.format("%08d", rand.nextInt(100000000)));
                s.setEmail("student" + (sIdx + i) + "@university.edu.cn");
                userMapper.insert(s);
                students.add(s);
            }
            sIdx += count;
        }

        result.put("teachers", teachers);
        result.put("students", students);
        return result;
    }

    private Long findCollegeId(Clazz clazz) {
        Major major = majorMapper.selectById(clazz.getMajorId());
        return major != null ? major.getCollegeId() : null;
    }

    private List<TeacherCourse> createTeacherCourses(Map<String, List<User>> users,
                                                      List<Course> courses, List<Semester> semesters,
                                                      List<Clazz> classes) {
        List<User> teachers = users.get("teachers");
        List<TeacherCourse> list = new ArrayList<>();
        // 按学院对课程和教师分组
        for (int i = 0; i < teachers.size(); i++) {
            User teacher = teachers.get(i);
            int collegeIdx = i / 5;
            int localIdx = i % 5;

            // 找到该学院的课程
            List<Course> collegeCourses = courses.stream()
                    .filter(c -> c.getCollegeId() == null || c.getCollegeId().equals(teacher.getCollegeId()))
                    .collect(Collectors.toList());

            // 每教师分配2-4门课
            int courseCount = 2 + rand.nextInt(3);
            for (int j = 0; j < courseCount; j++) {
                Course course = collegeCourses.get((localIdx * 3 + j) % collegeCourses.size());
                Semester semester = semesters.get(rand.nextInt(semesters.size()));

                // 选择授课班级（该教师所在学院的班级）
                List<Clazz> collegeClasses = new ArrayList<>();
                for (Clazz c : classes) {
                    // Simple: match by major's college
                    if (c.getMajorId() != null) {
                        Major major = majorMapper.selectById(c.getMajorId());
                        if (major != null && major.getCollegeId().equals(teacher.getCollegeId())) {
                            collegeClasses.add(c);
                        }
                    }
                }
                if (collegeClasses.isEmpty()) continue;

                // 选1-3个班级
                int classCount = 1 + rand.nextInt(Math.min(3, collegeClasses.size()));
                Collections.shuffle(collegeClasses, new Random(42 + i * 10 + j));
                List<Long> cids = collegeClasses.subList(0, classCount).stream()
                        .map(Clazz::getId).collect(Collectors.toList());

                TeacherCourse tc = new TeacherCourse();
                tc.setTeacherId(teacher.getId());
                tc.setCourseId(course.getId());
                tc.setSemesterId(semester.getId());
                tc.setClassIds(com.alibaba.fastjson2.JSON.toJSONString(cids));
                tcMapper.insert(tc);
                list.add(tc);
            }
        }
        return list;
    }

    private void createStudentCourses(Map<String, List<User>> users,
                                       List<TeacherCourse> teacherCourses,
                                       List<Clazz> classes) {
        List<User> students = users.get("students");

        for (User student : students) {
            // 找到该学生班级对应的授课安排
            List<TeacherCourse> availableTC = teacherCourses.stream()
                    .filter(tc -> classIdsContains(tc.getClassIds(), student.getClassId()))
                    .collect(Collectors.toList());

            // 每学生选4-8门课
            int count = 4 + rand.nextInt(5);
            count = Math.min(count, availableTC.size());
            Collections.shuffle(availableTC, new Random(student.getId().hashCode()));
            for (int i = 0; i < count; i++) {
                TeacherCourse tc = availableTC.get(i);
                // 检查是否已选
                if (scMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, student.getId())
                        .eq(StudentCourse::getTeacherCourseId, tc.getId())) > 0) continue;

                StudentCourse sc = new StudentCourse();
                sc.setStudentId(student.getId());
                sc.setTeacherCourseId(tc.getId());
                sc.setStatus("NORMAL");
                scMapper.insert(sc);
            }
        }
    }

    private void createGrades(Map<String, List<User>> users,
                               List<TeacherCourse> teacherCourses) {
        List<User> students = users.get("students");

        for (User student : students) {
            List<StudentCourse> selections = scMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudentCourse>()
                            .eq(StudentCourse::getStudentId, student.getId())
                            .eq(StudentCourse::getStatus, "NORMAL"));

            for (StudentCourse sc : selections) {
                // 生成合理成绩（大多数正常，少量不及格）
                double r = rand.nextDouble();
                int examScore;
                if (r < 0.05) {
                    examScore = 25 + rand.nextInt(35); // 5% 不及格 (25-59)
                } else if (r < 0.2) {
                    examScore = 60 + rand.nextInt(15); // 15% 及格 (60-74)
                } else if (r < 0.5) {
                    examScore = 75 + rand.nextInt(10); // 30% 中等 (75-84)
                } else if (r < 0.85) {
                    examScore = 85 + rand.nextInt(8);  // 35% 良好 (85-92)
                } else {
                    examScore = 93 + rand.nextInt(8);   // 15% 优秀 (93-100)
                }

                int usualScore = Math.min(100, examScore + rand.nextInt(11) - 5);
                if (usualScore < 0) usualScore = 40 + rand.nextInt(60);

                double finalScore = usualScore * 0.3 + examScore * 0.7;
                BigDecimal fs = new BigDecimal(String.format("%.1f", finalScore));
                BigDecimal gpa = calcGpa(fs);

                Grade grade = new Grade();
                grade.setStudentId(student.getId());
                grade.setTeacherCourseId(sc.getTeacherCourseId());
                grade.setUsualScore(new BigDecimal(usualScore));
                grade.setExamScore(new BigDecimal(examScore));
                grade.setFinalScore(fs);
                grade.setGpaPoint(gpa);
                grade.setGradeStatus(fs.compareTo(new BigDecimal("60")) < 0 ? "RETAKE" : "NORMAL");
                gradeMapper.insert(grade);
            }
        }
    }

    private BigDecimal calcGpa(BigDecimal score) {
        double s = score.doubleValue();
        if (s >= 95) return new BigDecimal("4.0");
        if (s >= 90) return new BigDecimal("3.7");
        if (s >= 85) return new BigDecimal("3.3");
        if (s >= 80) return new BigDecimal("3.0");
        if (s >= 75) return new BigDecimal("2.7");
        if (s >= 70) return new BigDecimal("2.3");
        if (s >= 65) return new BigDecimal("2.0");
        if (s >= 60) return new BigDecimal("1.0");
        return BigDecimal.ZERO;
    }

    private boolean classIdsContains(String classIds, Long classId) {
        try {
            List<Long> ids = com.alibaba.fastjson2.JSON.parseArray(classIds, Long.class);
            return ids != null && ids.contains(classId);
        } catch (Exception e) {
            return false;
        }
    }
}
