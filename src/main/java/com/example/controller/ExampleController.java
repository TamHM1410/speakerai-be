package com.example.controller;


import com.example.config.TestProfile;
import com.example.designPattern.factoryPattern.recruiment.enums.Department;
import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentProcess;
import com.example.designPattern.factoryPattern.recruiment.factory.impl.AgencyImpl;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class ExampleController {
    private final ApplicationContext applicationContext;
    private final AgencyImpl agencyImp;

    private final TestProfile testProfile;

    public ExampleController(ApplicationContext applicationContext, AgencyImpl agencyImpl, TestProfile testProfile) {
        this.applicationContext = applicationContext;
        this.agencyImp = agencyImpl;
        this.testProfile = testProfile;
    }

    @GetMapping("/example")
    public String test() {
        return "Example";
    }

    @GetMapping("/exclude")
    public String excludeBean() {
        boolean hasBeanName = applicationContext.containsBean("exampleService");
        return "Is contains bean :" + hasBeanName;
    }


    @GetMapping("/recruitment")
    public Map<String, String> getRecruitment(@RequestParam Department department) {
        if (department == null) {
            department = Department.SOFTWARE_ENGINEER;
        }

        RecruitmentProcess recruitmentAgency = agencyImp.createRecruitmentProcess(department);
        Map<String, String> map = new HashMap<>();
        map.put("skill", recruitmentAgency.accessSkills());
        map.put("conductInterview", recruitmentAgency.conductInterview());


        return map;
    }

    @GetMapping("/profile")
    public String profile() {
        return testProfile.getProfile();
    }
}
