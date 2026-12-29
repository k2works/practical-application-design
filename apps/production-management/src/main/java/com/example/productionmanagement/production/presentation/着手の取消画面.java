package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.application.着手の取消;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.現場の端末;
import com.example.productionmanagement.shared.確定要求ID;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 工程実績の入力の画面（S-08）から、誤って記録した着手を取り消す。 */
@Controller
public class 着手の取消画面 {

    private final 着手の取消 取消;
    private final 現場の端末 端末;

    public 着手の取消画面(着手の取消 取消, 現場の端末 端末) {
        this.取消 = 取消;
        this.端末 = 端末;
    }

    @PostMapping("/production-lots/{number}/results/{sequence}/start-cancel")
    ModelAndView 着手を取り消す(@PathVariable String number, @PathVariable int sequence, 実績の入力 入力,
            RedirectAttributes 次の画面) {
        try {
            取消.取り消す(new ロット番号(number), sequence, new 担当者コード(入力.worker()), 確定要求ID.読む(入力.request()));
            端末.担当者を覚える(入力.worker());
            次の画面.addFlashAttribute("message", number + " の着手を取り消しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute("error", 違反.getMessage());
        }
        return new ModelAndView("redirect:/production-lots/{number}/results/{sequence}")
                .addObject("number", number)
                .addObject("sequence", sequence);
    }
}
