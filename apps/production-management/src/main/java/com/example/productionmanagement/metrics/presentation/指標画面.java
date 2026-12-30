package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.application.推移の照会;
import com.example.productionmanagement.metrics.application.製作期間の照会;
import com.example.productionmanagement.metrics.application.在庫と段取の推移;
import java.time.YearMonth;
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

/** 指標ダッシュボード（S-14）。納期遵守率と、在庫と段取時間の推移。 */
@Controller
public class 指標画面 {

    private final 納期遵守の照会 照会;
    private final 推移の照会 推移;
    private final 製作期間の照会 製作期間;
    private final Clock 時計;

    public 指標画面(納期遵守の照会 照会, 推移の照会 推移, 製作期間の照会 製作期間, Clock 時計) {
        this.照会 = 照会;
        this.推移 = 推移;
        this.製作期間 = 製作期間;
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
        在庫と段取の推移 月ごと = 推移.推移(期間.終了());
        return new ModelAndView("metrics/indicators")
                .addObject("dies", 製作期間.直近の案件(期間.終了()))
                .addObject("months", 月ごと.月().値().stream().map(YearMonth::from).toList())
                .addObject("stocks", 月ごと.在庫().値())
                .addObject("setups", 月ごと.段取().値())
                .addObject("input", 入力)
                .addObject("start", 期間.開始().toString())
                .addObject("end", 期間.終了().toString())
                .addObject("customers", 照会.顧客の候補().値().stream().map(候補の表示::作る).toList())
                .addObject("rate", 明細.遵守率().orElse(""))
                .addObject("delivered", 明細.値().size())
                .addObject("late", 明細.遅れた明細().値())
                .addObject("overdue", 照会.超過した未納品(LocalDate.now(時計), 入力.customer()).値());
    }
}
