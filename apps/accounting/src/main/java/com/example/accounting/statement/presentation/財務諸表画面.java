package com.example.accounting.statement.presentation;

import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.statement.application.財務諸表の照会;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * 財務諸表の画面（S-08）。
 * 見られる役割は、試算表と同じ（UI 設計 5.1）。
 */
@Controller
public class 財務諸表画面 {

    private final 財務諸表の照会 照会;
    private final Clock clock;

    public 財務諸表画面(財務諸表の照会 照会, Clock clock) {
        this.照会 = 照会;
        this.clock = clock;
    }

    /** 月を指定しなければ、今日に近い月を示す。 */
    @必要な操作(操作.試算表の照会)
    @GetMapping("/financial-statements")
    ModelAndView 表示する(@RequestParam(name = "to", defaultValue = "") String 末日, Principal principal) {
        List<月の欄> 月 = 照会.選べる月の末日().stream().map(月の欄::末日から作る).toList();
        ModelAndView 画面 = new ModelAndView("statement/financial-statements")
                .addObject("loginId", principal.getName())
                .addObject("months", 月)
                .addObject("to", 末日);
        try {
            決める(末日).ifPresent(日付 -> 結果を足す(画面, 日付));
        } catch (業務ルール違反 e) {
            画面.addObject("error", e.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 画面;
    }

    private Optional<LocalDate> 決める(String 末日) {
        if (末日.isEmpty()) {
            return 照会.初めに示す末日(LocalDate.now(clock));
        }
        try {
            return Optional.of(LocalDate.parse(末日));
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("期間は、一覧の月から選んでください。", e);
        }
    }

    private void 結果を足す(ModelAndView 画面, LocalDate 末日) {
        画面.addObject("statement", 貸借対照表の表示.結果から作る(照会.貸借対照表を作る(末日), 末日))
                .addObject("to", 末日.toString());
    }
}
