package com.example.accounting.master.presentation;

import com.example.accounting.master.application.勘定科目の変更;
import com.example.accounting.master.application.版のある勘定科目;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.科目の変更内容;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.util.Optional;
import java.util.stream.Stream;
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
 * 勘定科目の変更画面（S-09）。
 */
@Controller
public class 勘定科目の変更画面 {

    private static final String 一覧へ = "redirect:/accounts";
    private static final String 誤りの属性 = "error";
    private static final String 知らせの属性 = "message";
    private static final String 利用者の属性 = "loginId";
    private static final String 科目の属性 = "account";

    private final 勘定科目の変更 変更;

    public 勘定科目の変更画面(勘定科目の変更 変更) {
        this.変更 = 変更;
    }

    @必要な操作(操作.勘定科目の保守)
    @GetMapping("/accounts/{code}")
    ModelAndView 表示する(@PathVariable("code") String code, Principal principal) {
        版のある勘定科目 今 = 変更.読む(new 勘定科目コード(code));
        勘定科目 科目 = 今.科目();
        return 画面(科目, new 勘定科目の変更の入力(
                科目.名称().値(), 科目.分類().費用の区分().map(費用区分::name).orElse(""),
                String.valueOf(科目.表示順().値()), 科目.取引先必須() ? "true" : "", 今.版()), "", principal);
    }

    @必要な操作(操作.勘定科目の保守)
    @PostMapping("/accounts/{code}")
    ModelAndView 更新する(
            @PathVariable("code") String code, 勘定科目の変更の入力 入力, Principal principal,
            RedirectAttributes redirect) {
        勘定科目コード 番号 = new 勘定科目コード(code);
        try {
            変更.変更する(番号, 内容(入力), 入力.version(), new 操作者(principal.getName()));
        } catch (更新の競合 e) {
            ModelAndView 今の画面 = 表示する(code, principal).addObject(誤りの属性, e.getMessage());
            return やり直し(今の画面, HttpStatus.CONFLICT);
        } catch (業務ルール違反 e) {
            return やり直し(画面(番号, 入力, e, principal), HttpStatus.UNPROCESSABLE_CONTENT);
        }
        redirect.addFlashAttribute(知らせの属性, "%s を更新しました。".formatted(code));
        return new ModelAndView(一覧へ);
    }

    @必要な操作(操作.勘定科目の保守)
    @GetMapping("/accounts/{code}/deactivate")
    ModelAndView 無効にする前に確かめる(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal) {
        勘定科目 科目 = 変更.読む(new 勘定科目コード(code)).科目();
        // 見出しや無効の科目は、確かめる画面を出さずに、理由を示して断る。
        科目.変えられることを確かめる();
        return new ModelAndView("master/deactivate")
                .addObject(利用者の属性, principal.getName())
                .addObject(科目の属性, 勘定科目の表示.科目から作る(科目))
                .addObject("version", version);
    }

    @必要な操作(操作.勘定科目の保守)
    @PostMapping("/accounts/{code}/deactivate")
    String 無効にする(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal,
            RedirectAttributes redirect) {
        変更.無効にする(new 勘定科目コード(code), version, new 操作者(principal.getName()));
        redirect.addFlashAttribute(知らせの属性, "%s を無効にしました。".formatted(code));
        return 一覧へ;
    }

    @必要な操作(操作.勘定科目の保守)
    @GetMapping("/accounts/{code}/activate")
    ModelAndView 有効に戻す前に確かめる(@PathVariable("code") String code, Principal principal) {
        版のある勘定科目 今 = 変更.読む(new 勘定科目コード(code));
        今.科目().無効であることを確かめる();
        return new ModelAndView("master/activate")
                .addObject(利用者の属性, principal.getName())
                .addObject(科目の属性, 勘定科目の表示.科目から作る(今.科目()))
                .addObject("version", 今.版());
    }

    @必要な操作(操作.勘定科目の保守)
    @PostMapping("/accounts/{code}/activate")
    String 有効に戻す(
            @PathVariable("code") String code, @RequestParam("version") int version, Principal principal,
            RedirectAttributes redirect) {
        変更.有効に戻す(new 勘定科目コード(code), version, new 操作者(principal.getName()));
        redirect.addFlashAttribute(知らせの属性, "%s を有効に戻しました。".formatted(code));
        return 一覧へ;
    }

    /** 開けない科目や、無効にできない理由は、一覧の画面に示す。 */
    @ExceptionHandler(業務ルール違反.class)
    String 断る(業務ルール違反 違反, RedirectAttributes redirect) {
        redirect.addFlashAttribute(誤りの属性, 違反.getMessage());
        return 一覧へ;
    }

    private ModelAndView 画面(勘定科目コード 番号, 勘定科目の変更の入力 入力, 業務ルール違反 理由, Principal principal) {
        return 画面(変更.読む(番号).科目(), 入力, 理由.getMessage(), principal);
    }

    private static ModelAndView やり直し(ModelAndView 画面, HttpStatus 状態) {
        画面.setStatus(状態);
        return 画面;
    }

    private static 科目の変更内容 内容(勘定科目の変更の入力 入力) {
        return new 科目の変更内容(
                new 勘定科目名(入力.name()),
                Stream.of(費用区分.values()).filter(区分 -> 区分.name().equals(入力.costCategory())).findFirst(),
                new 表示順(数にする(入力.displayOrder())),
                !入力.partnerRequired().isEmpty());
    }

    private static int 数にする(String 文字) {
        try {
            return Integer.parseInt(文字.strip());
        } catch (NumberFormatException e) {
            throw new 業務ルール違反("表示順は 1 以上の整数で入力してください。", e);
        }
    }

    private static ModelAndView 画面(
            勘定科目 科目, 勘定科目の変更の入力 入力, String 理由, Principal principal) {
        return new ModelAndView("master/account")
                .addObject(利用者の属性, principal.getName())
                .addObject(科目の属性, 勘定科目の表示.科目から作る(科目))
                .addObject("form", 入力)
                .addObject(誤りの属性, Optional.of(理由).filter(文 -> !文.isEmpty()).orElse(null))
                .addObject("costCategories", 費用区分.values());
    }
}
