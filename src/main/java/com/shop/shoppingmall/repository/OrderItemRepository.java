package com.shop.shoppingmall.repository;

import com.shop.shoppingmall.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 주문 상품 Repository
 * 현재는 기본 CRUD만 사용하므로 별도 메서드 없음
 * 주문 상품 조회는 Order 엔티티의 orderItems 컬렉션을 통해 접근
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
