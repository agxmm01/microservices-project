package com.employee.Service;

import com.employee.Exception.BadRequestException;
import com.employee.Model.Entity.Employee;
import com.employee.Model.dto.AddressDto;
import com.employee.Model.dto.EmployeeDTO;
import com.employee.Repository.EmployeeRepository;
import com.employee.client.AddressClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.employee.Exception.ResourceNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AddressClient addressClient;
    //private final ModelMapper modelMapper; // Can use model mapper or go for convert to Entity or convert to DTO function

    /**
     * Author : Agampal Singh
     * <p>Action : Save the employee to the database.</p>
    * This function saves the employee data to the database.
    * Ensures that the correct object is saved in the database
    *
    * @param employeeDTO this object is first checks if the user is trying to save the same username with the same id
     *                    so we return a runtime Exception.
    * */
    @Override
    public EmployeeDTO saveEmployee(EmployeeDTO employeeDTO) {
        if(employeeDTO.getId() != null) {
            throw new RuntimeException("Employee Already Exists");
        }

        Employee employee = convertToEntity(employeeDTO);
        employeeRepository.save(employee);
        return convertToDTO(employee);
    }

    /**
     * Author : Agampal Singh
     * <p>Action : Update the currently existing employee from the database.</p>
     * <p> This function makes sure the employee data is saved correctly in the database. </p>
     * <p>
     *     Note : We have to handle the id mismatch as well, if id is not equal return a runtime exception that says id mismatch.
     *      * And keep a check if no id is passed in the parameter.
     * </p>
     * @param id This is passed to check which employee that we are trying to update.
     * @param employeeDTO This is the employee that we have to update.
     *
     * */
    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        if(id == null || employeeDTO.getId() == null) {
            throw new BadRequestException("Please provide employee id");
        }

        // To match if you are providing the right id to change the data.
        if(!Objects.equals(employeeDTO.getId(), id)) {
            throw new BadRequestException("Id mismatch");
        }

        Employee employee = convertToEntity(employeeDTO);
        employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with id: " + id));
        employee = employeeRepository.save(employee);
        return convertToDTO(employee);
    }

    /**
     * Author : Agampal Singh.
     *
     * <p>Action : Delete Employee from the database.</p>
     *
     * <p>This function deletes the Employee from the database by sending the id.</p>
     *
     * <p>Note : First look for the employee using the repository,
     * if not found then throw ResourceNotFound exception.</p>
     *
     * @param id ID used to find and delete the employee.
     */


    @Override
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with id: " + id));
        employeeRepository.delete(employee);

    }

    /**
     * Author : Agampal Singh
     * <p>Action : Get a single employee from the database based on id.</p>
     * Description : This function checks the employee from the repository and then returns the DTO that has to be returned as response.
     * @param id id is used to find and return the employee as a response in JSON format.
     */

    @Override
    public EmployeeDTO getSingleEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with id : " + id));
        List<AddressDto> address = new ArrayList<>();
        EmployeeDTO dto = convertToDTO(employee);
        try {
            address = addressClient.getAddressByEmpId(employee.getId());
        }catch (Exception e){
            log.info("No address found");
        }
        dto.setAddress(address);
        return dto;
    }

    /**
     * Author : Agampal Singh
     * <p>Action : Get all the employees that are stored in the database.</p>
     * Description : This function returns all the employees that are currently stored in the database as List of EmployeeDTO.
     * If no employees are returned then throw a new ResourceNotFound Exception.
     * <p> Note : No parameters are passed in this function. </p>
     */

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        if(employees.isEmpty()) {
            throw new ResourceNotFoundException("No employees found");
        }
        List<EmployeeDTO> response = new ArrayList<>();
        List<EmployeeDTO> employeeDTOList = employees.stream().map(this::convertToDTO).toList();
        for(EmployeeDTO employeeDTO : employeeDTOList) {
            try {
                List<AddressDto> address = addressClient.getAddressByEmpId(employeeDTO.getId());
                employeeDTO.setAddress(address);
            }catch (Exception e) {
                log.info("No address found for employee id: {}", employeeDTO.getId());
                employeeDTO.setAddress(new ArrayList<>());
            }
            response.add(employeeDTO);
        }
        return response;
    }

    /**
     * Author : Agampal Singh
     * <p>Action : Mapping the current data to DTO format .</p>
     * Description : This is a utility function that is being used in place of model mapper in order to map the entity -> dto.
     * @param empCode String Employee Code to find Employee.
     * @param companyName String company name to find the company.
     */


    @Override
    public EmployeeDTO getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName) {
        Employee employee = employeeRepository.getEmployeeByEmpCodeAndCompanyName(empCode,companyName)
                .orElseThrow(() -> new ResourceNotFoundException("Employee Not Found with empCode : " + empCode + " and companyName : " + companyName));
        return convertToDTO(employee);
    }

    /**
     * Author : Agampal Singh
     * <p>Action : Mapping the current data to DTO format .</p>
     * Description : This is a utility function that is being used in place of model mapper in order to map the entity -> dto.
     * @param employee It is the entity that is being passed in order to convert it to DTO using the builder pattern.
     */

    private EmployeeDTO convertToDTO(Employee employee) {
        return EmployeeDTO.builder()
                .id(employee.getId())
                .empName(employee.getEmpName())
                .empMail(employee.getEmpMail())
                .empCode(employee.getEmpCode())
                .companyName(employee.getCompanyName())
                .build();
    }

    /**
     * Author : Agampal Singh
     * <p>Action : Mapping the current data to entity format .</p>
     * Description : This is a utility function that is being used in place of model mapper in order to map the dto -> entity.
     * @param employeeDTO It is the dto data that is being passed in order to convert it to entity using the builder pattern.
     */

    private Employee convertToEntity(EmployeeDTO employeeDTO) {
        return Employee.builder()
                .id(employeeDTO.getId())
                .empName(employeeDTO.getEmpName())
                .empMail(employeeDTO.getEmpMail())
                .empCode(employeeDTO.getEmpCode())
                .companyName(employeeDTO.getCompanyName())
                .build();
    }

}
