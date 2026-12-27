package com.example.accounting.master.presentation;

import com.example.accounting.master.application.取引先の登録;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先区分;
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
 * 取引先の画面（S-12）。
 */
@Controller
public class 取引先画面 {

    private final 取引先の登録 登録;

    public 取引先画面(取引先の登録 登録) {
        this.登録 = 登録;
    }

    @必要な操作(操作.製品と取引先の照会)
    @GetMapping("/partners")
    ModelAndView 表示する(Principal principal) {
        return 画面(取引先の入力.空の入力(), new 入力の誤り(), principal);
    }

    /** 誤りがあれば、入力を残したまま同じ画面に理由を示す。 */
    @必要な操作(操作.製品と取引先の保守)
    @PostMapping("/partners")
    ModelAndView 登録する(取引先の入力 入力, Principal principal, RedirectAttributes redirect) {
        入力の誤り 誤り = new 入力の誤り();
        Optional<取引先> 登録した相手 = new 取引先の読み取り(入力, 誤り).読み取る()
                .flatMap(相手 -> 誤り.読む("code", () -> 残す(相手, principal)));
        if (登録した相手.isEmpty()) {
            ModelAndView やり直し = 画面(入力, 誤り, principal);
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
        redirect.addFlashAttribute("message", "「%s」を登録しました。".formatted(登録した相手.get().名称().値()));
        return new ModelAndView("redirect:/partners");
    }

    private 取引先 残す(取引先 相手, Principal principal) {
        登録.登録する(相手, new 操作者(principal.getName()));
        return 相手;
    }

    private ModelAndView 画面(取引先の入力 入力, 入力の誤り 誤り, Principal principal) {
        return new ModelAndView("master/partners")
                .addObject("loginId", principal.getName())
                .addObject("form", 入力)
                .addObject("errors", 誤り.文())
                .addObject("kinds", 取引先区分.values())
                .addObject("partners", 登録.一覧を見る().値().stream().map(取引先の表示::取引先から作る).toList());
    }
}
