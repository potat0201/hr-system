package com.ledangkhoa.HrSystem.config;

import com.ledangkhoa.HrSystem.HrSystemApplication;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfig {
    @Bean
    public Logger logger () {
        return LoggerFactory.getLogger(HrSystemApplication.class);
    }

    @Bean
    public Gson gson() {
        return new Gson();
    }
}
