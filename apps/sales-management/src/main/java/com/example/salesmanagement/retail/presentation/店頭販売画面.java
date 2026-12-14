package com.example.salesmanagement.retail.presentation;

import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 店頭販売の画面（S-02）。販売の操作は、画面の島（static/js/retail-sale）が API で行う。
 */
@Controller
public class 店頭販売画面 {

    private final Clock 時計;

    public 店頭販売画面(Clock 時計) {
        this.時計 = 時計;
    }

    @GetMapping("/retail-sales")
    String 表示する(Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("businessDate", LocalDate.now(時計).toString());
        return "retail/retail-sales";
    }
}
