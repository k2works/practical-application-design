package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.proposal.application.案内の下書きの管理;
import com.example.salesmanagement.proposal.application.案内対象の抽出;
import com.example.salesmanagement.proposal.application.案内対象の抽出結果;
import com.example.salesmanagement.proposal.domain.抽出された顧客;
import com.example.salesmanagement.proposal.domain.案内の下書き;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * S-07 案内作成（US-17、US-18 の一部）。購買の条件で案内可の顧客を抽出し、件数と一覧で確かめ、個別に除外し、
 * 下書きとして保存して、あとで再開する。画面は状態を持たない。条件と除外は検索条件（URL）で持ち、保存したときだけ、
 * 下書きとして残す。送信は、まだ入れない。
 */
@Controller
public class 案内作成画面 {

    private static final String 画面 = "proposal/campaigns";
    private static final String 下書きの欄 = "draft";
    private static final String 誤りの欄 = "error";
    private static final String 戻す印 = "again";
    private static final String 番号の欄 = "draftId";
    private static final String 件名の欄 = "subject";
    private static final String 本文の欄 = "body";

    private final 案内対象の抽出 抽出;
    private final 案内の下書きの管理 下書き;

    public 案内作成画面(案内対象の抽出 抽出, 案内の下書きの管理 下書き) {
        this.抽出 = 抽出;
        this.下書き = 下書き;
    }

    @GetMapping("/campaigns")
    public ModelAndView 開く(
            @RequestParam Map<String, String> 値,
            @RequestParam(name = "excluded", required = false) List<String> 除外,
            Model model) {
        if (値.containsKey(下書きの欄) && !値.containsKey(戻す印)) {
            return 再開する(値.get(下書きの欄), model);
        }
        文脈 文脈 = new 文脈(new 案内抽出の入力(値), 除外 == null ? List.of() : 除外, 値.getOrDefault(下書きの欄, ""));
        枠を載せる(model, 文脈.入力());
        文面を載せる(model, 文脈.下書きの番号());
        // 「抽出する」（search）は監査に 1 回残す。除外・戻す（again）は、同じ条件で表示し直すだけで、記録を重ねない
        if (値.containsKey("search") || 値.containsKey(戻す印)) {
            抽出して載せる(model, 文脈, 値.containsKey("search"));
        }
        return new ModelAndView(画面, model.asMap());
    }

    /** 保存した下書きを開く。条件で抽出し直し（監査は残さない）、除外を重ねる。 */
    private ModelAndView 再開する(String 番号, Model model) {
        下書きを開いて文面を載せる(model, 番号).ifPresentOrElse(
                開いた -> 再開した結果を載せる(model, 開いた, 番号),
                () -> 枠を載せる(model, new 案内抽出の入力(Map.of())));
        return new ModelAndView(画面, model.asMap());
    }

