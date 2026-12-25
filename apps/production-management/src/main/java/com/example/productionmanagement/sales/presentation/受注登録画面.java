package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.application.受注の候補の照会;
import com.example.productionmanagement.sales.application.受注の登録;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 受注登録の画面（S-02）。顧客を選んでから、内容を入力する。 */
@Controller
public class 受注登録画面 {

    private final 受注の登録 登録;
    private final 受注の候補の照会 候補;

    public 受注登録画面(受注の登録 登録, 受注の候補の照会 候補) {
        this.登録 = 登録;
        this.候補 = 候補;
    }

    @GetMapping("/orders/new")
    ModelAndView 表示する(受注の入力 入力) {
        if (入力.customer().isEmpty()) {
            return 顧客を選ぶ画面();
        }
        try {
            return 内容を入力する画面(入力, 候補.顧客().選ぶ(入力.顧客コード()));
        } catch (業務ルール違反 違反) {
            return 理由を出す(顧客を選ぶ画面(), 違反);
        }
    }

    @PostMapping("/orders")
    ModelAndView 登録する(受注の入力 入力, RedirectAttributes 次の画面) {
        try {
            return 登録する(入力, 候補.顧客().選ぶ(入力.顧客コード()), 次の画面);
        } catch (業務ルール違反 違反) {
            return 理由を出す(顧客を選ぶ画面(), 違反);
        }
    }

    private ModelAndView 登録する(受注の入力 入力, 顧客 顧客, RedirectAttributes 次の画面) {
        try {
            製品一覧 製品 = 候補.製品();
            次の画面.addFlashAttribute("registered",
                    受注の表示.作る(登録.登録する(顧客, 入力.内容(製品)), 顧客, 製品));
            return new ModelAndView("redirect:/orders/new");
        } catch (業務ルール違反 違反) {
            return 理由を出す(内容を入力する画面(入力, 顧客), 違反);
        }
    }

    private ModelAndView 顧客を選ぶ画面() {
        return new ModelAndView("sales/order-customer")
                .addObject("customers", 候補.顧客().値().stream().map(選択肢::作る).toList());
    }

    private ModelAndView 内容を入力する画面(受注の入力 入力, 顧客 顧客) {
        return new ModelAndView("sales/order-new")
                .addObject("input", 入力)
                .addObject("customer", 顧客の表示.作る(顧客))
                .addObject("products", 候補.製品().値().stream().map(選択肢::作る).toList());
    }

    private static ModelAndView 理由を出す(ModelAndView 画面, 業務ルール違反 違反) {
        画面.addObject("error", 違反.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }
}
