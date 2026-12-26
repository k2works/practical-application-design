package com.example.productionmanagement.inventory.presentation;

import com.example.productionmanagement.inventory.application.製品在庫の照会;
import com.example.productionmanagement.master.domain.製品一覧;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 製品在庫の画面（S-11）。 */
@Controller
public class 製品在庫画面 {

    private final 製品在庫の照会 照会;

    public 製品在庫画面(製品在庫の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/stocks")
    ModelAndView 表示する() {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("inventory/stocks").addObject("stocks",
                照会.製品別の在庫().値().stream().map(在庫 -> 在庫の表示.作る(在庫, 製品)).toList());
    }
}
