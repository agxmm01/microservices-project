package com.address.Model.Entity;

import com.address.Model.Enums.AddressType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name = "tbl_address")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    private String street;
    private String city;
    private Long pinCode;
    private String state;
    private String country;
    @Enumerated(EnumType.STRING)
    private AddressType addressType;
}
