package com.example.productionmanagement.skill.presentation;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.skill.application.OJTの記録と照会;
import com.example.productionmanagement.skill.application.技能の記録と照会;
import com.example.productionmanagement.skill.domain.OJT番号;
import com.example.productionmanagement.skill.domain.OJT計画;
import com.example.productionmanagement.skill.domain.技能;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能一覧;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/** OJT の計画と実績の画面。 */
@Controller
public class OJT画面 {

    private static final String 知らせ = "message";
    private static final String 一覧へ = "redirect:/ojt";

    private final OJTの記録と照会 ojt;
    private final 技能の記録と照会 技能の照会;

    public OJT画面(OJTの記録と照会 ojt, 技能の記録と照会 技能の照会) {
        this.ojt = ojt;
        this.技能の照会 = 技能の照会;
    }

    @GetMapping("/ojt")
    ModelAndView 表示する() {
        return 共通("skill/ojt").addObject("plans", ojt.計画().値()).addObject("levels", 技能レベル.values())
                .addObject("token", UUID.randomUUID().toString());
    }

    @PostMapping("/ojt")
    ModelAndView 計画を作る(OJT計画の入力 入力, RedirectAttributes 次の画面) {
        try {
            ojt.計画を作る(入力.計画());
        } catch (業務ルール違反 違反) {
            return 断る(表示する().addObject("input", 入力), 違反);
        }
        次の画面.addFlashAttribute(知らせ, "OJT の計画を作りました。");
        return new ModelAndView(一覧へ);
    }

    @GetMapping("/ojt/{id}")
    ModelAndView 計画を表示する(@PathVariable int id) {
        OJT番号 番号 = new OJT番号(id);
        OJT計画 計画 = ojt.計画().探す(番号)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return 共通("skill/ojt-plan")
                .addObject("plan", 計画)
                .addObject("records", ojt.実績(番号).値())
                .addObject("steps", ojt.受け持ち工程(計画.組().担当()).値())
                .addObject("token", UUID.randomUUID().toString());
    }

    @PostMapping("/ojt/{id}/cancel")
    ModelAndView 計画を取り消す(@PathVariable int id, RedirectAttributes 次の画面) {
        try {
            ojt.計画を取り消す(new OJT番号(id));
        } catch (業務ルール違反 違反) {
            return 断る(計画を表示する(id), 違反);
        }
        次の画面.addFlashAttribute(知らせ, "OJT の計画を取り消しました。");
        return new ModelAndView(一覧へ);
    }

    @PostMapping("/ojt/{id}/records")
    ModelAndView 実績を記録する(@PathVariable int id, OJT実績の入力 入力, RedirectAttributes 次の画面) {
        try {
            ojt.実績を記録する(入力.実績(id));
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = ojt.計画().探す(new OJT番号(id)).isPresent()
                    ? 計画を表示する(id).addObject("input", 入力)
                    : 表示する();
            return 断る(画面, 違反);
        }
        次の画面.addFlashAttribute(知らせ, "実績を記録しました。");
        return new ModelAndView("redirect:/ojt/" + id);
    }

    @PostMapping("/ojt/{id}/records/{record}/cancel")
    ModelAndView 実績を取り消す(@PathVariable int id, @PathVariable("record") int recordNumber,
            RedirectAttributes 次の画面) {
        ojt.実績を取り消す(new OJT番号(id), recordNumber);
        次の画面.addFlashAttribute(知らせ, "実績を取り消しました。");
        return new ModelAndView("redirect:/ojt/" + id);
    }

    /** 担当者と技能の名前を引けるようにする。 */
    private ModelAndView 共通(String 画面) {
        担当者一覧 候補 = 技能の照会.担当者();
        技能一覧 一覧 = 技能の照会.技能マップ().技能();
        return new ModelAndView(画面)
                .addObject("workers", 候補.値())
                .addObject("names", 候補.値().stream().collect(Collectors.toMap(担当者::コード, 担当者::氏名)))
                .addObject("skills", 一覧.値())
                .addObject("skillNames", 一覧.値().stream().collect(Collectors.toMap(技能::番号, 技能::名称)));
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反) {
        画面.addObject("error", 違反.getMessage());
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }
}
