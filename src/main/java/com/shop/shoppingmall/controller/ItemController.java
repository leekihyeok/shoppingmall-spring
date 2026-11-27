package com.shop.shoppingmall.controller;

import com.shop.shoppingmall.dto.ItemFormDto;
import com.shop.shoppingmall.dto.ItemSearchDto;
import com.shop.shoppingmall.entity.Item;
import com.shop.shoppingmall.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

/**
 * 상품 관련 컨트롤러
 * - 관리자: 상품 등록/수정/목록 (/admin/item/...)
 * - 일반 사용자: 상품 상세 (/item/...)
 *
 * [접근 권한]
 * SecurityConfig에서 /admin/** 는 ADMIN 권한만 접근 가능하도록 설정됨
 */
@Controller
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    // ===================== 관리자 영역 =====================

    /**
     * 상품 등록 화면
     * GET /admin/item/new
     */
    @GetMapping("/admin/item/new")
    public String itemForm(Model model) {
        model.addAttribute("itemFormDto", new ItemFormDto());
        return "admin/itemForm";
    }

    /**
     * 상품 등록 처리
     * POST /admin/item/new
     *
     * @param itemFormDto   폼에서 입력한 상품 정보
     * @param bindingResult 유효성 검사 결과
     * @param itemImgFileList 업로드된 이미지 파일 목록 (최대 5개)
     *
     * [주의] @RequestParam List<MultipartFile> 로 여러 파일을 한 번에 받는다
     */
    @PostMapping("/admin/item/new")
    public String itemNew(@Valid ItemFormDto itemFormDto, BindingResult bindingResult,
                          Model model,
                          @RequestParam("itemImgFile") List<MultipartFile> itemImgFileList) {
        // 유효성 검사 실패
        if (bindingResult.hasErrors()) {
            return "admin/itemForm";
        }

        // 첫 번째 이미지(대표이미지)는 필수
        if (itemImgFileList.get(0).isEmpty() && itemFormDto.getId() == null) {
            model.addAttribute("errorMessage", "첫 번째 상품 이미지는 필수 입력값입니다.");
            return "admin/itemForm";
        }

        try {
            itemService.saveItem(itemFormDto, itemImgFileList);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "상품 등록 중 에러가 발생했습니다.");
            return "admin/itemForm";
        }

        return "redirect:/";
    }

    /**
     * 상품 수정 화면
     * GET /admin/item/{itemId}
     * → 기존 상품 정보와 이미지를 화면에 표시
     */
    @GetMapping("/admin/item/{itemId}")
    public String itemDtl(@PathVariable Long itemId, Model model) {
        try {
            ItemFormDto itemFormDto = itemService.getItemDtl(itemId);
            model.addAttribute("itemFormDto", itemFormDto);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "존재하지 않는 상품입니다.");
            model.addAttribute("itemFormDto", new ItemFormDto());
            return "admin/itemForm";
        }
        return "admin/itemForm";
    }

    /**
     * 상품 수정 처리
     * POST /admin/item/{itemId}
     */
    @PostMapping("/admin/item/{itemId}")
    public String itemUpdate(@Valid ItemFormDto itemFormDto, BindingResult bindingResult,
                             @RequestParam("itemImgFile") List<MultipartFile> itemImgFileList,
                             Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/itemForm";
        }

        if (itemImgFileList.get(0).isEmpty() && itemFormDto.getId() == null) {
            model.addAttribute("errorMessage", "첫 번째 상품 이미지는 필수 입력값입니다.");
            return "admin/itemForm";
        }

        try {
            itemService.updateItem(itemFormDto, itemImgFileList);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "상품 수정 중 에러가 발생했습니다.");
            return "admin/itemForm";
        }

        return "redirect:/";
    }

    /**
     * 관리자 상품 목록 (검색 + 페이징)
     * GET /admin/items?page=0&searchQuery=...
     *
     * @param itemSearchDto 검색 조건
     * @param page          현재 페이지 번호 (없으면 기본값 0)
     */
    @GetMapping("/admin/items")
    public String itemManage(ItemSearchDto itemSearchDto,
                             @RequestParam("page") Optional<Integer> page,
                             Model model) {
        // 한 페이지에 3개씩, 현재 페이지 번호
        Pageable pageable = PageRequest.of(page.orElse(0), 3);
        Page<Item> items = itemService.getAdminItemPage(itemSearchDto, pageable);

        model.addAttribute("items", items);
        model.addAttribute("itemSearchDto", itemSearchDto);
        model.addAttribute("maxPage", 5); // 화면에 표시할 최대 페이지 번호 개수
        return "admin/itemList";
    }

    // ===================== 사용자 영역 =====================

    /**
     * 상품 상세 화면 (일반 사용자)
     * GET /item/{itemId}
     */
    @GetMapping("/item/{itemId}")
    public String itemDtlUser(@PathVariable Long itemId, Model model) {
        ItemFormDto itemFormDto = itemService.getItemDtl(itemId);
        model.addAttribute("item", itemFormDto);
        return "item/itemDtl";
    }
}
