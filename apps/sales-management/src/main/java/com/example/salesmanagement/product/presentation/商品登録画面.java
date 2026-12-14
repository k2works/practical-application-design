package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import java.util.Arrays;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 商品登録の画面（S-08）。
 */
@Controller
@RequestMapping("/products")
public class 商品登録画面 {

    private static final String 画面 = "product/new";

    private final 商品の登録 登録;

    public 商品登録画面(商品の登録 登録) {
        this.登録 = 登録;
    }

    @GetMapping("/new")
    public String 開く(@RequestParam(required = false) String registered, Model model) {
        model.addAttribute("registered", registered);
        return 表示する(商品の入力.初期値(), model);
    }

    @PostMapping
    public String 登録する(
            @ModelAttribute("input") 商品の入力 入力, Model model, RedirectAttributes 転送) {
        try {
            商品 商品 = 登録.登録する(入力.内容(), 入力.単価());
            転送.addAttribute("registered", 商品.商品コード().値());
            return "redirect:/products/new";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(入力, model);
        }
    }

    /** 選べる販売単位と温度帯は、商品区分が決める。 */
    private String 表示する(商品の入力 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("saleUnits", Arrays.stream(販売単位.values()).filter(商品区分.加工品::扱える).toList());
        model.addAttribute("temperatureZones", Arrays.stream(温度帯.values()).filter(商品区分.加工品::扱える).toList());
        return 画面;
    }
}
