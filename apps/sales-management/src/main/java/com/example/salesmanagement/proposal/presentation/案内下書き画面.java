package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.application.宛名一覧の出力;
import com.example.salesmanagement.proposal.application.案内の下書きの管理;
import com.example.salesmanagement.proposal.domain.宛名一覧;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * S-07 案内作成の、下書きの一覧と破棄、宛名一覧（印刷用）（US-18 の一部）。
 * 一覧には、件名と更新日時と除外の件数だけを出す。氏名・電話番号が出るのは、宛名一覧だけ。
 */
@Controller
public class 案内下書き画面 {

    private static final String 一覧の画面 = "proposal/campaign-drafts";
    private static final String 誤りの欄 = "error";
    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final 案内の下書きの管理 下書き;
    private final 宛名一覧の出力 宛名;

    public 案内下書き画面(案内の下書きの管理 下書き, 宛名一覧の出力 宛名) {
        this.下書き = 下書き;
        this.宛名 = 宛名;
    }

    @GetMapping("/campaigns/drafts")
    public ModelAndView 一覧(Model model) {
        return 一覧を載せる(model);
    }

    /** 破棄する。確認のチェックが無ければ、破棄せずに、一覧に戻す。成功したら一覧へ移る（PRG）。 */
    @PostMapping("/campaigns/drafts/{番号}/discard")
    public ModelAndView 破棄する(
            @PathVariable("番号") String 番号,
            @RequestParam(name = "confirmed", required = false) String 確認,
            Model model) {
        if (!"yes".equals(確認)) {
            model.addAttribute(誤りの欄, "破棄するときは、「破棄してよいことを確かめました」にチェックを入れてください");
            return 一覧を載せる(model);
        }
        try {
            下書き.破棄する(new 案内下書き番号(番号));
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの欄, 違反.getMessage());
            return 一覧を載せる(model);
        }
        return new ModelAndView("redirect:/campaigns/drafts");
    }

    /** 宛名一覧（印刷用）。条件と除外は、検索条件（URL）で受ける。 */
    @GetMapping("/campaigns/labels")
    public ModelAndView 宛名一覧(
            @RequestParam Map<String, String> 値,
            @RequestParam(name = "excluded", required = false) List<String> 除外,
            Model model) {
        案内抽出の入力 入力 = new 案内抽出の入力(値);
        List<String> 除外の番号 = 除外 == null ? List.of() : 除外;
        model.addAttribute("backLink", 入力.リンク("/campaigns", "again", 除外の番号, 値.getOrDefault("draft", "")));
        try {
            宛名一覧 一覧 = 宛名.出力する(入力.条件(), 除外の番号.stream().map(顧客番号::new).toList());
            model.addAttribute("labels", 一覧.宛名());
            model.addAttribute("labelCount", 一覧.件数());
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤りの欄, 違反.getMessage());
        }
        return new ModelAndView("proposal/campaign-labels", model.asMap());
    }

    private ModelAndView 一覧を載せる(Model model) {
        model.addAttribute("drafts", 下書き.一覧().概要().stream().map(案内下書き画面::行にする).toList());
        return new ModelAndView(一覧の画面, model.asMap());
    }

    private static 行 行にする(案内の下書きの概要 概要) {
        return new 行(概要.番号().値(), 概要.件名(), 概要.更新日時().format(日時の形), 概要.除外件数());
    }

    /** 下書きの一覧の 1 行。 */
    public record 行(String 番号, String 件名, String 更新日時, int 除外件数) {
    }
}
