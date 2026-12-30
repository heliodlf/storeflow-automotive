package com.storeflow.backend.supplier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findByActiveTrue();

    List<Supplier> findByActiveFalse();

    Optional<Supplier> findByDocument(String document);

    boolean existsByDocument(String document);

    boolean existsByDocumentAndIdNot(String document, Long id);
}