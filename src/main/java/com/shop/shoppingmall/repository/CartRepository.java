package com.shop.shoppingmall.repository;

import com.shop.shoppingmall.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 장바구니 Repository
 * JpaRepository 상속으로 기본 CRUD 자동 제공
 */
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * 회원 ID로 장바구니 조회
     * 회원 1명당 장바구니는 1개이므로 반환 타입이 Cart (List 아님)
     * → SELECT * FROM cart WHERE member_id = ?
     */
    Cart findByMemberId(Long memberId);
}
