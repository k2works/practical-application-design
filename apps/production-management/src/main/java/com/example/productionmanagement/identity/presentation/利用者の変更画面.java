package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.ログインの手助け;
import com.example.productionmanagement.identity.application.利用者の変更;
import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.部門一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 利用者・権限管理の画面（S-16）の、変更、停止、ログインの手助け。管理者だけが開ける。 */
@Controller
public class 利用者の変更画面 {

    private final 利用者の照会 照会;
    private final 利用者の変更 変更;
    private final ログインの手助け 手助け;

    public 利用者の変更画面(利用者の照会 照会, 利用者の変更 変更, ログインの手助け 手助け) {
        this.照会 = 照会;
        this.変更 = 変更;
        this.手助け = 手助け;
    }

    @GetMapping("/users/{id}/edit")
    ModelAndView 表示する(@PathVariable String id) {
        利用者 利用者 = 探す(id);
        return 画面を作る(利用者, 利用者の入力.いまの値(利用者));
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping("/users/{id}")
    ModelAndView 変更する(@PathVariable String id, 利用者の入力 入力, RedirectAttributes 次の画面) {
        利用者 利用者 = 探す(id);
        try {
            変更.変更する(利用者.ログインID(), 入力.内容(利用者.内容().共用端末()), 入力.version());
        } catch (登録済み 違反) {
            return 断る(表示する(id), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(利用者, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 一覧へ戻る(次の画面, id + " の内容を変えました。");
    }

    @PostMapping("/users/{id}/stop")
    ModelAndView 停止する(@PathVariable String id, RedirectAttributes 次の画面) {
        return 操作する(id, 次の画面, 対象 -> {
            変更.停止する(対象);
            return id + " を停止しました。";
        });
    }

    @PostMapping("/users/{id}/resume")
    ModelAndView 再開する(@PathVariable String id, RedirectAttributes 次の画面) {
        return 操作する(id, 次の画面, 対象 -> {
            変更.再開する(対象);
            return id + " を再開しました。";
        });
    }

    @PostMapping("/users/{id}/unlock")
    ModelAndView ロックを解く(@PathVariable String id, RedirectAttributes 次の画面) {
        return 操作する(id, 次の画面, 対象 -> {
            手助け.ロックを解く(対象);
            return id + " のロックを解きました。";
        });
    }

    /** 渡すパスワードは、次の画面で 1 回だけ出す。 */
    @PostMapping("/users/{id}/password-reset")
    ModelAndView パスワードを渡し直す(@PathVariable String id, RedirectAttributes 次の画面) {
        return 操作する(id, 次の画面, 対象 -> {
            次の画面.addFlashAttribute("password", 手助け.パスワードを渡し直す(対象).値());
            return id + " のパスワードを作り直しました。";
        });
    }

    private ModelAndView 操作する(String id, RedirectAttributes 次の画面, 利用者の操作 操作) {
        利用者 利用者 = 探す(id);
        try {
            return 一覧へ戻る(次の画面, 操作.行う(利用者.ログインID()));
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(利用者, 利用者の入力.いまの値(利用者)), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    private static ModelAndView 一覧へ戻る(RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ);
        return new ModelAndView("redirect:/users");
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private 利用者 探す(String id) {
        return 照会.利用者を探す(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ModelAndView 画面を作る(利用者 利用者, 利用者の入力 入力) {
        部門一覧 部門 = 照会.すべての部門();
        return new ModelAndView("identity/user-edit")
                .addObject("user", 利用者の表示.作る(利用者, 部門))
                .addObject("locked", 照会.ロック中である(利用者))
                .addObject("input", 入力)
                .addObject("departments", 部門.値())
                .addObject("allRoles", 役割.values());
    }

    /** 利用者への 1 つの操作。画面に出す知らせを返す。 */
    @FunctionalInterface
    private interface 利用者の操作 {

        String 行う(ログインID 対象);
    }
}
