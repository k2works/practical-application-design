package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.application.案件の照会;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.master.domain.担当者一覧;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

/** 案件の画面を組み立てる。 */
@Component
class 案件の画面の内容 {

    private final 案件の照会 照会;

    案件の画面の内容(案件の照会 照会) {
        this.照会 = 照会;
    }

    ModelAndView 作る(案件番号 番号) {
        金型案件 案件 = 照会.案件(番号);
        LocalDate 今日 = 照会.今日();
        担当者一覧 担当者 = 照会.担当者();
        return new ModelAndView("diemaking/case")
                .addObject("item", 案件)
                .addObject("state", 案件.状態().name())
                .addObject("today", 今日)
                .addObject("processes", 案件.日程().値().stream()
                        .map(日程 -> 工程の表示の行.作る(日程, 担当者, 今日)).toList())
                .addObject("records", 照会.記録(番号).値())
                .addObject("workers", 担当者.値())
                .addObject("products", 照会.製品().値());
    }
}
