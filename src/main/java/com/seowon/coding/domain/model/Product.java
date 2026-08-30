package com.seowon.coding.domain.model;

import com.seowon.coding.domain.model.strategy.Tax;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.RoundingMode;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Product name is required")
    private String name;
    
    private String description;
    
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    
    private int stockQuantity;
    
    private String category;
    
    // Business logic
    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public void isHave(int qty) {
        if (getStockQuantity() < qty) {
            throw new IllegalStateException("insufficient stock for product");
        }
    }
    
    public void decreaseStock(int quantity) {
        if (quantity > stockQuantity) {
            throw new IllegalArgumentException("Not enough stock available");
        }
        stockQuantity -= quantity;
    }
    
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        stockQuantity += quantity;
    }

    /**
     * TODO #6: [리팩토링 - 전략 패턴 및 정확성]
     * 가격 변경 로직을 도메인 모델(Product)로 이동하고 다음을 개선하세요.
     * 1. BigDecimal 정확성: 모든 연산은 BigDecimal API를 사용하며, 소수점 처리 정책(RoundingMode)을 명시하세요.
     * 2. 확장성: 세율(Tax)이나 반올림 정책을 외부 정책 객체(Policy/Strategy)로 분리하여 DI로 주입받도록 설계하세요.
     * 3. 성능: 다건 처리 시 영속성 컨텍스트의 쓰기 지연(Write-behind)을 활용하여 DB I/O를 최소화하세요.
     */

    public void applyBulkPriceChange(Tax tax, double percentage, boolean includeTax) {
        Double changed = tax.calculateTax(percentage, includeTax, getPrice().intValue());
        BigDecimal newPrice = BigDecimal.valueOf(changed).setScale(2, RoundingMode.HALF_UP);
        setPrice(newPrice);
        }
    }