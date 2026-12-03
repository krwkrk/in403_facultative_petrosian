package ua.com.reactive.in403_facultative_petrosian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.entity.User;
import ua.com.reactive.in403_facultative_petrosian.service.UserService;

@RestController
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;

    @PostMapping("/registration")
    public Mono<ResponseEntity<String>> registration(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            return Mono.just(ResponseEntity.badRequest().body("Username and password are required"));
        }
        return userService.register(user.getUsername(), user.getPassword())
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body("User " + saved.getUsername() + " registered"))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists"));
    }
}
