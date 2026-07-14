package com.example.designPattern.factoryPattern.recruiment.factory;

import com.example.designPattern.factoryPattern.recruiment.enums.Department;

public interface RecruitmentAgency {
    RecruitmentProcess createRecruitmentProcess(Department department);
}
