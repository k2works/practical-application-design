package com.example.accounting.master.presentation;

import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 勘定科目の画面（S-09）。
 */
@Controller
public class 勘定科目画面 {

    private final 勘定科目の登録 登録;

    public 勘定科目画面(勘定科目の登録 登録) {
        this.登録 = 登録;
    }

    @必要な操作(操作.勘定科目の照会)
    @GetMapping("/accounts")
    ModelAndView 表示する(Principal principal) {
        return 画面(勘定科目の入力.空の入力(), new 入力の誤り(), principal);
    }

    /** 誤りがあれば、入力を残したまま同じ画面に理由を示す。 */
    @必要な操作(操作.勘定科目の保守)
    @PostMapping("/accounts")
    ModelAndView 登録する(勘定科目の入力 入力, Principal principal, RedirectAttributes redirect) {
        入力の誤り 誤り = new 入力の誤り();
        Optional<勘定科目> 登録した科目 = new 勘定科目の読み取り(入力, 誤り).読み取る()
                .flatMap(科目 -> 誤り.読む("code", () -> 残す(科目, principal)));
        if (登録した科目.isEmpty()) {
            ModelAndView やり直し = 画面(入力, 誤り, principal);
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
        redirect.addFlashAttribute("message", "「%s」を登録しました。".formatted(登録した科目.get().名称().値()));
        return new ModelAndView("redirect:/accounts");
    }

    private 勘定科目 残す(勘定科目 科目, Principal principal) {
        登録.登録する(科目, new 操作者(principal.getName()));
        return 科目;
    }

    private ModelAndView 画面(勘定科目の入力 入力, 入力の誤り 誤り, Principal principal) {
        return new ModelAndView("master/accounts")
                .addObject("loginId", principal.getName())
                .addObject("form", 入力)
                .addObject("errors", 誤り.文())
                .addObject("elements", 取引要素区分.values())
                .addObject("costCategories", 費用区分.values())
                .addObject("accounts", 登録.一覧を見る().値().stream().map(勘定科目の表示::科目から作る).toList());
    }
}
