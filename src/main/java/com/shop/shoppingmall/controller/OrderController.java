package com.shop.shoppingmall.controller;

import com.shop.shoppingmall.dto.OrderDto;
import com.shop.shoppingmall.dto.OrderHistDto;
import com.shop.shoppingmall.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

/**
 * 주문 관련 컨트롤러
 * - 주문하기 (Ajax)
 * - 주문 내역 조회
 * - 주문 취소 (Ajax)
 */
@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 단건 주문 (Ajax)
     * POST /order
     * 상품 상세 페이지에서 "바로 주문" 버튼 클릭 시 호출
     *
     * @ResponseBody : 뷰를 반환하지 않고 JSON/문자열을 HTTP 응답 Body로 직접 반환
     */
    @PostMapping("/order")
    public @ResponseBody ResponseEntity<?> order(
            @RequestBody @Valid OrderDto orderDto,
            BindingResult bindingResult,
            Principal principal) {

        if (bindingResult.hasErrors()) {
            StringBuilder sb = new StringBuilder();
            List<FieldError> fieldErrors = bindingResult.getFieldErrors();
            for (FieldError fieldError : fieldErrors) {
                sb.append(fieldError.getDefaultMessage());
            }
            return new ResponseEntity<>(sb.toString(), HttpStatus.BAD_REQUEST);
        }

        String email = principal.getName();
        Long orderId;
        try {
            orderId = orderService.order(orderDto, email);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(orderId, HttpStatus.OK);
    }

    /**
     * 주문 내역 화면
     * GET /orders?page=0
     */
    @GetMapping("/orders")
    public String orderHist(@RequestParam("page") Optional<Integer> page,
                            Principal principal,
                            Model model) {
        // 한 페이지에 4개씩
        Pageable pageable = PageRequest.of(page.orElse(0), 4);
        Page<OrderHistDto> orders = orderService.getOrderList(principal.getName(), pageable);

        model.addAttribute("orders", orders);
        model.addAttribute("maxPage", 5);
        return "order/orderHist";
    }

    /**
     * 주문 취소 (Ajax)
     * POST /order/{orderId}/cancel
     */
    @PostMapping("/order/{orderId}/cancel")
    public @ResponseBody ResponseEntity<?> cancelOrder(
            @PathVariable Long orderId,
            Principal principal) {

        // 본인 주문인지 확인
        if (!orderService.validateOrder(orderId, principal.getName())) {
            return new ResponseEntity<>("취소 권한이 없습니다.", HttpStatus.FORBIDDEN);
        }

        orderService.cancelOrder(orderId);
        return new ResponseEntity<>(orderId, HttpStatus.OK);
    }
}
