package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.application.受注状況の照会;
import com.example.productionmanagement.metrics.domain.受注状況一覧;
import com.example.productionmanagement.metrics.domain.状態の絞り込み;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/** 受注一覧の画面（S-04）。引当と出荷の予定を、納期の早い順に見せる。 */
@Controller
public class 受注一覧画面 {

    private final 受注状況の照会 照会;

    public 受注一覧画面(受注状況の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/orders")
    ModelAndView 一覧(一覧の条件 条件) {
        try {
            return 一覧の画面(条件, 照会.探す(条件.条件()));
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 一覧の画面(条件, new 受注状況一覧(List.of())).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    @GetMapping("/orders/{number}/{line}")
    ModelAndView 詳細(@PathVariable String number, @PathVariable int line) {
        受注明細番号 番号 = new 受注明細番号(new 受注番号(number), line);
        return new ModelAndView("metrics/order-detail")
                .addObject("order", 照会.読む(番号).map(受注状況の表示::作る)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .addObject("lots", ロットの状況の表示.ロットごとに分ける(照会.工程の状況(番号)));
    }

    private ModelAndView 一覧の画面(一覧の条件 条件, 受注状況一覧 状況) {
        return new ModelAndView("metrics/orders")
                .addObject("condition", 条件)
                .addObject("customers", 選択肢にする(照会.顧客の候補()))
                .addObject("products", 選択肢にする(照会.製品の候補()))
                .addObject("statuses", Arrays.stream(状態の絞り込み.values()).map(Enum::name).toList())
                .addObject("orders", 状況.表示する分().値().stream().map(受注状況の表示::作る).toList())
                .addObject("limit", 受注状況一覧.表示の上限)
                .addObject("more", 状況.続きがある());
    }

    private static List<候補の表示> 選択肢にする(絞り込みの候補一覧 候補) {
        return 候補.値().stream().map(候補の表示::作る).toList();
    }
}
