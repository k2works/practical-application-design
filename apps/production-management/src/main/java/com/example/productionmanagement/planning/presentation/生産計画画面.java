package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.application.ロットの予定の登録;
import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.application.予定の選択肢の照会;
import com.example.productionmanagement.planning.application.生産計画の照会;
import com.example.productionmanagement.planning.application.計画の確定;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出荷期限一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 生産計画の画面（S-06）。ロットに予定日と設備を決め、週の計画を確定する。 */
@Controller
public class 生産計画画面 {

    private static final String 計画の一覧 = "redirect:/production-plans/";
    private static final String 知らせ = "message";

    private final 生産計画の照会 照会;
    private final 予定の選択肢の照会 選択肢の照会;
    private final ロットの予定の登録 予定の登録;
    private final 計画の確定 確定;

    public 生産計画画面(
            生産計画の照会 照会, 予定の選択肢の照会 選択肢の照会, ロットの予定の登録 予定の登録, 計画の確定 確定) {
        this.照会 = 照会;
        this.選択肢の照会 = 選択肢の照会;
        this.予定の登録 = 予定の登録;
        this.確定 = 確定;
    }

    @GetMapping("/production-plans")
    String 今週へ移る() {
        return 計画の一覧 + 照会.今週().開始日();
    }

    @GetMapping("/production-plans/{week}")
    ModelAndView 表示する(@PathVariable String week) {
        return 画面を作る(パスの週(week), UnaryOperator.identity());
    }

    @PostMapping("/production-lots/{number}/schedule")
    ModelAndView 予定する(@PathVariable String number, 予定の入力 入力, RedirectAttributes 次の画面) {
        対象週 週 = 週を読む(入力.week()).orElseGet(照会::今週);
        try {
            予定の登録.予定する(new ロット番号(number), 入力.読んだバージョン(), 入力.予定());
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(週, ロット -> ロット.number().equals(number) ? ロット.入力を残す(入力) : ロット), 違反);
        }
        次の画面.addFlashAttribute(知らせ, number + " の予定を保存しました。");
        return new ModelAndView(計画の一覧 + 週.開始日());
    }

    @PostMapping("/production-plans/{week}/confirm")
    ModelAndView 確定する(@PathVariable String week, @RequestParam(defaultValue = "false") boolean acceptLate,
            RedirectAttributes 次の画面) {
        対象週 週 = パスの週(week);
        try {
            次の画面.addFlashAttribute(知らせ, "第 " + 確定.確定する(週, acceptLate).番号().番号() + " 版を確定しました。");
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(週, UnaryOperator.identity()), 違反);
        }
        return new ModelAndView(計画の一覧 + 週.開始日());
    }

    private ModelAndView 画面を作る(対象週 週, UnaryOperator<ロットの予定の表示> 直し方) {
        予定の選択肢 選択肢 = 選択肢の照会.選択肢();
        出荷期限一覧 期限 = 照会.出荷期限();
        List<ロットの予定の表示> 週のロット = 表示にする(照会.週のロット(週), 期限, 選択肢, 直し方);
        List<ロットの予定の表示> 予定のないロット = 表示にする(照会.予定のないロット(), 期限, 選択肢, 直し方);
        return new ModelAndView("planning/production-plan")
                .addObject("week", 週.開始日())
                .addObject("weekEnd", 週.終了日())
                .addObject("previous", 週.開始日().minusWeeks(1))
                .addObject("next", 週.開始日().plusWeeks(1))
                .addObject("lots", 週のロット)
                .addObject("unscheduled", 予定のないロット)
                .addObject("warnings", 週のロット.stream().filter(ロットの予定の表示::late).toList())
                .addObject("versions", 照会.版(週).値().stream().map(版の表示::作る).toList());
    }

    private static List<ロットの予定の表示> 表示にする(
            ロット一覧 ロット, 出荷期限一覧 期限, 予定の選択肢 選択肢, UnaryOperator<ロットの予定の表示> 直し方) {
        return ロット.値().stream().map(一つ -> 直し方.apply(ロットの予定の表示.作る(一つ, 期限, 選択肢))).toList();
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反) {
        画面.addObject("error", 違反.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private static 対象週 パスの週(String 週) {
        return 週を読む(週).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static Optional<対象週> 週を読む(String 週) {
        try {
            return Optional.of(new 対象週(LocalDate.parse(週)));
        } catch (DateTimeException | 業務ルール違反 _) {
            return Optional.empty();
        }
    }
}
