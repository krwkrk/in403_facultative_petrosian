package ua.com.reactive.in403_facultative_petrosian.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Student;
import ua.com.reactive.in403_facultative_petrosian.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Flux<Student> findAll() {
        return studentRepository.findAll();
    }

    public Mono<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    public Mono<Student> save(Student student) {
        student.setId(null);
        return studentRepository.save(student);
    }

    public Mono<Student> update(Long id, Student student) {
        return studentRepository.findById(id)
                .flatMap(existing -> {
                    existing.setFirstName(student.getFirstName());
                    existing.setLastName(student.getLastName());
                    existing.setEmail(student.getEmail());
                    return studentRepository.save(existing);
                });
    }

    public Mono<Void> deleteById(Long id) {
        return studentRepository.deleteById(id);
    }
}
