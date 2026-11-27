package com.shop.shoppingmall.controller;

import com.shop.shoppingmall.dto.CartDetailDto;
import com.shop.shoppingmall.dto.CartItemDto;
import com.shop.shoppingmall.dto.CartOrderDto;
import com.shop.shoppingmall.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * 장바구니 컨트롤러
 * 장바구니 담기/조회/수량변경/삭제/주문 처리
 *
 * [REST API 방식 사용]
 * 장바구니 담기/수정/삭제는 페이지 이동 없이 Ajax로 처리
 * → 반환 타입이 String(뷰명)이 아닌 ResponseEntity
 *
 * [Principal]
 * Spring Security가 제공하는 현재 로그인한 사용자 정보
 * principal.getName() → 로그인한 이메일 반환
 */
@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 장바구니 담기 (Ajax)
     * POST /cart
     * @param cartItemDto 담을 상품 ID + 수량
     * @param bindingResult 유효성 검사 결과
     * @param principal 현재 로그인한 사용자
     * @return ResponseEntity (성공: 200 OK, 실패: 400 Bad Request)
     */
    @PostMapping("/cart")
    public @ResponseBody ResponseEntity<?> order(
            @RequestBody @Valid CartItemDto cartItemDto,
            BindingResult bindingResult,
            Principal principal) {

        // 유효성 검사 실패 시 에러 메시지 반환
        if (bindingResult.hasErrors()) {
            StringBuilder sb = new StringBuilder();
            List<FieldError> fieldErrors = bindingResult.getFieldErrors();
            for (FieldError fieldError : fieldErrors) {
                sb.append(fieldError.getDefaultMessage());
            }
            return new ResponseEntity<>(sb.toString(), HttpStatus.BAD_REQUEST);
        }

        String email = principal.getName();
        Long cartItemId;
        try {
            cartItemId = cartService.addCart(cartItemDto, email);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(cartItemId, HttpStatus.OK);
    }

    /**
     * 장바구니 목록 화면
     * GET /cart
     */
    @GetMapping("/cart")
    public String orderHist(Principal principal, Model model) {
        List<CartDetailDto> cartDetailDtoList = cartService.getCartList(principal.getName());
        model.addAttribute("cartItems", cartDetailDtoList);
        return "cart/cart";
    }

    /**
     * 장바구니 수량 변경 (Ajax)
     * PATCH /cartItem/{cartItemId}
     */
    @PatchMapping("/cartItem/{cartItemId}")
    public @ResponseBody ResponseEntity<?> updateCartItem(
            @PathVariable Long cartItemId,
            int count,
            Principal principal) {

        // 본인 장바구니인지 확인
        if (!cartService.validateCartItem(cartItemId, principal.getName())) {
            return new ResponseEntity<>("수정 권한이 없습니다.", HttpStatus.FORBIDDEN);
        }
        cartService.updateCartItemCount(cartItemId, count);
        return new ResponseEntity<>(cartItemId, HttpStatus.OK);
    }

    /**
     * 장바구니 상품 삭제 (Ajax)
     * DELETE /cartItem/{cartItemId}
     */
    @DeleteMapping("/cartItem/{cartItemId}")
    public @ResponseBody ResponseEntity<?> deleteCartItem(
            @PathVariable Long cartItemId,
            Principal principal) {

        if (!cartService.validateCartItem(cartItemId, principal.getName())) {
            return new ResponseEntity<>("삭제 권한이 없습니다.", HttpStatus.FORBIDDEN);
        }
        cartService.deleteCartItem(cartItemId);
        return new ResponseEntity<>(cartItemId, HttpStatus.OK);
    }

    /**
     * 장바구니에서 주문 (Ajax)
     * POST /cart/orders
     */
    @PostMapping("/cart/orders")
    public @ResponseBody ResponseEntity<?> orderCartItem(
            @RequestBody CartOrderDto cartOrderDto,
            Principal principal) {

        List<CartOrderDto> cartOrderDtoList = cartOrderDto.getCartOrderDtoList();
        if (cartOrderDtoList == null || cartOrderDtoList.isEmpty()) {
            return new ResponseEntity<>("주문할 상품을 선택해주세요.", HttpStatus.BAD_REQUEST);
        }

        // 본인 장바구니인지 확인
        for (CartOrderDto dto : cartOrderDtoList) {
            if (!cartService.validateCartItem(dto.getCartItemId(), principal.getName())) {
                return new ResponseEntity<>("주문 권한이 없습니다.", HttpStatus.FORBIDDEN);
            }
        }

        Long orderId = cartService.orderCartItem(cartOrderDtoList, principal.getName());
        return new ResponseEntity<>(orderId, HttpStatus.OK);
    }
}
