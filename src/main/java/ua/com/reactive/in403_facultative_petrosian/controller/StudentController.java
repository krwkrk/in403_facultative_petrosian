package ua.com.reactive.in403_facultative_petrosian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Student;
import ua.com.reactive.in403_facultative_petrosian.service.StudentService;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public Flux<Student> getAll() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    public Mono<Student> getById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @PostMapping
    public Mono<Student> create(@RequestBody Student student) {
        return studentService.save(student);
    }

    @PutMapping("/{id}")
    public Mono<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return studentService.update(id, student);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable Long id) {
        return studentService.deleteById(id);
    }
}
