package com.shop.shoppingmall.config;

import com.shop.shoppingmall.constant.ItemSellStatus;
import com.shop.shoppingmall.constant.Role;
import com.shop.shoppingmall.entity.Item;
import com.shop.shoppingmall.entity.ItemImg;
import com.shop.shoppingmall.entity.Member;
import com.shop.shoppingmall.repository.ItemImgRepository;
import com.shop.shoppingmall.repository.ItemRepository;
import com.shop.shoppingmall.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 앱 시작 시 샘플 데이터를 자동으로 넣어주는 클래스
 * 이미 데이터가 있으면 중복 삽입하지 않고, imgUrl만 보정한다
 */
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final ItemRepository itemRepository;
    private final ItemImgRepository itemImgRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 각 상품에 대응하는 picsum.photos 고정 이미지 URL (seed로 항상 같은 이미지)
    private static final String[] IMAGE_URLS = {
        "https://picsum.photos/seed/nike1/400/300",
        "https://picsum.photos/seed/adidas2/400/300",
        "https://picsum.photos/seed/vans3/400/300",
        "https://picsum.photos/seed/nb4/400/300",
        "https://picsum.photos/seed/conv5/400/300",
        "https://picsum.photos/seed/puma6/400/300",
        "https://picsum.photos/seed/reebok7/400/300",
        "https://picsum.photos/seed/salomon8/400/300",
    };

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void init() {
        // 관리자 계정 생성 (없을 때만)
        if (memberRepository.findByEmail("admin@shop.com") == null) {
            Member admin = new Member();
            admin.setName("관리자");
            admin.setEmail("admin@shop.com");
            admin.setPassword(passwordEncoder.encode("admin1234"));
            admin.setAddress("서울시 강남구");
            admin.setRole(Role.ADMIN);
            memberRepository.save(admin);
        }

        if (itemRepository.count() > 0) {
            // 이미 상품이 있는 경우 → imgUrl이 비어있는 항목만 보정
            fixEmptyImgUrls();
            return;
        }

        // 최초 실행 시 샘플 상품 8개 삽입
        String[][] items = {
            {"나이키 에어맥스 90",    "59000",  "50", "나이키의 클래식 에어맥스 90. 쿠셔닝과 스타일을 동시에!"},
            {"아디다스 울트라부스트", "89000",  "30", "에너지 반환 쿠셔닝으로 편안한 착용감을 제공하는 프리미엄 러닝화"},
            {"반스 올드스쿨",         "79000",  "40", "스케이트보드 문화에서 탄생한 클래식 캔버스 스니커즈"},
            {"뉴발란스 574",          "69000",  "25", "레트로 감성의 대명사. 데일리 스니커즈로 최고의 선택"},
            {"컨버스 척 테일러",      "55000",  "60", "100년이 넘는 역사를 자랑하는 올아메리칸 클래식 스니커즈"},
            {"푸마 RS-X",             "75000",  "35", "볼드한 디자인과 편안한 착용감을 갖춘 라이프스타일 슈즈"},
            {"리복 클래식 레더",      "65000",  "45", "1983년 처음 출시된 이후 꾸준한 사랑을 받아온 클래식 운동화"},
            {"살로몬 스피드크로스",   "139000", "20", "트레일 러닝을 위한 최강의 그립력과 안정성을 제공"},
        };

        for (int i = 0; i < items.length; i++) {
            Item item = new Item();
            item.setItemName(items[i][0]);
            item.setPrice(Integer.parseInt(items[i][1]));
            item.setStockNumber(Integer.parseInt(items[i][2]));
            item.setItemDetail(items[i][3]);
            item.setItemSellStatus(ItemSellStatus.SELL);
            itemRepository.save(item);

            ItemImg itemImg = new ItemImg();
            itemImg.setItem(item);
            itemImg.setRepImgYn("Y");
            itemImg.setImgName("");
            itemImg.setOriImgName("");
            itemImg.setImgUrl(IMAGE_URLS[i]);
            itemImgRepository.save(itemImg);
        }
    }

    /**
     * 기존 데이터에서 imgUrl이 비어있는 ItemImg를 찾아 순서대로 picsum URL을 채워준다
     */
    private void fixEmptyImgUrls() {
        List<ItemImg> allRepImgs = itemImgRepository.findAll()
            .stream()
            .filter(img -> "Y".equals(img.getRepImgYn()))
            .filter(img -> img.getImgUrl() == null || img.getImgUrl().isBlank())
            .toList();

        for (int i = 0; i < allRepImgs.size(); i++) {
            ItemImg img = allRepImgs.get(i);
            String url = IMAGE_URLS[i % IMAGE_URLS.length];
            img.setImgUrl(url);
            itemImgRepository.save(img);
        }
    }
}
