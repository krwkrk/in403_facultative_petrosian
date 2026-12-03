package ua.com.reactive.in403_facultative_petrosian.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.dto.UserInfo;
import ua.com.reactive.in403_facultative_petrosian.entity.RolesHasUsers;
import ua.com.reactive.in403_facultative_petrosian.entity.User;
import ua.com.reactive.in403_facultative_petrosian.repository.RoleRepository;
import ua.com.reactive.in403_facultative_petrosian.repository.RolesHasUsersRepository;
import ua.com.reactive.in403_facultative_petrosian.repository.UserRepository;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class UserService implements ReactiveUserDetailsService {

    private final UserRepository userRepository;
    private final RolesHasUsersRepository rolesHasUsersRepository;
    private final RoleRepository roleRepository;

    public Flux<GrantedAuthority> getAuthorities(Long userId) {
        return rolesHasUsersRepository.findRoleIdsByUserId(userId)
                .flatMap(roleId -> roleRepository.findById(roleId))
                .map(role -> role).cast(GrantedAuthority.class);
    }

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .flatMap(user ->
                        getAuthorities(user.getId())
                                .collectList()
                                .map(authorities -> {
                                    user.setAuthorities(new HashSet<>(authorities));
                                    return user;
                                })
                );
    }

    public Flux<UserInfo> findAllWithRoles() {
        return userRepository.findAll()
                .sort((a, b) -> a.getId().compareTo(b.getId()))
                .concatMap(user -> getAuthorities(user.getId())
                        .map(GrantedAuthority::getAuthority)
                        .sort()
                        .collectList()
                        .map(roles -> new UserInfo(user.getId(), user.getUsername(), roles)));
    }

    public Mono<User> register(String username, String password) {
        return userRepository.findByUsername(username)
                .hasElement()
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.empty();
                    }
                    return roleRepository.findByName("ROLE_User")
                            .flatMap(role -> userRepository.save(new User(null, username, password))
                                    .flatMap(user -> rolesHasUsersRepository
                                            .save(new RolesHasUsers(null, role.getId(), user.getId()))
                                            .thenReturn(user)));
                });
    }
}
