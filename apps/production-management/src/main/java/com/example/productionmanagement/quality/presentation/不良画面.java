package com.example.productionmanagement.quality.presentation;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.productionmanagement.quality.application.不良の記録と照会;
import com.example.productionmanagement.quality.domain.原因区分;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

/** 不良の記録と傾向の画面。 */
@Controller
public class 不良画面 {

    private final 不良の記録と照会 照会;

    public 不良画面(不良の記録と照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/defects")
    ModelAndView 表示する() {
        return new ModelAndView("quality/defects")
                .addObject("waiting", 照会.記録を待つ検査())
                .addObject("trends", 照会.傾向())
                .addObject("processes", 照会.工程の選択肢().値())
                .addObject("causes", 原因区分.values())
                .addObject("token", UUID.randomUUID().toString());
    }

    @PostMapping("/defects")
    ModelAndView 記録する(不良の入力 入力, RedirectAttributes 次の画面) {
        try {
            照会.記録する(入力.記録());
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
        次の画面.addFlashAttribute("message", "不良を記録しました。");
        return new ModelAndView("redirect:/defects");
    }
}
