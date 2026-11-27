package com.shop.shoppingmall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 장바구니 상품 엔티티
 * 장바구니(Cart) 안에 담긴 개별 상품을 나타낸다
 * Cart : CartItem = 1 : N (장바구니 1개에 여러 상품)
 * Item : CartItem = 1 : N (상품 1개가 여러 장바구니에 담길 수 있음)
 */
@Entity
@Table(name = "cart_item")
@Getter @Setter
public class CartItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "cart_item_id")
    private Long id;

    /**
     * 어떤 장바구니에 속하는지 (N:1)
     * 여러 CartItem이 하나의 Cart에 속한다
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    /**
     * 어떤 상품인지 (N:1)
     * 여러 CartItem이 하나의 Item을 참조할 수 있다
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    /**
     * 장바구니에 담은 수량
     */
    private int count;

    /**
     * 장바구니 상품 생성 메서드 (정적 팩토리 메서드)
     * @param cart  담을 장바구니
     * @param item  담을 상품
     * @param count 담을 수량
     */
    public static CartItem createCartItem(Cart cart, Item item, int count) {
        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setItem(item);
        cartItem.setCount(count);
        return cartItem;
    }

    /**
     * 장바구니 수량 추가 메서드
     * 이미 담긴 상품을 또 담으면 수량을 더해준다
     */
    public void addCount(int count) {
        this.count += count;
    }

    /**
     * 장바구니 수량 변경 메서드
     */
    public void updateCount(int count) {
        this.count = count;
    }
}
