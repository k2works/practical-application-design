package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.application.顧客の閲覧の記録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.重複の候補がある;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.stream.StreamSupport;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-05 顧客登録。氏名と電話番号（または会員番号）だけで登録できる。同じ電話番号の顧客がいれば、
 * 登録せずに候補を示し、同一人物なら選び、別人なら会員番号で続ける（US-07）。
 */
@Controller
@RequestMapping("/customers")
public class 顧客登録画面 {

    private static final String 画面 = "customer/new";

    private final 顧客の登録 登録;
    private final 顧客の閲覧の記録 閲覧;

    public 顧客登録画面(顧客の登録 登録, 顧客の閲覧の記録 閲覧) {
        this.登録 = 登録;
        this.閲覧 = 閲覧;
    }

    @GetMapping("/new")
    public String 開く(@RequestParam(required = false) String registered, Model model) {
        model.addAttribute("registered", registered);
        model.addAttribute("input", 顧客登録の入力.空());
        return 画面;
    }

    @PostMapping
    public String 登録する(@ModelAttribute("input") 顧客登録の入力 入力, Model model, RedirectAttributes 転送) {
        try {
            顧客 登録した顧客 = 登録.登録する(new 顧客名(入力.name()), 識別(入力), 案内可否.から(入力.guidance()));
            転送.addAttribute("registered", 登録した顧客.顧客番号().値());
            return "redirect:/customers/new";
        } catch (重複の候補がある 重複) {
            閲覧.候補として表示した(重複.候補());
            model.addAttribute("candidates",
                    StreamSupport.stream(重複.候補().spliterator(), false).map(候補の表示::から).toList());
            model.addAttribute("error", 重複.getMessage());
            return 画面;
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 画面;
        }
    }

    private static 顧客識別 識別(顧客登録の入力 入力) {
        return new 顧客識別(
                入力.phone().isBlank() ? null : new 電話番号(入力.phone()),
                入力.memberNumber().isBlank() ? null : new 会員番号(入力.memberNumber()));
    }
}
