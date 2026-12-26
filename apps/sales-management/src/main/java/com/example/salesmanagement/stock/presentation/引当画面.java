package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の準備;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当番号;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

/**
 * S-15 引当・出庫（US-32）。商品と数量から候補を見て、確定する。確定・出庫・取消は PRG。
 * 誤りは、理由と入力を残して同じ画面に戻す。
 */
@Controller
@RequestMapping("/stock/allocations")
public class 引当画面 {

    private static final String 誤り = "error";
    private static final List<String> 用途の種別 = List.of("出庫指示", "製造", "EC 注文", "店頭補充");

    private final 引当の準備 準備;
    private final 引当の記録 記録;

    public 引当画面(引当の準備 準備, 引当の記録 記録) {
        this.準備 = 準備;
        this.記録 = 記録;
    }

    @GetMapping("/new")
    public String 開く(Model model) {
        return 入力の画面(引当のフォーム.空(), model);
    }

    @PostMapping("/preview")
    public String 見込む(@ModelAttribute("input") 引当のフォーム 入力, Model model) {
        try {
            model.addAttribute("preview", 記録.見込みを作る(new 商品コード(空なら無し(入力.product())), 数(入力.quantity())));
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤り, 違反.getMessage());
        }
        return 入力の画面(入力, model);
    }

    @PostMapping
    public String 確定する(@ModelAttribute("input") 引当のフォーム 入力, Model model, RedirectAttributes 転送) {
        try {
            var 結果 = 記録.引当を求める(依頼にする(入力));
            転送.addFlashAttribute("allocated", 結果.引当().stream().map(一つ -> 一つ.番号().値()).toList());
            return "redirect:/stock/allocations/new";
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤り, 違反.getMessage());
            return 入力の画面(入力, model);
        }
    }

    @GetMapping("/open")
    public String 番号で開く(@RequestParam(name = "number", defaultValue = "") String 番号, Model model) {
        if (番号.isBlank()) {
            model.addAttribute(誤り, "引当番号を入力してください");
            return 入力の画面(引当のフォーム.空(), model);
        }
        return "redirect:/stock/allocations/" + UriUtils.encodePathSegment(番号.trim(), StandardCharsets.UTF_8);
    }

    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号, Model model) {
        try {
            return 詳細の画面(記録.引当を探す(new 引当番号(番号)), model);
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤り, 違反.getMessage());
            return 入力の画面(引当のフォーム.空(), model);
        }
    }

    @PostMapping("/{number}/ship")
    public String 出庫する(@PathVariable("number") String 番号, Model model) {
        return 続きの操作(番号, model, 記録::出庫する);
    }

    @PostMapping("/{number}/cancel")
    public String 取り消す(@PathVariable("number") String 番号, Model model) {
        return 続きの操作(番号, model, 記録::取り消す);
    }

    private String 続きの操作(String 番号, Model model, Function<引当番号, 引当> 操作) {
        引当番号 対象 = new 引当番号(番号);
        try {
            EC注文の引当でないこと(対象);
            操作.apply(対象);
            return "redirect:/stock/allocations/" + 番号;
        } catch (業務ルール違反 違反) {
            model.addAttribute(誤り, 違反.getMessage());
            try {
                return 詳細の画面(記録.引当を探す(対象), model);
            } catch (業務ルール違反 _) {
                return 入力の画面(引当のフォーム.空(), model);
            }
        }
    }

    /** EC 注文の引当の取消・出庫は、EC 出荷の側が行う（在庫の画面から触ると、EC 注文の状態とずれる）。 */
    private void EC注文の引当でないこと(引当番号 対象) {
        if (在庫の引当の窓口.呼び出し元の種別.equals(記録.引当を探す(対象).呼び出し元().種別())) {
            throw new 業務ルール違反("EC 注文の引当は、EC 出荷の画面から操作してください");
        }
    }

    private 引当の依頼 依頼にする(引当のフォーム フォーム) {
        return new 引当の依頼(
                new 商品コード(空なら無し(フォーム.product())), 数(フォーム.quantity()),
                new 呼び出し元(空なら無し(フォーム.purposeType()), 空なら無し(フォーム.purposeNumber()).trim()),
                再送防止の識別子.画面の値(フォーム.requestId()));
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

    private String 入力の画面(引当のフォーム 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("products", 準備.選べる商品());
        model.addAttribute("purposes", 用途の種別);
        return "stock/allocation-new";
    }

    private String 詳細の画面(引当 引当, Model model) {
        model.addAttribute("allocation", 引当);
        model.addAttribute("productName", 準備.商品名(引当.商品コード()));
        return "stock/allocation-detail";
    }
}
