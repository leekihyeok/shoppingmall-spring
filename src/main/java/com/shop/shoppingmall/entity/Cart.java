package com.shop.shoppingmall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 장바구니 엔티티
 * 회원 1명당 장바구니는 1개만 존재한다 (1:1 관계)
 * 장바구니 안에 여러 상품이 담길 수 있다 (Cart : CartItem = 1 : N)
 */
@Entity
@Table(name = "cart")
@Getter @Setter @ToString
public class Cart extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "cart_id")
    private Long id;

    /**
     * 회원과 장바구니는 1:1 관계
     * @OneToOne : 회원 1명 - 장바구니 1개
     * fetch = FetchType.LAZY : 지연 로딩 (실제 사용 시점에 쿼리 실행)
     * @JoinColumn : 외래키 컬럼명 지정 (cart 테이블에 member_id 컬럼 생성)
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    /**
     * 장바구니 생성 메서드
     * 회원이 처음 장바구니에 상품을 담을 때 호출
     * 정적 팩토리 메서드 패턴 사용 → new Cart() 대신 Cart.createCart(member) 로 생성
     */
    public static Cart createCart(Member member) {
        Cart cart = new Cart();
        cart.setMember(member);
        return cart;
    }
}
