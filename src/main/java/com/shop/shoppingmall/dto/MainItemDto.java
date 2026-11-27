package com.shop.shoppingmall.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 메인 화면 상품 목록에 보여줄 데이터를 담는 DTO
 * 상품 전체 정보가 아닌 목록에 필요한 정보만 담아서 성능 최적화
 * (상품명, 가격, 대표이미지 URL 정도만 필요)
 */
@Getter @Setter
public class MainItemDto {

    private Long id;            // 상품 ID (상세 페이지 이동에 사용)
    private String itemName;    // 상품명
    private String itemDetail;  // 상품 설명 (목록에서 간략 표시용)
    private String imgUrl;      // 대표 이미지 URL
    private Integer price;      // 가격

    /**
     * JPQL @Query에서 직접 DTO로 조회할 때 사용하는 생성자
     * new MainItemDto(i.id, i.itemName, i.itemDetail, im.imgUrl, i.price) 형태로 호출
     */
    public MainItemDto(Long id, String itemName, String itemDetail, String imgUrl, Integer price) {
        this.id = id;
        this.itemName = itemName;
        this.itemDetail = itemDetail;
        this.imgUrl = imgUrl;
        this.price = price;
    }
}
