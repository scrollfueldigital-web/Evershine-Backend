package com.evershine.EvershineServer.blogApi.cacheConfig;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {

        CaffeineCacheManager manager = new CaffeineCacheManager();

        manager.registerCustomCache(
                "blogs",
                Caffeine.newBuilder()
                        .maximumSize(10)
                        .build()
        );

        manager.registerCustomCache(
                "blog-by-slug",
                Caffeine.newBuilder()
                        .maximumSize(30)
                        .build()
        );

        manager.registerCustomCache(
                "product-by-slug",
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .build()
        );

        return manager;
    }
}
