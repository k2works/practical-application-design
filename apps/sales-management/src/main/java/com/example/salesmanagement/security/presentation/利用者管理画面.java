package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.ロックの解除;
import com.example.salesmanagement.security.application.利用者の管理;
import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者の詳細;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 利用者の管理の画面（S-11）。
 */
@Controller
@RequestMapping("/users")
public class 利用者管理画面 {

    private static final String 一覧へ = "redirect:/users";
    private static final String 登録の画面 = "security/user-new";
    private static final String 変更の画面 = "security/user-edit";
    private static final String 理由の名前 = "error";

    private final 利用者の管理 管理;

    private final ロックの解除 解除;

    public 利用者管理画面(利用者の管理 管理, ロックの解除 解除) {
        this.管理 = 管理;
        this.解除 = 解除;
    }

    @GetMapping
    String 一覧(Model model) {
        model.addAttribute("users", 管理.一覧());
        model.addAttribute("locked", 解除.ロックした利用者().値());
        return "security/users";
    }

    @GetMapping("/new")
    String 登録の画面を開く(Model model) {
        return 登録の画面を表示する(利用者の入力.初期値(), model);
    }

    @PostMapping
    String 登録する(@ModelAttribute("input") 利用者の入力 入力, Model model, RedirectAttributes 転送) {
        try {
            パスワード 初期パスワード = 管理.登録する(入力.内容(入力.loginId()));
            // 次の画面の 1 回だけ表示する。URL には載せない。
            転送.addFlashAttribute("loginId", 入力.loginId());
            転送.addFlashAttribute("initialPassword", 初期パスワード.値());
            return "redirect:/users/registered";
        } catch (業務ルール違反 違反) {
            model.addAttribute(理由の名前, 違反.getMessage());
            return 登録の画面を表示する(入力, model);
        }
    }

    @GetMapping("/registered")
    String 登録の結果(Model model) {
        return model.containsAttribute("initialPassword") ? "security/user-registered" : 一覧へ;
    }

    @GetMapping("/{loginId}")
    String 変更の画面を開く(@PathVariable String loginId, Model model) {
        利用者の詳細 利用者 = 利用者を探す(loginId);
        return 変更の画面を表示する(利用者, 利用者の入力.of(利用者.内容()), model);
    }

    @PostMapping("/{loginId}")
    String 変更する(@PathVariable String loginId, @ModelAttribute("input") 利用者の入力 入力, Model model) {
        利用者の詳細 利用者 = 利用者を探す(loginId);
        try {
            管理.変更する(入力.内容(loginId));
            return 一覧へ;
        } catch (業務ルール違反 違反) {
            model.addAttribute(理由の名前, 違反.getMessage());
            return 変更の画面を表示する(利用者, 入力, model);
        }
    }

    @PostMapping("/{loginId}/stop")
    String 停止する(@PathVariable String loginId, Model model) {
        利用者の詳細 利用者 = 利用者を探す(loginId);
        try {
            管理.停止する(利用者.内容().ログインID());
            return 一覧へ;
        } catch (業務ルール違反 違反) {
            model.addAttribute(理由の名前, 違反.getMessage());
            return 変更の画面を表示する(利用者, 利用者の入力.of(利用者.内容()), model);
        }
    }

    @PostMapping("/{loginId}/unlock")
    String ロックを解除する(@PathVariable String loginId) {
        解除.解除する(利用者を探す(loginId).内容().ログインID());
        return 一覧へ;
    }

    private 利用者の詳細 利用者を探す(String loginId) {
        return 管理.利用者を見る(new ログインID(loginId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String 登録の画面を表示する(利用者の入力 入力, Model model) {
        選択肢を足す(入力, model);
        return 登録の画面;
    }

    private String 変更の画面を表示する(利用者の詳細 利用者, 利用者の入力 入力, Model model) {
        model.addAttribute("user", 利用者);
        model.addAttribute("locked", 解除.ロックした利用者().値().contains(利用者.内容().ログインID()));
        選択肢を足す(入力, model);
        return 変更の画面;
    }

    private void 選択肢を足す(利用者の入力 入力, Model model) {
        model.addAttribute("input", 入力);
        model.addAttribute("departments", 管理.部門一覧());
        model.addAttribute("roleNames", Arrays.stream(役割.values()).map(役割::名称).toList());
    }
}
