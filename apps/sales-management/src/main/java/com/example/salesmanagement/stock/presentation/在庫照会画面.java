package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.在庫の照会;
import com.example.salesmanagement.stock.domain.在庫の一覧;
import com.example.salesmanagement.stock.domain.在庫区分;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * S-18 在庫照会（US-34）。温度帯・在庫区分・商品・保管場所・残日数で絞り込み、冷凍在庫の週次推移と期限別内訳を見る。
 * 照会なので書き込みは無く、条件は GET のクエリで持つ（戻る・印刷・ブックマークで条件が残る）。
 */
@Controller
@RequestMapping("/stock/inventory")
public class 在庫照会画面 {

    private final 在庫の照会 照会;

    public 在庫照会画面(在庫の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping
    public String 開く(@ModelAttribute("filter") 在庫の絞り込みフォーム 条件, Model model) {
        model.addAttribute("today", 照会.今日());
        model.addAttribute("locations", 照会.保管場所の選択肢());
        model.addAttribute("temperatures", Arrays.asList(温度帯.values()));
        model.addAttribute("categories", Arrays.asList(在庫区分.values()));
        model.addAttribute("frozen", 照会.冷凍の状況を求める());
        try {
            model.addAttribute("inventory", 照会.探す(条件.条件にする()));
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            model.addAttribute("inventory", new 在庫の一覧(List.of()));
        }
        return "stock/inventory";
    }
}
