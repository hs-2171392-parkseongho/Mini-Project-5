INSERT INTO users(email, password, nickname, role, created_at)
VALUES ('a@a.com', '{noop}pw', 'tester', 'USER', NOW()),
    ('b@b.com', '{noop}pw', 'tester2', 'USER', NOW());

INSERT INTO books(user_id, title, author, content, created_at, updated_at)
VALUES (1, 'Spring 입문', '김철수', 'Spring Boot 기초 내용', NOW(), NOW()),
       (1, 'React 기초', '이영희', 'React 기초 내용', NOW(), NOW()),
       (1, 'Java 정석', '남궁성', 'Java 기본 문법 내용', NOW(), NOW());