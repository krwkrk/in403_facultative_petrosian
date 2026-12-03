package ua.com.reactive.in403_facultative_petrosian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Teacher;
import ua.com.reactive.in403_facultative_petrosian.service.TeacherService;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping
    public Flux<Teacher> getAll() {
        return teacherService.findAll();
    }

    @GetMapping("/{id}")
    public Mono<Teacher> getById(@PathVariable Long id) {
        return teacherService.findById(id);
    }

    @PostMapping
    public Mono<Teacher> create(@RequestBody Teacher teacher) {
        return teacherService.save(teacher);
    }

    @PutMapping("/{id}")
    public Mono<Teacher> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        return teacherService.update(id, teacher);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable Long id) {
        return teacherService.deleteById(id);
    }
}
