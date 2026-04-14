package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.Cart;
import com.example.amazon_clone.entity.Product;
import com.example.amazon_clone.repository.CartRepository;
import com.example.amazon_clone.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> search(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
    @Autowired
    private CartRepository cartRepository;

    public List<Product> recommendProducts(Long userId) {

        Cart cart = cartRepository.findByUserId(userId);

        if (cart == null || cart.getItems().isEmpty()) {
            return productRepository.findAll();
        }

        // Take first cart item category
        String category = cart.getItems()
                .get(0)
                .getProduct()
                .getCategory();

        return productRepository.findByCategory(category);
    }
    public void deleteProduct(Long id){
        productRepository.deleteById(id);
    }
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }
}