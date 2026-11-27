package com.shop.shoppingmall.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 장바구니에서 주문하기 요청 DTO
 * 장바구니 페이지에서 선택한 상품들을 주문할 때 사용
 */
@Getter @Setter
public class CartOrderDto {

    /**
     * 주문할 장바구니 상품 ID
     */
    private Long cartItemId;

    /**
     * 장바구니에서 여러 상품을 한 번에 주문할 때
     * 선택된 CartOrderDto 목록을 담아서 전달
     */
    private List<CartOrderDto> cartOrderDtoList;
}
