package ua.com.reactive.in403_facultative_petrosian.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import ua.com.reactive.in403_facultative_petrosian.entity.Message;

public interface MessageRepository extends ReactiveCrudRepository<Message, Long> {
}
