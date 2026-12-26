package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC注文の照会;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** S-23 EC 注文の一覧（US-36）。保留を先頭に出す。顧客の個人情報は出さない。 */
@Controller
@RequestMapping("/ec-orders")
public class EC注文画面 {

    private final EC注文の照会 照会;

    public EC注文画面(EC注文の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping
    public String 開く(Model model) {
        model.addAttribute("orders", 照会.注文の一覧());
        return "ecorder/ec-orders";
    }
}
