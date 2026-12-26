package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.application.予定の選択肢の照会;
import com.example.productionmanagement.planning.application.受注残の照会;
import com.example.productionmanagement.planning.application.在庫の引当;
import com.example.productionmanagement.planning.domain.突合の明細一覧;
import com.example.productionmanagement.sales.domain.受注残;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 1 つの製品の受注明細と在庫の突合（S-05）。在庫の引当と、その取消を行う。 */
@Controller
public class 在庫突合画面 {

    private final 受注残の照会 照会;
    private final 予定の選択肢の照会 選択肢の照会;
    private final 在庫の引当 引当;

    public 在庫突合画面(受注残の照会 照会, 予定の選択肢の照会 選択肢の照会, 在庫の引当 引当) {
        this.照会 = 照会;
        this.選択肢の照会 = 選択肢の照会;
        this.引当 = 引当;
    }

    @GetMapping("/order-balance/{product}")
    ModelAndView 表示する(@PathVariable String product) {
        return 画面を作る(製品を探す(product), Optional.empty());
    }

    @PostMapping("/order-balance/{product}/allocations")
    ModelAndView 引き当てる(@PathVariable String product, 引当の入力 入力, RedirectAttributes 次の画面) {
        製品 製品 = 製品を探す(product);
        try {
            引当.引き当てる(入力.選択(製品.コード()));
        } catch (業務ルール違反 違反) {
            return 断る(製品, Optional.of(入力.入れ直す()), 違反);
        }
        次の画面.addFlashAttribute("message", "選んだ受注明細に、在庫を引き当てました。");
        return 突合へ戻る(product);
    }

    @PostMapping("/order-balance/{product}/releases")
    ModelAndView 取り消す(@PathVariable String product, @RequestParam(defaultValue = "") String line,
            RedirectAttributes 次の画面) {
        製品 製品 = 製品を探す(product);
        try {
            引当.取り消す(製品.コード(), 引当の入力.番号を読む(line));
        } catch (業務ルール違反 違反) {
            return 断る(製品, Optional.empty(), 違反);
        }
        次の画面.addFlashAttribute("message", "引当を取り消し、在庫を未引当に戻しました。");
        return 突合へ戻る(product);
    }

    private static ModelAndView 突合へ戻る(String 製品) {
        ModelAndView 次 = new ModelAndView("redirect:/order-balance/{product}");
        次.addObject("product", 製品);
        return 次;
    }

    private ModelAndView 断る(製品 製品, Optional<引当の入力> 入力, 業務ルール違反 違反) {
        ModelAndView 画面 = 画面を作る(製品, 入力).addObject("error", 違反.getMessage());
        画面.setStatus(違反 instanceof 登録済み ? HttpStatus.CONFLICT : HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private ModelAndView 画面を作る(製品 製品, Optional<引当の入力> 入力) {
        受注残 残り = 照会.受注残();
        製品一覧 すべての製品 = 選択肢の照会.選択肢().製品();
        突合の明細一覧 明細 = 照会.突合(残り, 製品.コード());
        return new ModelAndView("planning/order-balance-product")
                .addObject("code", 製品.コード().値())
                .addObject("name", 製品.内容().名称().値())
                .addObject("shortages", 照会.不足分(残り).製品の分(製品.コード()).値().stream()
                        .map(不足 -> 不足分の表示.作る(不足, すべての製品)).toList())
                .addObject("lines", 明細.値().stream().map(突合の明細の表示::作る).toList())
                .addObject("input", 入力.orElseGet(() -> 引当の入力.初めて(明細)));
    }

    private 製品 製品を探す(String コード) {
        return 選択肢の照会.選択肢().製品().探す(new 製品コード(コード))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
