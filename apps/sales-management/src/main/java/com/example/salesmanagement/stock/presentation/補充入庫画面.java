package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.完成入庫の入力;
import com.example.salesmanagement.stock.application.完成入庫の準備;
import com.example.salesmanagement.stock.application.完成入庫の記録;
import com.example.salesmanagement.stock.domain.原料の使用;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.完成入庫の控え;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-16 補充入庫（US-31）。確定は PRG。誤りは、理由と入力を残して同じ画面に戻す。
 */
@Controller
@RequestMapping("/stock/productions")
public class 補充入庫画面 {

    private final 完成入庫の準備 準備;
    private final 完成入庫の記録 記録;

    public 補充入庫画面(完成入庫の準備 準備, 完成入庫の記録 記録) {
        this.準備 = 準備;
        this.記録 = 記録;
    }

    @GetMapping("/new")
    public String 開く(Model model) {
        return 表示する(補充入庫のフォーム.空(), model);
    }

    @PostMapping
    public String 記録する(@ModelAttribute("input") 補充入庫のフォーム 入力, Model model, RedirectAttributes 転送) {
        try {
            完成入庫の控え 結果 = 記録.記録する(入力にする(入力));
            転送.addFlashAttribute("produced", new 記録した補充入庫(
                    結果.番号().値(), 結果.ロット().値(),
                    結果.使った原料().明細().stream().map(明細 -> 明細.ロット().値() + " " + 明細.数量()).toList()));
            return "redirect:/stock/productions/new";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(入力, model);
        }
    }

    private 完成入庫の入力 入力にする(補充入庫のフォーム フォーム) {
        return new 完成入庫の入力(
                new 商品コード(空なら無し(フォーム.product())), 数(フォーム.quantity()), 日付(フォーム.expiry()),
                フォーム.lotNumber(), 空なら無し(フォーム.location()), 原料にする(フォーム),
                再送防止の識別子.画面の値(フォーム.requestId()));
    }

    private static 原料の使用の一覧 原料にする(補充入庫のフォーム フォーム) {
        List<原料の使用> 使用 = IntStream.range(0, 補充入庫のフォーム.原料の行数)
                .filter(行 -> !空である(フォーム, 行))
                .mapToObj(行 -> 原料の行(フォーム, 行))
                .toList();
        return new 原料の使用の一覧(使用);
    }

    private static boolean 空である(補充入庫のフォーム フォーム, int 行) {
        return フォーム.原料の商品(行).isBlank() && フォーム.原料の数量(行).isBlank();
    }

    private static 原料の使用 原料の行(補充入庫のフォーム フォーム, int 行) {
        if (フォーム.原料の商品(行).isBlank() || フォーム.原料の数量(行).isBlank()) {
            throw new 業務ルール違反("原料と数量は、両方入力してください");
        }
        return new 原料の使用(new 商品コード(フォーム.原料の商品(行)), 数(フォーム.原料の数量(行)));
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

    private String 表示する(補充入庫のフォーム 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("options", 準備.選択肢());
        model.addAttribute("rows", IntStream.range(0, 補充入庫のフォーム.原料の行数).boxed().toList());
        return "stock/production-new";
    }
}
