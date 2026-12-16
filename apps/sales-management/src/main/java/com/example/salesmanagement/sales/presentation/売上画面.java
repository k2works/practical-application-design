package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.application.売上の集計の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * S-10 売上。専務が期間（日・週・月・任意）を選んで、合計・前期比・区分別・商品別を見る（US-20）。
 * 条件を省くと、今日の日を見せる。期間が正しくなければ、理由を示して、入力した値を残す。
 */
@Controller
public class 売上画面 {

    private static final String 画面 = "sales/dashboard";

    private final 売上の集計の照会 照会;
    private final Clock 時計;

    売上画面(売上の集計の照会 照会, Clock 時計) {
        this.照会 = 照会;
        this.時計 = 時計;
    }

    @GetMapping("/sales-dashboard")
    public String 開く(@ModelAttribute 期間の指定 条件, @RequestParam(required = false) String csv,
            Model model, HttpServletResponse response) {
        期間の指定 指定 = 条件.空() ? new 期間の指定("day", LocalDate.now(時計).toString(), null, null) : 条件;
        model.addAttribute("form", 指定);
        model.addAttribute("csvTooLarge", "too-large".equals(csv));
        try {
            model.addAttribute("summary", 集計の応答.から(照会.照会する(指定.期間())));
            model.addAttribute("csvQuery", 指定);
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            response.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        }
        return 画面;
    }
}
