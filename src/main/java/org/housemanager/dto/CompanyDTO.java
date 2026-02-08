package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyDTO {
    private int id;
    private String name;
    private double monthlyRevenue;

    public CompanyDTO() {}

    public CompanyDTO(String name) {
        this.name = name;
    }
}
