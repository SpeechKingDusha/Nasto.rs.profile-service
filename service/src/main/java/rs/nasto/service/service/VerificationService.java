package rs.nasto.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import rs.nasto.domain.dto.VerificationState;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final ReactiveRedisTemplate<String, VerificationState> redisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    public Mono<String> generateCode() {
        return Mono
                .just(IntStream.range(0, 8)
                        .mapToObj(i -> String.valueOf(secureRandom.nextInt(10)))
                        .collect(Collectors.joining())
                );
    }

    public Mono<Boolean> saveCode(String userId, String code) {
        String key = "auth:code:" + userId;
        VerificationState state = new VerificationState(code, 0);

        // Сохраняем с TTL 5 минут
        return redisTemplate.opsForValue()
                .set(key, state, Duration.ofMinutes(5));
    }

    public Mono<Long> getRemainingTime(String userId) {
        String key = "auth:code:" + userId;
        return redisTemplate.getExpire(key)
                .map(duration -> {
                    long seconds = duration.getSeconds();
                    // Redis возвращает отрицательные значения, если ключа нет (-2)
                    // или у него нет TTL (-1)
                    return seconds > 0 ? seconds : 0L;
                });
    }

    public Mono<String> verifyCode(String userId, String userInput) {
        String redisKey = "auth:code:" + userId;

        return redisTemplate.opsForValue().get(redisKey)
                .cast(VerificationState.class) // Приводим Object к нашему DTO
                .flatMap(state -> {
                    // 1. Успех: Код совпал
                    if (state.getCode().equals(userInput)) {
                        return redisTemplate.delete(redisKey) // Удаляем код, он больше не нужен
                                .then(activateUserProfile(userId)) // Твоя логика активации в БД
                                .thenReturn("success");
                    }

                    // 2. Ошибка: Код не совпал, наращиваем попытки
                    int newAttempts = state.getAttempts() + 1;

                    if (newAttempts >= 3) {
                        // Превышено число попыток — удаляем старый и генерируем новый
                        return redisTemplate.delete(redisKey)
                                .then(initiateRegistration(userId, getEmailByUserId(userId))) // Перезапуск генерации
                                .thenReturn("attempts_exceeded_new_code_sent");
                    } else {
                        // Обновляем состояние в Redis (с сохранением остатка TTL!)
                        return redisTemplate.getExpire(redisKey)
                                .flatMap(remainingTtl -> {
                                    VerificationState newState = new VerificationState(state.getCode(), newAttempts);
                                    return redisTemplate.opsForValue()
                                            .set(redisKey, newState, remainingTtl)
                                            .thenReturn("invalid_code_attempts_left_" + (3 - newAttempts));
                                });
                    }
                })
                // 3. Кода нет в Redis (истек TTL или не запрашивали)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.GONE, "Код истек или не существует")));
    }
}
