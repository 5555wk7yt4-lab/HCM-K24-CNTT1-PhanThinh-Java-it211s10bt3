package com.example.it211ss10bt3.service;

import com.example.it211ss10bt3.dto.InventoryRequest;
import com.example.it211ss10bt3.entity.Product;
import com.example.it211ss10bt3.repository.ProductRepository;
import com.example.it211ss10bt3.repository.WarehouseKeeperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;
    private final WarehouseKeeperRepository keeperRepository;

    @Transactional
    public void importProduct(InventoryRequest request) {
        validateKeeper(request.getKeeperId());
        int updated = productRepository.importProduct(request.getSku(), request.getQuantity());
        if (updated == 0) {
            throw new IllegalArgumentException("Không tìm thấy mã SKU: " + request.getSku());
        }
    }

    @Transactional
    public void exportProduct(InventoryRequest request) {
        validateKeeper(request.getKeeperId());
        Product product = productRepository.findBySku(request.getSku())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU: " + request.getSku()));

        if (product.getQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
        }

        int updated = productRepository.exportProduct(request.getSku(), request.getQuantity());
        if (updated == 0) {
            // Đây là trường hợp race condition hoặc logic lọt qua
            throw new RuntimeException("Lỗi hệ thống khi cập nhật số lượng xuất kho.");
        }
    }

    public List<Product> getLowStockProducts() {
        return productRepository.findByQuantityLessThan(5L);
    }

    private void validateKeeper(Long keeperId) {
        if (!keeperRepository.existsById(keeperId)) {
            throw new IllegalArgumentException("Không tìm thấy mã nhân viên kho: " + keeperId);
        }
    }

    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
}