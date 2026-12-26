package com.example.accounting.security.presentation;

import com.example.accounting.security.application.利用者の管理;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.初期パスワード;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.役割;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 利用者と権限の画面（S-14）。
 */
@Controller
public class 利用者の画面 {

    private static final String 一覧へ = "redirect:/users";

    private final 利用者の管理 管理;

    public 利用者の画面(利用者の管理 管理) {
        this.管理 = 管理;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users")
    ModelAndView 表示する(Principal principal) {
        return 画面(利用者の入力.空の入力(), "", principal);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users")
    ModelAndView 登録する(利用者の入力 入力, Principal principal, RedirectAttributes redirect) {
        try {
            利用者の情報 情報 = 入力.利用者の情報();
            渡す(redirect, 情報.ログインID(), 管理.登録する(情報, 操作する人(principal)));
        } catch (業務ルール違反 e) {
            ModelAndView やり直し = 画面(入力, e.getMessage(), principal);
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
        return new ModelAndView(一覧へ);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/password")
    String 仮のパスワードを作り直す(
            @PathVariable("loginId") String loginId, Principal principal, RedirectAttributes redirect) {
        ログインID 対象 = new ログインID(loginId);
        渡す(redirect, 対象, 管理.仮のパスワードを作り直す(対象, 操作する人(principal)));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/role")
    String 役割を変える(
            @PathVariable("loginId") String loginId, @RequestParam("role") String role, Principal principal,
            RedirectAttributes redirect) {
        管理.役割を変える(new ログインID(loginId), 利用者の入力.役割を読む(role), 操作する人(principal));
        redirect.addFlashAttribute("message", "%s の役割を変更しました。".formatted(loginId));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/deactivate")
    ModelAndView 無効にする前に確かめる(@PathVariable("loginId") String loginId, Principal principal) {
        return new ModelAndView("security/deactivate")
                .addObject("loginId", principal.getName())
                .addObject("target", loginId);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/deactivate")
    String 無効にする(
            @PathVariable("loginId") String loginId, Principal principal, RedirectAttributes redirect) {
        管理.無効にする(new ログインID(loginId), 操作する人(principal));
        redirect.addFlashAttribute("message", "%s を無効にしました。".formatted(loginId));
        return 一覧へ;
    }

    /** 最後の責任者のように、断る理由は一覧の画面に示す。 */
    @ExceptionHandler(業務ルール違反.class)
    String 断る(業務ルール違反 違反, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", 違反.getMessage());
        return 一覧へ;
    }

    private static void 渡す(RedirectAttributes redirect, ログインID 対象, 初期パスワード 仮) {
        redirect.addFlashAttribute("target", 対象.値());
        redirect.addFlashAttribute("temporary", 仮.値());
    }

    private static 操作者 操作する人(Principal principal) {
        return new 操作者(principal.getName());
    }

    private ModelAndView 画面(利用者の入力 入力, String 理由, Principal principal) {
        return new ModelAndView("security/users")
                .addObject("loginId", principal.getName())
                .addObject("form", 入力)
                .addObject("formError", 理由)
                .addObject("roles", 役割.values())
                .addObject("users", 管理.一覧を見る().値().stream().map(利用者の表示::利用者から作る).toList());
    }
}
