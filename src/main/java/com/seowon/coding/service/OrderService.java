package com.seowon.coding.service;

import static com.seowon.coding.domain.model.Order.OrderStatus.PENDING;

import com.seowon.coding.domain.model.Order;
import com.seowon.coding.domain.model.OrderItem;
import com.seowon.coding.domain.model.ProcessingStatus;
import com.seowon.coding.domain.model.Product;
import com.seowon.coding.domain.repository.OrderRepository;
import com.seowon.coding.domain.repository.ProcessingStatusRepository;
import com.seowon.coding.domain.repository.ProductRepository;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProcessingStatusRepository processingStatusRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    

    public Order updateOrder(Long id, Order order) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with id: " + id);
        }
        order.setId(id);
        return orderRepository.save(order);
    }
    
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }


    /**
     * TODO #3: 구현 항목
     * 주어진 고객 정보로 새 Order를 생성
     * 지정된 Product를 주문에 추가
     * order 의 상태를 PENDING 으로 변경
     * orderDate 를 현재시간으로 설정
     * order 를 저장 (cascade 로 OrderItem 일괄 저장)
     * 각 Product 의 재고를 수정 (변경 감지로 자동 반영)
     * placeOrder 메소드의 시그니처는 변경하지 않은 채 구현하세요.
     */
    @Transactional
    public Order placeOrder(String customerName, String customerEmail, List<Long> productIds, List<Integer> quantities) {
        Order order = Order.builder()
                .customerName(customerName)
                .customerEmail(customerEmail)
                .status(PENDING)
                .orderDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();

        for (int i = 0; i < productIds.size(); i++) {
            Optional<Product> product = productService.getProductById(productIds.get(i));
            product.get().decreaseStock(quantities.get(i));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product.get())
                    .quantity(quantities.get(i))
                    .price(product.get().getPrice())
                    .build();
            order.addItem(orderItem);
        }

        orderRepository.save(order);
        return order;
    }

    /**
     * TODO #4 (리팩토링): Service 에 몰린 도메인 로직을 도메인 객체 안으로 이동
     * - Repository 또는 Mapper 조회는 도메인 객체 밖에서 해결하여 의존을 차단 합니다.
     * - #3 에서 추가한 도메인 메소드가 있을 경우 재사용해도 됩니다.
     */
    // OrderRequestDTO에서 어노테이션을 통해 validate를 진행
    public Order checkoutOrder(String customerName,
                               String customerEmail,
                               List<OrderProduct> orderProducts,
                               String couponCode) {

        Order order = Order.builder()
                .customerName(customerName)
                .customerEmail(customerEmail)
                .status(PENDING)
                .orderDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();


        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderProduct req : orderProducts) {
            Long pid = req.getProductId();
            int qty = req.getQuantity();

            Product product = productRepository.findById(pid)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + pid));
            product.isHave(qty);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(qty)
                    .price(product.getPrice())
                    .build();
            order.getItems().add(item);

            product.decreaseStock(qty);
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(qty)));
        }

        order.sale(subtotal, couponCode);
        order.markAsProcessing();
        return orderRepository.save(order);
    }

    /**
     * TODO #5: [코드 리뷰] - 장시간 처리되는 작업을 간주하여 실시간 진행률 조회를 위한 트랜잭션 분리
     *   (MyBatis 사용시 JpaRepository 호출을 Mapper 호출로 치환했다고 가정)
     * - 시나리오: 일괄 배송 처리(장시간 작업이라고 가정함) 중 진행률을 저장하여 다른 사용자가 변화하는 진행률을 조회 가능해야 함.
     * - 리뷰 포인트: proxy 및 transaction 분리, 대량 주문 처리시 이슈, 예외 전파/롤백 범위, 가독성 등
     * - 적당한 수준에서 요구사항(기획)을 가정하여 리뷰를 상세히 작성하세요.
     */

    // 트랜잭션 내에서 다른 함수 호출 시, 프록시가 호출된 함수에 적용되지 않아 REQUIRES_NEW를 사용한 것은 알겠지만,
    // 오래 걸리는 작업이 중간에 끼어 있음에도 불구하고 독립적인 트랜잭션을 만들어 둠으로써 대용량 처리 시, 데이터베이스 커넥션 풀 고갈이 빠른 시점에 올 것으로 예상된다.
    // 또한, 트랜잭션 내에 외부 API라고 가정한 부분이 끼어있어 호출 시에도 계속해서 데이터베이스 커넥션 풀을 잡고 있는 구조적 문제점이 있다.
    // 물론 트랜잭션 내에 모두 다 들어있기 때문에 외부 API 호출, 예상치 못한 데이터베이스의 에러 등에는 다른 조치 없이 롤백이 될 것으로 예상된다.
    // 하지만 구현을 다시 하는 경우, 중첩 트랜잭션 구조가 아닌, 외부 API는 외부로 분리해놓고 보상 트랜잭션등을 적용하여 실패 시 롤백이 되도록 보장하고,
    // 데이터베이스 커넥션을 계속 잡고 있지 않도록 중첩 트랜잭션 구조를 없애고 Redis 분산락 구조로 바꿀 것이다.
    // Redis를 가져오는 경우, 밖에서 대기하기 때문에 현재 구조보다 더 많은 요청을 받을 수 있을 것이다.
    @Transactional
    public void bulkShipOrdersParent(String jobId, List<Long> orderIds) {
        ProcessingStatus ps = processingStatusRepository.findByJobId(jobId)
                .orElseGet(() -> processingStatusRepository.save(ProcessingStatus.builder().jobId(jobId).build()));
        ps.markRunning(orderIds == null ? 0 : orderIds.size());
        processingStatusRepository.save(ps);

        int processed = 0;
        for (Long orderId : (orderIds == null ? List.<Long>of() : orderIds)) {
            try {
                orderRepository.findById(orderId).ifPresent(o -> o.setStatus(Order.OrderStatus.PROCESSING));
                someHeavyOperation();
                // 중간 진행률 저장
                this.updateProgressRequiresNew(jobId, ++processed, orderIds.size());
            } catch (Exception e) {
            }
        }
        ps = processingStatusRepository.findByJobId(jobId).orElse(ps);
        ps.markCompleted();
        processingStatusRepository.save(ps);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProgressRequiresNew(String jobId, int processed, int total) {
        ProcessingStatus ps = processingStatusRepository.findByJobId(jobId)
                .orElseGet(() -> ProcessingStatus.builder().jobId(jobId).build());
        ps.updateProgress(processed, total);
        processingStatusRepository.save(ps);
    }

    // 오래 걸리는 작업 이라는 가정 시뮬레이션
    private void someHeavyOperation() throws InterruptedException {
        TimeUnit.SECONDS.sleep(1);
    }

    /**
     * TODO #8: [동시성 제어]
     * 대규모 할인 행사 시 동일 상품에 대한 동시 주문이 폭주합니다.
     * 재고 차감 시 Race Condition이 발생하지 않도록 제어 로직을 완성하세요.
     * 1. 아래의 기본 구현(placeOrderWithLock)은 동시성 제어가 되지 않아 데이터 부정합이 발생할 수 있습니다.
     * 2. 전략 선택: Pessimistic Lock, Optimistic Lock, Distributed Lock 등 중 택 1 하여 로직을 수정하세요.
     * 3. 사유: 선택한 전략의 장단점 및 채택 사유를 주석으로 기술
     * 4. 검증: OrderConcurrencyTest의 테스트 케이스를 항상 통과해야 함 (Race Condition 방지 증명)
     */
    public Order placeOrderWithLock(String customerName, String customerEmail, List<Long> productIds, List<Integer> quantities) {
        Order order = Order.builder()
                .customerName(customerName)
                .customerEmail(customerEmail)
                .status(PENDING)
                .orderDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();

        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            int quantity = quantities.get(i);

            Product product = productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            product.decreaseStock(quantity);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .price(product.getPrice())
                    .build();
            order.addItem(item);
        }

        return orderRepository.save(order);
    }

    /**
     * TODO #9: [아키텍처 - 결합도 해소]
     * 현재 주문 생성 로직 내에 재고 차감이 강하게 결합되어 있습니다.
     * Spring Event 등을 활용해 주문 도메인과 재고 로직의 의존성을 분리하세요.
     * - 방법: 주문 저장 후 ApplicationEventPublisher 를 통해 OrderCreatedEvent 를 발행하세요.
     * - 구현: InventoryEventListener 에서 이벤트를 구독하여 재고를 처리하도록 수정합니다.
     */
    public Order placeOrderWithEvent(String customerName, String customerEmail, List<Long> productIds, List<Integer> quantities) {
        // 1. 주문 엔티티 생성 및 저장
        Order order = Order.builder()
                .customerName(customerName)
                .customerEmail(customerEmail)
                .status(PENDING)
                .orderDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();

        // 2. 주문 상품(OrderItem) 생성 로직...
        Order savedOrder = orderRepository.save(order);


        return savedOrder;
    }

}