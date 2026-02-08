package org.housemanager.service;

import org.housemanager.dao.CompanyDAO;
import org.housemanager.dao.CompanyDAOImpl;
import org.housemanager.dto.CompanyDTO;
import org.housemanager.models.Company;

import java.util.ArrayList;
import java.util.List;

public class CompanyService {
    private final CompanyDAO companyDAO = new CompanyDAOImpl();

    public List<CompanyDTO> findAll() {
        List<Company> companies = companyDAO.findAll();
        List<CompanyDTO> dtos = new ArrayList<>();
        for (Company company : companies) {
            dtos.add(toDTO(company));
        }
        return dtos;
    }

    public void save(CompanyDTO dto) {
        Company company = toEntity(dto);
        companyDAO.save(company);
    }
    
    public CompanyDTO findById(int id) {
        Company company = companyDAO.findById(id);
        return company != null ? toDTO(company) : null;
    }

    public void update(CompanyDTO dto) {
        Company company = toEntity(dto);
        companyDAO.update(company);
    }

    public void delete(int id) {
        companyDAO.delete(id);
    }

    private CompanyDTO toDTO(Company company) {
        CompanyDTO dto = new CompanyDTO();
        dto.setId(company.getId());
        dto.setName(company.getName());
        return dto;
    }

    private Company toEntity(CompanyDTO dto) {
        Company company = new Company();
        company.setId(dto.getId());
        company.setName(dto.getName());
        return company;
    }
}
