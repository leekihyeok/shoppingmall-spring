package com.shop.shoppingmall.service;

import com.shop.shoppingmall.dto.OrderDto;
import com.shop.shoppingmall.dto.OrderHistDto;
import com.shop.shoppingmall.dto.OrderItemDto;
import com.shop.shoppingmall.entity.*;
import com.shop.shoppingmall.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 주문 관련 비즈니스 로직 처리 서비스
 * - 단건 주문
 * - 복수 주문 (장바구니에서)
 * - 주문 내역 조회
 * - 주문 취소
 */
@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final ItemRepository itemRepository;
    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;
    private final ItemImgRepository itemImgRepository;

    /**
     * 단건 주문 (상품 상세 페이지에서 바로 주문)
     * @param orderDto 주문할 상품 ID + 수량
     * @param email    현재 로그인한 회원 이메일
     * @return 생성된 주문 ID
     */
    public Long order(OrderDto orderDto, String email) {
        Item item = itemRepository.findById(orderDto.getItemId())
                .orElseThrow(EntityNotFoundException::new);
        Member member = memberRepository.findByEmail(email);

        List<OrderItem> orderItemList = new ArrayList<>();
        // OrderItem 생성 시 내부에서 재고 감소 처리됨
        OrderItem orderItem = OrderItem.createOrderItem(item, orderDto.getCount());
        orderItemList.add(orderItem);

        // Order 생성 (주문일시, 상태 자동 세팅)
        Order order = Order.createOrder(member, orderItemList);
        orderRepository.save(order);

        return order.getId();
    }

    /**
     * 복수 주문 (장바구니에서 여러 상품 한 번에 주문)
     * @param orderDtoList 주문할 상품 목록
     * @param email        현재 로그인한 회원 이메일
     * @return 생성된 주문 ID
     */
    public Long orders(List<OrderDto> orderDtoList, String email) {
        Member member = memberRepository.findByEmail(email);
        List<OrderItem> orderItemList = new ArrayList<>();

        for (OrderDto orderDto : orderDtoList) {
            Item item = itemRepository.findById(orderDto.getItemId())
                    .orElseThrow(EntityNotFoundException::new);
            OrderItem orderItem = OrderItem.createOrderItem(item, orderDto.getCount());
            orderItemList.add(orderItem);
        }

        Order order = Order.createOrder(member, orderItemList);
        orderRepository.save(order);
        return order.getId();
    }

    /**
     * 주문 내역 조회 (페이징)
     * @param email    현재 로그인한 회원 이메일
     * @param pageable 페이징 정보
     * @return 주문 내역 페이지
     *
     * [처리 순서]
     * 1. 주문 목록 조회
     * 2. 각 주문의 상품 목록과 대표 이미지를 DTO에 담기
     * 3. Page 객체로 변환해서 반환
     */
    @Transactional(readOnly = true)
    public Page<OrderHistDto> getOrderList(String email, Pageable pageable) {
        List<Order> orders = orderRepository.findOrders(email, pageable);
        Long totalCount = orderRepository.countOrder(email);

        List<OrderHistDto> orderHistDtos = new ArrayList<>();
        for (Order order : orders) {
            OrderHistDto orderHistDto = new OrderHistDto(order);
            List<OrderItem> orderItems = order.getOrderItems();
            for (OrderItem orderItem : orderItems) {
                // 대표 이미지 조회
                ItemImg itemImg = itemImgRepository.findByItemIdAndRepImgYn(
                        orderItem.getItem().getId(), "Y");
                String imgUrl = itemImg != null ? itemImg.getImgUrl() : "";
                OrderItemDto orderItemDto = new OrderItemDto(orderItem, imgUrl);
                orderHistDto.addOrderItemDto(orderItemDto);
            }
            orderHistDtos.add(orderHistDto);
        }

        // List를 Page로 변환
        return new PageImpl<>(orderHistDtos, pageable, totalCount);
    }

    /**
     * 주문 취소 전 본인 확인
     * 다른 사람의 주문을 취소하려는 시도 차단
     */
    @Transactional(readOnly = true)
    public boolean validateOrder(Long orderId, String email) {
        Member curMember = memberRepository.findByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(EntityNotFoundException::new);
        Member savedMember = order.getMember();
        return curMember.getEmail().equals(savedMember.getEmail());
    }

    /**
     * 주문 취소
     * Order 엔티티의 cancelOrder() 호출 → 상태 변경 + 재고 복구
     */
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(EntityNotFoundException::new);
        order.cancelOrder();
    }
}
