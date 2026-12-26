package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.仕上見込み;
import com.example.productionmanagement.metrics.application.ロットの影響;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Objects;
import com.example.productionmanagement.metrics.application.進捗の照会;
import com.example.productionmanagement.metrics.domain.対象週;
import com.example.productionmanagement.metrics.domain.工程の進捗一覧;
import com.example.productionmanagement.metrics.domain.工程実績日報;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.metrics.domain.進捗の条件;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 進捗ボード（S-09）と工程実績日報。 */
@Controller
public class 進捗画面 {

    private static final DateTimeFormatter 時刻 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final 進捗の照会 照会;

    public 進捗画面(進捗の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/progress")
    ModelAndView ボード(進捗の入力 入力) {
        LocalDateTime 現在 = 照会.現在();
        try {
            対象週 週 = 対象週.含む(入力.日(現在.toLocalDate()));
            return ボードの画面(入力, 週, 照会.進捗(new 進捗の条件(週, 入力.machine(), 入力.product())), 現在);
        } catch (業務ルール違反 違反) {
            return 断る(ボードの画面(入力, 対象週.含む(現在.toLocalDate()), new 工程の進捗一覧(List.of()), 現在), 違反);
        }
    }

    @GetMapping("/progress/lots/{number}")
    ModelAndView ロット(@PathVariable String number) {
        ロットの影響 影響 = 照会.影響(number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDate 今日 = 照会.現在().toLocalDate();
        return new ModelAndView("metrics/lot-impact")
                .addObject("lot", number)
                .addObject("product", 影響.工程().値().getFirst().品名())
                .addObject("shortage", 影響.工程().不足数())
                .addObject("forecast", 見込みの文(影響.見込み()))
                .addObject("orders", 影響.受注().値().stream()
                        .map(明細 -> 影響する受注の表示.作る(明細, 影響.見込み()))
                        .toList())
                .addObject("processes", 影響.工程().値().stream().map(工程 -> 工程の進捗の表示.作る(工程, 今日)).toList());
    }

    private static String 見込みの文(仕上見込み 見込み) {
        if (見込み.作り終えた()) {
            return "作り終えています";
        }
        return Objects.toString(見込み.日(), "予定のない工程があります");
    }

    @GetMapping("/progress/daily-report")
    ModelAndView 日報(進捗の入力 入力) {
        LocalDate 今日 = 照会.現在().toLocalDate();
        try {
            LocalDate 日 = 入力.日(今日);
            return 日報の画面(日, 照会.日報(日));
        } catch (業務ルール違反 違反) {
            return 断る(日報の画面(今日, new 工程実績日報(List.of())), 違反);
        }
    }

    private ModelAndView ボードの画面(進捗の入力 入力, 対象週 週, 工程の進捗一覧 進捗, LocalDateTime 現在) {
        LocalDate 今日 = 現在.toLocalDate();
        return new ModelAndView("metrics/progress")
                .addObject("input", 入力)
                .addObject("start", 週.開始().toString())
                .addObject("end", 週.終了().toString())
                .addObject("now", 現在.format(時刻))
                .addObject("machines", 選択肢にする(照会.設備の候補()))
                .addObject("products", 選択肢にする(照会.製品の候補()))
                .addObject("lateCount", 進捗.遅れの件数(今日))
                .addObject("processes", 進捗.値().stream().map(工程 -> 工程の進捗の表示.作る(工程, 今日)).toList());
    }

    private static ModelAndView 日報の画面(LocalDate 日, 工程実績日報 日報) {
        return new ModelAndView("metrics/daily-report")
                .addObject("date", 日.toString())
                .addObject("rows", 日報.値())
                .addObject("totalQuantity", 日報.加工数の合計())
                .addObject("totalSetup", 日報.段取時間の合計());
    }

    private static List<候補の表示> 選択肢にする(絞り込みの候補一覧 候補) {
        return 候補.値().stream().map(候補の表示::作る).toList();
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反) {
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面.addObject("error", 違反.getMessage());
    }
}
