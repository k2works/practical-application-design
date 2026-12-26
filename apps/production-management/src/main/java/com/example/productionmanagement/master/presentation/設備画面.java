package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.工程の照会;
import com.example.productionmanagement.master.application.設備の照会;
import com.example.productionmanagement.master.application.設備の登録;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、設備の一覧と登録。 */
@Controller
@RequestMapping("/masters/machines")
public class 設備画面 {

    private final 設備の照会 照会;
    private final 工程の照会 工程の照会;
    private final 設備の登録 登録;

    public 設備画面(設備の照会 照会, 工程の照会 工程の照会, 設備の登録 登録) {
        this.照会 = 照会;
        this.工程の照会 = 工程の照会;
        this.登録 = 登録;
    }

    @GetMapping
    ModelAndView 一覧を表示する() {
        工程一覧 工程 = 工程の照会.すべての工程();
        return new ModelAndView("master/machines").addObject("machines",
                照会.すべての設備().値().stream().map(設備 -> 設備の表示の行.作る(設備, 工程)).toList());
    }

    @GetMapping("/new")
    ModelAndView 入力の画面を表示する() {
        return 入力の画面(設備の入力.最初の値);
    }

    @PostMapping
    ModelAndView 登録する(設備の入力 入力, RedirectAttributes 次の画面) {
        try {
            設備 設備 = 入力.新しい設備();
            登録.登録する(設備);
            次の画面.addFlashAttribute("message", 設備.コード().値() + " を登録しました。");
            return new ModelAndView("redirect:/masters/machines");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 入力の画面(入力).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    private ModelAndView 入力の画面(設備の入力 入力) {
        return new ModelAndView("master/machine-new")
                .addObject("input", 入力)
                .addObject("processes", 工程の照会.すべての工程().値());
    }
}
