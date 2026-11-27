package com.shop.shoppingmall.dto;

import com.shop.shoppingmall.constant.OrderStatus;
import com.shop.shoppingmall.entity.Order;
import lombok.Getter;
import lombok.Setter;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 주문 내역 화면에 표시할 주문 정보 DTO
 * 하나의 주문(Order)에 여러 주문 상품(OrderItemDto)이 포함된다
 */
@Getter @Setter
public class OrderHistDto {

    private Long orderId;               // 주문 ID
    private String orderDate;           // 주문 일시 (포맷 문자열로 변환)
    private OrderStatus orderStatus;    // 주문 상태 (ORDER/CANCEL)
    private List<OrderItemDto> orderItemDtoList = new ArrayList<>(); // 주문 상품 목록

    /**
     * Order 엔티티로부터 DTO 생성
     * 날짜는 "yyyy-MM-dd HH:mm" 포맷으로 변환해서 저장
     */
    public OrderHistDto(Order order) {
        this.orderId = order.getId();
        this.orderDate = order.getOrderDate()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.orderStatus = order.getOrderStatus();
    }

    /**
     * 주문 상품 DTO 추가
     */
    public void addOrderItemDto(OrderItemDto orderItemDto) {
        orderItemDtoList.add(orderItemDto);
    }
}
