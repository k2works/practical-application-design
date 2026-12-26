package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.application.検査の照会;
import com.example.productionmanagement.quality.application.検査の登録;
import com.example.productionmanagement.quality.application.検査の選択肢;
import com.example.productionmanagement.quality.application.検査の選択肢の照会;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査待ち;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.現場の端末;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 検査登録の画面（S-10）。検査待ちのロットを一覧し、合格数と不合格数を登録する。 */
@Controller
public class 検査画面 {

    private final 検査の照会 照会;
    private final 検査の登録 登録;
    private final 検査の選択肢の照会 選択肢の照会;
    private final 現場の端末 端末;

    public 検査画面(検査の照会 照会, 検査の登録 登録, 検査の選択肢の照会 選択肢の照会, 現場の端末 端末) {
        this.照会 = 照会;
        this.登録 = 登録;
        this.選択肢の照会 = 選択肢の照会;
        this.端末 = 端末;
    }

    @GetMapping("/inspections")
    ModelAndView 一覧する() {
        製品一覧 製品 = 選択肢の照会.選択肢().製品();
        return new ModelAndView("quality/inspections").addObject("lots",
                照会.検査待ちのロット().stream().map(待ち -> 検査待ちの表示.作る(待ち, 製品)).toList());
    }

    @GetMapping("/production-lots/{number}/inspection")
    ModelAndView 表示する(@PathVariable String number) {
        return 画面を作る(ロットを探す(number), 検査の入力.空());
    }

    @PostMapping("/production-lots/{number}/inspection")
    ModelAndView 登録する(@PathVariable String number, 検査の入力 入力, RedirectAttributes 次の画面) {
        検査待ち 待ち = ロットを探す(number);
        try {
            検査 検査 = 登録.登録する(待ち.ロット(), 入力.内容());
            端末.担当者を覚える(検査.内容().検査者().値());
            次の画面.addFlashAttribute("message", 知らせ(number, 検査));
        } catch (登録済み 違反) {
            return 断る(待ち, 入力, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(待ち, 入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return new ModelAndView("redirect:/inspections");
    }

    private static String 知らせ(String 番号, 検査 検査) {
        String 合格 = 番号 + " の検査を登録し、合格した " + 検査.内容().数().合格() + " 個を製品在庫に計上しました。";
        if (検査.内容().数().不合格() == 0) {
            return 合格;
        }
        return 合格 + "不合格の " + 検査.内容().数().不合格() + " 個は、生産管理課の処置を待ちます。";
    }

    private ModelAndView 断る(検査待ち 待ち, 検査の入力 入力, 業務ルール違反 違反, HttpStatus 応答) {
        ModelAndView 画面 = 画面を作る(待ち, 入力.入れ直す());
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private ModelAndView 画面を作る(検査待ち 待ち, 検査の入力 入力) {
        検査の選択肢 選択肢 = 選択肢の照会.選択肢();
        return new ModelAndView("quality/inspection")
                .addObject("lot", 検査待ちの表示.作る(待ち, 選択肢.製品()))
                .addObject("inspectors", 端末.担当者の欄(選択肢.担当者().選べる人(), 入力.inspector()))
                .addObject("input", 入力)
                .addObject("result", 照会.済んだ検査(待ち.ロット()).map(検査 -> 検査の表示.作る(検査, 選択肢.担当者())).orElse(null));
    }

    private 検査待ち ロットを探す(String 番号) {
        return 照会.検査するロット(new ロット番号(番号))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
