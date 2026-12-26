package com.example.productionmanagement.inventory.presentation;

import java.time.LocalDate;
import java.time.Clock;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.inventory.application.顧客の製品;
import com.example.productionmanagement.inventory.application.製品在庫の照会;
import com.example.productionmanagement.master.domain.製品一覧;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 製品在庫の画面（S-11）。 */
@Controller
public class 製品在庫画面 {

    private final 製品在庫の照会 照会;
    private final 顧客の製品 顧客の照会;
    private final Clock 時計;

    public 製品在庫画面(製品在庫の照会 照会, 顧客の製品 顧客の照会, Clock 時計) {
        this.照会 = 照会;
        this.顧客の照会 = 顧客の照会;
        this.時計 = 時計;
    }

    @GetMapping("/stocks")
    ModelAndView 表示する(在庫の絞り込み 絞り込み) {
        return 画面を作る("inventory/stocks", 絞り込み)
                .addObject("categories", 製品区分.values())
                .addObject("customers", 顧客の照会.顧客().値());
    }

    /** 紙に出す在庫一覧表。画面と同じ条件で絞る。 */
    @GetMapping("/stocks/print")
    ModelAndView 一覧表を出す(在庫の絞り込み 絞り込み) {
        return 画面を作る("inventory/stocks-print", 絞り込み).addObject("date", LocalDate.now(時計));
    }

    private ModelAndView 画面を作る(String 名前, 在庫の絞り込み 絞り込み) {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView(名前)
                .addObject("filter", 絞り込み)
                .addObject("stocks", 照会.絞り込んだ在庫(絞り込み.条件()).値().stream()
                        .map(在庫 -> 在庫の表示.作る(在庫, 製品))
                        .toList());
    }
}
