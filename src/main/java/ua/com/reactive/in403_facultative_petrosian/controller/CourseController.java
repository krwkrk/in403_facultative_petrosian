package ua.com.reactive.in403_facultative_petrosian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Course;
import ua.com.reactive.in403_facultative_petrosian.service.CourseService;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public Flux<Course> getAll() {
        return courseService.findAll();
    }

    @GetMapping("/{id}")
    public Mono<Course> getById(@PathVariable Long id) {
        return courseService.findById(id);
    }

    @PostMapping
    public Mono<Course> create(@RequestBody Course course) {
        return courseService.save(course);
    }

    @PutMapping("/{id}")
    public Mono<Course> update(@PathVariable Long id, @RequestBody Course course) {
        return courseService.update(id, course);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable Long id) {
        return courseService.deleteById(id);
    }
}
