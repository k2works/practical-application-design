package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.企画の判断の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.application.販売反応の照会;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.企画の判断の一覧;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.期間の指定;
import com.example.salesmanagement.productplan.domain.販売反応;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.商品コード;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-22 販売反応（一覧と詳細、判断の記録）（US-29）。商品にした企画の、販路別の販売、週ごとの推移、提案への反応を見て、
 * 継続・改良・終了の判断を残す。判断は PRG。誤りは、メッセージと入力を残して、同じ画面に戻す。
 */
@Controller
@RequestMapping("/sales-responses")
public class 販売反応画面 {

    private static final String 一覧の画面 = "productplan/sales-responses";
    private static final String 詳細の画面 = "productplan/sales-response-detail";
    private static final String 詳細へ = "redirect:/sales-responses/";
    private static final String エラーの名前 = "error";

    private final 商品企画の照会 企画照会;
    private final 販売反応の照会 反応照会;
    private final 企画の判断の記録 判断記録;

    public 販売反応画面(商品企画の照会 企画照会, 販売反応の照会 反応照会, 企画の判断の記録 判断記録) {
        this.企画照会 = 企画照会;
        this.反応照会 = 反応照会;
        this.判断記録 = 判断記録;
    }

    @GetMapping
    public String 一覧(Model model) {
        model.addAttribute("plans", 商品にした企画());
        return 一覧の画面;
    }

    /** 期間（開始日 from・終了日 to。どちらも任意）を指定すると、その期間の販売を見る。 */
    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号, @RequestParam(name = "from", required = false) String 開始,
            @RequestParam(name = "to", required = false) String 終了, Model model) {
        return 企画照会.探す(番号).filter(販売反応画面::商品にした).map(企画 -> 載せる(model, 企画, 開始, 終了))
                .orElseGet(() -> 見つからない(番号, model));
    }

    /** 期間（from・to）を指定して見ていたときは、判断を記録しても、その期間のまま見られる。 */
    @PostMapping("/{number}/decision")
    public String 判断する(@PathVariable("number") String 番号, @ModelAttribute("input") 判断の入力 入力, Model model,
            RedirectAttributes 次の画面) {
        try {
            判断記録.記録する(番号, 入力.verdict(), 入力.reason());
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラーの名前, 違反.getMessage());
            return 詳細(番号, 入力.from(), 入力.to(), model);
        }
        次の画面.addFlashAttribute("message", "判断を記録しました");
        return 詳細へ + 番号 + 期間の問い合わせ(入力.from(), 入力.to());
    }

    private static String 期間の問い合わせ(String 開始, String 終了) {
        var 問い合わせ = new StringBuilder();
        問い合わせ.append(付ける(問い合わせ, "from", 開始));
        問い合わせ.append(付ける(問い合わせ, "to", 終了));
        return 問い合わせ.toString();
    }

    private static String 付ける(StringBuilder 既に, String 名前, String 値) {
        if (値 == null || 値.isBlank()) {
            return "";
        }
        return (既に.isEmpty() ? "?" : "&") + 名前 + "=" + URLEncoder.encode(値.strip(), StandardCharsets.UTF_8);
    }

    private List<商品企画> 商品にした企画() {
        return 企画照会.一覧().企画().stream().filter(販売反応画面::商品にした).toList();
    }

    private static boolean 商品にした(商品企画 企画) {
        return 企画.状態() == 企画の状態.商品登録済 || 企画.状態() == 企画の状態.販売中;
    }

    private String 載せる(Model model, 商品企画 企画, String 開始, String 終了) {
        String 番号 = 企画.番号().値();
        model.addAttribute("plan", 企画);
        model.addAttribute("product", 企画照会.商品(番号).map(商品コード::値).orElse(""));
        model.addAttribute("salesStart", 企画照会.販売開始日(番号).map(LocalDate::toString).orElse(""));
        model.addAttribute("response", 見る(番号, 開始, 終了, model));
        企画の判断の一覧 判断 = 判断記録.履歴(番号);
        model.addAttribute("decisions", 判断);
        model.addAttribute("improvable", 判断.最新().filter(最新 -> 最新.区分() == 判断の区分.改良).isPresent());
        model.addAttribute("verdicts", 判断の区分.values());
        if (!model.containsAttribute("input")) {
            model.addAttribute("input", new 判断の入力(判断の区分.継続.name(), "", null, null));
        }
        return 詳細の画面;
    }

    /** 期間を見る。期間の誤りは、メッセージを出して、既定の期間（販売開始から今日まで）で見る。 */
    private 販売反応 見る(String 番号, String 開始, String 終了, Model model) {
        try {
            期間の指定 指定 = new 期間の指定(日付(開始), 日付(終了));
            販売反応 反応 = 反応照会.照会(番号, 指定).orElseThrow();
            model.addAttribute("period", 指定);
            return 反応;
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラーの名前, 違反.getMessage());
            model.addAttribute("period", 期間の指定.既定());
            return 反応照会.照会(番号).orElseThrow();
        }
    }

    private static LocalDate 日付(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(値.strip());
        } catch (DateTimeParseException 誤り) {
            throw new 業務ルール違反("日付は、yyyy-MM-dd の形（例 2030-04-01）で入力してください", 誤り);
        }
    }

    private String 見つからない(String 番号, Model model) {
        model.addAttribute(エラーの名前, "商品にした企画 " + 番号 + " がありません");
        return 一覧(model);
    }

    /** 画面に戻すための、判断の入力。期間（from・to）を指定して見ていたときは、それも受けて保つ。 */
    public record 判断の入力(String verdict, String reason, String from, String to) {
    }
}
