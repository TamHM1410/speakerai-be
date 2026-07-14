package com.example.designPattern.factoryPattern.recruiment.factory.impl;

import com.example.designPattern.factoryPattern.recruiment.enums.Department;
import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentAgency;
import com.example.designPattern.factoryPattern.recruiment.factory.RecruitmentProcess;
import com.example.designPattern.factoryPattern.recruiment.factory.designer.DesignerProcess;
import com.example.designPattern.factoryPattern.recruiment.factory.sale.SaleProcess;
import com.example.designPattern.factoryPattern.recruiment.factory.softwareEngineer.SoftwareEngineerProcess;
import org.springframework.stereotype.Component;

@Component
public class AgencyImpl implements RecruitmentAgency {

    @Override
    public RecruitmentProcess createRecruitmentProcess(Department department) {
        return switch (department) {
            case SALE -> new SaleProcess();
            case SOFTWARE_ENGINEER -> new SoftwareEngineerProcess();
            case DESIGNER -> new DesignerProcess();
        };
    }
}
