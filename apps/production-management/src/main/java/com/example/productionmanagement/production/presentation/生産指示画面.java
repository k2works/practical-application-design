package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.master.domain.使用金型一覧;
import com.example.productionmanagement.planning.domain.対象週;
import java.time.format.DateTimeFormatter;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.production.application.現場の選択肢;
import com.example.productionmanagement.production.application.現場の選択肢の照会;
import com.example.productionmanagement.production.application.指示の付帯の照会;
import com.example.productionmanagement.production.application.生産指示の照会;
import com.example.productionmanagement.production.domain.生産指示;
import com.example.productionmanagement.production.domain.生産指示一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/** 生産指示の画面（S-07）。1 日の作業を、設備ごとに段取順で見る。 */
@Controller
public class 生産指示画面 {

    private static final DateTimeFormatter 確定の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final 生産指示の照会 照会;
    private final 指示の付帯の照会 付帯;
    private final 現場の選択肢の照会 選択肢の照会;

    public 生産指示画面(生産指示の照会 照会, 指示の付帯の照会 付帯, 現場の選択肢の照会 選択肢の照会) {
        this.照会 = 照会;
        this.付帯 = 付帯;
        this.選択肢の照会 = 選択肢の照会;
    }

    @GetMapping("/work-instructions")
    String 今日へ移る() {
        return "redirect:/work-instructions/" + 照会.今日();
    }

    @GetMapping("/work-instructions/{date}")
    ModelAndView 表示する(@PathVariable String date, @RequestParam(defaultValue = "") String machine) {
        try {
            LocalDate 日 = LocalDate.parse(date);
            List<設備の指示> すべて = 設備ごとに分ける(照会.日の指示(日), 選択肢の照会.選択肢(照会.今日()), 付帯.版(日));
            return new ModelAndView("production/work-instructions")
                    .addObject("choices", すべて)
                    .addObject("selected", machine)
                    .addObject("machines", すべて.stream()
                            .filter(設備 -> machine.isEmpty() || 設備.code().equals(machine)).toList())
                    .addObject("overdue", 日.equals(照会.今日()) ? 残りの表示(日, machine) : List.of())
                    .addObject("date", 日)
                    .addObject("previous", 日.minusDays(1))
                    .addObject("next", 日.plusDays(1));
        } catch (DateTimeException | 業務ルール違反 例外) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, null, 例外);
        }
    }

    private List<指示の表示> 残りの表示(LocalDate 今日, String 設備コード) {
        現場の選択肢 選択肢 = 選択肢の照会.選択肢(今日);
        List<生産指示> 残り = 照会.残っている指示(今日).値().stream()
                .filter(一つ -> 設備コード.isEmpty() || 一つ.予定().設備().値().equals(設備コード))
                .toList();
        使用金型一覧 金型 = 使用金型(残り);
        return 残り.stream()
                .map(一つ -> 指示の表示.作る(一つ, 選択肢, 金型.名称(一つ.製品(), 一つ.工程()), false))
                .toList();
    }

    /** 紙で渡す生産指示書（US-21）。week を指定すると、全設備の 1 週分。 */
    @GetMapping("/work-instructions/{date}/print")
    ModelAndView 指示書を出す(@PathVariable String date, @RequestParam(defaultValue = "") String machine,
            @RequestParam(defaultValue = "") String week) {
        try {
            LocalDate 日 = LocalDate.parse(date);
            List<指示書の1日> 日々 = week.isEmpty() ? List.of(指示書の日(日, machine)) : 週の指示書(new 対象週(日));
            return new ModelAndView("production/work-instructions-print")
                    .addObject("days", 日々.stream().filter(一日 -> !一日.machines().isEmpty()).toList())
                    .addObject("date", 日);
        } catch (DateTimeException | 業務ルール違反 例外) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, null, 例外);
        }
    }

    private List<指示書の1日> 週の指示書(対象週 週) {
        return 週.開始日().datesUntil(週.終了日().plusDays(1)).map(日 -> 指示書の日(日, "")).toList();
    }

    private 指示書の1日 指示書の日(LocalDate 日, String 設備コード) {
        版一覧 版 = 付帯.版(日);
        String 版の表示 = 版.最新()
                .map(最新 -> "第 %d 版（%s に確定）".formatted(最新.番号().番号(), 最新.確定日時().format(確定の形)))
                .orElse("");
        List<設備の指示> すべて = 設備ごとに分ける(照会.日の指示(日), 選択肢の照会.選択肢(照会.今日()), 版);
        return new 指示書の1日(日.toString(), 版の表示, すべて.stream()
                .filter(設備 -> 設備コード.isEmpty() || 設備.code().equals(設備コード)).toList());
    }

    private List<設備の指示> 設備ごとに分ける(生産指示一覧 指示, 現場の選択肢 選択肢, 版一覧 版) {
        使用金型一覧 金型 = 使用金型(指示.値());
        return 指示.値().stream()
                .collect(Collectors.groupingBy(一つ -> 一つ.予定().設備(), LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(組 -> new 設備の指示(組.getKey().値(), 選択肢.設備().名称(組.getKey()), 表示にする(組.getValue(), 選択肢, 金型, 版)))
                .toList();
    }

    private 使用金型一覧 使用金型(List<生産指示> 指示) {
        return 付帯.使用金型(指示.stream().map(生産指示::製品).toList());
    }

    private static List<指示の表示> 表示にする(List<生産指示> 指示, 現場の選択肢 選択肢, 使用金型一覧 金型, 版一覧 版) {
        return 指示.stream().map(一つ -> 指示の表示.作る(一つ, 選択肢, 金型.名称(一つ.製品(), 一つ.工程()),
                版.後から変わった(一つ.ロット(), 一つ.工順()))).toList();
    }
}
