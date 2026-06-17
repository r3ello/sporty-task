package com.sporty.hometask.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

@Configuration
public class RandomConfig {

    @Bean
    public DoubleSupplier rewardDraw() {
        return () -> ThreadLocalRandom.current().nextDouble(0.0, 100.0);
    }
}
