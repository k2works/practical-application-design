package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.application.予定の選択肢の照会;
import com.example.productionmanagement.planning.application.段取順の並べ替え;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.段取の並び;
import com.example.productionmanagement.planning.domain.段取の向き;
import com.example.productionmanagement.planning.domain.段取の移動;
import com.example.productionmanagement.planning.domain.段取の行;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 段取順の画面（S-06 のレーン）。同じ設備と日の作業を、前後に動かす。 */
@Controller
public class 段取順画面 {

    private final 段取順の並べ替え 並べ替え;
    private final 予定の選択肢の照会 選択肢の照会;

    public 段取順画面(段取順の並べ替え 並べ替え, 予定の選択肢の照会 選択肢の照会) {
        this.並べ替え = 並べ替え;
        this.選択肢の照会 = 選択肢の照会;
    }

    @GetMapping("/setup-orders/{date}")
    ModelAndView 表示する(@PathVariable String date, @RequestParam(defaultValue = "") String machine) {
        return 画面を作る(日を読む(date), machine);
    }

    @PostMapping("/setup-orders/{date}")
    ModelAndView 入れ替える(@PathVariable String date, 並べ替えの入力 入力, RedirectAttributes 次の画面) {
        LocalDate 日 = 日を読む(date);
        段取の移動 移動 = new 段取の移動(new ロット番号(入力.lot()), 入力.sequence(),
                入力.earlier() ? 段取の向き.前 : 段取の向き.後, 入力.seen());
        try {
            並べ替え.入れ替える(日, new 設備コード(入力.machine()), 移動);
        } catch (登録済み 違反) {
            return 断る(日, 入力.machine(), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(日, 入力.machine(), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute("message", 入力.lot() + " の段取順を変えました。");
        ModelAndView 次 = new ModelAndView("redirect:/setup-orders/{date}");
        次.addObject("date", 日.toString());
        次.addObject("machine", 入力.machine());
        return 次;
    }

    private ModelAndView 断る(LocalDate 日, String 設備, 業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 画面を作る(日, 設備).addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }

    private ModelAndView 画面を作る(LocalDate 日, String 設備) {
        予定の選択肢 選択肢 = 選択肢の照会.選択肢();
        ModelAndView 画面 = new ModelAndView("planning/setup-orders")
                .addObject("date", 日)
                .addObject("previous", 日.minusDays(1))
                .addObject("next", 日.plusDays(1))
                .addObject("week", new 対象週(日).開始日())
                .addObject("machines", 選択肢.設備().値().stream().map(設備の表示::作る).toList())
                .addObject("selected", 設備)
                .addObject("lines", List.of());
        if (!設備.isEmpty()) {
            段取の並び 並び = 並べ替え.並び(日, new 設備コード(設備));
            画面.addObject("lines", 表示にする(並び, 選択肢)).addObject("seen", 並び.目印());
        }
        return 画面;
    }

    /** 前の作業と同じ金型が続くところに印を付ける。 */
    private List<段取の表示> 表示にする(段取の並び 並び, 予定の選択肢 選択肢) {
        List<段取の表示> 表示 = new ArrayList<>();
        for (段取の行 行 : 並び.値()) {
            String 金型 = 並べ替え.使用金型(行.製品(), 行.工程());
            boolean 同じ = !金型.isEmpty() && !表示.isEmpty() && 表示.getLast().mold().equals(金型);
            表示.add(new 段取の表示(行.予定().段取順(), 行.ロット().値(), 行.工順(),
                    選択肢.製品().選ぶ(行.製品()).内容().名称().値(), 行.数量(),
                    ロットの内訳.作る(行.対応(), 行.数量()), 選択肢.工程().名称(行.工程()), 金型, 同じ, 行.動かせる()));
        }
        return 表示;
    }

    private static LocalDate 日を読む(String 日) {
        try {
            LocalDate 読んだ日 = LocalDate.parse(日);
            if (対象週.扱える(読んだ日)) {
                return 読んだ日;
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (DateTimeException 例外) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, null, 例外);
        }
    }
}
