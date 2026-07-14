package com.speakerAi;

import com.speakerAi.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = {
        "com.example",
        "com.speakerAi"
})

//@ComponentScan(excludeFilters = {
//        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = {ExampleService.class})
//})
@EnableConfigurationProperties(JwtProperties.class)

public class EnglishAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnglishAppApplication.class, args);
    }
}
