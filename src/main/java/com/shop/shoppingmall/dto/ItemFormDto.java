package com.shop.shoppingmall.dto;

import com.shop.shoppingmall.constant.ItemSellStatus;
import com.shop.shoppingmall.entity.Item;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 상품 등록/수정 폼 데이터 전달 객체 (DTO)
 * 관리자가 상품을 등록하거나 수정할 때 화면에서 전달받는 데이터를 담는다
 *
 * [Entity와 DTO를 분리하는 이유]
 * - Entity는 DB와 직접 연결되므로 화면에 노출하면 보안 위험
 * - 화면에 필요한 데이터만 골라서 DTO로 주고받는 것이 안전하고 유연함
 */
@Getter @Setter
public class ItemFormDto {

    // 상품 수정 시 필요한 ID (등록 시에는 null)
    private Long id;

    @NotBlank(message = "상품명은 필수 입력값입니다.")
    private String itemName;        // 상품명

    @NotNull(message = "가격은 필수 입력값입니다.")
    private Integer price;          // 가격 (int 대신 Integer 사용 → null 체크 가능)

    @NotBlank(message = "상품 상세설명은 필수 입력값입니다.")
    private String itemDetail;      // 상품 상세설명

    @NotNull(message = "재고는 필수 입력값입니다.")
    private Integer stockNumber;    // 재고수량

    private ItemSellStatus itemSellStatus;  // 판매상태 (SELL/SOLD_OUT)

    /**
     * 상품 이미지 정보 목록
     * 등록/수정 화면에서 기존 이미지 정보를 보여주기 위해 사용
     * 최대 5개의 이미지를 등록할 수 있도록 설계
     */
    private List<ItemImgDto> itemImgDtoList = new ArrayList<>();

    /**
     * 상품 이미지 ID 목록
     * 수정 시 기존 이미지 ID를 함께 넘겨서 어떤 이미지를 수정할지 판별
     */
    private List<Long> itemImgIds = new ArrayList<>();

    /**
     * Item 엔티티를 ItemFormDto로 변환 (수정 화면에서 기존 데이터 보여줄 때 사용)
     */
    public static ItemFormDto of(Item item) {
        ItemFormDto itemFormDto = new ItemFormDto();
        itemFormDto.setId(item.getId());
        itemFormDto.setItemName(item.getItemName());
        itemFormDto.setPrice(item.getPrice());
        itemFormDto.setItemDetail(item.getItemDetail());
        itemFormDto.setStockNumber(item.getStockNumber());
        itemFormDto.setItemSellStatus(item.getItemSellStatus());
        return itemFormDto;
    }
}
