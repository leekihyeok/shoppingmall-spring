package com.shop.shoppingmall.dto;

import com.shop.shoppingmall.constant.ItemSellStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * 상품 검색 조건을 담는 DTO
 * 관리자 상품 목록 페이지에서 검색 필터로 사용
 */
@Getter @Setter
public class ItemSearchDto {

    /**
     * 상품 등록 기간 필터
     * "all"  : 전체
     * "1d"   : 최근 1일
     * "1w"   : 최근 1주
     * "1m"   : 최근 1개월
     * "6m"   : 최근 6개월
     */
    private String searchDateType;

    /**
     * 상품 판매 상태 필터
     * null이면 전체 조회
     */
    private ItemSellStatus searchSellStatus;

    /**
     * 검색 기준
     * "itemName"   : 상품명으로 검색
     * "createdBy"  : 등록자로 검색
     */
    private String searchBy;

    /**
     * 검색 키워드
     */
    private String searchQuery = "";
}
