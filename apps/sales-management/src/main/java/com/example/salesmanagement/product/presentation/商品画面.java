package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.価格の追加;
import com.example.salesmanagement.product.application.商品の照会;
import com.example.salesmanagement.product.application.商品の更新;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
public class 商品画面 {

    private static final String 画面 = "product/show";
    private static final String 入力の名前 = "input";
    private static final String 誤りの名前 = "error";
    private static final String 転送先 = "redirect:/products/";
    private static final String 単価の理由 = "単価は 1 円以上の整数で入力してください";

    private final 商品の照会 照会;
    private final 価格の追加 追加;
    private final 商品の更新 更新;

    public 商品画面(商品の照会 照会, 価格の追加 追加, 商品の更新 更新) {
        this.照会 = 照会;
        this.追加 = 追加;
        this.更新 = 更新;
    }

    @GetMapping
    public String 開く(
            @PathVariable String productCode,
            @RequestParam Map<String, String> 結果,
            Model model) {
        model.addAttribute("added", 結果.containsKey("added"));
        model.addAttribute("updated", 結果.containsKey("updated"));
        model.addAttribute("ended", 結果.containsKey("ended"));
        return 表示する(商品を探す(productCode), model);
    }

    @PostMapping
    public String 更新する(@PathVariable String productCode, @ModelAttribute("update") 更新の入力 入力, Model model) {
        商品 商品 = 商品を探す(productCode);
        try {
            更新.更新する(商品.商品コード(), new 商品名(入力.name(), 入力.reading()),
                    new 規格と原価(入力.spec(), 原価にする(入力.cost())), 温度にする(入力.temperature()));
            return 転送先 + 商品.商品コード().値() + "?updated";
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの名前, 違反.getMessage());
            return 表示する(商品, model);
        }
    }

    @PostMapping("/end-of-sale")
    public String 販売終了にする(@PathVariable String productCode, @RequestParam String endDate, Model model) {
        商品 商品 = 商品を探す(productCode);
        try {
            更新.販売終了にする(商品.商品コード(), 日付にする(endDate, "販売終了日"));
            return 転送先 + 商品.商品コード().値() + "?ended";
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの名前, 違反.getMessage());
            return 表示する(商品, model);
        }
    }

    @PostMapping("/prices")
    public String 追加する(@PathVariable String productCode, @ModelAttribute(入力の名前) 価格の入力 入力, Model model) {
        商品 商品 = 商品を探す(productCode);
        try {
            追加.追加する(商品.商品コード(), 販路を選ぶ(入力.channel()), 単価にする(入力.unitPrice()), 日付にする(入力.startDate(), "適用開始日"));
            return 転送先 + 商品.商品コード().値() + "?added";
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの名前, 違反.getMessage());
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
        if (!model.containsAttribute("update")) {
            model.addAttribute("update", 更新の入力.から(商品));
        }
        商品区分 区分 = 商品.内容().扱い().区分();
        model.addAttribute("fixedTemperature", 区分.温度帯は構成から決まる());
        model.addAttribute("temperatures", 区分.温度帯は構成から決まる()
                ? List.of(商品.内容().扱い().温度帯())
                : Arrays.stream(温度帯.values()).filter(区分::扱える).toList());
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

    private static 金額 原価にする(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return new 金額(Long.parseLong(値.strip()));
        } catch (NumberFormatException 誤り) {
            throw 原因つき(new 業務ルール違反("原価は 0 円以上の整数で入力してください"), 誤り);
        }
    }

    private static 温度帯 温度にする(String 値) {
        try {
            return 温度帯.valueOf(値);
        } catch (IllegalArgumentException 誤り) {
            throw 原因つき(new 業務ルール違反("温度帯を選んでください"), 誤り);
        }
    }

    private static LocalDate 日付にする(String 値, String 項目) {
        try {
            return LocalDate.parse(値.strip());
        } catch (DateTimeParseException 誤り) {
            throw 原因つき(new 業務ルール違反(項目 + "は年月日（例：2030-04-01）で入力してください"), 誤り);
        }
    }

    private static 業務ルール違反 原因つき(業務ルール違反 違反, Exception 原因) {
        違反.initCause(原因);
        return 違反;
    }

    /** 画面に戻す入力。 */
    public record 価格の入力(String channel, String unitPrice, String startDate) {
    }

    /** 更新できる項目だけ。区分と販売単位は、画面にも出さない。 */
    public record 更新の入力(String name, String reading, String spec, String cost, String temperature) {

        static 更新の入力 から(商品 商品) {
            商品の内容 内容 = 商品.内容();
            return new 更新の入力(
                    内容.名称().名称(), 内容.名称().読み(), 内容.規格と原価().規格() == null ? "" : 内容.規格と原価().規格(),
                    内容.規格と原価().原価() == null ? "" : String.valueOf(内容.規格と原価().原価().円()),
                    内容.扱い().温度帯().name());
        }
    }
}
