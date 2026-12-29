package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.application.資材の照会;
import com.example.productionmanagement.material.application.資材の登録;
import com.example.productionmanagement.material.domain.単位;
import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材区分;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 資材の一覧と登録の画面。 */
@Controller
@RequestMapping("/materials")
public class 資材画面 {

    private final 資材の照会 照会;
    private final 資材の登録 登録;

    public 資材画面(資材の照会 照会, 資材の登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    ModelAndView 表示する() {
        return 画面を作る(資材の入力.空);
    }

    @PostMapping
    ModelAndView 登録する(資材の入力 入力, RedirectAttributes 次の画面) {
        try {
            資材 登録した = 登録.登録する(入力.内容());
            次の画面.addFlashAttribute("message",
                    登録した.コード().値() + " " + 登録した.内容().名称() + " を登録しました。");
            return new ModelAndView("redirect:/materials");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 画面を作る(入力).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    private ModelAndView 画面を作る(資材の入力 入力) {
        return new ModelAndView("material/materials")
                .addObject("input", 入力)
                .addObject("materials", 照会.すべての資材().値().stream().map(資材の表示の行::作る).toList())
                .addObject("kinds", 資材区分.values())
                .addObject("units", 単位.values());
    }
}
