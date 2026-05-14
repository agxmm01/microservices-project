package com.address.Repository;

import com.address.Model.Entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByEmployeeId(Long empId);
}
