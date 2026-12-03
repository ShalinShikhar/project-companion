package com.lovable.distrubuted_lovable.common_lib.error;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class SharedExceptionAutoConfigution {
    @Bean
    public GlobalExceptionHandler globalExceptionHandler()
    {
        return new GlobalExceptionHandler();
    }
}
