package com.inventory.management.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.inventory.management.model.Supplier;
import com.inventory.management.repository.SupplierRepository;

@Service
public class SupplierService {

    @Autowired
    public SupplierRepository supplierRepository;

    // Regular expressions for validation of email and phone.
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]+$"); // only digits allowed

    // get all suppliers.
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    // add supplier.
    public Supplier addSupplier(Supplier supplier) {
        // Validate name
        if (supplier.getName() == null || supplier.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }
        if (supplier.getName().length() > 100) {
            throw new IllegalArgumentException("Supplier name must not exceed 100 characters.");
        }

        // Validate email
        if (supplier.getEmail() == null || supplier.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (!EMAIL_PATTERN.matcher(supplier.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (supplier.getEmail().length() > 100) {
            throw new IllegalArgumentException("Email must not exceed 100 characters.");
        }

        // Validate phone
        if (supplier.getPhone() == null || supplier.getPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (!PHONE_PATTERN.matcher(supplier.getPhone()).matches()) {
            throw new IllegalArgumentException("Phone number must contain only numeric values.");
        }
        if (supplier.getPhone().length() > 50) {
            throw new IllegalArgumentException("Phone number must not exceed 50 digits.");
        }

        // Save and return the valid supplier
        return supplierRepository.save(supplier);
    }

    // update supplier
    public Supplier updateSupplier(Integer id, Supplier supplierDetails) {
        // Fetch existing supplier or throw exception if not found
        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Supplier with ID " + id + " not found."));

        // Update fields only if values are provided
        if (supplierDetails.getName() != null && !supplierDetails.getName().trim().isEmpty()) {
            if (supplierDetails.getName().length() > 100) {
                throw new IllegalArgumentException("Supplier name must not exceed 100 characters.");
            }
            existingSupplier.setName(supplierDetails.getName());
        }

        if (supplierDetails.getEmail() != null && !supplierDetails.getEmail().trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(supplierDetails.getEmail()).matches()) {
                throw new IllegalArgumentException("Invalid email format.");
            }
            if (supplierDetails.getEmail().length() > 100) {
                throw new IllegalArgumentException("Email must not exceed 100 characters.");
            }
            existingSupplier.setEmail(supplierDetails.getEmail());
        }

        if (supplierDetails.getPhone() != null && !supplierDetails.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(supplierDetails.getPhone()).matches()) {
                throw new IllegalArgumentException("Phone number must contain only numeric values.");
            }
            if (supplierDetails.getPhone().length() > 50) {
                throw new IllegalArgumentException("Phone number must not exceed 50 digits.");
            }
            existingSupplier.setPhone(supplierDetails.getPhone());
        }

        // Save updated supplier
        return supplierRepository.save(existingSupplier);
    }
}
