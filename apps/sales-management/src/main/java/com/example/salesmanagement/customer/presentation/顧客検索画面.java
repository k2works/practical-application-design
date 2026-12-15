package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.顧客の検索;
import com.example.salesmanagement.customer.domain.顧客の検索語;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** S-04 顧客検索。電話番号（全桁か下 4 桁）・会員番号・氏名の一部で、来店客を特定する（US-08）。 */
@Controller
@RequestMapping("/customers")
public class 顧客検索画面 {

    private final 顧客の検索 検索;

    public 顧客検索画面(顧客の検索 検索) {
        this.検索 = 検索;
    }

    @GetMapping
    public String 開く(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("q", q == null ? "" : q);
        if (q == null || q.isBlank()) {
            return "customer/index";
        }
        try {
            model.addAttribute("results", 検索.探す(new 顧客の検索語(q)).候補().stream().map(検索候補の表示::から).toList());
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
        }
        return "customer/index";
    }
}
