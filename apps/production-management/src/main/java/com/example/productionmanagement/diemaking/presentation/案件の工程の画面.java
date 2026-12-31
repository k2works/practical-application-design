package com.example.productionmanagement.diemaking.presentation;

import java.time.Clock;
import java.time.LocalDate;
import com.example.productionmanagement.diemaking.application.案件の指定;
import com.example.productionmanagement.diemaking.application.案件の進行;
import com.example.productionmanagement.diemaking.domain.案件の工程;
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
    private final Clock clock;

    public 案件の工程の画面(案件の進行 進行, 案件の操作の実行 実行, Clock clock) {
        this.進行 = 進行;
        this.実行 = 実行;
        this.clock = clock;
    }

    @PostMapping("/plans/{process}")
    ModelAndView 予定を立てる(@PathVariable String number, @RequestParam int version, @PathVariable String process,
            工程の入力 入力) {
        return 実行.実行する(number, process + "の予定を登録しました。",
                () -> 進行.進める(指定(number, version), 案件 -> 入力.予定(案件, process)));
    }

    @PostMapping("/design-result")
    ModelAndView 設計の実績を記録する(@PathVariable String number, @RequestParam int version, 工程の入力 入力) {
        return 実績(指定(number, version), 案件の工程.設計, 入力);
    }

    @PostMapping("/results/{process}")
    ModelAndView 実績を記録する(@PathVariable String number, @RequestParam int version, @PathVariable String process,
            工程の入力 入力) {
        return 実行.実行する(number, process + "の実績を記録しました。", () -> {
            LocalDate 今日 = LocalDate.now(clock);
            進行.進める(指定(number, version), 案件 -> 入力.実績(案件, 案件の工程.選ぶ(process), 今日));
        });
    }

    @PostMapping("/design-result/cancel")
    ModelAndView 設計の実績を取り消す(@PathVariable String number, @RequestParam int version) {
        return 実行.実行する(number, "設計の実績を取り消しました。",
                () -> 進行.進める(指定(number, version), 案件 -> 案件.実績を取り消す(案件の工程.設計)));
    }

    @PostMapping("/results/{process}/cancel")
    ModelAndView 実績を取り消す(@PathVariable String number, @RequestParam int version, @PathVariable String process) {
        return 実行.実行する(number, process + "の実績を取り消しました。",
                () -> 進行.進める(指定(number, version), 案件 -> 案件.実績を取り消す(案件の工程.選ぶ(process))));
    }

    private ModelAndView 実績(案件の指定 指定, 案件の工程 工程, 工程の入力 入力) {
        LocalDate 今日 = LocalDate.now(clock);
        return 実行.実行する(指定.番号().値(), 工程.name() + "の実績を記録しました。",
                () -> 進行.進める(指定, 案件 -> 入力.実績(案件, 工程, 今日)));
    }

    private static 案件の指定 指定(String number, int version) {
        return new 案件の指定(new 案件番号(number), version);
    }
}
