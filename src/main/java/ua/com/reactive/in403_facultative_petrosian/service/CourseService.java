package ua.com.reactive.in403_facultative_petrosian.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.Course;
import ua.com.reactive.in403_facultative_petrosian.repository.CourseRepository;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    @Autowired
    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Flux<Course> findAll() {
        return courseRepository.findAll();
    }

    public Mono<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Mono<Course> save(Course course) {
        course.setId(null);
        return courseRepository.save(course);
    }

    public Mono<Course> update(Long id, Course course) {
        return courseRepository.findById(id)
                .flatMap(existing -> {
                    existing.setTitle(course.getTitle());
                    existing.setDescription(course.getDescription());
                    existing.setTeacherId(course.getTeacherId());
                    return courseRepository.save(existing);
                });
    }

    public Mono<Void> deleteById(Long id) {
        return courseRepository.deleteById(id);
    }
}
