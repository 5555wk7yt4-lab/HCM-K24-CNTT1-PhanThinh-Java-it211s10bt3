package com.example.it211ss10bt3.controller;

import com.example.it211ss10bt3.dto.InventoryRequest;
import com.example.it211ss10bt3.entity.Product;
import com.example.it211ss10bt3.entity.WarehouseKeeper;
import com.example.it211ss10bt3.repository.WarehouseKeeperRepository;
import com.example.it211ss10bt3.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final WarehouseKeeperRepository keeperRepository;

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.ok(inventoryService.createProduct(product));
    }

    @PostMapping("/keepers")
    public ResponseEntity<WarehouseKeeper> createKeeper(@RequestBody WarehouseKeeper keeper) {
        return ResponseEntity.ok(keeperRepository.save(keeper));
    }

    @PostMapping("/inventory/import")
    public ResponseEntity<String> importProduct(@RequestBody InventoryRequest request) {
        inventoryService.importProduct(request);
        return ResponseEntity.ok("Nhập kho thành công");
    }

    @PostMapping("/inventory/export")
    public ResponseEntity<String> exportProduct(@RequestBody InventoryRequest request) {
        inventoryService.exportProduct(request);
        return ResponseEntity.ok("Xuất kho thành công");
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<Product>> getLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStockProducts());
    }
}