package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.ギフト送付先の照会;
import com.example.salesmanagement.customer.application.ギフト送付先の管理;
import com.example.salesmanagement.customer.domain.ギフト送付先の集まり;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * S-05 ギフト送付先（US-10）。顧客ごとに、有効な送付先を一覧し、足す・直す・無効にする。
 * 変えたら一覧に戻る（PRG）。入力に誤りがあるときは、入力を残して同じ画面に戻す。
 */
@Controller
@RequestMapping("/customers/{number}/gifts")
public class ギフト送付先画面 {

    private static final String 画面 = "customer/gifts";
    private static final String 入力の名前 = "input";

    private final ギフト送付先の照会 照会;
    private final ギフト送付先の管理 管理;
    private final 顧客の氏名の照会 氏名照会;

    public ギフト送付先画面(ギフト送付先の照会 照会, ギフト送付先の管理 管理, 顧客の氏名の照会 氏名照会) {
        this.照会 = 照会;
        this.管理 = 管理;
        this.氏名照会 = 氏名照会;
    }

    @GetMapping
    public String 開く(@PathVariable String number, Model model) {
        model.addAttribute(入力の名前, ギフト送付先の入力.空());
        return 一覧を出す(number, model);
    }

    @PostMapping
    public String 足す(@PathVariable String number, @ModelAttribute(入力の名前) ギフト送付先の入力 入力, Model model) {
        return 変える(number, model, 足す欄へ戻す(model, 入力), () -> 管理.足す(new 顧客番号(number), 入力.送付先にする()));
    }

    @PostMapping("/{seq}")
    public String 直す(@PathVariable String number, @PathVariable int seq,
            @ModelAttribute(入力の名前) ギフト送付先の入力 入力, Model model) {
        return 変える(number, model, 行へ戻す(model, seq, 入力), () -> 管理.直す(new 顧客番号(number), seq, 入力.送付先にする()));
    }

    @PostMapping("/{seq}/enable")
    public String 戻す(@PathVariable String number, @PathVariable int seq, Model model) {
        return 変える(number, model, 足す欄へ戻す(model, ギフト送付先の入力.空()), () -> 管理.戻す(new 顧客番号(number), seq));
    }

    @PostMapping("/{seq}/disable")
    public String 無効にする(@PathVariable String number, @PathVariable int seq, Model model) {
        return 変える(number, model, 足す欄へ戻す(model, ギフト送付先の入力.空()), () -> 管理.無効にする(new 顧客番号(number), seq));
    }

    /**
     * 変える。誤りのときは、入力を残して戻す（戻し方は呼び出し側が決める）。
     */
    private String 変える(String number, Model model, Runnable 入力を戻す, Runnable 変更) {
        try {
            変更.run();
            return "redirect:/customers/" + number + "/gifts";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
        } catch (DuplicateKeyException _) {
            model.addAttribute("error", "ほかの端末と同時に足したため、もう一度押してください");
        }
        入力を戻す.run();
        return 一覧を出す(number, model);
    }

    private static Runnable 足す欄へ戻す(Model model, ギフト送付先の入力 入力) {
        return () -> model.addAttribute(入力の名前, 入力);
    }

    /** 直すときの入力は、直そうとした行に戻し、足す欄には入れない（入ると、そのまま押して同じ送付先が 2 件になる）。 */
    private static Runnable 行へ戻す(Model model, int 行, ギフト送付先の入力 入力) {
        return () -> {
            model.addAttribute(入力の名前, ギフト送付先の入力.空());
            model.addAttribute("editSeq", 行);
            model.addAttribute("edit", 入力);
        };
    }

    private String 一覧を出す(String number, Model model) {
        try {
            model.addAttribute("customerNumber", number);
            ギフト送付先の集まり 今 = 照会.開く(new 顧客番号(number));
            model.addAttribute("gifts", 今.有効なもの().全部());
            model.addAttribute("disabledGifts", 今.無効なもの().全部());
            model.addAttribute("activeCount", 今.有効な件数());
            model.addAttribute("limit", ギフト送付先の集まり.上限);
            // 氏名は、表示のためだけに取る（保存せず、ログ・監査の備考にも書かない）
            model.addAttribute("customerName", 氏名照会.氏名(new 顧客番号(number)).orElse(""));
        } catch (業務ルール違反 違反) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, 違反.getMessage(), 違反);
        }
        return 画面;
    }
}
