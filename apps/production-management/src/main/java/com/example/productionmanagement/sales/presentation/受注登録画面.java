package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.application.受注の候補の照会;
import com.example.productionmanagement.sales.application.受注の登録;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.util.function.Function;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    ModelAndView 表示する(@RequestParam MultiValueMap<String, String> 項目) {
        受注の入力 入力 = 受注の入力.読む(項目);
        return 入力.customer().isEmpty() ? 顧客を選ぶ画面() : 顧客を決めて(入力, 顧客 -> 内容を入力する画面(入力, 顧客));
    }

    @PostMapping(path = "/orders", params = "add")
    ModelAndView 行を足す(@RequestParam MultiValueMap<String, String> 項目) {
        受注の入力 入力 = 受注の入力.読む(項目).行を足す();
        return 顧客を決めて(入力, 顧客 -> 内容を入力する画面(入力, 顧客));
    }

    @PostMapping("/orders")
    ModelAndView 登録する(@RequestParam MultiValueMap<String, String> 項目, RedirectAttributes 次の画面) {
        受注の入力 入力 = 受注の入力.読む(項目);
        return 顧客を決めて(入力, 顧客 -> 登録する(入力, 顧客, 次の画面));
    }

    private ModelAndView 顧客を決めて(受注の入力 入力, Function<顧客, ModelAndView> 続き) {
        try {
            return 続き.apply(候補.顧客().選ぶ(入力.顧客コード()));
        } catch (業務ルール違反 違反) {
            return 理由を出す(顧客を選ぶ画面(), 違反);
        }
    }

    private ModelAndView 登録する(受注の入力 入力, 顧客 顧客, RedirectAttributes 次の画面) {
        製品一覧 製品 = 候補.製品();
        try {
            次の画面.addFlashAttribute("registered",
                    受注の表示.作る(登録.登録する(顧客, 入力.内容(製品), 入力.確かめた重複()), 顧客, 製品));
            return new ModelAndView("redirect:/orders/new");
        } catch (登録済み 重複) {
            return 重複を確かめる画面(入力, 顧客, 重複);
        } catch (業務ルール違反 違反) {
            return 理由を出す(内容を入力する画面(入力, 顧客), 違反);
        }
    }

    private ModelAndView 重複を確かめる画面(受注の入力 入力, 顧客 顧客, 登録済み 重複) {
        製品一覧 製品 = 候補.製品();
        ModelAndView 画面 = 理由を出す(内容を入力する画面(入力, 顧客), 重複)
                .addObject("duplicates", 登録.似た受注明細(顧客, 入力.内容(製品)).値().stream()
                        .map(明細 -> 受注明細の表示.作る(明細, 製品)).toList());
        画面.setStatus(HttpStatus.CONFLICT);
        return 画面;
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
