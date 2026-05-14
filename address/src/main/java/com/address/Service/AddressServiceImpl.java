package com.address.Service;

import com.address.Exception.CustomException;
import com.address.Exception.ResourceNotFoundException;
import com.address.Model.Entity.Address;
import com.address.Model.dto.AddressDto;
import com.address.Model.dto.AddressRequest;
import com.address.Model.dto.AddressRequestDto;
import com.address.Model.dto.EmployeeDTO;
import com.address.Repository.AddressRepository;
import com.address.client.EmployeeClient;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final EmployeeClient employeeClient;

    public AddressServiceImpl(AddressRepository addressRepository, EmployeeClient employeeClient) {
        this.addressRepository = addressRepository;
        this.employeeClient = employeeClient;
    }


    /**
     * Author : Agampal Singh
     * <p>Action : Save the address </p>
     * @param addressRequest This function takes addressRequest as it parameters and saves it to the database using the address repository.
     *                       Main Idea is first to convert it to Entity and then save it to database. List is used because one employee can have multiple address.
     * */
    @Override
    public List<AddressDto> saveAddress(AddressRequest addressRequest) {
       
        EmployeeDTO employee = employeeClient.getSingleEmployee(addressRequest.getEmpId());
        if(employee == null) {
            throw new CustomException("No employee found against the id " + addressRequest.getEmpId());
        }
        List<Address> listToSave = this.saveOrUpdateAddress(addressRequest);
        List<Address> savedAddress = addressRepository.saveAll(listToSave);
        return savedAddress.stream().map(this::convertToDto).toList();
    }

    /**
     * Author : Agampal Singh
     * Action : Update the address
     * @param addressRequest This function takes addressRequest as it parameters and Updates it to the database using the address repository.
     *                      If not address is available for given EmployeeId, we print the log that no address exist
     *                       To update we need to check for nonNullIds of the Addresses that will be passed. If the Employee has passed only one addressId,
     *                       then the notPassedId should be deleted from the database.
     * */
    @Override
    public List<AddressDto> updateAddress(AddressRequest addressRequest) {
        
        EmployeeDTO employee = employeeClient.getSingleEmployee(addressRequest.getEmpId());
        List<Address> addressByEmpId = addressRepository.findAllByEmployeeId(addressRequest.getEmpId());
        if(addressByEmpId.isEmpty()) {
            log.info("No address found for Employee ID {}", addressRequest.getEmpId());
            log.info("Creating a new address for Employee ID {}", addressRequest.getEmpId());
        }

        List<Address> listToUpdate = this.saveOrUpdateAddress(addressRequest);
        List<Long> upcomingNonNullIds = listToUpdate.stream().map(Address::getId).filter(Objects::nonNull).toList();
        List<Long> existingIds = addressByEmpId.stream().map(Address::getId).toList();
        Set<Long> upcomingIdsSet = new HashSet<>(upcomingNonNullIds);

        List<Long> idsToDelete = existingIds.stream()
                .filter(id -> !upcomingIdsSet.contains(id))
                .toList();
        if(!idsToDelete.isEmpty()) {
            addressRepository.deleteAllById(idsToDelete);
        }

        List<Address> updatedAddress = addressRepository.saveAll(listToUpdate);
        return updatedAddress.stream().map(this::convertToDto).toList();
    }

    @Override
    public AddressDto getSingleAddress(Long id) {
        Address address = addressRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No address found against the id " + id));
        return convertToDto(address);
    }

    @Override
    public List<AddressDto> getAllAddress() {
        List<Address> addressList = addressRepository.findAll();
        if(addressList.isEmpty()) {
            throw new ResourceNotFoundException("No address found");
        }
        return addressList.stream().map(this::convertToDto).toList();
    }

    @Override
    public void deleteAddress(Long id) {
        Address address = addressRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No address found"));
        addressRepository.delete(address);
    }

    @Override
    public List<AddressDto> getAddressByEmpId(Long empId) {
        List<Address> addressByEmpId = addressRepository.findAllByEmployeeId(empId);
        if(addressByEmpId.isEmpty()) {
            log.info("No address found for employee id: {}", empId);
            return new ArrayList<>();
        }
        return addressByEmpId.stream().map(this::convertToDto).toList();
    }


    private AddressDto convertToDto(Address address) {
        return AddressDto.builder()
                .id(address.getId())
                .street(address.getStreet())
                .city(address.getCity())
                .country(address.getCountry())
                .state(address.getState())
                .pinCode(address.getPinCode())
                .addressType(address.getAddressType())
                .employeeId(address.getEmployeeId())
                .build();
    }

    private List<Address> saveOrUpdateAddress(AddressRequest addressRequest) {
        List<Address> listToSave = new ArrayList<>();

        for(AddressRequestDto addressRequestDto : addressRequest.getAddressRequestDtoList()) {
            Address address = Address.builder()
                    .id(addressRequestDto.getId() == null ? null : addressRequestDto.getId())
                    .street(addressRequestDto.getStreet())
                    .city(addressRequestDto.getCity())
                    .country(addressRequestDto.getCountry())
                    .state(addressRequestDto.getState())
                    .pinCode(addressRequestDto.getPinCode())
                    .addressType(addressRequestDto.getAddressType())
                    .employeeId(addressRequest.getEmpId())
                    .build();
            listToSave.add(address);
        }
        return listToSave;
    }
}
