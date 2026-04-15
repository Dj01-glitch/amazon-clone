package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Product;
import com.example.amazon_clone.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")  // Secure entire controller
public class AdminProductController {

    private final ProductService productService;

    // Add product
    @PostMapping
    public ResponseEntity<Product> addProduct(@Valid @RequestBody Product product) {
        Product saved = productService.saveProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Add product with image upload
    @PostMapping("/with-image")
    public ResponseEntity<Product> addProductWithImage(
            @RequestPart("product") @Valid Product product,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Product saved = productService.saveProductWithImage(product, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Bulk add products (CSV import)
    @PostMapping("/bulk")
    public ResponseEntity<BulkImportResult> bulkAddProducts(@RequestParam("file") MultipartFile file) {
        BulkImportResult result = productService.bulkImportProducts(file);
        return ResponseEntity.ok(result);
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        return ResponseEntity.ok(updated);
    }

    // Update product image
    @PutMapping("/{id}/image")
    public ResponseEntity<Product> updateProductImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        Product updated = productService.updateProductImage(id, image);
        return ResponseEntity.ok(updated);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }

    // Bulk delete products
    @DeleteMapping("/bulk")
    public ResponseEntity<Map<String, Object>> bulkDeleteProducts(@RequestBody List<Long> productIds) {
        int deletedCount = productService.bulkDeleteProducts(productIds);
        return ResponseEntity.ok(Map.of(
                "deletedCount", deletedCount,
                "message", deletedCount + " products deleted"
        ));
    }

    // Get all products (paginated)
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.getAllProductsPaginated(pageable));
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get low stock products
    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }

    // Get out of stock products
    @GetMapping("/out-of-stock")
    public ResponseEntity<List<Product>> getOutOfStockProducts() {
        return ResponseEntity.ok(productService.getOutOfStockProducts());
    }

    // Update stock
    @PutMapping("/{id}/stock")
    public ResponseEntity<Product> updateStock(
            @PathVariable Long id,
            @RequestBody StockUpdateRequest request) {
        Product updated = productService.updateStock(id, request.getQuantity());
        return ResponseEntity.ok(updated);
    }

    // Bulk update stock
    @PutMapping("/bulk/stock")
    public ResponseEntity<Map<String, Object>> bulkUpdateStock(@RequestBody List<StockUpdateItem> updates) {
        int updatedCount = productService.bulkUpdateStock(updates);
        return ResponseEntity.ok(Map.of(
                "updatedCount", updatedCount,
                "message", updatedCount + " products updated"
        ));
    }

    // Update price
    @PutMapping("/{id}/price")
    public ResponseEntity<Product> updatePrice(
            @PathVariable Long id,
            @RequestBody PriceUpdateRequest request) {
        Product updated = productService.updatePrice(id, request.getPrice());
        return ResponseEntity.ok(updated);
    }

    // Bulk price update (e.g., percentage discount)
    @PutMapping("/bulk/price/discount")
    public ResponseEntity<Map<String, Object>> applyCategoryDiscount(
            @RequestBody DiscountRequest request) {
        int updatedCount = productService.applyCategoryDiscount(
                request.getCategory(),
                request.getDiscountPercentage()
        );
        return ResponseEntity.ok(Map.of(
                "updatedCount", updatedCount,
                "message", "Applied " + request.getDiscountPercentage() + "% discount to " + updatedCount + " products"
        ));
    }

    // Search products (admin with more filters)
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock,
            Pageable pageable) {
        return ResponseEntity.ok(productService.adminSearch(keyword, category, minPrice, maxPrice, inStock, pageable));
    }

    // Get product statistics
    @GetMapping("/stats")
    public ResponseEntity<ProductStats> getProductStats() {
        return ResponseEntity.ok(productService.getProductStats());
    }

    // Get products by category stats
    @GetMapping("/stats/categories")
    public ResponseEntity<List<CategoryStats>> getCategoryStats() {
        return ResponseEntity.ok(productService.getCategoryStats());
    }

    // Export products (CSV)
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportProducts() {
        byte[] csvData = productService.exportProductsToCsv();
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=\"products.csv\"")
                .body(csvData);
    }

    // Toggle product visibility
    @PutMapping("/{id}/visibility")
    public ResponseEntity<Product> toggleVisibility(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        Product updated = productService.toggleVisibility(id, request.get("visible"));
        return ResponseEntity.ok(updated);
    }

    // Request DTOs
    @lombok.Data
    static class StockUpdateRequest {
        private Integer quantity;
    }

    @lombok.Data
    public static class StockUpdateItem {
        private Long productId;
        private Integer quantity;
    }

    @lombok.Data
    static class PriceUpdateRequest {
        private BigDecimal price;
    }

    @lombok.Data
    static class DiscountRequest {
        private String category;
        private Integer discountPercentage;
    }

    @lombok.Data
    public static class BulkImportResult {
        private int totalProcessed;
        private int successCount;
        private int failureCount;
        private List<String> errors;
    }

    @lombok.Data
    public static class ProductStats {
        private long totalProducts;
        private long activeProducts;
        private long outOfStockProducts;
        private long lowStockProducts;
        private BigDecimal averagePrice;
        private Map<String, Long> productsByCategory;
    }

    @lombok.Data
    public static class CategoryStats {
        private String category;
        private long productCount;
        private BigDecimal averagePrice;
        private long totalStock;
    }
}