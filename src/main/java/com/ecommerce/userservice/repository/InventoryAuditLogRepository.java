package com.ecommerce.userservice.repository;

import com.ecommerce.userservice.model.InventoryAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryAuditLogRepository extends JpaRepository<InventoryAuditLog, UUID> {
    List<InventoryAuditLog> findBySku(String sku);
}
