package com.storeflow.backend.customer;

import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(
            CustomerRepository customerRepository,
            CustomerMapper customerMapper
    ) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public CustomerResponse create(CustomerRequest request) {

        Customer customer = customerMapper.toEntity(request);

        String document = customer.getDocument();

        if (document != null && customerRepository.existsByDocument(document)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um cliente cadastrado com este documento"
            );
        }

        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(savedCustomer);
    }

    public List<CustomerResponse> findAll() {

        return customerRepository.findByActiveTrue()
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public List<CustomerResponse> findAllInactive() {

        return customerRepository.findByActiveFalse()
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public CustomerResponse findById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));

        return customerMapper.toResponse(customer);
    }

    public CustomerResponse update(Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));

        customer.setPersonType(request.getPersonType());
        customer.setName(request.getName());
        customer.setDocument(
                DocumentValidator.normalize(request.getDocument())
        );
        String document = customer.getDocument();

        if (document != null
                && customerRepository.existsByDocumentAndIdNot(document, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe outro cliente cadastrado com este documento"
            );
        }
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

        Customer updatedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(updatedCustomer);
    }

    public CustomerResponse deactivate(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));

        customer.setActive(false);

        Customer updatedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(updatedCustomer);
    }

    public CustomerResponse activate(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));

        customer.setActive(true);

        Customer updatedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(updatedCustomer);
    }
}