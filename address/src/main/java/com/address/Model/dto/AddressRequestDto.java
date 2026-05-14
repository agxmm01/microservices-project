package com.address.Model.dto;


import com.address.Model.Enums.AddressType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddressRequestDto {
    private Long id;
    private String street;
    private String city;
    private String state;
    private Long pinCode;
    private String country;
    private AddressType addressType;
}
