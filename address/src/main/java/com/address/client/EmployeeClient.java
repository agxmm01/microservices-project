package com.address.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.address.Model.dto.EmployeeDTO;

@FeignClient(name = "employeeClient", url = "${employee.service.url}")
public interface EmployeeClient {
    @GetMapping("/get/{id}")
    EmployeeDTO getSingleEmployee(@PathVariable("id") Long id);
}
