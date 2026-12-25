package com.example.productionmanagement.identity.presentation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** ログインの画面（S-01）。 */
@Controller
public class ログイン画面 {

    @GetMapping("/login")
    String 表示する() {
        return "identity/login";
    }
}
