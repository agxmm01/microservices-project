package com.address.Controller;

import com.address.Model.dto.AddressDto;
import com.address.Model.dto.AddressRequest;
import com.address.Service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @PostMapping("/save-address")
    public ResponseEntity<List<AddressDto>> saveAddress(@RequestBody AddressRequest addressRequest) {
        List<AddressDto> response = addressService.saveAddress(addressRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/update-address/{empId}")
    public ResponseEntity<List<AddressDto>> updateAddress(@RequestBody AddressRequest addressRequest, @PathVariable Long empId) {
        List<AddressDto> response = addressService.updateAddress(addressRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/all-address")
    public ResponseEntity<List<AddressDto>> getAllAddress(@RequestParam(required = false) Long empId) {
        List<AddressDto> response;
        if(empId != null) {
            response = addressService.getAddressByEmpId(empId);
        } else {
            response = addressService.getAllAddress();
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/get-address/{addressId}")
    public ResponseEntity<AddressDto> getAddressById(@PathVariable Long addressId) {
        AddressDto addressDto = addressService.getSingleAddress(addressId);
        return new ResponseEntity<>(addressDto, HttpStatus.OK);
    }

    @DeleteMapping("/delete-address/{addressId}")
    public ResponseEntity<String>  deleteAddress(@PathVariable Long addressId) {
        addressService.deleteAddress(addressId);
        return new ResponseEntity<>("Address Deleted Successfully" , HttpStatus.NO_CONTENT);
    }

    @GetMapping("/get-address-employee/{empId}")
    public ResponseEntity<List<AddressDto>> getAddressByEmpId(@PathVariable Long empId) {
        List<AddressDto> response = addressService.getAddressByEmpId(empId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