    private void 再開した結果を載せる(Model model, 案内の下書き 開いた, String 番号) {
        案内抽出の入力 入力 = 案内抽出の入力.から(開いた.条件());
        枠を載せる(model, 入力);
        try {
            List<String> 除外 = 開いた.除外().番号().map(顧客番号::値).toList();
            結果を載せる(model, new 文脈(入力, 除外, 番号), 抽出.表示し直す(開いた.条件()));
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの欄, 違反.getMessage());
            枠を載せる(model, new 案内抽出の入力(Map.of()));
        }
    }

    /**
     * 下書きに保存する。入力の誤りは、保存せず、同じ画面に戻す。成功したら下書きの一覧へ移る（PRG）。
     * 再開した下書きの条件を変えて保存したときは、元の下書きは変えず、新しい下書きとして保存する。
     */
    @PostMapping("/campaigns/drafts")
    public ModelAndView 保存する(
            @RequestParam Map<String, String> 値,
            @RequestParam(name = "excluded", required = false) List<String> 除外,
            Model model) {
        文脈 文脈 = new 文脈(new 案内抽出の入力(値), 除外 == null ? List.of() : 除外, 値.getOrDefault(下書きの欄, ""));
        文面 文面 = new 文面(値.getOrDefault(件名の欄, ""), 値.getOrDefault(本文の欄, ""));
        try {
            案内抽出条件 条件 = 文脈.入力().条件();
            書き込む(文脈.下書きの番号(), 条件, 文面, 実際に除外する顧客(条件, 文脈.除外()));
            return new ModelAndView("redirect:/campaigns/drafts");
        } catch (業務ルール違反 違反) {
            return 保存できない(model, 文脈, 文面, 違反);
        }
    }

    /** 保存を断る。入力と文面を残して、同じ画面に理由を出す。 */
    private ModelAndView 保存できない(Model model, 文脈 文脈, 文面 文面, 業務ルール違反 違反) {
        枠を載せる(model, 文脈.入力());
        model.addAttribute(件名の欄, 文面.件名());
        model.addAttribute(本文の欄, 文面.本文());
        model.addAttribute(番号の欄, 文脈.下書きの番号());
        抽出して載せる(model, 文脈, false);
        model.addAttribute(誤りの欄, 違反.getMessage());
        return new ModelAndView(画面, model.asMap());
    }

    /** 抽出の結果にいる顧客のうち、除外に指定された顧客。結果にいない番号は、保存しない（判断は、結果が持つ）。 */
    private List<顧客番号> 実際に除外する顧客(案内抽出条件 条件, List<String> 除外の番号) {
        return 抽出.表示し直す(条件).除外に当たる顧客(除外の番号);
    }

    private void 書き込む(String 番号, 案内抽出条件 条件, 文面 文面, List<顧客番号> 除外) {
        if (番号.isBlank() || !下書き.開く(new 案内下書き番号(番号)).条件().equals(条件)) {
            下書き.新しく保存する(条件, 文面.件名(), 文面.本文(), 除外);
            return;
        }
        下書き.直して保存する(new 案内下書き番号(番号), 文面.件名(), 文面.本文(), 除外);
    }

    private void 枠を載せる(Model model, 案内抽出の入力 入力) {
        model.addAttribute("input", 入力);
        model.addAttribute("categories", 商品区分.values());
        model.addAttribute("limit", 案内対象の抽出.一覧の上限);
        model.addAttribute("hiddenConditions", 入力.条件の値());
    }

    /** 下書きの番号がついているとき、保存した件名・本文を、保存の欄に戻す。 */
    private void 文面を載せる(Model model, String 番号) {
        if (番号.isEmpty()) {
            return;
        }
        下書きを開いて文面を載せる(model, 番号);
    }

    /** 下書きを開き、件名・本文・番号を保存の欄に載せる。開けなければ、理由を画面に出して、空を返す。 */
    private Optional<案内の下書き> 下書きを開いて文面を載せる(Model model, String 番号) {
        try {
            案内の下書き 開いた = 下書き.開く(new 案内下書き番号(番号));
            model.addAttribute(番号の欄, 番号);
            model.addAttribute(件名の欄, 開いた.件名().値());
            model.addAttribute(本文の欄, 開いた.本文().値());
            return Optional.of(開いた);
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの欄, 違反.getMessage());
            return Optional.empty();
        }
    }

    private void 抽出して載せる(Model model, 文脈 文脈, boolean 抽出する) {
        try {
            案内抽出条件 条件 = 文脈.入力().条件();
            結果を載せる(model, 文脈, 抽出する ? 抽出.抽出する(条件) : 抽出.表示し直す(条件));
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの欄, 違反.getMessage());
        }
    }

    private void 結果を載せる(Model model, 文脈 文脈, 案内対象の抽出結果 結果) {
        List<行> 対象 = new ArrayList<>();
        List<行> 除外した = new ArrayList<>();
        List<String> 実際に除外 = 結果.除外に当たる顧客(文脈.除外()).stream().map(顧客番号::値).toList();
        for (抽出された顧客 顧客 : 結果.顧客()) {
            (実際に除外.contains(顧客.顧客番号().値()) ? 除外した : 対象).add(行にする(文脈, 顧客, 実際に除外));
        }
        model.addAttribute("total", 結果.件数());
        model.addAttribute("targetCount", 結果.件数() - 除外した.size());
        model.addAttribute("targets", 対象);
        model.addAttribute("excludedCustomers", 除外した);
        model.addAttribute("excludedNumbers", 実際に除外);
        model.addAttribute("over", 結果.上限を超えた());
        model.addAttribute("labelsLink", 文脈.入力().リンク("/campaigns/labels", "", 実際に除外, 文脈.下書きの番号()));
    }

    /** 一覧の 1 行。リンクは、この顧客の除外（除外済みなら戻す）を反映する。 */
    private static 行 行にする(文脈 文脈, 抽出された顧客 顧客, List<String> 実際に除外) {
        String 番号 = 顧客.顧客番号().値();
        List<String> 変えた除外 = 実際に除外.contains(番号) ? 引く(実際に除外, 番号) : 足す(実際に除外, 番号);
        return new 行(顧客.氏名(), 番号, 顧客.最終購入日().toString(), 顧客.来店回数(),
                文脈.入力().リンク("/campaigns", 戻す印, 変えた除外, 文脈.下書きの番号()));
    }

    private static List<String> 足す(List<String> 除外, String 番号) {
        List<String> 新しい = new ArrayList<>(除外);
        新しい.add(番号);
        return 新しい;
    }

    private static List<String> 引く(List<String> 除外, String 番号) {
        return 除外.stream().filter(他 -> !他.equals(番号)).toList();
    }

    /** 画面の文脈。入力・除外した顧客の番号・開いている下書きの番号（なければ空）。 */
    private record 文脈(案内抽出の入力 入力, List<String> 除外, String 下書きの番号) {
    }

    /** 下書きの件名と本文。 */
    private record 文面(String 件名, String 本文) {
    }

    /** 一覧の 1 行。リンクは、この行の除外（または戻す）を反映した同じ画面。 */
    public record 行(String 氏名, String 顧客番号, String 最終購入日, int 来店回数, String リンク) {
    }
}
