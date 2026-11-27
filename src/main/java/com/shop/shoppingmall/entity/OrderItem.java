package com.shop.shoppingmall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 주문 상품 엔티티
 * 하나의 주문(Order) 안에 담긴 개별 상품 정보
 * 주문 시점의 가격(orderPrice)을 별도로 저장한다
 * → 나중에 상품 가격이 변경되어도 주문 당시의 가격을 보존하기 위함
 */
@Entity
@Table(name = "order_item")
@Getter @Setter
public class OrderItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "order_item_id")
    private Long id;

    /**
     * 어떤 상품인지 (N:1)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    /**
     * 어떤 주문에 속하는지 (N:1)
     * Order 엔티티의 addOrderItem() 메서드에서 세팅된다
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    /**
     * 주문 당시의 가격 (상품 가격 변동에 영향받지 않기 위해 별도 저장)
     */
    private int orderPrice;

    /**
     * 주문 수량
     */
    private int count;

    /**
     * 주문 상품 생성 메서드 (정적 팩토리 메서드)
     * 상품의 재고를 감소시키고 주문 상품을 생성한다
     * @param item  주문할 상품
     * @param count 주문 수량
     */
    public static OrderItem createOrderItem(Item item, int count) {
        OrderItem orderItem = new OrderItem();
        orderItem.setItem(item);
        orderItem.setCount(count);
        orderItem.setOrderPrice(item.getPrice()); // 현재 가격을 주문가격으로 저장

        // 주문 시 재고 감소
        item.setStockNumber(item.getStockNumber() - count);
        return orderItem;
    }

    /**
     * 주문 취소 시 재고 복구
     * 취소된 수량만큼 재고를 다시 늘려준다
     */
    public void cancel() {
        item.setStockNumber(item.getStockNumber() + count);
    }

    /**
     * 주문 상품 소계 (가격 × 수량)
     */
    public int getTotalPrice() {
        return orderPrice * count;
    }
}
