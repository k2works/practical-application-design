package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.監査ログの照会;
import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * S-12 監査ログ。専務が期間・利用者・操作・対象で絞り込んで、時系列で見る（US-26）。照会専用で、変更の操作はない。
 * 期間を省くと、今日までの 7 日間を見せる。条件が正しくなければ、理由を示して、入力した値を残す。
 */
@Controller
public class 監査ログ画面 {

    private static final String 画面 = "security/audit-logs";
    private static final int 既定の日数 = 7;

    private final 監査ログの照会 照会;
    private final Clock 時計;

    監査ログ画面(監査ログの照会 照会, Clock 時計) {
        this.照会 = 照会;
        this.時計 = 時計;
    }

    @GetMapping("/audit-logs")
    public String 開く(@ModelAttribute 監査の絞り込みの指定 条件, Model model, HttpServletResponse response) {
        監査の絞り込みの指定 指定 = 期間を補う(条件);
        model.addAttribute("form", 指定);
        model.addAttribute("actions", 監査操作.values());
        model.addAttribute("maxItems", 監査ログの一覧.最大件数);
        model.addAttribute("maxDays", 監査の絞り込み.最大の日数);
        model.addAttribute("defaultDays", 既定の日数);
        try {
            model.addAttribute("result", 監査ログの応答.から(照会.照会する(指定.絞り込み())));
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            response.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        }
        return 画面;
    }

    /** 期間の両方が空なら、今日までの 7 日間にする。ほかの条件はそのまま残す。 */
    private 監査の絞り込みの指定 期間を補う(監査の絞り込みの指定 条件) {
        if (!空(条件.from()) || !空(条件.to())) {
            return 条件;
        }
        LocalDate 今日 = LocalDate.now(時計);
        return new 監査の絞り込みの指定(今日.minusDays(既定の日数 - 1L).toString(), 今日.toString(),
                条件.user(), 条件.action(), 条件.table(), 条件.recordId());
    }

    private static boolean 空(String 値) {
        return 値 == null || 値.isBlank();
    }
}
