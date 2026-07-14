package com.example.controller.beanScope;

import com.example.controller.ExampleServiceInterface;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class PrototypeBeanScope {

    private final ExampleServiceInterface exampleServiceInterface1;
    private final ExampleServiceInterface exampleServiceInterface2;

    public PrototypeBeanScope(@Qualifier("vieImpl") ExampleServiceInterface ex1, @Qualifier("vieImpl") ExampleServiceInterface ex2) {
        this.exampleServiceInterface1 = ex1;
        this.exampleServiceInterface2 = ex2;
    }

    @GetMapping("/prototype")
    public String getHashCode() {
        return "Hash code sv 1:" + exampleServiceInterface1.hashCode() + " hashcode sv 2 :" + exampleServiceInterface2.hashCode();
    }

}
