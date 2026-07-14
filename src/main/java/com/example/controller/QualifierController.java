package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class QualifierController {
    private final ExampleServiceInterface exampleService;

    public QualifierController(ExampleServiceInterface exampleService) {
        this.exampleService = exampleService;
    }

    @GetMapping("/qualifier")
    public String qualifier() {
        return exampleService.getLanguage();
    }
}
