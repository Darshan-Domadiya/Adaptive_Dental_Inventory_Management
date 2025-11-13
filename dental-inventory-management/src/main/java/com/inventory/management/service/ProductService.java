package com.inventory.management.service;

import com.inventory.management.model.Category;
import com.inventory.management.model.Product;
import com.inventory.management.model.Supplier;

import com.inventory.management.repository.ProductRepository;
import com.inventory.management.repository.CategoryRepository;
import com.inventory.management.repository.SupplierRepository;

import org.springframework.stereotype.Service;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    // Constructor Injection
    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
            SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll(); // Fetches all products
    }

    public Product getProductById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product saveProduct(Product product) {
        // check if name is empty
        if (product.getName() == null || product.getName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name is required");
        }

        if (product.getCategory() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is required");
        }

        if (product.getSupplier() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supplier is required");
        }

        return productRepository.save(product);
    }

    public Product deleteProductById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        productRepository.deleteById(id); // actually delete it
        return product; // return deleted product
    }

    // update product with provided details.
    public Product updateProduct(Integer id, Product productDetails) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        // // Update basic fields
        // existingProduct.setName(productDetails.getName());
        // existingProduct.setUnitCost(productDetails.getUnitCost());
        // existingProduct.setReorderFrequency(productDetails.getReorderFrequency());

        // Update only if the new value is provided (not null or empty)
        if (productDetails.getName() != null && !productDetails.getName().trim().isEmpty()) {
            existingProduct.setName(productDetails.getName());
        }

        if (productDetails.getUnitCost() != null) {
            existingProduct.setUnitCost(productDetails.getUnitCost());
        }

        if (productDetails.getReorderFrequency() != null) {
            existingProduct.setReorderFrequency(productDetails.getReorderFrequency());
        }

        // For Category
        if (productDetails.getCategory() != null && productDetails.getCategory().getId() != null) {
            Category existingCategory = categoryRepository.findById(productDetails.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Category not found with id " + productDetails.getCategory().getId()));
            existingProduct.setCategory(existingCategory);
        }

        //  For Supplier
        if (productDetails.getSupplier() != null && productDetails.getSupplier().getId() != null) {
            Supplier existingSupplier = supplierRepository.findById(productDetails.getSupplier().getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Supplier not found with id " + productDetails.getSupplier().getId()));
            existingProduct.setSupplier(existingSupplier);
        }

        return productRepository.save(existingProduct);
    }

}
