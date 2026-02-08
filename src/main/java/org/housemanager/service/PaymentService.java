package org.housemanager.service;

import org.housemanager.dao.*;
import org.housemanager.dto.PaymentDTO;
import org.housemanager.models.Apartment;
import org.housemanager.models.Building;
import org.housemanager.models.Payment;
import org.housemanager.models.Resident;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentService {
    private final PaymentDAO paymentDAO = new PaymentDAOImpl();
    private final ApartmentDAO apartmentDAO = new ApartmentDAOImpl();
    private final BuildingDAO buildingDAO = new BuildingDAOImpl();
    private final ResidentDAO residentDAO = new ResidentDAOImpl();

    public List<PaymentDTO> findAll() {
        return paymentDAO.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PaymentDTO calculateAndSavePayment(int apartmentId) {
        Apartment apartment = apartmentDAO.findById(apartmentId);
        if (apartment == null) throw new IllegalArgumentException("Apartment not found");

        Building building = buildingDAO.findById(apartment.getBuildingId());
        if (building == null) throw new IllegalArgumentException("Building not found");

        List<Resident> residents = residentDAO.findByApartmentId(apartmentId);

        double amount = apartment.getArea() * building.getFeePerSqm();
        if (apartment.isHasPet()) {
            amount += building.getFeePerPet();
        }
        for (Resident resident : residents) {
            if (resident.getAge() > 7 && resident.isUsesElevator()) {
                amount += building.getFeePerElevatorUser();
            }
        }

        Payment payment = new Payment();
        payment.setApartmentId(apartmentId);
        payment.setBuildingId(building.getId());
        payment.setEmployeeId(building.getEmployeeId());
        // Assuming employee is in a company, we'd need to fetch that. For now, null.
        // payment.setCompanyId(...); 
        payment.setAmount(amount);
        payment.setDate(LocalDate.now());

        paymentDAO.save(payment);
        savePaymentToFile(payment);
        
        return toDTO(payment);
    }

    private void savePaymentToFile(Payment payment) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("payments.txt", true))) {
            writer.println(payment.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private PaymentDTO toDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setCompanyId(payment.getCompanyId());
        dto.setEmployeeId(payment.getEmployeeId());
        dto.setBuildingId(payment.getBuildingId());
        dto.setApartmentId(payment.getApartmentId());
        dto.setAmount(payment.getAmount());
        dto.setDate(payment.getDate());
        return dto;
    }

    private Payment toEntity(PaymentDTO dto) {
        Payment payment = new Payment();
        payment.setId(dto.getId());
        payment.setCompanyId(dto.getCompanyId());
        payment.setEmployeeId(dto.getEmployeeId());
        payment.setBuildingId(dto.getBuildingId());
        payment.setApartmentId(dto.getApartmentId());
        payment.setAmount(dto.getAmount());
        payment.setDate(dto.getDate());
        return payment;
    }
}
