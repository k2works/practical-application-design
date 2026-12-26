package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.application.利用者の登録;
import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.部門一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 利用者・権限管理の画面（S-16）の、一覧と登録。管理者だけが開ける。 */
@Controller
public class 利用者の登録画面 {

    private final 利用者の照会 照会;
    private final 利用者の登録 登録;

    public 利用者の登録画面(利用者の照会 照会, 利用者の登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping("/users")
    ModelAndView 一覧する() {
        部門一覧 部門 = 照会.すべての部門();
        return new ModelAndView("identity/users").addObject("users",
                照会.すべての利用者().値().stream().map(利用者 -> 利用者の表示.作る(利用者, 部門)).toList());
    }

    @GetMapping("/users/new")
    ModelAndView 入力の画面を表示する() {
        return 入力の画面(利用者の入力.最初の値);
    }

    /** 渡すパスワードは、次の画面で 1 回だけ出す。 */
    @PostMapping("/users")
    ModelAndView 登録する(利用者の入力 入力, RedirectAttributes 次の画面) {
        try {
            利用者の内容 内容 = 入力.内容(入力.shared());
            パスワード 渡す値 = 登録.登録する(入力.ログインID(), 内容);
            次の画面.addFlashAttribute("message", "%s（%s）を登録しました。".formatted(内容.名前().値(), 入力.loginId()));
            次の画面.addFlashAttribute("password", 渡す値.値());
        } catch (登録済み 違反) {
            return 断る(入力, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return new ModelAndView("redirect:/users");
    }

    private ModelAndView 断る(利用者の入力 入力, 業務ルール違反 違反, HttpStatus 応答) {
        ModelAndView 画面 = 入力の画面(入力).addObject("error", 違反.getMessage());
        画面.setStatus(応答);
        return 画面;
    }

    private ModelAndView 入力の画面(利用者の入力 入力) {
        return new ModelAndView("identity/user-new")
                .addObject("input", 入力)
                .addObject("departments", 照会.すべての部門().値())
                .addObject("allRoles", 役割.values());
    }
}
