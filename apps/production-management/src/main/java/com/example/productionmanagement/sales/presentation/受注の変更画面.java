package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.sales.application.受注の変更;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 受注明細の数量と納期の変更と、取消の画面（US-09）。 */
@Controller
public class 受注の変更画面 {

    private static final String 場所 = "/orders/{number}/{line}";

    private final 受注の変更 変更;

    public 受注の変更画面(受注の変更 変更) {
        this.変更 = 変更;
    }

    @GetMapping(場所 + "/change")
    ModelAndView 表示する(@PathVariable String number, @PathVariable int line) {
        return 画面を作る(番号(number, line));
    }

    @PostMapping(場所 + "/change")
    ModelAndView 変える(@PathVariable String number, @PathVariable int line, 受注の変更の入力 入力,
            RedirectAttributes 次の画面) {
        受注明細番号 番号 = 番号(number, line);
        return 実行する(番号, 次の画面, "を変更しました。",
                () -> 変更.変える(番号, 入力.開いたときの値(), 入力.新しい値()));
    }

    @PostMapping(場所 + "/cancel")
    ModelAndView 取り消す(@PathVariable String number, @PathVariable int line, Authentication 利用者,
            RedirectAttributes 次の画面) {
        受注明細番号 番号 = 番号(number, line);
        boolean 生産管理課 = 利用者.getAuthorities().stream()
                .anyMatch(権限 -> "ROLE_生産管理課".equals(権限.getAuthority()));
        return 実行する(番号, 次の画面, "を取り消しました。", () -> 変更.取り消す(番号, 生産管理課));
    }

    private ModelAndView 実行する(受注明細番号 番号, RedirectAttributes 次の画面, String した事, Runnable 処理) {
        try {
            処理.run();
            次の画面.addFlashAttribute("message", 番号.表記() + " " + した事);
            return new ModelAndView("redirect:/orders/%s/%d/change".formatted(番号.受注番号().値(), 番号.行番号()));
        } catch (登録済み 違反) {
            return 断る(番号, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(番号, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    private ModelAndView 画面を作る(受注明細番号 番号) {
        受注明細 明細 = 変更.読む(番号);
        return new ModelAndView("sales/order-change")
                .addObject("number", 番号.受注番号().値())
                .addObject("line", 番号.行番号())
                .addObject("detail", 明細)
                .addObject("status", 明細.状態().name());
    }

    private ModelAndView 断る(受注明細番号 番号, 業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 画面を作る(番号).addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }

    private static 受注明細番号 番号(String number, int line) {
        return new 受注明細番号(new 受注番号(number), line);
    }
}
