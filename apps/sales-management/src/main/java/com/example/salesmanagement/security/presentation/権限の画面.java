package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.権限の変更;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割操作権限;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作の集まり;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 役割と操作の対応の画面（S-11）。
 */
@Controller
@RequestMapping("/permissions")
public class 権限の画面 {

    private final 権限の変更 変更;

    public 権限の画面(権限の変更 変更) {
        this.変更 = 変更;
    }

    @GetMapping
    String 開く(@RequestParam(required = false) String saved, Model model) {
        model.addAttribute("saved", saved != null);
        return 表示する(model);
    }

    @PostMapping
    String 変える(@RequestParam String role,
            @RequestParam(required = false) List<操作> operations, Model model) {
        try {
            操作の集まり 許す操作 = operations == null
                    ? 操作の集まり.of()
                    : new 操作の集まり(operations.stream().collect(Collectors.toSet()));
            変更.変える(役割.名称から(role), 許す操作);
            return "redirect:/permissions?saved";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 表示する(model);
        }
    }

    private String 表示する(Model model) {
        役割操作権限 対応 = 変更.対応を見る();
        model.addAttribute("roles", Arrays.stream(役割.values())
                .map(役割名 -> new 役割の表示(役割名.名称(), 対応.操作(役割名), 役割名 != 役割.管理者))
                .toList());
        model.addAttribute("operations", 操作.values());
        return "security/permissions";
    }
}
