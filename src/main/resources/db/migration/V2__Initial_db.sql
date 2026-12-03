CREATE TABLE teachers (
    id bigserial NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    department character varying(255)
);

CREATE TABLE students (
    id bigserial NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    email character varying(255) NOT NULL
);

CREATE TABLE courses (
    id bigserial NOT NULL,
    title character varying(255) NOT NULL,
    description character varying(1000),
    teacher_id bigint NOT NULL
);

CREATE TABLE enrollments (
    id bigserial NOT NULL,
    student_id bigint NOT NULL,
    course_id bigint NOT NULL,
    enrollment_date date NOT NULL,
    status character varying(50) NOT NULL
);

CREATE TABLE grade_archive (
    id bigserial NOT NULL,
    enrollment_id bigint NOT NULL,
    grade integer NOT NULL,
    graded_at date NOT NULL
);

ALTER TABLE teachers ADD PRIMARY KEY (id);
ALTER TABLE students ADD PRIMARY KEY (id);
ALTER TABLE courses ADD PRIMARY KEY (id);
ALTER TABLE enrollments ADD PRIMARY KEY (id);
ALTER TABLE grade_archive ADD PRIMARY KEY (id);

ALTER TABLE students
    ADD CONSTRAINT uq_student_email UNIQUE (email);

ALTER TABLE courses
    ADD CONSTRAINT fk_course_teacher_id
    FOREIGN KEY (teacher_id) REFERENCES teachers(id);

ALTER TABLE enrollments
    ADD CONSTRAINT fk_enrollment_student_id
    FOREIGN KEY (student_id) REFERENCES students(id);

ALTER TABLE enrollments
    ADD CONSTRAINT fk_enrollment_course_id
    FOREIGN KEY (course_id) REFERENCES courses(id);

ALTER TABLE enrollments
    ADD CONSTRAINT uq_enrollment_student_course UNIQUE (student_id, course_id);

ALTER TABLE grade_archive
    ADD CONSTRAINT fk_grade_archive_enrollment_id
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id);

ALTER TABLE grade_archive
    ADD CONSTRAINT uq_grade_archive_enrollment_id UNIQUE (enrollment_id);

ALTER TABLE grade_archive
    ADD CONSTRAINT chk_grade_archive_grade CHECK (grade BETWEEN 0 AND 100);
