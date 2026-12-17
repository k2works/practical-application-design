package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.proposal.application.案内対象の抽出;
import com.example.salesmanagement.proposal.application.案内対象の抽出結果;
import com.example.salesmanagement.proposal.domain.抽出された顧客;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * S-07 案内作成（US-17）。購買の条件で案内可の顧客を抽出し、件数と一覧で確かめ、個別に除外する。
 * 画面は状態を持たない。条件と除外は検索条件（URL）で持ち、除外は保存しない。送信・下書きは US-18。
 */
@Controller
public class 案内作成画面 {

    private static final String 画面 = "proposal/campaigns";
    private static final List<String> 条件の名前 = List.of(
            案内抽出の入力.分類, 案内抽出の入力.期間の向き, 案内抽出の入力.日数, 案内抽出の入力.ギフト, 案内抽出の入力.最小, 案内抽出の入力.最大);

    private final 案内対象の抽出 抽出;

    public 案内作成画面(案内対象の抽出 抽出) {
        this.抽出 = 抽出;
    }

    @GetMapping("/campaigns")
    public ModelAndView 開く(
            @RequestParam Map<String, String> 値,
            @RequestParam(name = "excluded", required = false) List<String> 除外,
            Model model) {
        案内抽出の入力 入力 = new 案内抽出の入力(値);
        model.addAttribute("input", 入力);
        model.addAttribute("categories", 商品区分.values());
        model.addAttribute("limit", 案内対象の抽出.一覧の上限);
        // 「抽出する」（search）は監査に 1 回残す。除外・戻す（again）は、同じ条件で表示し直すだけで、記録を重ねない
        if (値.containsKey("search") || 値.containsKey("again")) {
            抽出して載せる(model, 入力, 除外 == null ? List.of() : 除外, 値.containsKey("search"));
        }
        return new ModelAndView(画面, model.asMap());
    }

    private void 抽出して載せる(Model model, 案内抽出の入力 入力, List<String> 除外, boolean 抽出する) {
        try {
            案内抽出条件 条件 = 入力.条件();
            結果を載せる(model, 入力, 抽出する ? 抽出.抽出する(条件) : 抽出.表示し直す(条件), 除外);
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
        }
    }

    private void 結果を載せる(Model model, 案内抽出の入力 入力, 案内対象の抽出結果 結果, List<String> 除外) {
        List<行> 対象 = new ArrayList<>();
        List<行> 除外した = new ArrayList<>();
        List<String> 実際に除外 = 結果.顧客().stream().map(顧客 -> 顧客.顧客番号().値()).filter(除外::contains).toList();
        for (抽出された顧客 顧客 : 結果.顧客()) {
            String 番号 = 顧客.顧客番号().値();
            boolean 除外済み = 実際に除外.contains(番号);
            行 行 = new 行(顧客.氏名(), 番号, 顧客.最終購入日().toString(), 顧客.来店回数(),
                    リンク(入力, 除外済み ? 引く(実際に除外, 番号) : 足す(実際に除外, 番号)));
            (除外済み ? 除外した : 対象).add(行);
        }
        model.addAttribute("total", 結果.件数());
        model.addAttribute("targetCount", 結果.件数() - 除外した.size());
        model.addAttribute("targets", 対象);
        model.addAttribute("excludedCustomers", 除外した);
        model.addAttribute("over", 結果.上限を超えた());
    }

    private static List<String> 足す(List<String> 除外, String 番号) {
        List<String> 新しい = new ArrayList<>(除外);
        新しい.add(番号);
        return 新しい;
    }

    private static List<String> 引く(List<String> 除外, String 番号) {
        return 除外.stream().filter(他 -> !他.equals(番号)).toList();
    }

    /** 同じ条件のまま、除外だけを変えたリンク。条件の値と顧客番号だけを URL に入れる（氏名は入れない）。 */
    private static String リンク(案内抽出の入力 入力, List<String> 除外) {
        UriComponentsBuilder URL = UriComponentsBuilder.fromPath("/campaigns").queryParam("again", "1");
        条件の名前.stream().filter(名前 -> !入力.値(名前).isEmpty()).forEach(名前 -> URL.queryParam(名前, 入力.値(名前)));
        除外.forEach(番号 -> URL.queryParam("excluded", 番号));
        return URL.encode().build().toUriString();
    }

    /** 一覧の 1 行。リンクは、この行の除外（または戻す）を反映した同じ画面。 */
    public record 行(String 氏名, String 顧客番号, String 最終購入日, int 来店回数, String リンク) {
    }
}
