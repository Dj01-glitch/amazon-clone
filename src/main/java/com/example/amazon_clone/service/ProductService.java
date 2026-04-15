package com.example.amazon_clone.service;

import com.example.amazon_clone.controller.AdminProductController;
import com.example.amazon_clone.entity.Cart;
import com.example.amazon_clone.entity.CartItem;
import com.example.amazon_clone.entity.Product;
import com.example.amazon_clone.repository.CartRepository;
import com.example.amazon_clone.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    private final String uploadDir = "uploads/products/";

    // Create/Update
    public Product saveProduct(Product product) {
        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Product> getAllProductsPaginated(int page, int size) {
        return productRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public Page<Product> getByCategoryPaginated(String category, int page, int size) {
        return productRepository.findByCategory(category, PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public List<Product> search(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    @Transactional(readOnly = true)
    public List<Product> filterByPrice(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceBetween(min, max);
    }

    @Transactional(readOnly = true)
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    @Transactional(readOnly = true)
    public List<Product> recommendProducts(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return productRepository.findTopRatedProducts(PageRequest.of(0, 10));
        }

        List<String> categories = cart.getItems().stream()
                .map(CartItem::getProduct)
                .map(Product::getCategory)
                .distinct()
                .collect(Collectors.toList());

        List<Long> productIdsInCart = cart.getItems().stream()
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toList());

        return productRepository.findAll().stream()
                .filter(p -> categories.contains(p.getCategory()))
                .filter(p -> !productIdsInCart.contains(p.getId()))
                .filter(Product::isInStock)
                .limit(10)
                .collect(Collectors.toList());
    }

    public void updateStock(Long productId, int quantityChange) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int newStock = product.getStockQuantity() + quantityChange;
        if (newStock < 0) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        product.setStockQuantity(newStock);
        productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(existing -> {
                    existing.setName(updatedProduct.getName());
                    existing.setDescription(updatedProduct.getDescription());
                    existing.setPrice(updatedProduct.getPrice());
                    existing.setStockQuantity(updatedProduct.getStockQuantity());
                    existing.setCategory(updatedProduct.getCategory());
                    existing.setImageUrl(updatedProduct.getImageUrl());
                    return productRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Transactional
    public Product saveProductWithImage(Product product, MultipartFile image) {
        if (image != null && !image.isEmpty()) {
            String imageUrl = uploadImage(image);
            product.setImageUrl(imageUrl);
        }
        return saveProduct(product);
    }

    @Transactional
    public Product updateProductImage(Long id, MultipartFile image) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (image != null && !image.isEmpty()) {
            String imageUrl = uploadImage(image);
            product.setImageUrl(imageUrl);
        }
        return productRepository.save(product);
    }

    private String uploadImage(MultipartFile image) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = image.getOriginalFilename();
            String extension = originalFilename != null ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            Path filePath = uploadPath.resolve(filename);
            Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/products/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findByStockQuantityLessThan(threshold);
    }

    @Transactional(readOnly = true)
    public List<Product> getOutOfStockProducts() {
        return productRepository.findByStockQuantity(0);
    }

    @Transactional
    public Product updateStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStockQuantity(quantity);
        return productRepository.save(product);
    }

    @Transactional
    public int bulkUpdateStock(List<AdminProductController.StockUpdateItem> updates) {
        int count = 0;
        for (AdminProductController.StockUpdateItem update : updates) {
            try {
                Product product = productRepository.findById(update.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found: " + update.getProductId()));
                product.setStockQuantity(update.getQuantity());
                productRepository.save(product);
                count++;
            } catch (Exception e) {
                System.err.println("Failed to update stock: " + e.getMessage());
            }
        }
        return count;
    }

    @Transactional
    public Product updatePrice(Long id, BigDecimal price) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setPrice(price);
        return productRepository.save(product);
    }

    @Transactional
    public int applyCategoryDiscount(String category, Integer discountPercentage) {
        List<Product> products = productRepository.findByCategory(category);
        BigDecimal multiplier = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(discountPercentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
        );

        products.forEach(product -> {
            BigDecimal newPrice = product.getPrice().multiply(multiplier);
            product.setPrice(newPrice.setScale(2, RoundingMode.HALF_UP));
        });

        productRepository.saveAll(products);
        return products.size();
    }

    @Transactional(readOnly = true)
    public Page<Product> adminSearch(String keyword, String category,
                                     BigDecimal minPrice, BigDecimal maxPrice,
                                     Boolean inStock, Pageable pageable) {
        return productRepository.adminSearch(keyword, category, minPrice, maxPrice, inStock, pageable);
    }

    @Transactional(readOnly = true)
    public AdminProductController.ProductStats getProductStats() {
        AdminProductController.ProductStats stats = new AdminProductController.ProductStats();
        List<Product> allProducts = productRepository.findAll();

        stats.setTotalProducts(allProducts.size());
        stats.setActiveProducts(allProducts.stream().filter(p -> p.getStockQuantity() > 0).count());
        stats.setOutOfStockProducts(allProducts.stream().filter(p -> p.getStockQuantity() == 0).count());
        stats.setLowStockProducts(allProducts.stream().filter(p -> p.getStockQuantity() > 0 && p.getStockQuantity() < 10).count());

        double avgPrice = allProducts.stream()
                .mapToDouble(p -> p.getPrice().doubleValue())
                .average().orElse(0.0);
        stats.setAveragePrice(BigDecimal.valueOf(avgPrice));

        Map<String, Long> categoryCount = allProducts.stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
        stats.setProductsByCategory(categoryCount);

        return stats;
    }

    @Transactional(readOnly = true)
    public List<AdminProductController.CategoryStats> getCategoryStats() {
        Map<String, AdminProductController.CategoryStats> statsMap = new HashMap<>();
        List<Product> allProducts = productRepository.findAll();

        for (Product p : allProducts) {
            String category = p.getCategory();
            AdminProductController.CategoryStats stats = statsMap.computeIfAbsent(category, k -> {
                AdminProductController.CategoryStats s = new AdminProductController.CategoryStats();
                s.setCategory(category);
                s.setProductCount(0L);
                s.setTotalStock(0L);
                s.setAveragePrice(BigDecimal.ZERO);
                return s;
            });
            stats.setProductCount(stats.getProductCount() + 1);
            stats.setTotalStock(stats.getTotalStock() + p.getStockQuantity());
        }

        for (AdminProductController.CategoryStats stats : statsMap.values()) {
            double avg = allProducts.stream()
                    .filter(p -> p.getCategory().equals(stats.getCategory()))
                    .mapToDouble(p -> p.getPrice().doubleValue())
                    .average().orElse(0.0);
            stats.setAveragePrice(BigDecimal.valueOf(avg));
        }

        return new ArrayList<>(statsMap.values());
    }

    public byte[] exportProductsToCsv() {
        List<Product> products = productRepository.findAll();
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Description,Price,Stock,Category,Rating\n");

        for (Product p : products) {
            csv.append(p.getId()).append(",")
                    .append(escapeCsv(p.getName())).append(",")
                    .append(escapeCsv(p.getDescription())).append(",")
                    .append(p.getPrice()).append(",")
                    .append(p.getStockQuantity()).append(",")
                    .append(escapeCsv(p.getCategory())).append(",")
                    .append(p.getRating()).append("\n");
        }
        return csv.toString().getBytes();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @Transactional
    public Product toggleVisibility(Long id, Boolean visible) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        // Add 'visible' field to Product entity if needed
        return productRepository.save(product);
    }

    public AdminProductController.BulkImportResult bulkImportProducts(MultipartFile file) {
        AdminProductController.BulkImportResult result = new AdminProductController.BulkImportResult();
        result.setTotalProcessed(0);
        result.setSuccessCount(0);
        result.setFailureCount(0);
        result.setErrors(new ArrayList<>());

        try {
            String content = new String(file.getBytes());
            String[] lines = content.split("\n");

            for (int i = 1; i < lines.length; i++) {
                result.setTotalProcessed(result.getTotalProcessed() + 1);
                try {
                    String[] fields = lines[i].split(",");
                    Product product = new Product();
                    product.setName(fields[0].trim());
                    product.setDescription(fields[1].trim());
                    product.setPrice(new BigDecimal(fields[2].trim()));
                    product.setStockQuantity(Integer.parseInt(fields[3].trim()));
                    product.setCategory(fields[4].trim());

                    productRepository.save(product);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.setFailureCount(result.getFailureCount() + 1);
                    result.getErrors().add("Line " + i + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse CSV: " + e.getMessage());
        }
        return result;
    }

    public int bulkDeleteProducts(List<Long> productIds) {
        productRepository.deleteAllById(productIds);
        return productIds.size();
    }
    @Transactional(readOnly = true)
    public Page<Product> getAllProductsPaginated(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
}