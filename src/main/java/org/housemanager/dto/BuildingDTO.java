package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BuildingDTO {
    private int id;
    private String address;
    private int floors;
    private int totalApartments;
    private double area;
    private double commonArea;
    private int employeeId;
    private double feePerSqm;
    private double feePerElevatorUser;
    private double feePerPet;
}
