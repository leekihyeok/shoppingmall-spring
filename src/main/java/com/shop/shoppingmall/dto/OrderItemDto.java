package com.shop.shoppingmall.dto;

import com.shop.shoppingmall.entity.OrderItem;
import lombok.Getter;
import lombok.Setter;

/**
 * 주문 상품 정보 DTO
 * 주문 내역 화면에서 각 주문 상품의 정보를 보여줄 때 사용
 */
@Getter @Setter
public class OrderItemDto {

    private String itemName;    // 주문한 상품명
    private int count;          // 주문 수량
    private int orderPrice;     // 주문 당시 가격 (현재 가격과 다를 수 있음)
    private String imgUrl;      // 상품 이미지 URL

    /**
     * OrderItem 엔티티로부터 DTO 생성
     * @param orderItem 주문 상품 엔티티
     * @param imgUrl    상품 대표 이미지 URL
     */
    public OrderItemDto(OrderItem orderItem, String imgUrl) {
        this.itemName = orderItem.getItem().getItemName();
        this.count = orderItem.getCount();
        this.orderPrice = orderItem.getOrderPrice();
        this.imgUrl = imgUrl;
    }
}
