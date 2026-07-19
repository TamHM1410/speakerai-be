INSERT INTO learning_domains(id,code,name,description,order_index) VALUES
('10000000-0000-0000-0000-000000000001','LANGUAGE','Ngoại ngữ','Các khóa học ngoại ngữ',1),
('10000000-0000-0000-0000-000000000002','INFORMATION_TECHNOLOGY','Công nghệ thông tin','Lập trình và hạ tầng',2);
INSERT INTO categories(id,domain_id,code,name,order_index) VALUES
('20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','ENGLISH_COMMUNICATION','Tiếng Anh giao tiếp',1),
('20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','BACKEND','Backend Development',1);
INSERT INTO courses(id,category_id,code,name,description,level,language_code,estimated_minutes,status,published_at) VALUES
('30000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','ENGLISH_A1','English Communication A1','Giao tiếp tiếng Anh cho người mới bắt đầu','BEGINNER','en',60,'PUBLISHED',now()),
('30000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000002','SPRING_BOOT_BASIC','Spring Boot Fundamentals','Xây dựng REST API với Spring Boot','BEGINNER','vi',90,'PUBLISHED',now());
INSERT INTO course_modules(id,course_id,code,name,order_index,estimated_minutes) VALUES
('40000000-0000-0000-0000-000000000001','30000000-0000-0000-0000-000000000001','GREETINGS','Greetings',1,30),
('40000000-0000-0000-0000-000000000002','30000000-0000-0000-0000-000000000002','REST','REST API Basics',1,45);
INSERT INTO lessons(id,module_id,code,name,lesson_type,order_index,passing_score,estimated_minutes) VALUES
('50000000-0000-0000-0000-000000000001','40000000-0000-0000-0000-000000000001','INTRODUCE_YOURSELF','Introduce yourself','MIXED',1,70,15),
('50000000-0000-0000-0000-000000000002','40000000-0000-0000-0000-000000000002','FIRST_ENDPOINT','Your first endpoint','PRACTICE',1,70,20);
INSERT INTO lesson_activities(id,lesson_id,activity_type,title,instruction,content,order_index,passing_score,estimated_seconds) VALUES
('60000000-0000-0000-0000-000000000001','50000000-0000-0000-0000-000000000001','THEORY','Basic greeting','Đọc đoạn hội thoại','{"body":"Hello! My name is Tam. Nice to meet you."}',1,NULL,180),
('60000000-0000-0000-0000-000000000002','50000000-0000-0000-0000-000000000001','MULTIPLE_CHOICE','Choose the greeting','Chọn đáp án đúng','{"question":"Which sentence is a greeting?","options":["Goodbye","Hello","Thanks"],"correctAnswer":"Hello"}',2,70,120),
('60000000-0000-0000-0000-000000000003','50000000-0000-0000-0000-000000000002','CODING','Create a GET endpoint','Hoàn thiện controller','{"language":"JAVA","starterCode":"@GetMapping(\"/hello\")","testCases":[{"expectedOutput":"Hello"}],"timeLimitMs":2000}',1,70,600);
INSERT INTO roadmaps(id,category_id,code,name,description,level,status) VALUES
('70000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000002','BACKEND_JAVA','Backend Java Developer','Lộ trình backend Java','BEGINNER','PUBLISHED');
INSERT INTO roadmap_courses(id,roadmap_id,course_id,order_index,required) VALUES
('80000000-0000-0000-0000-000000000001','70000000-0000-0000-0000-000000000001','30000000-0000-0000-0000-000000000002',1,true);
