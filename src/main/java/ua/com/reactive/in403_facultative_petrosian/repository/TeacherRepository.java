package ua.com.reactive.in403_facultative_petrosian.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import ua.com.reactive.in403_facultative_petrosian.entity.Teacher;

public interface TeacherRepository extends ReactiveCrudRepository<Teacher, Long> {
}
