package com.employee.Repository;

import com.employee.Model.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Optional<Employee> findById(Long id);

    Optional<Employee> getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName);
}
