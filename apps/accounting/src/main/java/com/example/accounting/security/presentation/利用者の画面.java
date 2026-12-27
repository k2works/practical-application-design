package com.example.accounting.security.presentation;

import com.example.accounting.security.application.利用者の名乗り;
import com.example.accounting.security.application.利用者の管理;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.初期パスワード;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.役割;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 利用者と権限の画面（S-14）。
 */
@Controller
public class 利用者の画面 {

    private static final String 一覧へ = "redirect:/users";
    private static final String 知らせの属性 = "message";
    private static final String 利用者の属性 = "loginId";
    private static final String 対象の属性 = "target";

    private final 利用者の管理 管理;

    public 利用者の画面(利用者の管理 管理) {
        this.管理 = 管理;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users")
    ModelAndView 表示する(Principal principal) {
        return 画面(利用者の入力.空の入力(), "", principal);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users")
    ModelAndView 登録する(利用者の入力 入力, Principal principal, RedirectAttributes redirect) {
        try {
            利用者の情報 情報 = 入力.利用者の情報();
            渡す(redirect, 情報.ログインID(), 管理.登録する(情報, 操作する人(principal)));
        } catch (業務ルール違反 e) {
            ModelAndView やり直し = 画面(入力, e.getMessage(), principal);
            やり直し.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return やり直し;
        }
        return new ModelAndView(一覧へ);
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/password")
    ModelAndView 作り直す前に確かめる(@PathVariable("loginId") String loginId, Principal principal) {
        return new ModelAndView("security/reissue")
                .addObject(利用者の属性, principal.getName())
                .addObject(対象の属性, loginId);
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/role")
    ModelAndView 役割を変える前に確かめる(@PathVariable("loginId") String loginId,
            @RequestParam(name = "role", defaultValue = "") String role, Principal principal) {
        return new ModelAndView("security/role-check")
                .addObject(利用者の属性, principal.getName())
                .addObject(対象の属性, loginId)
                // "role" はヘッダーの表示が使うので、別の名前にする。
                .addObject("newRole", 利用者の入力.役割を読む(role).名称());
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/password")
    String 仮のパスワードを作り直す(
            @PathVariable("loginId") String loginId, Principal principal, RedirectAttributes redirect) {
        ログインID 対象 = new ログインID(loginId);
        渡す(redirect, 対象, 管理.仮のパスワードを作り直す(対象, 操作する人(principal)));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/role")
    String 役割を変える(
            @PathVariable("loginId") String loginId, @RequestParam("role") String role, Principal principal,
            RedirectAttributes redirect) {
        管理.役割を変える(new ログインID(loginId), 利用者の入力.役割を読む(role), 操作する人(principal));
        redirect.addFlashAttribute(知らせの属性, "%s の役割を変更しました。".formatted(loginId));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/deactivate")
    ModelAndView 無効にする前に確かめる(@PathVariable("loginId") String loginId, Principal principal) {
        return new ModelAndView("security/deactivate")
                .addObject(利用者の属性, principal.getName())
                .addObject(対象の属性, loginId);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/deactivate")
    String 無効にする(
            @PathVariable("loginId") String loginId, Principal principal, RedirectAttributes redirect) {
        管理.無効にする(new ログインID(loginId), 操作する人(principal));
        redirect.addFlashAttribute(知らせの属性, "%s を無効にしました。".formatted(loginId));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/activate")
    ModelAndView 戻す前に確かめる(@PathVariable("loginId") String loginId, Principal principal) {
        return new ModelAndView("security/activate")
                .addObject(利用者の属性, principal.getName())
                .addObject(対象の属性, loginId);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/activate")
    String 有効に戻す(@PathVariable("loginId") String loginId, Principal principal, RedirectAttributes redirect) {
        ログインID 対象 = new ログインID(loginId);
        渡す(redirect, 対象, 管理.有効に戻す(対象, 操作する人(principal)));
        return 一覧へ;
    }

    @必要な操作(操作.利用者の管理)
    @GetMapping("/users/{loginId}/profile")
    ModelAndView 氏名と連絡先を表示する(@PathVariable("loginId") String loginId, Principal principal) {
        // 版を先に読む。間にほかの人が更新した場合に、古い版で競合になるようにする（上書きしない）。
        int 版 = 管理.版を見る(new ログインID(loginId));
        利用者の表示 今 = 利用者の一覧().stream().filter(利用者 -> 利用者.loginId().equals(loginId) && 利用者.active())
                .findFirst().orElseThrow(() -> new 業務ルール違反("有効な利用者ではありません: " + loginId));
        return 氏名の画面(loginId, new 氏名と連絡先の入力(今.name(), 今.contact(), 版), principal);
    }

    @必要な操作(操作.利用者の管理)
    @PostMapping("/users/{loginId}/profile")
    ModelAndView 氏名と連絡先を変える(@PathVariable("loginId") String loginId,
            @ModelAttribute 氏名と連絡先の入力 入力, Principal principal, RedirectAttributes redirect) {
        try {
            管理.氏名と連絡先を変える(new ログインID(loginId), new 利用者の名乗り(入力.name(), 入力.contact()),
                    入力.version(), 操作する人(principal));
        } catch (更新の競合 e) {
            return やり直し(氏名と連絡先を表示する(loginId, principal), e, HttpStatus.CONFLICT);
        } catch (業務ルール違反 e) {
            return やり直し(氏名の画面(loginId, 入力, principal), e, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        redirect.addFlashAttribute(知らせの属性, "%s の氏名と連絡先を変更しました。".formatted(loginId));
        return new ModelAndView(一覧へ);
    }

    /** 最後の責任者のように、断る理由は一覧の画面に示す。 */
    @ExceptionHandler(業務ルール違反.class)
    String 断る(業務ルール違反 違反, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", 違反.getMessage());
        return 一覧へ;
    }

    private static void 渡す(RedirectAttributes redirect, ログインID 対象, 初期パスワード 仮) {
        redirect.addFlashAttribute(対象の属性, 対象.値());
        redirect.addFlashAttribute("temporary", 仮.値());
    }

    private static 操作者 操作する人(Principal principal) {
        return new 操作者(principal.getName());
    }

    private ModelAndView 画面(利用者の入力 入力, String 理由, Principal principal) {
        return new ModelAndView("security/users")
                .addObject(利用者の属性, principal.getName())
                .addObject("form", 入力)
                .addObject("formError", 理由)
                .addObject("roles", 役割.values())
                .addObject("users", 利用者の一覧());
    }

    private List<利用者の表示> 利用者の一覧() {
        return 管理.一覧を見る().値().stream().map(利用者の表示::利用者から作る).toList();
    }

    private static ModelAndView 氏名の画面(String 対象, 氏名と連絡先の入力 入力, Principal principal) {
        return new ModelAndView("security/profile")
                .addObject(利用者の属性, principal.getName())
                .addObject(対象の属性, 対象)
                .addObject("name", 入力.name())
                .addObject("contact", 入力.contact())
                .addObject("version", 入力.version());
    }

    private static ModelAndView やり直し(ModelAndView 画面, 業務ルール違反 理由, HttpStatus 状態) {
        画面.addObject("error", 理由.getMessage()).setStatus(状態);
        return 画面;
    }
}
