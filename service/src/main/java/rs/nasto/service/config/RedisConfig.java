package rs.nasto.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import rs.nasto.domain.dto.VerificationState;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, VerificationState> reactiveRedisTemplate(ReactiveRedisConnectionFactory factory) {
        StringRedisSerializer keySerializer = new StringRedisSerializer();

        Jackson2JsonRedisSerializer<VerificationState> valueSerializer =
                new Jackson2JsonRedisSerializer<>(VerificationState.class);

        RedisSerializationContext<String, VerificationState> context =
                RedisSerializationContext.<String, VerificationState>newSerializationContext(keySerializer)
                        .value(valueSerializer)
                        .build();

        return new ReactiveRedisTemplate<>(factory, context);
    }
}
