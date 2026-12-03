package ua.com.reactive.in403_facultative_petrosian.dto;

import java.util.List;

public record UserInfo(Long id, String username, List<String> roles) {
}
