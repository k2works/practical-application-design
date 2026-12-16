package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.店頭の商品の検索;
import com.example.salesmanagement.retail.application.店頭販売の後入力;
import com.example.salesmanagement.retail.domain.後入力の重複の確認要求;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.shared.権限違反;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.記録の対象;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * S-13 後入力。システムが止まった日の紙の控えを、過去の日時と紙の金額で入力する（US-47）。
 * 7 日より前は専務だけ。権限のない操作は 403 で断り、監査ログに拒否を残す。
 */
@Controller
@RequestMapping("/retail-sales/backfill")
public class 販売の後入力画面 {

    private static final String 画面 = "retail/backfill";
    private static final String 画面のパス = "/retail-sales/backfill";
    private static final int 明細の欄の数 = 8;

    private final 店頭販売の後入力 後入力;
    private final 店頭の商品の検索 検索;
    private final 拒否の応答 拒否;
    private final Clock 時計;

    public 販売の後入力画面(店頭販売の後入力 後入力, 店頭の商品の検索 検索, 拒否の応答 拒否, Clock 時計) {
        this.後入力 = 後入力;
        this.検索 = 検索;
        this.拒否 = 拒否;
        this.時計 = 時計;
    }

    @GetMapping
    public String 開く(@RequestParam(required = false) String done, Model model) {
        用意する(model, new 後入力の入力(UUID.randomUUID(), null, null, null, false, null, List.of()));
        model.addAttribute("done", done);
        return 画面;
    }

    @PostMapping
    public String 入力する(@ModelAttribute("form") 後入力の入力 入力, Model model, HttpServletResponse 応答) {
        try {
            記録した販売 販売 = 後入力.後入力する(入力.要求にする().内容());
            return "redirect:" + UriComponentsBuilder.fromPath(画面のパス)
                    .queryParam("done", 販売.番号().値()).build().toUriString();
        } catch (権限違反 違反) {
            throw 拒否.断る(違反, new 記録の対象("店頭販売データ", "後入力 " + 入力.saleDateTime()));
        } catch (後入力の重複の確認要求 確認要求) {
            model.addAttribute("duplicate", true);
            return 直す画面(model, 入力, 確認要求, 応答);
        } catch (業務ルール違反 違反) {
            model.addAttribute("duplicate", false);
            return 直す画面(model, 入力, 違反, 応答);
        }
    }

    private String 直す画面(Model model, 後入力の入力 入力, 業務ルール違反 違反, HttpServletResponse 応答) {
        用意する(model, 入力);
        model.addAttribute("error", 違反.getMessage());
        応答.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        return 画面;
    }

    private void 用意する(Model model, 後入力の入力 入力) {
        model.addAttribute("form", 入力);
        model.addAttribute("rowCount", 明細の欄の数);
        model.addAttribute("products", 選択肢());
    }

    private List<商品の選択肢> 選択肢() {
        LocalDate 今日 = LocalDate.now(時計);
        return 検索.探す("", "", 今日).店頭の商品(今日)
                .map(商品 -> new 商品の選択肢(
                        商品.商品コード().値(),
                        商品.名称() + "（" + 商品.販売単位().name() + "）"))
                .toList();
    }

    /** 商品の選択肢。値は商品コード。 */
    public record 商品の選択肢(String code, String label) {
    }
}
