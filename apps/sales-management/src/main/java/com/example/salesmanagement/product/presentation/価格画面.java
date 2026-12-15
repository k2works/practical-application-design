package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.価格の追加;
import com.example.salesmanagement.product.application.商品の照会;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * S-08 商品の画面。販路別の価格を適用期間つきで見て、新しい価格を追加する（US-02）。
 * 価格の金額は書き換えず、新しい適用開始日の価格として追加する。
 */
@Controller
@RequestMapping("/products/{productCode}")
public class 価格画面 {

    private static final String 画面 = "product/show";
    private static final String 入力の名前 = "input";
    private static final String 単価の理由 = "単価は 1 円以上の整数で入力してください";

    private final 商品の照会 照会;
    private final 価格の追加 追加;

    public 価格画面(商品の照会 照会, 価格の追加 追加) {
        this.照会 = 照会;
        this.追加 = 追加;
    }

    @GetMapping
    public String 開く(@PathVariable String productCode, @RequestParam(required = false) String added, Model model) {
        model.addAttribute("added", added != null);
        return 表示する(商品を探す(productCode), model);
    }

    @PostMapping("/prices")
    public String 追加する(@PathVariable String productCode, @ModelAttribute(入力の名前) 価格の入力 入力, Model model) {
        商品 商品 = 商品を探す(productCode);
        try {
            追加.追加する(商品.商品コード(), 販路を選ぶ(入力.channel()), 単価にする(入力.unitPrice()), 日付にする(入力.startDate()));
            return "redirect:/products/" + 商品.商品コード().値() + "?added";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(商品, model);
        }
    }

    private 商品 商品を探す(String 商品コードの値) {
        return 照会.商品コードで探す(new 商品コード(商品コードの値))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String 表示する(商品 商品, Model model) {
        model.addAttribute("product", 商品);
        model.addAttribute("channels", Arrays.asList(販路.values()));
        model.addAttribute("unit", 商品.内容().扱い().販売単位() == 販売単位.計量売り ? "円/100g" : "円/個");
        if (!model.containsAttribute(入力の名前)) {
            model.addAttribute(入力の名前, new 価格の入力(販路.直営小売.name(), "", ""));
        }
        return 画面;
    }

    private static 販路 販路を選ぶ(String 値) {
        try {
            return 販路.valueOf(値);
        } catch (IllegalArgumentException 誤り) {
            throw 原因つき(new 業務ルール違反("販路を選んでください"), 誤り);
        }
    }

    private static 単価 単価にする(String 値) {
        try {
            return new 単価(new 金額(Long.parseLong(値.strip())));
        } catch (NumberFormatException 誤り) {
            throw 原因つき(new 業務ルール違反(単価の理由), 誤り);
        }
    }

    private static LocalDate 日付にする(String 値) {
        try {
            return LocalDate.parse(値.strip());
        } catch (DateTimeParseException 誤り) {
            throw 原因つき(new 業務ルール違反("適用開始日は年月日（例：2030-04-01）で入力してください"), 誤り);
        }
    }

    private static 業務ルール違反 原因つき(業務ルール違反 違反, Exception 原因) {
        違反.initCause(原因);
        return 違反;
    }

    /** 画面に戻す入力。 */
    public record 価格の入力(String channel, String unitPrice, String startDate) {
    }
}
