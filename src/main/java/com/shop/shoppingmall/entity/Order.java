package com.shop.shoppingmall.entity;

import com.shop.shoppingmall.constant.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 주문 엔티티
 * 주의: 'order'는 SQL 예약어이므로 테이블명을 'orders'로 지정한다
 * 회원(Member) 1명이 여러 주문(Order)을 할 수 있다 (1:N)
 * 주문(Order) 1개에 여러 주문 상품(OrderItem)이 존재한다 (1:N)
 */
@Entity
@Table(name = "orders")
@Getter @Setter
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "order_id")
    private Long id;

    /**
     * 주문한 회원 (N:1)
     * 여러 주문이 하나의 회원에 속한다
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    /**
     * 주문 일시
     */
    private LocalDateTime orderDate;

    /**
     * 주문 상태 (ORDER: 주문완료, CANCEL: 취소)
     * EnumType.STRING → DB에 "ORDER", "CANCEL" 문자열로 저장
     */
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    /**
     * 주문 상품 목록 (1:N)
     * cascade = ALL : 주문 저장/삭제 시 주문상품도 함께 처리
     * orphanRemoval = true : 주문에서 제거된 주문상품은 DB에서도 삭제
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();

    /**
     * 주문 상품 추가 메서드
     * 주문 생성 시 orderItems 리스트에 추가하고
     * 반대로 OrderItem에도 order를 세팅해줘야 양방향 관계가 성립한다
     */
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    /**
     * 주문 생성 메서드 (정적 팩토리 메서드)
     * @param member     주문한 회원
     * @param orderItems 주문 상품 목록
     */
    public static Order createOrder(Member member, List<OrderItem> orderItems) {
        Order order = new Order();
        order.setMember(member);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.ORDER);
        for (OrderItem orderItem : orderItems) {
            order.addOrderItem(orderItem);
        }
        return order;
    }

    /**
     * 주문 총 금액 계산
     * 각 주문 상품의 (가격 × 수량) 합산
     */
    public int getTotalPrice() {
        return orderItems.stream()
                .mapToInt(OrderItem::getTotalPrice)
                .sum();
    }

    /**
     * 주문 취소 메서드
     * 주문 상태를 CANCEL로 변경하고
     * 각 주문 상품의 재고를 원복한다
     */
    public void cancelOrder() {
        this.orderStatus = OrderStatus.CANCEL;
        for (OrderItem orderItem : orderItems) {
            orderItem.cancel();
        }
    }
}
