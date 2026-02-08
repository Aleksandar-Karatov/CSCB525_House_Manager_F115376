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
    private double builtUpArea;
    private double commonPartsArea;
    private int employeeId;
    private String employeeName;
    private double feePerSqm;
    private double feePerResidentWithElevator;
    private double feePerPet;
}
