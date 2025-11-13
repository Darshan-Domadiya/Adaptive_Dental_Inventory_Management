package com.inventory.management.controller;

import com.inventory.management.model.Product;
import com.inventory.management.service.ProductService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*") // for frontend access
public class ProductController {

    private final ProductService productService;

    // Constructor Injection
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // GET products by id.
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {
        return productService.getProductById(id);
    }

    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        try {
            Product saved = productService.saveProduct(product);
            return ResponseEntity.status(201).body(saved); // 201 + product in body
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage()); // 500 + error message
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteProduct(@PathVariable Integer id) {
        try {
            Product deletedProduct = productService.deleteProductById(id);
            return ResponseEntity.ok(deletedProduct); // send deleted product as response
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body("ERROR:" + e.getMessage()); // 404 if not found
        }
    }

    // // Update API
    @PostMapping("/{id}")
        public ResponseEntity<?> updateProduct(@PathVariable Integer id, @RequestBody Product product) {
            try {
                Product updatedProduct = productService.updateProduct(id, product);
                return ResponseEntity.ok(updatedProduct);
            } catch (RuntimeException e) {
                return ResponseEntity.status(404).body("Error: " + e.getMessage());
            }
        }
    

}
