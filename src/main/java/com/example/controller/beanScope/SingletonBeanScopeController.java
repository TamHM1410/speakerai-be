package com.example.controller.beanScope;

import com.example.controller.ExampleServiceInterface;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class SingletonBeanScopeController {
    private final ExampleServiceInterface exampleServiceInterface1;
    private final ExampleServiceInterface exampleServiceInterface2;

    public SingletonBeanScopeController(ExampleServiceInterface ex1, ExampleServiceInterface ex2) {
        this.exampleServiceInterface1 = ex1;
        this.exampleServiceInterface2 = ex2;
    }

    @GetMapping("/hashCode")
    public String getHashCode() {
        return "Hash code sv 1:" + exampleServiceInterface1.hashCode() + " hashcode sv 2 :" + exampleServiceInterface2.hashCode();
    }


}
