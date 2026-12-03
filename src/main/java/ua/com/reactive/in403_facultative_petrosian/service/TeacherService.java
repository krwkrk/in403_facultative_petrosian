package ua.com.reactive.in403_facultative_petrosian.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Teacher;
import ua.com.reactive.in403_facultative_petrosian.repository.TeacherRepository;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;

    @Autowired
    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public Flux<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    public Mono<Teacher> findById(Long id) {
        return teacherRepository.findById(id);
    }

    public Mono<Teacher> save(Teacher teacher) {
        teacher.setId(null);
        return teacherRepository.save(teacher);
    }

    public Mono<Teacher> update(Long id, Teacher teacher) {
        return teacherRepository.findById(id)
                .flatMap(existing -> {
                    existing.setFirstName(teacher.getFirstName());
                    existing.setLastName(teacher.getLastName());
                    existing.setDepartment(teacher.getDepartment());
                    return teacherRepository.save(existing);
                });
    }

    public Mono<Void> deleteById(Long id) {
        return teacherRepository.deleteById(id);
    }
}
