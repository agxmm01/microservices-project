package com.employee.Controller;

import com.employee.Exception.MissingParameterException;
import com.employee.Model.dto.EmployeeDTO;
import com.employee.Service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService; //Interface should be injected in place of implementation class

    /**
     * Author : Agampal Singh
     * <p> Action : Creates a new Employee. </p>
     * Accepts Employee data from the request body and stores it in the database.
     * @param employeeDTO employee data to be created.
     * @return Returns the response entity of type Employee dto with status 201.
     * */
    // Mapping -> url:8081/staff/register
    @PostMapping("/register")
    public ResponseEntity<EmployeeDTO> saveEmployee(@RequestBody EmployeeDTO employeeDTO) {
        EmployeeDTO response = employeeService.saveEmployee(employeeDTO); // Overriding the method already done in Implementation class
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Author : Agampal Singh
     * <p> Action : Update the data for current existing employee. </p>
     * Accepts id as Path variable to find the employee and Employee data from the request body and updates it in the database.
     * @param employeeDTO employee data to be created.
     * @param id id to find the employee from the database.
     * @return Returns the response entity of type Employee dto with status 200.
     * */
    // Mapping -> url:8081/staff/update-profile/[id]
    @PutMapping("/update-profile/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(@RequestBody EmployeeDTO employeeDTO, @PathVariable Long id) {
        EmployeeDTO response = employeeService.updateEmployee(id,employeeDTO);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Author : Agampal Singh
     * <p> Action : Deletes an Employee from the database. </p>
     * Accepts employee id from path variable and then deletes it using the service.
     * @param id employee id to be deleted.
     * @return Returns the response entity of type String with status 204.
     * */
    // Mapping -> url:8081/staff/delete-emp/[id]
    @DeleteMapping("/delete-emp/{id}")
    public ResponseEntity<String>  deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return new ResponseEntity<>("Employee Deleted Successfully",HttpStatus.NO_CONTENT);
    }


    /**
     * Author : Agampal Singh
     * <p> Action : Gets an Employee based on id from the database. </p>
     * Accepts employee id from path variable and then returns the ResponseEntity.
     * @param id employee data to be created.
     * @return Returns the response entity of type Employee dto with status 200.
     * */
    // Mapping -> url:8081/staff/get/[id]
    @GetMapping("/get/{id}")
    public ResponseEntity<EmployeeDTO> getSingleEmployee(@PathVariable Long id) {
        EmployeeDTO response = employeeService.getSingleEmployee(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    /**
     * Author : Agampal Singh
     * <p> Action : Returns the list of all employees in the database. </p>
     * Accepts no parameter and then returns the Response Entity of List of EmployeeDTO.
     * <p>No Parameter is being accepted. </p>
     * @return Returns the response entity of type List of Employee dto with status 200.
     * */
    // Mapping -> url:8081/staff/get-all
    @GetMapping("/get-all")
    public ResponseEntity<Iterable<EmployeeDTO>> getAllEmployees() {
        Iterable<EmployeeDTO> response = employeeService.getAllEmployees();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    /**
     * Author : Agampal Singh
     * <p> Action : Gets an Employee based on employee code and company name from the database. </p>
     * Accepts employee code and company name from request parameters and then returns the ResponseEntity.
     * @param empCode employee code to be searched.
     * @param companyName company name to be searched.
     * @return Response entity of type EmployeeDTO with status 200 if found else throws ResourceNotFoundException.
     */

    @GetMapping("/get-staff-code")
    public ResponseEntity<EmployeeDTO> getEmployeeByEmpCodeAndCompanyName(@RequestParam (required = false)String empCode,
                                                                          @RequestParam (required = false)String companyName) {
        List<String> missingParameters = new ArrayList<>();
        if(empCode == null || empCode.trim().isEmpty()){
            missingParameters.add("empCode");
        }

        if(companyName == null || companyName.trim().isEmpty()){
            missingParameters.add("companyName");
        }
        if(!missingParameters.isEmpty()) {
            String finalMessage = missingParameters.stream().collect(Collectors.joining(","));
            throw new MissingParameterException("Please Provide " + finalMessage);
        }

        EmployeeDTO employee = employeeService.getEmployeeByEmpCodeAndCompanyName(empCode,companyName);
        return new ResponseEntity<>(employee, HttpStatus.OK);

    }
}
