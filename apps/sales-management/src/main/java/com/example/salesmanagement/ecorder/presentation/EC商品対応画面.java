package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC注文の照会;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * S-23b EC 商品の対応表（US-36）。対応の無い EC 商品を見て、自社の商品コードを結ぶ。登録は PRG。
 * 誤りは、入力を残して同じ画面に戻す。登録で取込済になった保留の注文の件数を知らせる。
 */
@Controller
@RequestMapping("/ec-product-mappings")
public class EC商品対応画面 {

    private static final String 画面 = "ecorder/ec-product-mappings";

    private final EC注文の照会 照会;
    private final EC商品対応の登録 登録;

    public EC商品対応画面(EC注文の照会 照会, EC商品対応の登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    public String 開く(@RequestParam(name = "registered", required = false) Integer 件数, Model model) {
        if (件数 != null) {
            model.addAttribute("message", 件数 + " 件の注文を取り込みました");
        }
        return 載せる(model);
    }

    @PostMapping
    public String 登録する(@RequestParam("ecProduct") String EC商品, @RequestParam("product") String 商品, Model model) {
        try {
            int 件数 = 登録.登録する(new EC商品コード(EC商品), new 商品コード(商品));
            return "redirect:/ec-product-mappings?registered=" + 件数;
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            model.addAttribute("inputEcProduct", EC商品);
            model.addAttribute("inputProduct", 商品);
            return 載せる(model);
        }
    }

    private String 載せる(Model model) {
        model.addAttribute("unmapped", 照会.未対応の商品());
        model.addAttribute("mappings", 照会.現在の対応());
        return 画面;
    }
}
