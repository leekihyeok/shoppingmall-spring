package com.shop.shoppingmall.service;

import com.shop.shoppingmall.entity.ItemImg;
import com.shop.shoppingmall.repository.ItemImgRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 상품 이미지 관련 비즈니스 로직 처리 서비스
 * - 이미지 파일을 서버 디스크에 저장/삭제
 * - 이미지 정보를 DB에 저장/수정
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ItemImgService {

    /**
     * application.properties의 itemImgLocation 값 주입
     * 실제 파일 저장 경로: C:/shop/item
     */
    @Value("${itemImgLocation}")
    private String itemImgLocation;

    private final ItemImgRepository itemImgRepository;

    /**
     * 상품 이미지 저장
     * @param itemImg     이미지 엔티티 (item, repImgYn 세팅된 상태)
     * @param itemImgFile 업로드 파일
     */
    public void saveItemImg(ItemImg itemImg, MultipartFile itemImgFile) throws IOException {
        String oriImgName = itemImgFile.getOriginalFilename();
        String imgName = "";
        String imgUrl = "";

        if (!StringUtils.isEmpty(oriImgName)) {
            imgName = uploadFile(itemImgLocation, oriImgName, itemImgFile.getBytes());
            imgUrl = "/item/" + imgName;
        }

        itemImg.setOriImgName(oriImgName);
        itemImg.setImgName(imgName);
        itemImg.setImgUrl(imgUrl);
        itemImgRepository.save(itemImg);
    }

    /**
     * 상품 이미지 수정
     * 새 파일이 있으면 기존 파일 삭제 후 교체
     */
    public void updateItemImg(Long itemImgId, MultipartFile itemImgFile) throws IOException {
        if (!itemImgFile.isEmpty()) {
            ItemImg savedItemImg = itemImgRepository.findById(itemImgId)
                    .orElseThrow(EntityNotFoundException::new);

            if (!StringUtils.isEmpty(savedItemImg.getImgName())) {
                deleteFile(itemImgLocation + "/" + savedItemImg.getImgName());
            }

            String oriImgName = itemImgFile.getOriginalFilename();
            String imgName = uploadFile(itemImgLocation, oriImgName, itemImgFile.getBytes());
            String imgUrl = "/item/" + imgName;

            // @Transactional 덕분에 save() 없이 변경감지로 자동 UPDATE
            savedItemImg.setOriImgName(oriImgName);
            savedItemImg.setImgName(imgName);
            savedItemImg.setImgUrl(imgUrl);
        }
    }

    /**
     * 파일 디스크 저장 - UUID로 고유 파일명 생성
     */
    private String uploadFile(String uploadPath, String originalFileName, byte[] fileData) throws IOException {
        UUID uuid = UUID.randomUUID();
        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String savedFileName = uuid.toString() + extension;
        FileCopyUtils.copy(fileData, new File(uploadPath + "/" + savedFileName));
        return savedFileName;
    }

    /**
     * 파일 디스크 삭제
     */
    private void deleteFile(String filePath) {
        File deleteFile = new File(filePath);
        if (deleteFile.exists()) {
            deleteFile.delete();
        }
    }
}
