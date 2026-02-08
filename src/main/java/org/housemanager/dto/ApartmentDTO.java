package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApartmentDTO {
    private int id;
    private int buildingId;
    private int number;
    private double area;
    private int floor;
    private String ownerName;
    private boolean hasPet;
}
