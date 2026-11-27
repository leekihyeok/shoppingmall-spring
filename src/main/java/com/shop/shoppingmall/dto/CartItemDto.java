package com.shop.shoppingmall.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 장바구니 담기 요청 DTO
 * 사용자가 상품 상세 페이지에서 "장바구니 담기" 버튼을 클릭할 때
 * 어떤 상품을 몇 개 담을지 정보를 전달받는다
 */
@Getter @Setter
public class CartItemDto {

    /**
     * 담을 상품의 ID
     * @NotNull : null이면 안 됨 (어떤 상품인지 반드시 필요)
     */
    @NotNull(message = "상품 아이디는 필수 입력값입니다.")
    private Long itemId;

    /**
     * 담을 수량
     * @Min(1) : 최소 1개 이상이어야 함
     */
    @Min(value = 1, message = "최소 1개 이상 담아주세요.")
    private int count;
}
