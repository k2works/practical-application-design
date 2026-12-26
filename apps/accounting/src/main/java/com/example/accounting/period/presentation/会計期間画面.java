package com.example.accounting.period.presentation;

import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.period.domain.会計年度;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 会計期間の画面（S-10）。
 */
@Controller
public class 会計期間画面 {

    private final 会計年度の作成 作成;

    public 会計期間画面(会計年度の作成 作成) {
        this.作成 = 作成;
    }

    @必要な操作(操作.会計期間の照会)
    @GetMapping("/fiscal-periods")
    ModelAndView 表示する(Principal principal) {
        return 画面("", principal);
    }

    /** 誤りがあれば、入力を残したまま同じ画面に理由を示す。 */
    @必要な操作(操作.会計年度の作成)
    @PostMapping("/fiscal-periods")
    ModelAndView 作成する(@RequestParam("startDate") String 開始日, Principal principal, RedirectAttributes redirect) {
        try {
            会計年度 年度 = 作成.作る(日付を読む(開始日), new 操作者(principal.getName()));
            redirect.addFlashAttribute("message", "%sの会計年度と 12 の期間を作成しました。".formatted(年度.名称()));
            return new ModelAndView("redirect:/fiscal-periods");
        } catch (業務ルール違反 e) {
            ModelAndView やり直し = 画面(開始日, principal).addObject("error", e.getMessage());
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
    }

    private static LocalDate 日付を読む(String 文字) {
        try {
            return LocalDate.parse(文字);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("年度の開始日を入力してください。", e);
        }
    }

    private ModelAndView 画面(String 開始日, Principal principal) {
        return new ModelAndView("period/fiscal-periods")
                .addObject("loginId", principal.getName())
                .addObject("startDate", 開始日)
                .addObject("periods", 期間の表示());
    }

    private List<会計期間の表示> 期間の表示() {
        Map<決算期, String> 名称 = 作成.年度の一覧を見る().値().stream()
                .collect(Collectors.toMap(会計年度::番号, 会計年度::名称));
        return 作成.期間の一覧を見る().値().stream()
                .map(期間 -> 会計期間の表示.期間から作る(名称.get(期間.番号().決算期()), 期間))
                .toList();
    }
}
