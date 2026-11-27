package com.shop.shoppingmall.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 장바구니 목록 화면에 보여줄 상품 정보 DTO
 * 장바구니 페이지에서 담긴 각 상품의 상세 정보를 표시할 때 사용
 */
@Getter @Setter
public class CartDetailDto {

    private Long cartItemId;    // 장바구니 상품 ID (수량 변경/삭제 시 필요)
    private String itemName;    // 상품명
    private int price;          // 상품 단가
    private int count;          // 담은 수량
    private String imgUrl;      // 상품 대표 이미지 URL

    /**
     * JPQL에서 DTO로 직접 조회할 때 사용하는 생성자
     * Repository에서 new CartDetailDto(...) 형태로 호출
     */
    public CartDetailDto(Long cartItemId, String itemName, int price, int count, String imgUrl) {
        this.cartItemId = cartItemId;
        this.itemName = itemName;
        this.price = price;
        this.count = count;
        this.imgUrl = imgUrl;
    }

    /**
     * 소계 계산 (단가 × 수량)
     * 화면에서 ${cartDetailDto.totalPrice} 형태로 사용
     */
    public int getTotalPrice() {
        return price * count;
    }
}
