package com.example.designPattern.factoryPattern.recruiment.factory.softwareEngineer;

import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentProcess;

public class SoftwareEngineerProcess implements RecruitmentProcess {
    @Override
    public String accessSkills() {
        return "Java - Backend , React js  ,, Linux ,...";
    }

    @Override
    public String conductInterview() {
        return "Software engineering conduct interview";
    }
}
