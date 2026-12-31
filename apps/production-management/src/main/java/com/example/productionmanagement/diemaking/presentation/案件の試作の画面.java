package com.example.productionmanagement.diemaking.presentation;

import java.time.Clock;
import java.time.LocalDate;
import com.example.productionmanagement.diemaking.application.案件の指定;
import com.example.productionmanagement.diemaking.application.案件の進行;
import com.example.productionmanagement.diemaking.domain.案件の記録;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.master.domain.製品コード;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/** 試作確認、金型の台帳登録、量産への移行（US-49）。 */
@Controller
@RequestMapping("/die-cases/{number}")
public class 案件の試作の画面 {

    private final 案件の進行 進行;
    private final 案件の操作の実行 実行;
    private final Clock clock;

    public 案件の試作の画面(案件の進行 進行, 案件の操作の実行 実行, Clock clock) {
        this.進行 = 進行;
        this.実行 = 実行;
        this.clock = clock;
    }

    @PostMapping("/trial")
    ModelAndView 試作を確認する(@PathVariable String number,
            @RequestParam int version, @RequestParam boolean approved, 記録の入力 入力) {
        return 実行.実行する(number, "試作の確認を記録しました。", () -> 確認する(指定(number, version), approved, 入力));
    }

    @PostMapping("/die")
    ModelAndView 金型を登録する(@PathVariable String number,
            @RequestParam int version, @RequestParam String name, @RequestParam String storage) {
        return 実行.実行する(number, "金型を台帳に登録しました。",
                () -> 進行.金型を登録する(指定(number, version), name, storage));
    }

    @PostMapping("/production")
    ModelAndView 量産へ移行する(@PathVariable String number, @RequestParam int version, @RequestParam String product) {
        return 実行.実行する(number, "量産へ移行しました。",
                () -> 進行.量産へ移行する(指定(number, version), new 製品コード(product)));
    }

    private void 確認する(案件の指定 指定, boolean 承認, 記録の入力 入力) {
        案件の記録 記録 = 入力.試作確認(承認);
        LocalDate 今日 = LocalDate.now(clock);
        進行.進めて記録する(指定, 案件 -> 案件.試作を確認する(承認, 記録.日付(), 今日), 記録);
    }

    private static 案件の指定 指定(String number, int version) {
        return new 案件の指定(new 案件番号(number), version);
    }
}
