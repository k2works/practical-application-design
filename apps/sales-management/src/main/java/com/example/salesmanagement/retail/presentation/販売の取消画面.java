package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.取消の一覧の照会;
import com.example.salesmanagement.retail.application.店頭販売の取消;
import com.example.salesmanagement.retail.domain.取消の理由;
import com.example.salesmanagement.retail.domain.販売の一覧;
import com.example.salesmanagement.retail.domain.販売の取消;
import com.example.salesmanagement.retail.domain.販売の概要;
import com.example.salesmanagement.retail.domain.販売の明細の一覧;
import com.example.salesmanagement.shared.権限違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.記録の対象;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * S-03 販売の取消。ある日の販売の一覧から選び、理由を選んで取り消す（US-14）。
 * 前日以前は専務だけ。権限のない操作は 403 で断り、監査ログに拒否を残す。
 */
@Controller
@RequestMapping("/retail-sales/cancel")
public class 販売の取消画面 {

    private static final String 画面 = "retail/cancel";
    private static final String 画面のパス = "/retail-sales/cancel";

    private final 取消の一覧の照会 一覧;
    private final 店頭販売の取消 取消;
    private final 監査の記録 監査;

    public 販売の取消画面(取消の一覧の照会 一覧, 店頭販売の取消 取消, 監査の記録 監査) {
        this.一覧 = 一覧;
        this.取消 = 取消;
        this.監査 = 監査;
    }

    @GetMapping
    public String 開く(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String selected,
            @RequestParam(required = false) String cancelled,
            Model model) {
        LocalDate 日 = date == null ? 一覧.今日() : date;
        販売の一覧 販売 = 表示を用意する(model, 日);
        model.addAttribute("selected", selected);
        販売の概要 選んだ = 選んだ販売(販売, selected);
        model.addAttribute("selectedRow", 選んだ);
        model.addAttribute("lines", 選んだ == null ? new 販売の明細の一覧(List.of()) : 一覧.明細(日, selected));
        model.addAttribute("cancelled", cancelled);
        return 画面;
    }

    @PostMapping
    public String 取り消す(@ModelAttribute 取消の入力 入力, Model model, HttpServletResponse 応答) {
        try {
            取消.取り消す(入力.number(), new 販売の取消(取消の理由.名称から(入力.reason()), 入力.note()));
        } catch (権限違反 違反) {
            監査.記録する(監査操作.拒否, new 記録の対象("店頭販売データ", 入力.number()), 違反.getMessage());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 違反.getMessage(), 違反);
        } catch (業務ルール違反 違反) {
            return 直す画面(入力, 違反, model, 応答);
        }
        UriComponentsBuilder 戻り先 = UriComponentsBuilder.fromPath(画面のパス);
        if (入力.date() != null) {
            戻り先.queryParam("date", 入力.date());
        }
        return "redirect:" + 戻り先.queryParam("cancelled", 入力.number()).build().toUriString();
    }

    /** 理由を直して、もう一度取り消せるように、同じ画面を示す。 */
    private String 直す画面(取消の入力 入力, 業務ルール違反 違反, Model model, HttpServletResponse 応答) {
        販売の一覧 販売 = 表示を用意する(model, 入力.date() == null ? 一覧.今日() : 入力.date());
        model.addAttribute("selected", 入力.number());
        販売の概要 選んだ = 選んだ販売(販売, 入力.number());
        model.addAttribute("selectedRow", 選んだ);
        model.addAttribute("lines", 選んだ == null ? new 販売の明細の一覧(List.of()) : 一覧.明細(販売の日(入力), 入力.number()));
        model.addAttribute("error", 違反.getMessage());
        応答.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        return 画面;
    }

    private LocalDate 販売の日(取消の入力 入力) {
        return 入力.date() == null ? 一覧.今日() : 入力.date();
    }

    /** 選んだ販売の行。取り消す前に、時刻・顧客・合計を見せるため。 */
    private static 販売の概要 選んだ販売(販売の一覧 販売, String 番号) {
        return 番号 == null ? null : 販売.番号の販売(番号).orElse(null);
    }

    private 販売の一覧 表示を用意する(Model model, LocalDate 日) {
        販売の一覧 販売;
        try {
            販売 = 一覧.一覧(日);
            model.addAttribute("rows", 販売);
        } catch (権限違反 違反) {
            監査.記録する(監査操作.拒否, new 記録の対象("店頭販売データ", "日付 " + 日), 違反.getMessage());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 違反.getMessage(), 違反);
        }
        model.addAttribute("date", 日);
        model.addAttribute("today", 一覧.今日());
        model.addAttribute("canPickDate", 一覧.日付を選べる());
        model.addAttribute("reasons", Arrays.stream(取消の理由.values()).map(Enum::name).toList());
        return 販売;
    }
}
