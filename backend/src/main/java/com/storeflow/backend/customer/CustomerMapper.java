package com.storeflow.backend.customer;

import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer();

        customer.setPersonType(request.getPersonType());
        customer.setName(request.getName());
        customer.setDocument(
                DocumentValidator.normalize(request.getDocument())
        );
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setMobilePhone(request.getMobilePhone());
        customer.setZipCode(request.getZipCode());
        customer.setStreet(request.getStreet());
        customer.setNumber(request.getNumber());
        customer.setComplement(request.getComplement());
        customer.setNeighborhood(request.getNeighborhood());
        customer.setCity(request.getCity());
        customer.setState(request.getState());

        return customer;
    }

    public CustomerResponse toResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setPersonType(customer.getPersonType());
        response.setName(customer.getName());
        response.setDocument(customer.getDocument());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        response.setMobilePhone(customer.getMobilePhone());
        response.setZipCode(customer.getZipCode());
        response.setStreet(customer.getStreet());
        response.setNumber(customer.getNumber());
        response.setComplement(customer.getComplement());
        response.setNeighborhood(customer.getNeighborhood());
        response.setCity(customer.getCity());
        response.setState(customer.getState());
        response.setActive(customer.getActive());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());

        return response;
    }
}