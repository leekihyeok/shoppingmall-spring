package com.shop.shoppingmall.controller;

import com.shop.shoppingmall.dto.ItemSearchDto;
import com.shop.shoppingmall.dto.MainItemDto;
import com.shop.shoppingmall.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * 메인 화면 컨트롤러
 * 판매중인 상품 목록을 페이징해서 보여준다
 */
@Controller
@RequiredArgsConstructor
public class MainController {

    private final ItemService itemService;

    /**
     * 메인 페이지
     * GET /?page=0&searchQuery=키워드
     *
     * @param itemSearchDto 검색 조건 (키워드)
     * @param page          현재 페이지 번호 (없으면 0)
     */
    @GetMapping("/")
    public String main(ItemSearchDto itemSearchDto,
                       @RequestParam("page") Optional<Integer> page,
                       Model model) {
        // 한 페이지에 6개씩 상품 표시
        Pageable pageable = PageRequest.of(page.orElse(0), 6);
        Page<MainItemDto> items = itemService.getMainItemPage(itemSearchDto, pageable);

        model.addAttribute("items", items);
        model.addAttribute("itemSearchDto", itemSearchDto);
        model.addAttribute("maxPage", 5);
        return "main";
    }
}
