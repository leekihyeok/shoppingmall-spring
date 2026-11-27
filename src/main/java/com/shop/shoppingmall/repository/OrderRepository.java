package com.shop.shoppingmall.repository;

import com.shop.shoppingmall.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 주문 Repository
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 회원 이메일로 주문 목록 조회 (페이징)
     * → 주문 내역 화면에서 사용
     * → 최신 주문이 먼저 오도록 ORDER BY o.orderDate DESC
     */
    @Query("select o from Order o where o.member.email = :email order by o.orderDate desc")
    List<Order> findOrders(@Param("email") String email, Pageable pageable);

    /**
     * 회원 이메일로 총 주문 개수 조회
     * → 페이징 처리 시 전체 개수를 알아야 총 페이지 수 계산 가능
     */
    @Query("select count(o) from Order o where o.member.email = :email")
    Long countOrder(@Param("email") String email);
}
