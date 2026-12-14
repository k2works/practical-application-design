package com.example.salesmanagement.retail.presentation;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 店頭販売の画面（S-02）。今は枠だけで、販売の操作は後で作る。
 */
@Controller
public class 店頭販売画面 {

    @GetMapping("/retail-sales")
    String 表示する(Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        return "retail/retail-sales";
    }
}
