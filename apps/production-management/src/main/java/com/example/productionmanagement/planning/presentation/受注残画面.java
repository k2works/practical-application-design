package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.application.ロットの作成;
import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.application.予定の選択肢の照会;
import com.example.productionmanagement.planning.application.受注残の照会;
import com.example.productionmanagement.sales.domain.受注残;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 受注残と不足数の画面（S-05）。不足している受注明細から、ロットを作る。 */
@Controller
public class 受注残画面 {

    private final 受注残の照会 照会;
    private final 予定の選択肢の照会 選択肢の照会;
    private final ロットの作成 作成;

    public 受注残画面(受注残の照会 照会, 予定の選択肢の照会 選択肢の照会, ロットの作成 作成) {
        this.照会 = 照会;
        this.選択肢の照会 = 選択肢の照会;
        this.作成 = 作成;
    }

    @GetMapping("/order-balance")
    ModelAndView 表示する() {
        受注残 残り = 照会.受注残();
        製品一覧 製品 = 選択肢の照会.選択肢().製品();
        return new ModelAndView("planning/order-balance")
                .addObject("shortages", 照会.不足分(残り).値().stream().map(不足 -> 不足分の表示.作る(不足, 製品)).toList())
                .addObject("lines", 残り.計画していない明細().値().stream()
                        .map(明細 -> 明細の表示.作る(明細, 製品)).toList());
    }

    @PostMapping("/production-lots")
    ModelAndView ロットを作る(明細の入力 入力, RedirectAttributes 次の画面) {
        try {
            予定の選択肢 選択肢 = 選択肢の照会.選択肢();
            次の画面.addFlashAttribute("created", ロットの表示.作る(作成.作る(入力.番号()), 選択肢.製品(), 選択肢.工程()));
            return new ModelAndView("redirect:/order-balance");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }
}
