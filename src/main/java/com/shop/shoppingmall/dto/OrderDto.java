package com.shop.shoppingmall.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 단건 주문 요청 DTO
 * 상품 상세 페이지에서 바로 주문하기 버튼 클릭 시 사용
 * (장바구니를 거치지 않고 바로 주문하는 경우)
 */
@Getter @Setter
public class OrderDto {

    /**
     * 주문할 상품 ID
     */
    @NotNull(message = "상품 아이디는 필수 입력값입니다.")
    private Long itemId;

    /**
     * 주문 수량 (1~999개 제한)
     */
    @Min(value = 1, message = "최소 주문 수량은 1개입니다.")
    @Max(value = 999, message = "최대 주문 수량은 999개입니다.")
    private int count;
}
