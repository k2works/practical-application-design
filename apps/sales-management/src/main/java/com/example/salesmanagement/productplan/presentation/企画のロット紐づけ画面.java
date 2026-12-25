package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.application.企画のロットの紐づけ;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 在庫のロットを企画へ紐づける（US-27、E4）。在庫照会（S-18）の行から入り、企画を選ぶ。紐づけは PRG。
 */
@Controller
@RequestMapping("/product-plans")
public class 企画のロット紐づけ画面 {

    private static final String 画面 = "productplan/lot-link";

    private final 企画のロットの紐づけ 紐づけ;
    private final 商品企画の照会 照会;

    public 企画のロット紐づけ画面(企画のロットの紐づけ 紐づけ, 商品企画の照会 照会) {
        this.紐づけ = 紐づけ;
        this.照会 = 照会;
    }

    @GetMapping("/lot-link")
    public String 開く(@RequestParam("product") String 商品, @RequestParam("lot") String ロット, Model model) {
        model.addAttribute("input", new ロットの指定(商品, ロット));
        model.addAttribute("plans", 照会.一覧().企画().stream()
                .filter(企画 -> 企画.状態() != 企画の状態.見送り).toList());
        return 画面;
    }

    @PostMapping("/{number}/lots")
    public String 紐づける(@PathVariable("number") String 番号, @ModelAttribute("input") ロットの指定 指定, Model model,
            RedirectAttributes 次の画面) {
        try {
            紐づけ.紐づける(番号, 指定.product(), 指定.lot());
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 開く(指定.product(), 指定.lot(), model);
        }
        次の画面.addFlashAttribute("message", "ロットを紐づけました");
        return "redirect:/product-plans/" + 番号;
    }

    /** 紐づけるロットの指定（画面の名前のまま）。 */
    public record ロットの指定(String product, String lot) {
    }
}
