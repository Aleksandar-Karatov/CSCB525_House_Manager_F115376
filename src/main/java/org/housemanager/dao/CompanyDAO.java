package org.housemanager.dao;

import org.housemanager.models.Company;
import java.util.List;

public interface CompanyDAO {
    void save(Company company);
    Company findById(int id);
    List<Company> findAll();
    void update(Company company);
    void delete(int id);
}
