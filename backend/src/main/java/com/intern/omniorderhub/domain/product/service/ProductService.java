package com.intern.omniorderhub.service;

import com.intern.omniorderhub.dto.ProductRequest;
import com.intern.omniorderhub.dto.ProductResponse;
import com.intern.omniorderhub.entity.Product;
import com.intern.omniorderhub.repository.ProductRepository;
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

    // 1. Tạo sản phẩm mới
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product: {}", request.getName());

        // Kiểm tra mã sản phẩm đã tồn tại chưa
        if (productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Mã sản phẩm đã tồn tại: " + request.getCode());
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

    // 2. Lấy danh sách sản phẩm (phân trang, tìm kiếm)
    public Page<ProductResponse> getProducts(String search, Pageable pageable) {
        log.debug("📋 Getting products with search: {}", search);

        Page<Product> products;

        if (search != null && !search.isEmpty()) {
            products = productRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    search, search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }

        return products.map(this::mapToResponse);
    }

    // 3. Lấy chi tiết sản phẩm
    public ProductResponse getProductById(UUID id) {
        log.debug("Getting product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        return mapToResponse(product);
    }

    // 4. Cập nhật sản phẩm
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        log.info("Updating product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra mã sản phẩm (nếu thay đổi)
        if (!product.getCode().equals(request.getCode()) &&
                productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Mã sản phẩm đã tồn tại: " + request.getCode());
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

    // 5. Xóa sản phẩm
    public void deleteProduct(UUID id) {
        log.info("🗑Deleting product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra xem sản phẩm đã có trong đơn hàng nào chưa
        // (Có thể check ở OrderItemRepository)
        // Nếu có thể bỏ qua hoặc ném lỗi

        productRepository.delete(product);
        log.info("Product deleted: {}", id);
    }

    // 6. Lấy danh sách sản phẩm sắp hết hàng
    public List<ProductResponse> getLowStockProducts(Integer threshold) {
        log.info("⚠️ Getting low stock products (threshold: {})", threshold);

        List<Product> products = productRepository.findByStockQuantityLessThan(
                threshold != null ? threshold : 10);

        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 7. Map Entity → Response DTO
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