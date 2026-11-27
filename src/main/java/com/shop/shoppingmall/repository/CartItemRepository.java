package com.shop.shoppingmall.repository;

import com.shop.shoppingmall.dto.CartDetailDto;
import com.shop.shoppingmall.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 장바구니 상품 Repository
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * 특정 장바구니에 특정 상품이 이미 담겨있는지 확인
     * 이미 담긴 상품을 또 담으면 수량만 추가한다
     * → SELECT * FROM cart_item WHERE cart_id = ? AND item_id = ?
     */
    CartItem findByCartIdAndItemId(Long cartId, Long itemId);

    /**
     * 장바구니 목록 조회 - JPQL로 DTO 직접 조회
     *
     * [JPQL 직접 DTO 조회 방법]
     * new 패키지명.클래스명(생성자 파라미터) 형태로 작성
     * → CartDetailDto의 생성자 파라미터 순서와 일치해야 함
     *
     * [JOIN 설명]
     * ci : CartItem (장바구니 상품)
     * ci.item : CartItem이 참조하는 Item (상품)
     * im : ItemImg (상품 이미지)
     * im.repImgYn = 'Y' : 대표 이미지만 조회
     */
    @Query("select new com.shop.shoppingmall.dto.CartDetailDto(ci.id, i.itemName, i.price, ci.count, im.imgUrl) " +
            "from CartItem ci " +
            "join ci.item i " +
            "join ItemImg im on im.item.id = i.id and im.repImgYn = 'Y' " +
            "where ci.cart.id = :cartId " +
            "order by ci.regTime desc")
    List<CartDetailDto> findCartDetailDtoList(@Param("cartId") Long cartId);
}
