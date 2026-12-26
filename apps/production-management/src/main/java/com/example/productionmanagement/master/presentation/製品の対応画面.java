package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.製品の対応の変更;
import com.example.productionmanagement.master.application.製品の照会;
import com.example.productionmanagement.master.application.顧客の照会;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、顧客側の製品コードと自社の製品の対応。 */
@Controller
@RequestMapping("/masters/customers/{code}/products")
public class 製品の対応画面 {

    private final 顧客の照会 照会;
    private final 製品の照会 製品の照会;
    private final 製品の対応の変更 変更;

    public 製品の対応画面(顧客の照会 照会, 製品の照会 製品の照会, 製品の対応の変更 変更) {
        this.照会 = 照会;
        this.製品の照会 = 製品の照会;
        this.変更 = 変更;
    }

    @GetMapping
    ModelAndView 表示する(@PathVariable String code) {
        return 画面を作る(顧客の変更画面.探す(照会, code), new 製品の対応の入力("", "", 0));
    }

    /** 無効にした製品には、新しく対応づけない。 */
    @PostMapping
    ModelAndView 対応づける(@PathVariable String code, 製品の対応の入力 入力, RedirectAttributes 次の画面) {
        顧客 顧客 = 顧客の変更画面.探す(照会, code);
        try {
            製品の対応 対応 = 入力.対応(製品の照会.すべての製品().使える製品());
            変更.対応づける(顧客.コード(), 対応, 入力.version());
            return 開き直す(code, 次の画面, 対応.顧客側().値() + " を登録しました。");
        } catch (登録済み 違反) {
            return 顧客の変更画面.断る(表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 顧客の変更画面.断る(画面を作る(顧客, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    /** 顧客側製品コードには記号も使えるので、URL ではなく本文で受け取る。 */
    @PostMapping("/remove")
    ModelAndView 外す(@PathVariable String code, 製品の対応の入力 入力, RedirectAttributes 次の画面) {
        try {
            変更.外す(顧客の変更画面.探す(照会, code).コード(), new 顧客側製品コード(入力.clientCode()),
                    入力.version());
        } catch (登録済み 違反) {
            return 顧客の変更画面.断る(表示する(code), 違反, HttpStatus.CONFLICT);
        }
        return 開き直す(code, 次の画面, 入力.clientCode() + " の対応を外しました。");
    }

    private static ModelAndView 開き直す(String code, RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ).addAttribute("code", code);
        return new ModelAndView("redirect:/masters/customers/{code}/products");
    }

    private ModelAndView 画面を作る(顧客 顧客, 製品の対応の入力 入力) {
        製品一覧 製品 = 製品の照会.すべての製品();
        return new ModelAndView("master/customer-products")
                .addObject("customer", 顧客の表示の行.作る(顧客))
                .addObject("version", 顧客.版())
                .addObject("input", 入力)
                .addObject("mappings", 照会.製品の対応(顧客.コード()).値().stream()
                        .map(対応 -> 製品の対応の表示の行.作る(対応, 製品)).toList())
                .addObject("products", 製品.使える製品().値());
    }
}
