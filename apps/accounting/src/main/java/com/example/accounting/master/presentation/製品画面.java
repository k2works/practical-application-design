package com.example.accounting.master.presentation;

import com.example.accounting.master.application.製品の登録;
import com.example.accounting.master.domain.新しい製品;
import com.example.accounting.master.domain.税区分;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品系列;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 製品の画面（S-11）。
 */
@Controller
public class 製品画面 {

    private final 製品の登録 登録;

    public 製品画面(製品の登録 登録) {
        this.登録 = 登録;
    }

    @必要な操作(操作.製品と取引先の照会)
    @GetMapping("/products")
    ModelAndView 表示する(Principal principal) {
        return 画面(製品の入力.空の入力(), new 入力の誤り(), principal);
    }

    /** 誤りがあれば、入力を残したまま同じ画面に理由を示す。 */
    @必要な操作(操作.製品と取引先の保守)
    @PostMapping("/products")
    ModelAndView 登録する(製品の入力 入力, Principal principal, RedirectAttributes redirect) {
        入力の誤り 誤り = new 入力の誤り();
        Optional<新しい製品> 登録した製品 = new 製品の読み取り(入力, 誤り).読み取る()
                .flatMap(内容 -> 誤り.読む("code", () -> 残す(内容, principal)));
        if (登録した製品.isEmpty()) {
            ModelAndView やり直し = 画面(入力, 誤り, principal);
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
        redirect.addFlashAttribute("message", "「%s」を登録しました。".formatted(登録した製品.get().名称().値()));
        return new ModelAndView("redirect:/products");
    }

    private 新しい製品 残す(新しい製品 内容, Principal principal) {
        登録.登録する(内容, new 操作者(principal.getName()));
        return 内容;
    }

    private ModelAndView 画面(製品の入力 入力, 入力の誤り 誤り, Principal principal) {
        List<製品系列> 系列 = 登録.製品系列の一覧を見る().値();
        List<税区分> 税区分の選択肢 = 登録.税区分の一覧を見る().値();
        return new ModelAndView("master/products")
                .addObject("loginId", principal.getName())
                .addObject("form", 入力)
                .addObject("errors", 誤り.文())
                .addObject("lines", 系列)
                .addObject("taxes", 税区分の選択肢)
                .addObject("products", 一覧の行(系列, 税区分の選択肢));
    }

    private List<製品の表示> 一覧の行(List<製品系列> 系列, List<税区分> 税区分の選択肢) {
        Map<製品系列コード, String> 系列の名称 = 系列.stream()
                .collect(Collectors.toMap(製品系列::コード, 一つ -> 一つ.名称().値()));
        Map<税区分コード, String> 税区分の名称 = 税区分の選択肢.stream()
                .collect(Collectors.toMap(税区分::コード, 税区分::名称));
        return 登録.製品の一覧を見る().値().stream()
                .map(一つ -> 行(一つ, 系列の名称, 税区分の名称))
                .toList();
    }

    private static 製品の表示 行(製品 製品, Map<製品系列コード, String> 系列の名称, Map<税区分コード, String> 税区分の名称) {
        return new 製品の表示(
                製品.コード().値(),
                製品.名称().値(),
                系列の名称.get(製品.系列()),
                製品.既定の税区分().map(コード -> 税区分の名称.getOrDefault(コード, コード.値())).orElse("-"),
                製品.有効());
    }
}
