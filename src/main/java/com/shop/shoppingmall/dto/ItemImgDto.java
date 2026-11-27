package com.shop.shoppingmall.dto;

import com.shop.shoppingmall.entity.ItemImg;
import lombok.Getter;
import lombok.Setter;

/**
 * 상품 이미지 데이터 전달 객체 (DTO)
 * Entity(ItemImg)를 직접 화면에 넘기지 않고
 * 필요한 데이터만 골라서 전달하기 위해 사용
 */
@Getter @Setter
public class ItemImgDto {

    private Long id;            // 이미지 ID
    private String imgName;     // 저장된 이미지 파일명 (UUID 기반)
    private String oriImgName;  // 원본 이미지 파일명
    private String imgUrl;      // 이미지 접근 URL (/item/uuid.jpg)
    private String repImgYn;    // 대표 이미지 여부 (Y/N)

    /**
     * ItemImg 엔티티를 ItemImgDto로 변환하는 메서드
     * 엔티티 → DTO 변환은 Service 계층에서 처리한다
     *
     * 사용 예시: ItemImgDto dto = ItemImgDto.of(itemImg);
     */
    public static ItemImgDto of(ItemImg itemImg) {
        ItemImgDto itemImgDto = new ItemImgDto();
        itemImgDto.setId(itemImg.getId());
        itemImgDto.setImgName(itemImg.getImgName());
        itemImgDto.setOriImgName(itemImg.getOriImgName());
        itemImgDto.setImgUrl(itemImg.getImgUrl());
        itemImgDto.setRepImgYn(itemImg.getRepImgYn());
        return itemImgDto;
    }
}
