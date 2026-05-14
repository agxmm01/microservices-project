package com.address.Model.dto;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
public class AddressRequest {
    private Long empId;
    private List<AddressRequestDto> addressRequestDtoList;

}
