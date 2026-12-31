package com.example.accounting.statement.presentation;

import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.statement.application.財務諸表の照会;
import com.example.accounting.statement.application.財務諸表の出力;
import com.example.accounting.statement.application.集計の範囲;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * 財務諸表の画面（S-08）。
 * 見られる役割は、試算表と同じ（UI 設計 5.1）。
 */
@Controller
public class 財務諸表画面 {

    private static final String 損益計算書の指定 = "損益計算書";

    private final 財務諸表の照会 照会;
    private final 財務諸表の出力 出力;
    private final Clock clock;

    public 財務諸表画面(財務諸表の照会 照会, 財務諸表の出力 出力, Clock clock) {
        this.照会 = 照会;
        this.出力 = 出力;
        this.clock = clock;
    }

    /** 印刷の前に監査ログに残す。残せたときだけ、画面が印刷を開く。 */
    @必要な操作(操作.試算表の照会)
    @PostMapping("/financial-statements/print")
    ResponseEntity<Void> 印刷を残す(@ModelAttribute 印刷の指定 指定, Principal principal) {
        try {
            String 残す指定 = 指定.指定();
            if (照会.選べる月の末日().stream().noneMatch(末日 -> 末日.toString().equals(指定.to()))) {
                return ResponseEntity.unprocessableContent().build();
            }
            出力.印刷を残す(指定.帳票(), 残す指定, new 操作者(principal.getName()));
        } catch (業務ルール違反 _) {
            return ResponseEntity.unprocessableContent().build();
        }
        return ResponseEntity.noContent().build();
    }

    /** 月を指定しなければ、締めていない最初の月を示す。 */
    @必要な操作(操作.試算表の照会)
    @GetMapping("/financial-statements")
    ModelAndView 表示する(@RequestParam(name = "to", defaultValue = "") String 末日,
            @RequestParam(name = "view", defaultValue = "貸借対照表") String 表,
            @RequestParam(name = "span", defaultValue = "月次") String 範囲, Principal principal) {
        List<月の欄> 月 = 照会.選べる月の末日().stream().map(月の欄::末日から作る).toList();
        ModelAndView 画面 = new ModelAndView("statement/financial-statements")
                .addObject("loginId", principal.getName())
                .addObject("months", 月)
                .addObject("to", 末日)
                .addObject("view", 表)
                .addObject("span", 範囲);
        try {
            決める(末日).ifPresent(日付 -> {
                画面.addObject("to", 日付.toString());
                結果を足す(画面, 日付, 表, 範囲);
            });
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

    /** 表と範囲の指定が一覧にないときは、貸借対照表と月次にする。 */
    private void 結果を足す(ModelAndView 画面, LocalDate 末日, String 表, String 範囲) {
        if (損益計算書の指定.equals(表)) {
            集計の範囲 集計 = 集計の範囲.累計.name().equals(範囲) ? 集計の範囲.累計 : 集計の範囲.月次;
            画面.addObject("income", 損益計算書の表示.結果から作る(照会.損益計算書を作る(末日, 集計), 末日));
            return;
        }
        画面.addObject("statement", 貸借対照表の表示.結果から作る(照会.貸借対照表を作る(末日), 末日));
    }
}
