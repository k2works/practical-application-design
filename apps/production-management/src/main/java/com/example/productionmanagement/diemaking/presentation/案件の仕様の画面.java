package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.application.案件の指定;
import com.example.productionmanagement.diemaking.application.案件の進行;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.domain.金型案件;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/** 仕様の確認と確定、中止、設計変更（US-46、48）。 */
@Controller
@RequestMapping("/die-cases/{number}")
public class 案件の仕様の画面 {

    private final 案件の進行 進行;
    private final 案件の操作の実行 実行;

    public 案件の仕様の画面(案件の進行 進行, 案件の操作の実行 実行) {
        this.進行 = 進行;
        this.実行 = 実行;
    }

    @PostMapping("/specification-start")
    ModelAndView 仕様確認を始める(@PathVariable String number, @RequestParam int version) {
        return 実行.実行する(number, "仕様確認を始めました。",
                () -> 進行.進める(指定(number, version), 金型案件::仕様確認を始める));
    }

    @PostMapping("/specification")
    ModelAndView 仕様を確定する(@PathVariable String number, @RequestParam int version, 記録の入力 入力) {
        return 実行.実行する(number, "仕様を確定しました。",
                () -> 進行.進めて記録する(指定(number, version), 金型案件::仕様を確定する, 入力.仕様確定()));
    }

    @PostMapping("/cancel")
    ModelAndView 中止する(@PathVariable String number, @RequestParam int version) {
        return 実行.実行する(number, "案件を中止しました。",
                () -> 進行.進める(指定(number, version), 金型案件::中止する));
    }

    @PostMapping("/changes")
    ModelAndView 変更を記録する(@PathVariable String number, @RequestParam int version, 記録の入力 入力) {
        return 実行.実行する(number, "設計変更を記録しました。",
                () -> 進行.変更を記録する(指定(number, version), 入力.設計変更()));
    }

    private static 案件の指定 指定(String number, int version) {
        return new 案件の指定(new 案件番号(number), version);
    }
}
