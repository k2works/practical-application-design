package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * 合計残高試算表の画面（S-06）。
 */
@Controller
public class 試算表画面 {

    private final 試算表の照会 照会;
    private final Clock clock;

    public 試算表画面(試算表の照会 照会, Clock clock) {
        this.照会 = 照会;
        this.clock = clock;
    }

    /** 期間を指定しなければ、今日に近い月を示す。 */
    @必要な操作(操作.試算表の照会)
    @GetMapping("/trial-balance")
    ModelAndView 表示する(
            @RequestParam(name = "from", defaultValue = "") String 開始日,
            @RequestParam(name = "to", defaultValue = "") String 終了日, Principal principal) {
        会計期間の一覧 一覧 = 照会.選べる期間();
        ModelAndView 画面 = new ModelAndView("ledger/trial-balance")
                .addObject("loginId", principal.getName())
                .addObject("months", 一覧.値().stream().map(月の選択肢::期間から作る).toList())
                .addObject("from", 開始日)
                .addObject("to", 終了日);
        try {
            期間を決める(一覧, 開始日, 終了日).ifPresent(期間 -> 結果を足す(画面, 期間));
        } catch (業務ルール違反 e) {
            画面.addObject("error", e.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 画面;
    }

    private Optional<照会する期間> 期間を決める(会計期間の一覧 一覧, String 開始日, String 終了日) {
        if (開始日.isEmpty() && 終了日.isEmpty()) {
            return 照会する期間.初めに示す(一覧, LocalDate.now(clock));
        }
        return Optional.of(照会する期間.選ぶ(一覧, 日付を読む(開始日), 日付を読む(終了日)));
    }

    private void 結果を足す(ModelAndView 画面, 照会する期間 期間) {
        画面.addObject("from", 期間.範囲().開始日().toString())
                .addObject("to", 期間.範囲().終了日().toString())
                .addObject("trialBalance", 試算表の表示.結果から作る(照会.照会する(期間)));
    }

    private static LocalDate 日付を読む(String 文字) {
        try {
            return LocalDate.parse(文字);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反(照会する期間.一覧にない().getMessage(), e);
        }
    }
}
