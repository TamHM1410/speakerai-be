package com.example.controller;

import org.springframework.stereotype.Service;

@Service("exampleService")
public class ExampleService {

    public String qualifier(){
        return  "Qualifier";
    }
}
