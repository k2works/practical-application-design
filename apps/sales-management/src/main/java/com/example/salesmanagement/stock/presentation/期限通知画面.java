package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.stock.application.期限の通知の照会;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * S-19 期限の通知（US-35）。日次のジョブが作った通知を、新しい順に見る。既読にできる（利用者ごと）。
 * 通知は画面だけで、メールなどの外へは出さない。既読は PRG（押したあとは一覧に戻る）。
 */
@Controller
@RequestMapping("/stock/expiry-alerts")
public class 期限通知画面 {

    private static final String 一覧へ = "redirect:/stock/expiry-alerts";

    private final 期限の通知の照会 照会;

    public 期限通知画面(期限の通知の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping
    public String 開く(Model model) {
        model.addAttribute("alerts", 照会.一覧());
        model.addAttribute("today", 照会.今日());
        return "stock/expiry-alerts";
    }

    @PostMapping("/{id}/read")
    public String 既読にする(@PathVariable("id") long 通知ID) {
        照会.既読にする(通知ID);
        return 一覧へ;
    }
}
