package com.seowon.coding.domain.repository;

import com.seowon.coding.domain.model.OrderItem;
import com.seowon.coding.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    OrderItem findAllByProduct(Product product);

}
