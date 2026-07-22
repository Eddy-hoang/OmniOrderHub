package com.intern.omniorderhub.domain.product.service;

import com.intern.omniorderhub.domain.product.dto.ProductRequest;
import com.intern.omniorderhub.domain.product.dto.ProductResponse;
import com.intern.omniorderhub.domain.product.entity.Product;
import com.intern.omniorderhub.domain.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    // 1. TÃ¡ÂºÂ¡o sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m mÃ¡Â»â€ºi
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product: {}", request.getName());

        // KiÃ¡Â»Æ’m tra mÃƒÂ£ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m Ã„â€˜ÃƒÂ£ tÃ¡Â»â€œn tÃ¡ÂºÂ¡i chÃ†Â°a
        if (productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("MÃƒÂ£ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m Ã„â€˜ÃƒÂ£ tÃ¡Â»â€œn tÃ¡ÂºÂ¡i: " + request.getCode());
        }

        Product product = Product.builder()
                .name(request.getName())
                .code(request.getCode())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : 0)
                .description(request.getDescription())
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created: {}", saved.getCode());
        return mapToResponse(saved);
    }

    // 2. LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m (phÃƒÂ¢n trang, tÃƒÂ¬m kiÃ¡ÂºÂ¿m)
    public Page<ProductResponse> getProducts(String search, Pageable pageable) {
        log.debug("Ã°Å¸â€œâ€¹ Getting products with search: {}", search);

        Page<Product> products;

        if (search != null && !search.isEmpty()) {
            products = productRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    search, search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }

        return products.map(this::mapToResponse);
    }

    // 3. LÃ¡ÂºÂ¥y chi tiÃ¡ÂºÂ¿t sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m
    public ProductResponse getProductById(UUID id) {
        log.debug("Getting product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("KhÃƒÂ´ng tÃƒÂ¬m thÃ¡ÂºÂ¥y sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m"));

        return mapToResponse(product);
    }

    // 4. CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        log.info("Updating product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("KhÃƒÂ´ng tÃƒÂ¬m thÃ¡ÂºÂ¥y sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m"));

        // KiÃ¡Â»Æ’m tra mÃƒÂ£ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m (nÃ¡ÂºÂ¿u thay Ã„â€˜Ã¡Â»â€¢i)
        if (!product.getCode().equals(request.getCode()) &&
                productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("MÃƒÂ£ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m Ã„â€˜ÃƒÂ£ tÃ¡Â»â€œn tÃ¡ÂºÂ¡i: " + request.getCode());
        }

        product.setName(request.getName());
        product.setCode(request.getCode());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());

        Product updated = productRepository.save(product);
        log.info("Product updated: {}", updated.getCode());
        return mapToResponse(updated);
    }

    // 5. XÃƒÂ³a sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m
    public void deleteProduct(UUID id) {
        log.info("Ã°Å¸â€”â€˜Deleting product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("KhÃƒÂ´ng tÃƒÂ¬m thÃ¡ÂºÂ¥y sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m"));

        // KiÃ¡Â»Æ’m tra xem sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m Ã„â€˜ÃƒÂ£ cÃƒÂ³ trong Ã„â€˜Ã†Â¡n hÃƒÂ ng nÃƒÂ o chÃ†Â°a
        // (CÃƒÂ³ thÃ¡Â»Æ’ check Ã¡Â»Å¸ OrderItemRepository)
        // NÃ¡ÂºÂ¿u cÃƒÂ³ thÃ¡Â»Æ’ bÃ¡Â»Â qua hoÃ¡ÂºÂ·c nÃƒÂ©m lÃ¡Â»â€”i

        productRepository.delete(product);
        log.info("Product deleted: {}", id);
    }

    // 6. LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m sÃ¡ÂºÂ¯p hÃ¡ÂºÂ¿t hÃƒÂ ng
    public List<ProductResponse> getLowStockProducts(Integer threshold) {
        log.info("Ã¢Å¡Â Ã¯Â¸Â Getting low stock products (threshold: {})", threshold);

        List<Product> products = productRepository.findByStockQuantityLessThan(
                threshold != null ? threshold : 10);

        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 7. Map Entity Ã¢â€ â€™ Response DTO
    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .code(product.getCode())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .description(product.getDescription())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}