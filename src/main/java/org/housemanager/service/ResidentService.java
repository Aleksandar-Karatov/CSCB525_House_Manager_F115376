package org.housemanager.service;

import org.housemanager.dao.ResidentDAO;
import org.housemanager.dao.ResidentDAOImpl;
import org.housemanager.dto.ResidentDTO;
import org.housemanager.models.Resident;

import java.util.List;
import java.util.stream.Collectors;

public class ResidentService {
    private final ResidentDAO residentDAO = new ResidentDAOImpl();

    public List<ResidentDTO> findByApartmentId(int apartmentId) {
        return residentDAO.findByApartmentId(apartmentId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(ResidentDTO dto) {
        Resident resident = toEntity(dto);
        residentDAO.save(resident);
    }
    
    public ResidentDTO findById(int id) {
        Resident resident = residentDAO.findById(id);
        return resident != null ? toDTO(resident) : null;
    }

    public void update(ResidentDTO dto) {
        Resident resident = toEntity(dto);
        residentDAO.update(resident);
    }

    public void delete(int id) {
        residentDAO.delete(id);
    }

    private ResidentDTO toDTO(Resident resident) {
        ResidentDTO dto = new ResidentDTO();
        dto.setId(resident.getId());
        dto.setApartmentId(resident.getApartmentId());
        dto.setName(resident.getName());
        dto.setAge(resident.getAge());
        dto.setUsesElevator(resident.isUsesElevator());
        return dto;
    }

    private Resident toEntity(ResidentDTO dto) {
        Resident resident = new Resident();
        resident.setId(dto.getId());
        resident.setApartmentId(dto.getApartmentId());
        resident.setName(dto.getName());
        resident.setAge(dto.getAge());
        resident.setUsesElevator(dto.isUsesElevator());
        return resident;
    }
}
