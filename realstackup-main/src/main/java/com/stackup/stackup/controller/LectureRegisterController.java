package com.stackup.stackup.controller;

import com.stackup.stackup.domain.LectureForm;
import com.stackup.stackup.domain.Product;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.FileUploadService;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class LectureRegisterController {

    private final MainMapper mainMapper;
    private final FileUploadService fileUploadService;

    @GetMapping("/lectureregister")
    public String showLectureRegisterForm() {
        return "lectureregister";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "업로드 용량을 초과했습니다. 영상이나 이미지를 줄여주세요.");
        return "redirect:/lectureregister";
    }

    @PostMapping("/register")
    public String registerLecture(
            @RequestParam(required = false) String pdName,
            @RequestParam(required = false) String pdCat,
            @RequestParam(required = false) String pdPro,
            @RequestParam(required = false) String pdContent,
            @RequestParam(required = false) String pdPrice,
            @RequestParam("pdImg") MultipartFile pdImg,
            @RequestParam("pdVideo") MultipartFile pdVideo,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        System.out.println(">>> [DEBUG] registerLecture() 호출됨");

        LectureForm form = new LectureForm();
        form.setPdName(pdName);
        form.setPdCat(pdCat);
        form.setPdPro(pdPro);
        form.setPdContent(pdContent);
        form.setPdImg(pdImg);
        form.setPdVideo(pdVideo);

        if (pdName == null || pdName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000001"));
            redirectAttributes.addFlashAttribute("errorField", "pdName");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdPro == null || pdPro.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000003"));
            redirectAttributes.addFlashAttribute("errorField", "pdPro");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdCat == null || pdCat.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000002"));
            redirectAttributes.addFlashAttribute("errorField", "pdCat");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdPrice == null || pdPrice.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000005"));
            redirectAttributes.addFlashAttribute("errorField", "pdPrice");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        int price;
        try {
            price = Integer.parseInt(pdPrice.replaceAll("[^0-9]", ""));
            form.setPdPrice(price);
            if (price == 0) {
                redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000005")); // 새로운 코드
                redirectAttributes.addFlashAttribute("errorField", "pdPrice");
                redirectAttributes.addFlashAttribute("formData", form);
                return "redirect:/lectureregister";
            }
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000006"));
            redirectAttributes.addFlashAttribute("errorField", "pdPrice");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdContent == null || pdContent.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000004"));
            redirectAttributes.addFlashAttribute("errorField", "pdContent");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdImg == null || pdImg.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000008"));
            redirectAttributes.addFlashAttribute("errorField", "pdImg");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        if (pdVideo == null || pdVideo.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000009"));
            redirectAttributes.addFlashAttribute("errorField", "pdVideo");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        String imgPath;
        String videoPath;

        try {
            imgPath = fileUploadService.saveLectureImage(pdImg);
            videoPath = fileUploadService.saveLectureVideo(pdVideo);
        } catch (IOException e) {
            System.out.println(">>> [에러] 파일 저장 실패: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000007"));
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lectureregister";
        }

        Product product = new Product();
        product.setPdName(form.getPdName());
        product.setPdCat(form.getPdCat());
        product.setPdPro(form.getPdPro());
        product.setPdContent(form.getPdContent());
        product.setPdPrice(form.getPdPrice());
        product.setPdImg(imgPath);
        product.setPdVideo(videoPath);
        product.setPdStatus(1);

        System.out.println(">>> [DEBUG] DB 저장 시도: " + product);
        mainMapper.insertLecture(product);
        System.out.println(">>> [DEBUG] DB 저장 완료");

        return "redirect:/managelecture";
    }
}
