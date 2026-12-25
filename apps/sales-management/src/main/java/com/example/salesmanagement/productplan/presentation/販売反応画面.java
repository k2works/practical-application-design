package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.企画の判断の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.application.販売反応の照会;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-22 販売反応（一覧と詳細、判断の記録）（US-29）。商品にした企画の、販路別の販売、週ごとの推移、提案への反応を見て、
 * 継続・改良・終了の判断を残す。判断は PRG。誤りは、メッセージと入力を残して、同じ画面に戻す。
 */
@Controller
@RequestMapping("/sales-responses")
public class 販売反応画面 {

    private static final String 一覧の画面 = "productplan/sales-responses";
    private static final String 詳細の画面 = "productplan/sales-response-detail";
    private static final String 詳細へ = "redirect:/sales-responses/";

    private final 商品企画の照会 企画照会;
    private final 販売反応の照会 反応照会;
    private final 企画の判断の記録 判断記録;

    public 販売反応画面(商品企画の照会 企画照会, 販売反応の照会 反応照会, 企画の判断の記録 判断記録) {
        this.企画照会 = 企画照会;
        this.反応照会 = 反応照会;
        this.判断記録 = 判断記録;
    }

    @GetMapping
    public String 一覧(Model model) {
        model.addAttribute("plans", 商品にした企画());
        return 一覧の画面;
    }

    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号, Model model) {
        return 企画照会.探す(番号).filter(販売反応画面::商品にした).map(企画 -> 載せる(model, 企画))
                .orElseGet(() -> 見つからない(番号, model));
    }

    @PostMapping("/{number}/decision")
    public String 判断する(@PathVariable("number") String 番号, @ModelAttribute("input") 判断の入力 入力, Model model,
            RedirectAttributes 次の画面) {
        try {
            判断記録.記録する(番号, 入力.verdict(), 入力.reason());
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 詳細(番号, model);
        }
        次の画面.addFlashAttribute("message", "判断を記録しました");
        return 詳細へ + 番号;
    }

    private List<商品企画> 商品にした企画() {
        return 企画照会.一覧().企画().stream().filter(販売反応画面::商品にした).toList();
    }

    private static boolean 商品にした(商品企画 企画) {
        return 企画.状態() == 企画の状態.商品登録済 || 企画.状態() == 企画の状態.販売中;
    }

    private String 載せる(Model model, 商品企画 企画) {
        String 番号 = 企画.番号().値();
        model.addAttribute("plan", 企画);
        model.addAttribute("product", 企画照会.商品(番号).map(商品コード::値).orElse(""));
        model.addAttribute("salesStart", 企画照会.販売開始日(番号).map(LocalDate::toString).orElse(""));
        model.addAttribute("response", 反応照会.照会(番号).orElseThrow());
        model.addAttribute("decisions", 判断記録.履歴(番号));
        model.addAttribute("verdicts", 判断の区分.values());
        if (!model.containsAttribute("input")) {
            model.addAttribute("input", new 判断の入力(判断の区分.継続.name(), ""));
        }
        return 詳細の画面;
    }

    private String 見つからない(String 番号, Model model) {
        model.addAttribute("error", "商品にした企画 " + 番号 + " がありません");
        return 一覧(model);
    }

    /** 画面に戻すための、判断の入力。 */
    public record 判断の入力(String verdict, String reason) {
    }
}
