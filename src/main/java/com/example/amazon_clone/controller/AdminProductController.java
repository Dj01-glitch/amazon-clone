package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Product;
import com.example.amazon_clone.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@CrossOrigin
public class AdminProductController {

    private final ProductService productService;

    // Add product
    @PostMapping
    public Product addProduct(@RequestBody Product product){
        return productService.saveProduct(product);
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id,
                                 @RequestBody Product product){

        product.setId(id);
        return productService.saveProduct(product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id){

        productService.deleteProduct(id);

        return "Product Deleted Successfully";
    }

    // View all products
    @GetMapping
    public List<Product> getAllProducts(){
        return productService.getAllProducts();
    }

}