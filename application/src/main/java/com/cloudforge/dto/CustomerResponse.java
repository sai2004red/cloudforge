
package com.cloudforge.dto;

import com.cloudforge.entity.Customer;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String address,
        Boolean active
) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getActive()
        );
    }
}
