package ua.com.reactive.in403_facultative_petrosian.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.dto.UserInfo;
import ua.com.reactive.in403_facultative_petrosian.entity.User;
import ua.com.reactive.in403_facultative_petrosian.service.UserService;

@RestController
@RequiredArgsConstructor
public class AccountController {

    private final UserService userService;

    @GetMapping("/me")
    public Mono<ResponseEntity<UserInfo>> me(@AuthenticationPrincipal User user) {
        if (user == null) {
            return Mono.just(ResponseEntity.noContent().build());
        }
        return Mono.just(ResponseEntity.ok(new UserInfo(user.getId(), user.getUsername(),
                user.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList())));
    }

    @GetMapping("/admin/users")
    public Flux<UserInfo> users() {
        return userService.findAllWithRoles();
    }
}
