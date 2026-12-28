package com.eduardoScremimexample.omni_commerce_api.cache;

import com.eduardoScremimexample.omni_commerce_api.dto.ServiceItemResponse;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper
    ) {
        JavaType serviceListType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, ServiceItemResponse.class);
        JacksonJsonRedisSerializer<List<ServiceItemResponse>> valueSerializer =
                new JacksonJsonRedisSerializer<>(objectMapper, serviceListType);

        RedisCacheConfiguration activeServicesCache = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer));

        return RedisCacheManager.builder(connectionFactory)
                .withCacheConfiguration("activeServicesByProfessional", activeServicesCache)
                .build();
    }
}
