package com.example.controller.impl;

import com.example.controller.ExampleServiceInterface;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component("vieImpl")
@Primary
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VieImpl implements ExampleServiceInterface {
    @Override
    public String getLanguage() {
        return "Vietnamese";
    }
}
