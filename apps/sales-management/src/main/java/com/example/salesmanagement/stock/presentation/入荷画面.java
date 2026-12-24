package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.入荷の準備;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の結果;
import com.example.salesmanagement.stock.application.入荷の記録;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-14 入荷登録（US-30）。確定は PRG。誤りは、理由と入力を残して同じ画面に戻す。
 */
@Controller
@RequestMapping("/stock/arrivals")
public class 入荷画面 {

    private final 入荷の準備 準備;
    private final 入荷の記録 記録;
    private final Clock 時計;

    public 入荷画面(入荷の準備 準備, 入荷の記録 記録, Clock 時計) {
        this.準備 = 準備;
        this.記録 = 記録;
        this.時計 = 時計;
    }

    @GetMapping("/new")
    public String 開く(Model model) {
        return 表示する(入荷のフォーム.空(), model);
    }

    @PostMapping
    public String 記録する(@ModelAttribute("input") 入荷のフォーム 入力, Model model, RedirectAttributes 転送) {
        try {
            入荷の結果 結果 = 記録.記録する(入力にする(入力));
            転送.addFlashAttribute("recorded", new 記録した入荷(
                    結果.入荷().番号().値(), 結果.入荷().受領区分().name(),
                    結果.在庫ロット().map(ロット -> ロット.ロット番号().値()).orElse(""), 入力.location()));
            return "redirect:/stock/arrivals/new";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(入力, model);
        }
    }

    private 入荷の入力 入力にする(入荷のフォーム フォーム) {
        return new 入荷の入力(
                フォーム.supplier(), new 商品コード(空なら無し(フォーム.product())), LocalDate.now(時計),
                数(フォーム.quantity()), 数(フォーム.accepted()), 日付(フォーム.expiry()),
                フォーム.reason(), フォーム.lotNumber(), フォーム.location());
    }

    private static String 空なら無し(String 値) {
        return 値 == null ? "" : 値;
    }

    private static int 数(String 値) {
        try {
            return Integer.parseInt(空なら無し(値).trim());
        } catch (NumberFormatException e) {
            throw new 業務ルール違反("数量は数字で入力してください", e);
        }
    }

    private static LocalDate 日付(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(値.trim());
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("期限は日付で入力してください", e);
        }
    }

    private String 表示する(入荷のフォーム 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("options", 準備.選択肢());
        return "stock/arrival-new";
    }
}
