package com.storeflow.backend.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByActiveTrue();

    List<Customer> findByActiveFalse();

    boolean existsByDocument(String document);

    boolean existsByDocumentAndIdNot(String document, Long id);

}