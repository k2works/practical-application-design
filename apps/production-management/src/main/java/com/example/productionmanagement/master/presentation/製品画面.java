package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.製品の照会;
import com.example.productionmanagement.master.application.製品の登録;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、製品の一覧と登録。 */
@Controller
@RequestMapping("/masters/products")
public class 製品画面 {

    private final 製品の登録 登録;
    private final 製品の照会 照会;

    public 製品画面(製品の登録 登録, 製品の照会 照会) {
        this.登録 = 登録;
        this.照会 = 照会;
    }

    @GetMapping
    String 一覧を表示する(Model model) {
        model.addAttribute("products", 照会.すべての製品().値().stream().map(製品の表示::作る).toList());
        return "master/products";
    }

    @GetMapping("/new")
    ModelAndView 入力の画面を表示する() {
        return 入力の画面(製品の入力.最初の値);
    }

    @PostMapping
    ModelAndView 登録する(製品の入力 入力, RedirectAttributes 次の画面) {
        try {
            製品 製品 = 登録.登録する(入力.内容());
            次の画面.addFlashAttribute("registered", 製品.コード().値());
            return new ModelAndView("redirect:/masters/products");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 入力の画面(入力).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    private static ModelAndView 入力の画面(製品の入力 入力) {
        return new ModelAndView("master/product-new")
                .addObject("input", 入力)
                .addObject("categories", 製品区分.values());
    }
}
