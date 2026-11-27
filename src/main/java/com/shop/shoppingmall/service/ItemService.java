package com.shop.shoppingmall.service;

import com.shop.shoppingmall.constant.ItemSellStatus;
import com.shop.shoppingmall.dto.ItemFormDto;
import com.shop.shoppingmall.dto.ItemImgDto;
import com.shop.shoppingmall.dto.ItemSearchDto;
import com.shop.shoppingmall.dto.MainItemDto;
import com.shop.shoppingmall.entity.Item;
import com.shop.shoppingmall.entity.ItemImg;
import com.shop.shoppingmall.repository.ItemImgRepository;
import com.shop.shoppingmall.repository.ItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 상품 관련 비즈니스 로직 처리 서비스
 * - 상품 등록, 수정, 조회
 * - 관리자 상품 목록 (검색/페이징)
 * - 메인 화면 상품 목록
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemImgRepository itemImgRepository;
    private final ItemImgService itemImgService;

    /**
     * 상품 등록
     * @param itemFormDto    화면에서 입력한 상품 정보
     * @param itemImgFileList 업로드한 이미지 파일 목록 (최대 5개)
     * @return 등록된 상품 ID
     *
     * [처리 순서]
     * 1. DTO → 엔티티 변환 후 상품 저장
     * 2. 이미지 파일을 순서대로 저장 (첫 번째가 대표 이미지)
     */
    public Long saveItem(ItemFormDto itemFormDto, List<MultipartFile> itemImgFileList) throws IOException {
        // 1. 상품 저장
        Item item = new Item();
        item.setItemName(itemFormDto.getItemName());
        item.setPrice(itemFormDto.getPrice());
        item.setItemDetail(itemFormDto.getItemDetail());
        item.setStockNumber(itemFormDto.getStockNumber());
        item.setItemSellStatus(itemFormDto.getItemSellStatus());
        itemRepository.save(item);

        // 2. 이미지 저장
        for (int i = 0; i < itemImgFileList.size(); i++) {
            ItemImg itemImg = new ItemImg();
            itemImg.setItem(item);
            // 첫 번째 이미지를 대표 이미지(Y)로, 나머지는 N으로 설정
            itemImg.setRepImgYn(i == 0 ? "Y" : "N");
            itemImgService.saveItemImg(itemImg, itemImgFileList.get(i));
        }

        return item.getId();
    }

    /**
     * 상품 상세 조회 (등록/수정 화면용)
     * @param itemId 조회할 상품 ID
     * @return 상품 정보 + 이미지 목록이 담긴 DTO
     */
    @Transactional(readOnly = true) // 조회만 하므로 readOnly → 성능 최적화
    public ItemFormDto getItemDtl(Long itemId) {
        // 1. 이미지 목록 조회
        List<ItemImg> itemImgList = itemImgRepository.findByItemIdOrderByIdAsc(itemId);
        List<ItemImgDto> itemImgDtoList = new ArrayList<>();
        for (ItemImg itemImg : itemImgList) {
            itemImgDtoList.add(ItemImgDto.of(itemImg));
        }

        // 2. 상품 조회
        Item item = itemRepository.findById(itemId)
                .orElseThrow(EntityNotFoundException::new);

        // 3. 엔티티 → DTO 변환
        ItemFormDto itemFormDto = ItemFormDto.of(item);
        itemFormDto.setItemImgDtoList(itemImgDtoList);
        return itemFormDto;
    }

    /**
     * 상품 수정
     * @param itemFormDto    수정할 상품 정보
     * @param itemImgFileList 새로 업로드한 이미지 목록
     * @return 수정된 상품 ID
     */
    public Long updateItem(ItemFormDto itemFormDto, List<MultipartFile> itemImgFileList) throws IOException {
        // 1. 상품 조회 후 필드 업데이트 (변경감지로 자동 UPDATE)
        Item item = itemRepository.findById(itemFormDto.getId())
                .orElseThrow(EntityNotFoundException::new);
        item.setItemName(itemFormDto.getItemName());
        item.setPrice(itemFormDto.getPrice());
        item.setItemDetail(itemFormDto.getItemDetail());
        item.setStockNumber(itemFormDto.getStockNumber());
        item.setItemSellStatus(itemFormDto.getItemSellStatus());

        // 2. 이미지 수정 (기존 이미지 ID와 새 파일을 매핑)
        List<Long> itemImgIds = itemFormDto.getItemImgIds();
        for (int i = 0; i < itemImgFileList.size(); i++) {
            itemImgService.updateItemImg(itemImgIds.get(i), itemImgFileList.get(i));
        }

        return item.getId();
    }

    /**
     * 관리자 상품 목록 조회 (검색 + 페이징)
     */
    @Transactional(readOnly = true)
    public Page<Item> getAdminItemPage(ItemSearchDto itemSearchDto, Pageable pageable) {
        return itemRepository.findAdminItems(
                itemSearchDto.getSearchSellStatus(),
                itemSearchDto.getSearchQuery(),
                pageable
        );
    }

    /**
     * 메인 화면 상품 목록 조회 (검색 + 페이징)
     * 판매중인 상품만, 대표이미지 포함
     */
    @Transactional(readOnly = true)
    public Page<MainItemDto> getMainItemPage(ItemSearchDto itemSearchDto, Pageable pageable) {
        return itemRepository.findMainItems(itemSearchDto.getSearchQuery(), pageable);
    }
}
