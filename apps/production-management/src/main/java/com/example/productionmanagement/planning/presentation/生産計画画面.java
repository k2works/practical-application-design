package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.完了工順一覧;
import com.example.productionmanagement.planning.domain.計画行;
import com.example.productionmanagement.planning.domain.版一覧;
import java.util.Objects;
import java.util.Comparator;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.application.版の中身;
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

    public 生産計画画面(生産計画の照会 照会, 予定の選択肢の照会 選択肢の照会, ロットの予定の登録 予定の登録,
            計画の確定 確定) {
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

    @GetMapping("/production-plans/{week}/versions/{number}")
    ModelAndView 版を表示する(@PathVariable String week, @PathVariable int number) {
        対象週 週 = パスの週(week);
        版の中身 中身 = 照会.版の中身(週, number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        予定の選択肢 選択肢 = 選択肢の照会.選択肢();
        return new ModelAndView("planning/plan-version")
                .addObject("week", 週.開始日())
                .addObject("version", 版の表示.作る(中身.版(), 中身.差分().値().size()))
                .addObject("changes", 違いにする(中身, 選択肢))
                .addObject("rows", 版の行にする(中身, 選択肢));
    }

    private static List<版の表示> 版の一覧(版一覧 版) {
        return 版.値().stream()
                .map(一つ -> 版の表示.作る(一つ, 版.差分(一つ.番号().番号()).値().size()))
                .toList();
    }

    private static List<版の違いの表示> 違いにする(版の中身 中身, 予定の選択肢 選択肢) {
        return 中身.差分().値().stream().map(違い -> {
            計画行 行 = 違い.対象();
            生産ロット ロット = 中身のロット(中身, 行);
            return new 版の違いの表示(違い.区分().name(), 行.ロット番号().値(),
                    選択肢.製品().選ぶ(ロット.製品コード()).内容().名称().値(), 工程名(ロット, 行.工順(), 選択肢),
                    予定の文(違い.前()), 予定の文(違い.後()));
        }).toList();
    }

    private static String 予定の文(計画行 行) {
        if (行 == null) {
            return "なし";
        }
        return "%s %s %s番目 %d 個".formatted(行.予定().予定日(), 行.予定().設備().値(),
                Objects.toString(行.予定().段取順(), "-"), 行.数量());
    }

    private static 生産ロット 中身のロット(版の中身 中身, 計画行 行) {
        return 中身.ロット().値().stream()
                .filter(一つ -> 一つ.番号().equals(行.ロット番号())).findFirst().orElseThrow();
    }

    /** 設備、予定日、段取順の順に並べる。 */
    private static List<版の行の表示> 版の行にする(版の中身 中身, 予定の選択肢 選択肢) {
        return 中身.版().行().値().stream().map(行 -> {
            生産ロット ロット = 中身のロット(中身, 行);
            return new 版の行の表示(行.予定().設備().値(), 行.予定().予定日().toString(), 行.予定().段取順(),
                    行.ロット番号().値(), 選択肢.製品().選ぶ(ロット.製品コード()).内容().名称().値(),
                    工程名(ロット, 行.工順(), 選択肢), 行.数量());
        }).sorted(Comparator.comparing(版の行の表示::machine)
                .thenComparing(版の行の表示::date)
                .thenComparingInt(版の行の表示::order)).toList();
    }

    private static String 工程名(生産ロット ロット, int 工順, 予定の選択肢 選択肢) {
        return ロット.工程().値().stream()
                .filter(一工程 -> 一工程.工順() == 工順)
                .map(一工程 -> 選択肢.工程().名称(一工程.工程コード()))
                .findFirst().orElseThrow();
    }

    private ModelAndView 画面を作る(対象週 週, UnaryOperator<ロットの予定の表示> 直し方) {
        予定の選択肢 選択肢 = 選択肢の照会.選択肢();
        出荷期限一覧 期限 = 照会.出荷期限();
        List<ロットの予定の表示> 週のロット = 表示にする(照会.週のロット(週), 期限, 選択肢, 直し方);
        List<ロットの予定の表示> 予定のないロット = 表示にする(照会.予定のないロット(), 期限, 選択肢, 直し方);
        List<ロットの予定の表示> 持ち越し = 表示にする(照会.持ち越しロット(週), 期限, 選択肢, 直し方);
        return new ModelAndView("planning/production-plan")
                .addObject("carried", 持ち越し)
                .addObject("week", 週.開始日())
                .addObject("weekEnd", 週.終了日())
                .addObject("previous", 週.開始日().minusWeeks(1))
                .addObject("next", 週.開始日().plusWeeks(1))
                .addObject("lots", 週のロット)
                .addObject("unscheduled", 予定のないロット)
                .addObject("warnings", 週のロット.stream().filter(ロットの予定の表示::late).toList())
                .addObject("partials", 照会.一部完了のロット().値().stream()
                        .map(ロット -> new 一部完了の表示(ロット.番号().値(),
                                選択肢.製品().選ぶ(ロット.製品コード()).内容().名称().値(), ロット.数量(),
                                String.valueOf(ロット.バージョン()), 照会.続行できる(ロット), ロット.工程().続行中(), 照会.分けられる(ロット)))
                        .toList())
                .addObject("versions", 版の一覧(照会.版(週)))
                .addObject("waiting", 照会.処置待ちの件数());
    }

    private List<ロットの予定の表示> 表示にする(
            ロット一覧 ロット, 出荷期限一覧 期限, 予定の選択肢 選択肢, UnaryOperator<ロットの予定の表示> 直し方) {
        完了工順一覧 終わった = 照会.終わった工順(ロット);
        return ロット.値().stream().map(一つ -> 直し方.apply(
                ロットの予定の表示.作る(一つ, 期限, 選択肢, 終わった.ロットの(一つ.番号())))).toList();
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
