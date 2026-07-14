package com.example.designPattern.factoryPattern.recruiment.factory.designer;

import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentProcess;

public class DesignerProcess implements RecruitmentProcess {
    @Override
    public String accessSkills() {
        return "Designer access skill";
    }

    @Override
    public String conductInterview() {
        return "Designer conduct interview";
    }
}
