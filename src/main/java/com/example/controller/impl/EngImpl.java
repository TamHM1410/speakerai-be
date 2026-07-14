package com.example.controller.impl;

import com.example.controller.ExampleServiceInterface;
import org.springframework.stereotype.Component;

@Component("engImpl")
public class EngImpl implements ExampleServiceInterface {
    @Override
    public String getLanguage() {
        return "English";
    }
}
