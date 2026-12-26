package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.application.納期遵守の照会;
import com.example.productionmanagement.metrics.domain.指標の期間;
import com.example.productionmanagement.metrics.domain.納品した明細一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 指標ダッシュボード（S-14）の納期遵守率。 */
@Controller
public class 指標画面 {

    private final 納期遵守の照会 照会;
    private final Clock 時計;

    public 指標画面(納期遵守の照会 照会, Clock 時計) {
        this.照会 = 照会;
        this.時計 = 時計;
    }

    @GetMapping("/indicators")
    ModelAndView 指標(指標の入力 入力) {
        LocalDate 今日 = LocalDate.now(時計);
        try {
            指標の期間 期間 = 入力.期間(今日);
            return 画面(入力, 期間, 照会.探す(期間, 入力.customer()));
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 画面(入力, 指標の期間.月(今日), new 納品した明細一覧(List.of()))
                    .addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    private ModelAndView 画面(指標の入力 入力, 指標の期間 期間, 納品した明細一覧 明細) {
        return new ModelAndView("metrics/indicators")
                .addObject("input", 入力)
                .addObject("start", 期間.開始().toString())
                .addObject("end", 期間.終了().toString())
                .addObject("customers", 照会.顧客の候補().値().stream().map(候補の表示::作る).toList())
                .addObject("rate", 明細.遵守率().orElse(""))
                .addObject("delivered", 明細.値().size())
                .addObject("late", 明細.遅れた明細().値());
    }
}
