package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class ApartmentDTO {
    private int id;
    private String number;
    private double area;
    private int buildingId;
    private String ownerName;
    private int numberOfResidents;
    private int elevatorUsersCount;
    private boolean hasPet;
    private LocalDate lastPaymentDate;
    private double calculatedFee;
}
