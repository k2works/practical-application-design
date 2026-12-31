package com.example.productionmanagement.diemaking.presentation;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.application.案件の受付;
import com.example.productionmanagement.diemaking.application.案件の照会;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

/** 金型製作の案件の一覧と受付（US-46、47）。 */
@Controller
@RequestMapping("/die-cases")
public class 案件一覧画面 {

    private final 案件の受付 受付;
    private final 案件の照会 照会;
    private final 案件の画面の内容 画面の内容;

    public 案件一覧画面(案件の受付 受付, 案件の照会 照会, 案件の画面の内容 画面の内容) {
        this.受付 = 受付;
        this.照会 = 照会;
        this.画面の内容 = 画面の内容;
    }

    @GetMapping
    ModelAndView 表示する() {
        顧客一覧 顧客 = 受付.顧客();
        LocalDate 今日 = 照会.今日();
        return new ModelAndView("diemaking/cases")
                .addObject("customers", 顧客.値())
                .addObject("today", 今日)
                .addObject("cases", 照会.一覧().値().stream()
                        .map(案件 -> 案件の表示の行.作る(案件, 顧客.値().stream()
                                .filter(一つ -> 一つ.コード().equals(案件.内容().発注元()))
                                .map(一つ -> 一つ.内容().名称()).findFirst().orElse(""), 今日))
                        .toList());
    }

    @GetMapping("/{number}")
    ModelAndView 一件を表示する(@PathVariable String number) {
        return 画面の内容.作る(new 案件番号(number));
    }

    @PostMapping
    ModelAndView 受け付ける(受付の入力 入力, RedirectAttributes 次の画面) {
        try {
            String 番号 = 受付.受け付ける(入力.内容()).値();
            次の画面.addFlashAttribute("message", "案件 " + 番号 + " を受け付けました。");
            return new ModelAndView("redirect:/die-cases/" + 番号);
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }
}
