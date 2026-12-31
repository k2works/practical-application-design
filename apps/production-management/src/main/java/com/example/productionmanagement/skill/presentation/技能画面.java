package com.example.productionmanagement.skill.presentation;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.skill.application.技能の記録と照会;
import com.example.productionmanagement.skill.domain.作業標準;
import com.example.productionmanagement.skill.domain.作業標準一覧;
import com.example.productionmanagement.skill.domain.技能;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能番号;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/** 技能マップと作業標準の画面。 */
@Controller
public class 技能画面 {

    private static final String 知らせ = "message";
    private static final String 一覧へ = "redirect:/skills";

    private final 技能の記録と照会 照会;

    public 技能画面(技能の記録と照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/skills")
    ModelAndView 表示する() {
        担当者一覧 候補 = 照会.担当者();
        return new ModelAndView("skill/skills")
                .addObject("map", 照会.技能マップ())
                .addObject("workers", 候補.値())
                .addObject("names", 候補.値().stream()
                        .collect(Collectors.toMap(担当者::コード, 担当者::氏名)))
                .addObject("levels", 技能レベル.values());
    }

    @PostMapping("/skills")
    ModelAndView 技能を登録する(@RequestParam String name, RedirectAttributes 次の画面) {
        try {
            照会.技能を登録する(name);
        } catch (業務ルール違反 違反) {
            return 断る(表示する(), 違反);
        }
        次の画面.addFlashAttribute(知らせ, "技能「" + name.strip() + "」を登録しました。");
        return new ModelAndView(一覧へ);
    }

    @PostMapping("/skills/levels")
    ModelAndView レベルを記録する(習熟の入力 入力, RedirectAttributes 次の画面) {
        try {
            照会.レベルを記録する(入力.記録());
        } catch (業務ルール違反 違反) {
            return 断る(表示する(), 違反);
        }
        次の画面.addFlashAttribute(知らせ, "レベルを記録しました。");
        return new ModelAndView(一覧へ);
    }

    @GetMapping("/skills/{id}")
    ModelAndView 作業標準を表示する(@PathVariable int id) {
        技能番号 番号 = new 技能番号(id);
        技能 対象 = 照会.技能マップ().技能().探す(番号)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        作業標準一覧 版 = 照会.作業標準(番号);
        return new ModelAndView("skill/standard")
                .addObject("skill", 対象)
                .addObject("standards", 版.値())
                .addObject("latest", 版.最新の版());
    }

    @PostMapping("/skills/{id}/standard")
    ModelAndView 作業標準を直す(@PathVariable int id, @RequestParam int version, @RequestParam String text,
            RedirectAttributes 次の画面) {
        try {
            照会.作業標準を直す(new 作業標準(new 技能番号(id), version + 1, text));
        } catch (業務ルール違反 違反) {
            // 版は進めずに返す。もう一度押しても、先の人の変更を消さない。
            ModelAndView 画面 = 照会.技能マップ().技能().探す(new 技能番号(id)).isPresent()
                    ? 作業標準を表示する(id).addObject("draft", text).addObject("latest", version)
                    : 表示する();
            return 断る(画面, 違反);
        }
        次の画面.addFlashAttribute(知らせ,
                "作業標準を版 " + (version + 1) + " として登録しました。");
        return new ModelAndView("redirect:/skills/" + id);
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反) {
        画面.addObject("error", 違反.getMessage());
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }
}
