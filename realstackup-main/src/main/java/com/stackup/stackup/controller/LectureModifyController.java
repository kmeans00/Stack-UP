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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequiredArgsConstructor
public class LectureModifyController {

    private final MainMapper mainMapper;
    private final FileUploadService fileUploadService;

    @GetMapping("/lecturemodify")
    public String showModifyPage() {
        return "lecturemodify";
    }

    @GetMapping("/lecture/edit/{pdNum}")
    public String showLectureEditForm(@PathVariable int pdNum, RedirectAttributes redirectAttributes) {
        Product product = mainMapper.findLectureByPdNum(pdNum);
        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "해당 강의를 찾을 수 없습니다.");
            return "redirect:/managelecture";
        }

        LectureForm form = new LectureForm();
        form.setPdNum(product.getPdNum());
        form.setPdName(product.getPdName());
        form.setPdCat(product.getPdCat());
        form.setPdPro(product.getPdPro());
        form.setPdContent(product.getPdContent());
        form.setPdPrice(product.getPdPrice());

        redirectAttributes.addFlashAttribute("formData", form);
        redirectAttributes.addFlashAttribute("existingImg", product.getPdImg());
        redirectAttributes.addFlashAttribute("existingVideo", product.getPdVideo());

        return "redirect:/lecturemodify";
    }

    @PostMapping("/lecture/update/{pdNum}")
    public String updateLecture(
            @PathVariable int pdNum,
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
        System.out.println(">>> [DEBUG] updateLecture() 호출됨");

        LectureForm form = new LectureForm();
        form.setPdNum(pdNum);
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
            return "redirect:/lecturemodify";
        }

        if (pdPro == null || pdPro.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000003"));
            redirectAttributes.addFlashAttribute("errorField", "pdPro");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lecturemodify";
        }

        if (pdCat == null || pdCat.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000002"));
            redirectAttributes.addFlashAttribute("errorField", "pdCat");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lecturemodify";
        }

        if (pdPrice == null || pdPrice.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000005"));
            redirectAttributes.addFlashAttribute("errorField", "pdPrice");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lecturemodify";
        }

        int price;
        try {
            price = Integer.parseInt(pdPrice.replaceAll("[^0-9]", ""));
            form.setPdPrice(price);
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000006"));
            redirectAttributes.addFlashAttribute("errorField", "pdPrice");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lecturemodify";
        }

        String imgPath;
        String videoPath;

        try {
            Product existing = mainMapper.findLectureByPdNum(pdNum);

            imgPath = (pdImg != null && !pdImg.isEmpty()) ?
                    fileUploadService.saveLectureImage(pdImg) : existing.getPdImg();

            videoPath = (pdVideo != null && !pdVideo.isEmpty()) ?
                    fileUploadService.saveLectureVideo(pdVideo) : existing.getPdVideo();

        } catch (IOException e) {
            System.out.println(">>> [에러] 파일 저장 실패: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000007"));
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/lecturemodify";
        }

        Product product = new Product();
        product.setPdNum(pdNum);
        product.setPdName(form.getPdName());
        product.setPdCat(form.getPdCat());
        product.setPdPro(form.getPdPro());
        product.setPdContent(form.getPdContent());
        product.setPdPrice(form.getPdPrice());
        product.setPdImg(imgPath);
        product.setPdVideo(videoPath);

        System.out.println(">>> [DEBUG] DB 수정 시도: " + product);
        mainMapper.updateLecture(product);
        System.out.println(">>> [DEBUG] DB 수정 완료");

        return "redirect:/managelecture";
    }
}
