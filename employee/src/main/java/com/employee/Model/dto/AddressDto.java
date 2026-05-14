package com.employee.Model.dto;

import com.employee.Model.Enums.AddressType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddressDto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private String street;
    private String city;
    private Long pinCode;
    private String state;
    private String country;
    @Enumerated(EnumType.STRING)
    private AddressType addressType;
}
