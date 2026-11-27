package com.shop.shoppingmall.service;

import com.shop.shoppingmall.dto.CartDetailDto;
import com.shop.shoppingmall.dto.CartItemDto;
import com.shop.shoppingmall.dto.CartOrderDto;
import com.shop.shoppingmall.dto.OrderDto;
import com.shop.shoppingmall.entity.Cart;
import com.shop.shoppingmall.entity.CartItem;
import com.shop.shoppingmall.entity.Item;
import com.shop.shoppingmall.entity.Member;
import com.shop.shoppingmall.repository.CartItemRepository;
import com.shop.shoppingmall.repository.CartRepository;
import com.shop.shoppingmall.repository.ItemRepository;
import com.shop.shoppingmall.repository.MemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 장바구니 관련 비즈니스 로직 처리 서비스
 * - 장바구니 담기
 * - 장바구니 목록 조회
 * - 수량 변경
 * - 삭제
 * - 장바구니에서 주문
 */
@Service
@Transactional
@RequiredArgsConstructor
public class CartService {

    private final ItemRepository itemRepository;
    private final MemberRepository memberRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderService orderService;

    /**
     * 장바구니에 상품 담기
     * @param cartItemDto 담을 상품 ID + 수량
     * @param email       현재 로그인한 회원 이메일
     * @return 장바구니 상품 ID
     *
     * [처리 로직]
     * 1. 장바구니가 없으면 새로 생성
     * 2. 이미 담긴 상품이면 수량만 추가
     * 3. 처음 담는 상품이면 CartItem 새로 생성
     */
    public Long addCart(CartItemDto cartItemDto, String email) {
        Item item = itemRepository.findById(cartItemDto.getItemId())
                .orElseThrow(EntityNotFoundException::new);
        Member member = memberRepository.findByEmail(email);

        // 1. 장바구니 조회 (없으면 생성)
        Cart cart = cartRepository.findByMemberId(member.getId());
        if (cart == null) {
            cart = Cart.createCart(member);
            cartRepository.save(cart);
        }

        // 2. 이미 담긴 상품인지 확인
        CartItem savedCartItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), item.getId());
        if (savedCartItem != null) {
            // 이미 있으면 수량만 추가
            savedCartItem.addCount(cartItemDto.getCount());
            return savedCartItem.getId();
        } else {
            // 처음 담는 상품이면 새로 생성
            CartItem cartItem = CartItem.createCartItem(cart, item, cartItemDto.getCount());
            cartItemRepository.save(cartItem);
            return cartItem.getId();
        }
    }

    /**
     * 장바구니 목록 조회
     * @param email 현재 로그인한 회원 이메일
     */
    @Transactional(readOnly = true)
    public List<CartDetailDto> getCartList(String email) {
        List<CartDetailDto> cartDetailDtoList = new ArrayList<>();
        Member member = memberRepository.findByEmail(email);
        Cart cart = cartRepository.findByMemberId(member.getId());

        // 장바구니가 없으면 빈 목록 반환
        if (cart == null) {
            return cartDetailDtoList;
        }

        cartDetailDtoList = cartItemRepository.findCartDetailDtoList(cart.getId());
        return cartDetailDtoList;
    }

    /**
     * 장바구니 수량 변경 전 본인 확인
     * 다른 사람의 장바구니를 수정하려는 시도 차단
     */
    @Transactional(readOnly = true)
    public boolean validateCartItem(Long cartItemId, String email) {
        Member curMember = memberRepository.findByEmail(email);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(EntityNotFoundException::new);
        Member savedMember = cartItem.getCart().getMember();
        return curMember.getEmail().equals(savedMember.getEmail());
    }

    /**
     * 장바구니 상품 수량 변경
     */
    public void updateCartItemCount(Long cartItemId, int count) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(EntityNotFoundException::new);
        cartItem.updateCount(count);
    }

    /**
     * 장바구니 상품 삭제
     */
    public void deleteCartItem(Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(EntityNotFoundException::new);
        cartItemRepository.delete(cartItem);
    }

    /**
     * 장바구니에서 선택한 상품들을 주문
     * @param cartOrderDtoList 주문할 장바구니 상품 목록
     * @param email            현재 로그인한 회원 이메일
     * @return 생성된 주문 ID
     */
    public Long orderCartItem(List<CartOrderDto> cartOrderDtoList, String email) {
        List<OrderDto> orderDtoList = new ArrayList<>();
        for (CartOrderDto cartOrderDto : cartOrderDtoList) {
            CartItem cartItem = cartItemRepository.findById(cartOrderDto.getCartItemId())
                    .orElseThrow(EntityNotFoundException::new);
            OrderDto orderDto = new OrderDto();
            orderDto.setItemId(cartItem.getItem().getId());
            orderDto.setCount(cartItem.getCount());
            orderDtoList.add(orderDto);
        }

        // OrderService의 복수 주문 메서드 호출
        Long orderId = orderService.orders(orderDtoList, email);

        // 주문 완료 후 장바구니에서 삭제
        for (CartOrderDto cartOrderDto : cartOrderDtoList) {
            CartItem cartItem = cartItemRepository.findById(cartOrderDto.getCartItemId())
                    .orElseThrow(EntityNotFoundException::new);
            cartItemRepository.delete(cartItem);
        }

        return orderId;
    }
}
