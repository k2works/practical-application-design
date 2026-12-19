package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.ギフトセットの照会;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-09 ギフトセットの一覧と登録（US-05）。
 */
@Controller
@RequestMapping("/gift-sets")
public class ギフトセット画面 {

    private static final String 登録の画面 = "product/gift-set-new";

    private final ギフトセットの照会 照会;
    private final ギフトセットの登録 登録;

    public ギフトセット画面(ギフトセットの照会 照会, ギフトセットの登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    public String 一覧(@RequestParam(required = false) String registered, Model model) {
        model.addAttribute("registered", registered);
        model.addAttribute("giftSets", 照会.一覧する());
        return "product/gift-sets";
    }

    @GetMapping("/new")
    public String 開く(Model model) {
        return 表示する(ギフトセットの入力.初期値(), model);
    }

    @PostMapping
    public String 登録する(
            @ModelAttribute("input") ギフトセットの入力 入力, Model model, RedirectAttributes 転送) {
        try {
            商品 ギフト = 登録.登録する(入力.内容());
            転送.addAttribute("registered", ギフト.商品コード().値());
            return "redirect:/gift-sets";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(入力, model);
        }
    }

    private String 表示する(ギフトセットの入力 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("candidates", 照会.構成商品の候補().商品());
        return 登録の画面;
    }
}
