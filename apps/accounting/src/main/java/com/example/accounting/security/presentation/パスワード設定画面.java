package com.example.accounting.security.presentation;

import com.example.accounting.security.application.パスワードの設定;
import com.example.accounting.security.application.操作の許可;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.shared.操作を問わない;
import com.example.accounting.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * パスワード設定画面。
 */
@Controller
public class パスワード設定画面 {

    private static final String 最初の画面へ = "redirect:/";

    private final パスワードの設定 設定;
    private final 操作の許可 許可;

    public パスワード設定画面(パスワードの設定 設定, 操作の許可 許可) {
        this.設定 = 設定;
        this.許可 = 許可;
    }

    @操作を問わない
    @GetMapping("/password")
    ModelAndView 表示する(Principal principal) {
        return 仮のパスワードの人(principal) ? 画面(principal, "") : new ModelAndView(最初の画面へ);
    }

    @操作を問わない
    @PostMapping("/password")
    ModelAndView 決める(
            @RequestParam("password") String 値, @RequestParam("confirmation") String 確認,
            HttpServletRequest request) {
        Principal principal = request.getUserPrincipal();
        if (!仮のパスワードの人(principal)) {
            return new ModelAndView(最初の画面へ);
        }
        if (!値.equals(確認)) {
            return やり直し(principal, "確認の入力が一致しません");
        }
        try {
            残して続ける(request, 設定.決める(new ログインID(principal.getName()), 値));
        } catch (業務ルール違反 e) {
            return やり直し(principal, e.getMessage());
        }
        return new ModelAndView(最初の画面へ);
    }

    /** ログインし直さずに続ける。セッションの番号は作り直す。 */
    private static void 残して続ける(HttpServletRequest request, パスワードハッシュ ハッシュ) {
        request.changeSessionId();
        ログインの覚え.覚える(request.getSession(), ハッシュ);
    }

    private boolean 仮のパスワードの人(Principal principal) {
        return Optional.ofNullable(principal)
                .flatMap(本人 -> 許可.今の利用者(new ログインID(本人.getName())))
                .map(利用者::状態).filter(状態 -> !状態.初回設定済()).isPresent();
    }

    private static ModelAndView やり直し(Principal principal, String 理由) {
        ModelAndView 画面 = 画面(principal, 理由);
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private static ModelAndView 画面(Principal principal, String 理由) {
        return new ModelAndView("security/password")
                .addObject("loginId", principal.getName())
                .addObject("error", 理由);
    }
}
