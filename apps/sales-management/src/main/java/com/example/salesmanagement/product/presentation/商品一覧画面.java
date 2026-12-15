package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.商品の照会;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * S-08 商品の一覧。販売終了の商品も出し、名称か読みの一部で探して、詳細へ進む（US-03）。
 */
@Controller
@RequestMapping("/products")
public class 商品一覧画面 {

    private final 商品の照会 照会;

    public 商品一覧画面(商品の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping
    public String 開く(@RequestParam(name = "q", defaultValue = "") String 名称の一部, Model model) {
        model.addAttribute("q", 名称の一部.strip());
        model.addAttribute("products", 照会.一覧する(名称の一部.strip()).商品());
        return "product/index";
    }
}
