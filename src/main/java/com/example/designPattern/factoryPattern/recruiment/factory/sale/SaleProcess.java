package com.example.designPattern.factoryPattern.recruiment.factory.sale;

import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentProcess;

public class SaleProcess implements RecruitmentProcess {
    @Override
    public String accessSkills() {
        return "Sale access skill";
    }

    @Override
    public String conductInterview() {
        return "Sale conduct interview";
    }
}
