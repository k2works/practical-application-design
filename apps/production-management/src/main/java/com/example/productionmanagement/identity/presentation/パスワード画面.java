package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.パスワードの変更;
import com.example.productionmanagement.shared.業務ルール違反;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

/** 本人がパスワードを設定する画面。仮のパスワードの利用者は、ログインの直後にここへ移る。 */
@Controller
public class パスワード画面 {

    private final パスワードの変更 変更;
    private final boolean 画面に入力してある;

    /** 画面に入力してあるパスワードを変えると、ほかの人がログインできなくなるので、その環境では変えさせない。 */
    public パスワード画面(パスワードの変更 変更, @Value("${prodmgmt.login.prefill:false}") boolean 画面に入力してある) {
        this.変更 = 変更;
        this.画面に入力してある = 画面に入力してある;
    }

    @GetMapping("/password")
    ModelAndView 表示する(Authentication ログイン中) {
        return new ModelAndView("identity/password").addObject("first", 認証の情報.仮のパスワードである(ログイン中));
    }

    @PostMapping("/password")
    ModelAndView 設定する(パスワードの入力 入力, Authentication ログイン中, HttpSession 端末) {
        try {
            変えられる環境か確かめる();
            変更.変更する(ログイン中.getName(), 入力.申し込み());
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 表示する(ログイン中).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
        端末.invalidate();
        return new ModelAndView("redirect:/login?changed");
    }

    private void 変えられる環境か確かめる() {
        if (画面に入力してある) {
            throw new 業務ルール違反("この環境では、全員が同じパスワードを使うので、変えられません");
        }
    }
}
