package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.ギフトセットの中身;
import com.example.salesmanagement.product.application.ギフトセットの構成の変更;
import com.example.salesmanagement.product.application.ギフトセットの照会;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.ギフトセットの詳細;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-09 ギフトセットの一覧、登録、構成の変更（US-05）。
 */
@Controller
@RequestMapping("/gift-sets")
public class ギフトセット画面 {

    private static final String 登録の画面 = "product/gift-set-new";

    private final ギフトセットの照会 照会;
    private final ギフトセットの登録 登録;
    private final ギフトセットの構成の変更 変更;

    public ギフトセット画面(ギフトセットの照会 照会, ギフトセットの登録 登録, ギフトセットの構成の変更 変更) {
        this.変更 = 変更;
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    public String 一覧(Model model) {
        model.addAttribute("giftSets", 照会.一覧する());
        return "product/gift-sets";
    }

    @GetMapping("/new")
    public String 開く(@RequestParam(name = "name", defaultValue = "") String 商品名, Model model) {
        return 表示する(ギフトセットの入力.初期値(商品名), model);
    }

    @PostMapping
    public String 登録する(
            @ModelAttribute("input") ギフトセットの入力 入力, Model model, RedirectAttributes 転送) {
        try {
            商品 ギフト = 登録.登録する(入力.内容());
            転送.addAttribute("productCode", ギフト.商品コード().値());
            return "redirect:/gift-sets/{productCode}?registered";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(入力, model);
        }
    }

    @GetMapping("/{productCode}")
    public String 詳細(@PathVariable String productCode, @RequestParam Map<String, String> 結果, Model model) {
        ギフトセットの詳細 詳細 = 詳細を探す(productCode);
        model.addAttribute("registered", 結果.containsKey("registered"));
        model.addAttribute("changed", 結果.containsKey("changed"));
        Map<String, String> 今の数量 = 詳細.中身().stream().collect(Collectors.toMap(
                行 -> 行.構成商品().商品コード().値(), 行 -> String.valueOf(行.数量())));
        return 詳細を表示する(詳細, 今の数量, model);
    }

    /** 断ったときは、入力した数量を残し、版は読み直した今の版にする。 */
    @PostMapping("/{productCode}")
    public String 変更する(
            @PathVariable String productCode,
            @RequestParam int version,
            @ModelAttribute("input") ギフトセットの入力 入力,
            Model model) {
        商品コード コード = 詳細を探す(productCode).ギフト().商品コード();
        try {
            変更.変更する(コード, version, 入力.構成());
            return "redirect:/gift-sets/" + コード.値() + "?changed";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 詳細を表示する(詳細を探す(productCode), 入力.quantity(), model);
        }
    }

    private ギフトセットの詳細 詳細を探す(String 商品コードの値) {
        return 照会.詳細(new 商品コード(商品コードの値))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String 詳細を表示する(ギフトセットの詳細 詳細, Map<String, String> 数量, Model model) {
        model.addAttribute("detail", 詳細);
        model.addAttribute("quantity", 数量);
        model.addAttribute("discontinued", 詳細.中身().stream()
                .filter(ギフトセットの中身::販売終了)
                .map(行 -> 行.構成商品().内容().名称().名称())
                .collect(Collectors.joining("、")));
        model.addAttribute("candidates", 照会.構成商品の候補().商品());
        return "product/gift-set";
    }

    private String 表示する(ギフトセットの入力 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("quantity", 入力.quantity());
        model.addAttribute("candidates", 照会.構成商品の候補().商品());
        return 登録の画面;
    }
}
