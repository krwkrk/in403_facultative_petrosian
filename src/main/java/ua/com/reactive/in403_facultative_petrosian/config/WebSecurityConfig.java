package ua.com.reactive.in403_facultative_petrosian.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationFailureHandler;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.ServerAuthenticationFailureHandler;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ua.com.reactive.in403_facultative_petrosian.service.UserService;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class WebSecurityConfig {

    private final UserService userDetailsService;

    public WebSecurityConfig(UserService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public ReactiveAuthenticationManager authenticationManager() {
        UserDetailsRepositoryReactiveAuthenticationManager authManager =
                new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        authManager.setPasswordEncoder(passwordEncoder());
        return authManager;
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http.csrf(csrf -> csrf.disable())
                .authorizeExchange(exchange ->
                        exchange.pathMatchers("/", "/registration", "/me")
                                .permitAll()
                                .pathMatchers("/users").hasRole("User")
                                .pathMatchers("/admin", "/admin/**").hasRole("Admin")
                                .pathMatchers(HttpMethod.POST, "/teachers", "/students", "/courses").hasRole("Admin")
                                .pathMatchers(HttpMethod.PUT, "/teachers/*", "/students/*", "/courses/*").hasRole("Admin")
                                .pathMatchers(HttpMethod.DELETE, "/teachers/*", "/students/*", "/courses/*").hasRole("Admin")
                                .anyExchange().authenticated()
                )
                .formLogin(form -> form
                        .authenticationSuccessHandler(successHandler())
                        .authenticationFailureHandler(failureHandler()))
                .logout(logout -> logout.logoutSuccessHandler(logoutSuccessHandler()))
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(entryPoint()))
                .authenticationManager(authenticationManager())
                .build();
    }

    private static boolean isAjax(ServerWebExchange exchange) {
        return "XMLHttpRequest".equals(exchange.getRequest().getHeaders().getFirst("X-Requested-With"));
    }

    private static Mono<Void> status(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    private ServerAuthenticationSuccessHandler successHandler() {
        RedirectServerAuthenticationSuccessHandler redirect = new RedirectServerAuthenticationSuccessHandler("/");
        return (webFilterExchange, authentication) -> isAjax(webFilterExchange.getExchange())
                ? status(webFilterExchange.getExchange(), HttpStatus.OK)
                : redirect.onAuthenticationSuccess(webFilterExchange, authentication);
    }

    private ServerAuthenticationFailureHandler failureHandler() {
        RedirectServerAuthenticationFailureHandler redirect = new RedirectServerAuthenticationFailureHandler("/login?error");
        return (webFilterExchange, exception) -> isAjax(webFilterExchange.getExchange())
                ? status(webFilterExchange.getExchange(), HttpStatus.UNAUTHORIZED)
                : redirect.onAuthenticationFailure(webFilterExchange, exception);
    }

    private ServerLogoutSuccessHandler logoutSuccessHandler() {
        RedirectServerLogoutSuccessHandler redirect = new RedirectServerLogoutSuccessHandler();
        return (webFilterExchange, authentication) -> isAjax(webFilterExchange.getExchange())
                ? status(webFilterExchange.getExchange(), HttpStatus.OK)
                : redirect.onLogoutSuccess(webFilterExchange, authentication);
    }

    private ServerAuthenticationEntryPoint entryPoint() {
        RedirectServerAuthenticationEntryPoint redirect = new RedirectServerAuthenticationEntryPoint("/login");
        return (exchange, exception) -> isAjax(exchange)
                ? status(exchange, HttpStatus.UNAUTHORIZED)
                : redirect.commence(exchange, exception);
    }
}
