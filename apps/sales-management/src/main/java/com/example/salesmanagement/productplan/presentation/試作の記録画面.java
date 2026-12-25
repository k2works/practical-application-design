package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.商品企画の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 試作の記録（US-27）。職人が、試作できる企画（企画中・試作評価）に、結果のメモと原価の見込みを残す。記録は PRG。
 */
@Controller
@RequestMapping("/prototypes")
public class 試作の記録画面 {

    private static final String 画面 = "productplan/prototypes";
    private static final String エラー = "error";

    private final 商品企画の記録 記録;
    private final 商品企画の照会 照会;

    public 試作の記録画面(商品企画の記録 記録, 商品企画の照会 照会) {
        this.記録 = 記録;
        this.照会 = 照会;
    }

    @GetMapping
    public String 開く(Model model) {
        model.addAttribute("plans", 照会.一覧().企画().stream()
                .filter(企画 -> 企画.状態().進められる(企画の状態.試作評価)).toList());
        return 画面;
    }

    @PostMapping("/{number}")
    public String 記録する(@PathVariable("number") String 番号, @ModelAttribute 試作の入力 入力, Model model,
            RedirectAttributes 次の画面) {
        try {
            記録.試作を記録する(番号, 入力.memo(), 数にする(入力.cost()));
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
            return 開く(model);
        }
        次の画面.addFlashAttribute("message", "試作を記録しました");
        return "redirect:/prototypes";
    }

    /** 試作の入力（画面の名前のまま）。 */
    public record 試作の入力(String memo, String cost) {
    }

    private static long 数にする(String 入力) {
        if (入力 == null) {
            throw new 業務ルール違反("原価の見込みがありません");
        }
        try {
            return Long.parseLong(入力.strip());
        } catch (NumberFormatException 誤り) {
            throw new 業務ルール違反("原価の見込みは、数字で入れてください", 誤り);
        }
    }
}
