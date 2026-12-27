package com.example.accounting.master.presentation;

import com.example.accounting.master.application.版のある取引先;
import com.example.accounting.master.application.取引先の変更;
import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.取引先の変更内容;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.登録番号;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.util.Optional;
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
 * 取引先の変更画面（S-12）。
 */
@Controller
public class 取引先の変更画面 {

    private static final String 一覧へ = "redirect:/partners";
    private static final String 誤りの属性 = "error";

    private static final String 知らせの属性 = "message";
    private static final String 利用者の属性 = "loginId";
    private final 取引先の変更 変更;

    public 取引先の変更画面(取引先の変更 変更) {
        this.変更 = 変更;
    }

    @必要な操作(操作.製品と取引先の保守)
    @GetMapping("/partners/{code}")
    ModelAndView 表示する(@PathVariable("code") String code, Principal principal) {
        版のある取引先 今 = 変更.読む(new 取引先コード(code));
        取引先 対象 = 今.相手();
        対象.変えられることを確かめる();
        return 画面(対象, new 取引先の変更の入力(
                対象.名称().値(), 対象.区分().名称(), 対象.番号().map(登録番号::値).orElse(""), 今.版()), "", principal);
    }

    @必要な操作(操作.製品と取引先の保守)
    @PostMapping("/partners/{code}")
    ModelAndView 更新する(
            @PathVariable("code") String code, 取引先の変更の入力 入力, Principal principal,
            RedirectAttributes redirect) {
        取引先コード 番号 = new 取引先コード(code);
        try {
            変更.変更する(番号, 内容(入力), 入力.version(), new 操作者(principal.getName()));
        } catch (更新の競合 e) {
            ModelAndView 今の画面 = 表示する(code, principal).addObject(誤りの属性, e.getMessage());
            return やり直し(今の画面, HttpStatus.CONFLICT);
        } catch (業務ルール違反 e) {
            return やり直し(画面(変更.読む(番号).相手(), 入力, e.getMessage(), principal),
                    HttpStatus.UNPROCESSABLE_CONTENT);
        }
        redirect.addFlashAttribute(知らせの属性, "%s を更新しました。".formatted(code));
        return new ModelAndView(一覧へ);
    }

    @必要な操作(操作.製品と取引先の保守)
    @GetMapping("/partners/{code}/deactivate")
    ModelAndView 無効にする前に確かめる(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal) {
        取引先 対象 = 変更.読む(new 取引先コード(code)).相手();
        // 無効のものは、確かめる画面を出さずに、理由を示して断る。
        対象.変えられることを確かめる();
        return new ModelAndView("master/partner-deactivate")
                .addObject(利用者の属性, principal.getName())
                .addObject("code", 対象.コード().値())
                .addObject("name", 対象.名称().値())
                .addObject("version", version);
    }

    @必要な操作(操作.製品と取引先の保守)
    @PostMapping("/partners/{code}/deactivate")
    String 無効にする(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal,
            RedirectAttributes redirect) {
        変更.無効にする(new 取引先コード(code), version, new 操作者(principal.getName()));
        redirect.addFlashAttribute(知らせの属性, "%s を無効にしました。".formatted(code));
        return 一覧へ;
    }

    @必要な操作(操作.製品と取引先の保守)
    @GetMapping("/partners/{code}/activate")
    ModelAndView 有効に戻す前に確かめる(@PathVariable("code") String code, Principal principal) {
        版のある取引先 今 = 変更.読む(new 取引先コード(code));
        今.相手().無効であることを確かめる();
        return new ModelAndView("master/partner-activate")
                .addObject(利用者の属性, principal.getName())
                .addObject("code", 今.相手().コード().値())
                .addObject("name", 今.相手().名称().値())
                .addObject("version", 今.版());
    }

    @必要な操作(操作.製品と取引先の保守)
    @PostMapping("/partners/{code}/activate")
    String 有効に戻す(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal,
            RedirectAttributes redirect) {
        変更.有効に戻す(new 取引先コード(code), version, new 操作者(principal.getName()));
        redirect.addFlashAttribute(知らせの属性, "%s を有効に戻しました。".formatted(code));
        return 一覧へ;
    }

    /** 開けないものや、無効にできない理由は、一覧の画面に示す。 */
    @ExceptionHandler(業務ルール違反.class)
    String 断る(業務ルール違反 違反, RedirectAttributes redirect) {
        redirect.addFlashAttribute(誤りの属性, 違反.getMessage());
        return 一覧へ;
    }

    private static ModelAndView やり直し(ModelAndView 画面, HttpStatus 状態) {
        画面.setStatus(状態);
        return 画面;
    }

    private static 取引先の変更内容 内容(取引先の変更の入力 入力) {
        return new 取引先の変更内容(
                new マスタ名(入力.name()),
                取引先区分.名称から(入力.kind()),
                Optional.of(入力.registration().strip()).filter(値 -> !値.isEmpty()).map(登録番号::new));
    }

    private ModelAndView 画面(取引先 対象, 取引先の変更の入力 入力, String 理由, Principal principal) {
        return new ModelAndView("master/partner")
                .addObject(利用者の属性, principal.getName())
                .addObject("code", 対象.コード().値())
                .addObject("kinds", 取引先区分.values())
                .addObject("form", 入力)
                .addObject(誤りの属性, Optional.of(理由).filter(文 -> !文.isEmpty()).orElse(null));
    }
}
