package com.example.accounting.security.presentation;

import com.example.accounting.security.application.パスワードの変更;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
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
 * パスワード変更画面。
 */
@Controller
public class パスワード変更画面 {

    private final パスワードの変更 変更;

    public パスワード変更画面(パスワードの変更 変更) {
        this.変更 = 変更;
    }

    @操作を問わない
    @GetMapping("/password/change")
    ModelAndView 表示する(Principal principal, @RequestParam(name = "done", defaultValue = "false") boolean 済み) {
        return 画面(principal, "").addObject("done", 済み);
    }

    @操作を問わない
    @PostMapping("/password/change")
    ModelAndView 変える(@RequestParam("current") String 今の値, @RequestParam("password") String 値,
            @RequestParam("confirmation") String 確認, HttpServletRequest request) {
        Principal principal = request.getUserPrincipal();
        if (!値.equals(確認)) {
            return やり直し(principal, "確認の入力が一致しません");
        }
        try {
            Optional<パスワードハッシュ> 新しい = 変更.変える(new ログインID(principal.getName()), 今の値, 値);
            if (新しい.isEmpty()) {
                return やり直し(principal, "今のパスワードが違います");
            }
            // この端末は続けて使える。ほかの端末のログインは、次の操作で切れる。
            request.changeSessionId();
            ログインの覚え.覚える(request.getSession(), 新しい.get());
        } catch (業務ルール違反 e) {
            return やり直し(principal, e.getMessage());
        }
        return new ModelAndView("redirect:/password/change?done=true");
    }

    private static ModelAndView やり直し(Principal principal, String 理由) {
        ModelAndView 画面 = 画面(principal, 理由);
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private static ModelAndView 画面(Principal principal, String 理由) {
        return new ModelAndView("security/password-change")
                .addObject("loginId", principal.getName())
                .addObject("error", 理由);
    }
}
