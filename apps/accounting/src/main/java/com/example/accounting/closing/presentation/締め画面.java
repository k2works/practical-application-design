package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの照会;
import com.example.accounting.closing.application.締めの申請;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 月次締めの画面（S-07、US-17）。 */
@Controller
public class 締め画面 {

    private final 締めの照会 照会;
    private final 締めの申請 申請;

    public 締め画面(締めの照会 照会, 締めの申請 申請) {
        this.照会 = 照会;
        this.申請 = 申請;
    }

    @必要な操作(操作.締めの照会)
    @GetMapping("/closing")
    ModelAndView 一覧を表示する(Principal principal) {
        return 画面(照会.初めに示す期間(), principal);
    }

    @必要な操作(操作.締めの照会)
    @GetMapping("/closing/{fiscalYear}/{month}")
    ModelAndView 表示する(@PathVariable("fiscalYear") int 年, @PathVariable("month") int 月, Principal principal) {
        期間の指定 指定 = new 期間の指定(年, 月);
        Optional<会計期間ID> 番号 = 指定.番号があれば().filter(候補 -> 照会.詳細(候補).isPresent());
        if (番号.isEmpty()) {
            return 断る(番号, "その会計期間はありません。", principal);
        }
        return 画面(番号, principal);
    }

    @必要な操作(操作.締めの申請)
    @PostMapping("/closing/{fiscalYear}/{month}/request")
    ModelAndView 申請する(@PathVariable("fiscalYear") int 年, @PathVariable("month") int 月, Principal principal,
            RedirectAttributes redirect) {
        return 操作する(new 期間の指定(年, 月), 締めの依頼.申請, principal, redirect);
    }

    @必要な操作(操作.締めの申請)
    @PostMapping("/closing/{fiscalYear}/{month}/withdraw")
    ModelAndView 取り下げる(@PathVariable("fiscalYear") int 年, @PathVariable("month") int 月, Principal principal,
            RedirectAttributes redirect) {
        return 操作する(new 期間の指定(年, 月), 締めの依頼.取り下げ, principal, redirect);
    }

    private ModelAndView 操作する(期間の指定 指定, 締めの依頼 依頼, Principal principal, RedirectAttributes redirect) {
        try {
            依頼.実行する(申請, 指定.番号(), new 操作者(principal.getName()));
        } catch (業務ルール違反 e) {
            return 断る(指定.番号があれば(), e.getMessage(), principal);
        }
        redirect.addFlashAttribute("message", 依頼.結果の知らせ());
        return new ModelAndView("redirect:/closing/%d/%d".formatted(指定.fiscalYear(), 指定.month()));
    }

    private ModelAndView 断る(Optional<会計期間ID> 番号, String 理由, Principal principal) {
        ModelAndView 画面 = 画面(番号, principal).addObject("error", 理由);
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private ModelAndView 画面(Optional<会計期間ID> 番号, Principal principal) {
        ModelAndView 画面 = new ModelAndView("closing/closing")
                .addObject("loginId", principal.getName())
                .addObject("periods", 照会.期間の一覧().stream().map(期間の欄::対象から作る).toList());
        番号.flatMap(照会::詳細).ifPresent(詳細 -> 画面.addObject("detail", 締めの表示.詳細から作る(詳細)));
        return 画面;
    }
}
