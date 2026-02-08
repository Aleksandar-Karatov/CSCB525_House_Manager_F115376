package org.housemanager.dao;

import org.housemanager.models.Employee;
import java.util.List;

public interface EmployeeDAO {
    void save(Employee employee);
    Employee findById(int id);
    List<Employee> findAll();
    List<Employee> findByCompanyId(int companyId);
    void update(Employee employee);
    void delete(int id);
}
