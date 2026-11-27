package com.shop.shoppingmall.repository;

import com.shop.shoppingmall.constant.ItemSellStatus;
import com.shop.shoppingmall.dto.MainItemDto;
import com.shop.shoppingmall.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 상품 Repository
 * QueryDSL 대신 JPQL @Query를 사용해 검색/페이징 처리
 */
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * 관리자 상품 목록 - 판매상태 + 키워드 검색 (페이징)
     * @param searchSellStatus 판매상태 필터 (null이면 전체)
     * @param searchQuery      검색어 (상품명에 포함된 경우)
     * @param pageable         페이징 정보 (페이지 번호, 사이즈, 정렬)
     */
    @Query("select i from Item i " +
            "where (:searchSellStatus is null or i.itemSellStatus = :searchSellStatus) " +
            "and (:searchQuery = '' or i.itemName like %:searchQuery%) " +
            "order by i.regTime desc")
    Page<Item> findAdminItems(@Param("searchSellStatus") ItemSellStatus searchSellStatus,
                              @Param("searchQuery") String searchQuery,
                              Pageable pageable);

    /**
     * 메인 화면 상품 목록 - 대표이미지 포함 DTO 직접 조회 (페이징)
     * JPQL에서 new 패키지.클래스() 로 DTO를 직접 생성해서 반환
     * → 필요한 컬럼만 조회해 성능 최적화
     *
     * [JOIN 조건]
     * ItemImg im on im.item.id = i.id and im.repImgYn = 'Y'
     * → 각 상품의 대표 이미지(Y)만 가져온다
     */
    @Query("select new com.shop.shoppingmall.dto.MainItemDto(i.id, i.itemName, i.itemDetail, im.imgUrl, i.price) " +
            "from Item i " +
            "join ItemImg im on im.item.id = i.id and im.repImgYn = 'Y' " +
            "where i.itemSellStatus = 'SELL' " +
            "and (:searchQuery = '' or i.itemName like %:searchQuery%) " +
            "order by i.regTime desc")
    Page<MainItemDto> findMainItems(@Param("searchQuery") String searchQuery, Pageable pageable);
}
