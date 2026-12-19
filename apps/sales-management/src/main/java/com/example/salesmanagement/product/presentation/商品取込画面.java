package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.商品の一括登録;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 商品を CSV で一括登録する画面（S-08、US-06）。
 */
@Controller
@RequestMapping("/products/import")
public class 商品取込画面 {

    private static final String 画面 = "product/import";

    private final 商品の一括登録 一括登録;

    public 商品取込画面(商品の一括登録 一括登録) {
        this.一括登録 = 一括登録;
    }

    @GetMapping
    public String 開く(@RequestParam(required = false) Integer registered, Model model) {
        model.addAttribute("registered", registered);
        model.addAttribute("header", 商品のCSV.見出し);
        return 画面;
    }

    @PostMapping
    public String 読み込む(
            @RequestParam(value = "file", required = false) MultipartFile ファイル,
            Model model,
            RedirectAttributes 転送) {
        try {
            転送.addAttribute("registered", 一括登録.登録する(商品のCSV.読む(ファイル)));
            return "redirect:/products/import";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 開く(null, model);
        }
    }
}
