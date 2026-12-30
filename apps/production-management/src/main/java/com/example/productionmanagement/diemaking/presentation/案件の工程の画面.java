package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.application.案件の指定;
import com.example.productionmanagement.diemaking.application.案件の進行;
import com.example.productionmanagement.diemaking.domain.案件番号;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/** 工程の予定と実績（US-47）。 */
@Controller
@RequestMapping("/die-cases/{number}")
public class 案件の工程の画面 {

    private final 案件の進行 進行;
    private final 案件の操作の実行 実行;

    public 案件の工程の画面(案件の進行 進行, 案件の操作の実行 実行) {
        this.進行 = 進行;
        this.実行 = 実行;
    }

    @PostMapping("/plans/{process}")
    ModelAndView 予定を立てる(@PathVariable String number, @RequestParam int version, @PathVariable String process,
            工程の入力 入力) {
        return 実行.実行する(number, () -> 進行.進める(指定(number, version), 案件 -> 入力.予定(案件, process)));
    }

    @PostMapping("/results/{process}")
    ModelAndView 実績を記録する(@PathVariable String number, @RequestParam int version, @PathVariable String process,
            工程の入力 入力) {
        return 実行.実行する(number, () -> 進行.進める(指定(number, version), 案件 -> 入力.実績(案件, process)));
    }

    private static 案件の指定 指定(String number, int version) {
        return new 案件の指定(new 案件番号(number), version);
    }
}
