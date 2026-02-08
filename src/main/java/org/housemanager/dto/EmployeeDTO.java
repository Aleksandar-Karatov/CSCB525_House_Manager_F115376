package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeDTO {
    private int id;
    private String name;
    private int companyId;
    private String companyName;
    private long buildingCount;
    private double monthlyRevenue;
}
