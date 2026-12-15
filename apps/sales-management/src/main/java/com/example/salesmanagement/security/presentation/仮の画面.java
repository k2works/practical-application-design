package com.example.salesmanagement.security.presentation;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * まだ中身のない画面。URL を先に決め、以降の Bolt で業務のコンテキストの画面に置き換える。
 */
@Controller
public class 仮の画面 {

    private static final Map<String, 内容> 内容一覧 = Map.ofEntries(
            Map.entry("/retail-sales/cancel", 内容.of("販売の取消")),
            Map.entry("/customers", 内容.of("顧客", new 案内先("顧客を登録する", "/customers/new"))),
            Map.entry("/customers/new", 内容.of("顧客登録")),
            Map.entry("/proposals", 内容.of("提案")),
            Map.entry("/campaigns", 内容.of("案内")),
            Map.entry("/products", 内容.of("商品一覧", new 案内先("商品を登録する", "/products/new"))),
            Map.entry("/gift-sets", 内容.of("ギフトセット")),
            Map.entry("/sales-dashboard", 内容.of("売上")),
            Map.entry("/users", 内容.of("利用者", new 案内先("役割と操作の対応", "/permissions"))),
            Map.entry("/permissions", 内容.of("役割と操作の対応")),
            Map.entry("/audit-logs", 内容.of("監査ログ")));

    @GetMapping({"/retail-sales/cancel", "/customers", "/customers/new", "/proposals", "/campaigns", "/products",
        "/gift-sets", "/sales-dashboard", "/users", "/permissions", "/audit-logs"})
    String 表示する(HttpServletRequest 要求, Model model) {
        内容 表示 = 内容一覧.get(要求.getRequestURI().substring(要求.getContextPath().length()));
        model.addAttribute("title", 表示.名前());
        model.addAttribute("links", 表示.案内先一覧());
        return "security/preparing";
    }

    public record 案内先(String 名前, String パス) {
    }

    private record 内容(String 名前, List<案内先> 案内先一覧) {

        static 内容 of(String 名前, 案内先... 案内先一覧) {
            return new 内容(名前, List.of(案内先一覧));
        }
    }
}
