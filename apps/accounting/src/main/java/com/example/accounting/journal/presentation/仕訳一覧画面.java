package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.一括の確定;
import com.example.accounting.journal.application.一括確定の結果;
import com.example.accounting.journal.application.仕訳一覧の照会;
import com.example.accounting.journal.application.確定の指示;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 仕訳一覧の画面（S-03）。下書きと確定した仕訳を確かめ、下書きをまとめて確定する。
 */
@Controller
public class 仕訳一覧画面 {

    private static final String 利用者の欄 = "loginId";

    private final 仕訳一覧の照会 照会;
    private final 一括の確定 確定;
    private final 確認の内容の組み立て 確認;

    仕訳一覧画面(仕訳一覧の照会 照会, 一括の確定 確定, 確認の内容の組み立て 確認) {
        this.照会 = 照会;
        this.確定 = 確定;
        this.確認 = 確認;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals")
    String 表示する(一覧の絞り込み 絞り込み, Principal principal, Model model) {
        model.addAttribute("filter", 絞り込み);
        model.addAttribute("months", 照会.会計期間を見る().値().stream()
                .map(期間 -> YearMonth.from(期間.範囲().開始日()).toString()).toList());
        model.addAttribute("rows", 行(絞り込み.条件()));
        model.addAttribute(利用者の欄, principal.getName());
        return "journal/list";
    }

    /** 確定は取り消せないので、件数と内容を見せてから確定する。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/journals/confirm-check")
    String 確定を確かめる(
            @RequestParam(name = "id", required = false) List<Integer> ids, Principal principal, Model model) {
        if (ids == null) {
            model.addAttribute("error", "確定する下書きを選んでください。");
            return 表示する(new 一覧の絞り込み("", ""), principal, model);
        }
        List<一覧の行の表示> 対象 = 行(下書きのすべて()).stream().filter(行 -> ids.contains(行.id())).toList();
        model.addAttribute("targets", 確認.組み立てる(対象));
        model.addAttribute("unbalanced", 対象.stream().filter(一覧の行の表示::unbalanced).count());
        model.addAttribute("gone", ids.size() - 対象.size());
        model.addAttribute("requestIds", 対象.stream().map(行 -> UUID.randomUUID().toString()).toList());
        model.addAttribute(利用者の欄, principal.getName());
        return "journal/confirm-check";
    }

    /** 同じ確認の画面から送り直しても、要求 ID が同じなので、二重に確定しない。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/journals/confirm")
    String まとめて確定する(@RequestParam("id") List<Integer> ids,
            @RequestParam("requestId") List<String> requestIds, Principal principal, Model model) {
        List<確定の指示> 指示 = IntStream.range(0, Math.min(ids.size(), requestIds.size()))
                .mapToObj(順 -> new 確定の指示(new 仕訳ID(ids.get(順)), new 確定要求ID(requestIds.get(順))))
                .toList();
        一括確定の結果 結果 = 確定.まとめて確定する(指示, new 操作者(principal.getName()));
        model.addAttribute("confirmed", 結果.確定した().stream().map(仕訳 -> 仕訳.通し番号().値()).toList());
        model.addAttribute("failures", 失敗の表示.結果から作る(結果, 行(下書きのすべて())));
        model.addAttribute(利用者の欄, principal.getName());
        return "journal/confirm-result";
    }

    private List<一覧の行の表示> 行(一覧の条件 条件) {
        return 照会.一覧を見る(条件).値().stream().map(一覧の行の表示::仕訳から作る).toList();
    }

    private static 一覧の条件 下書きのすべて() {
        return new 一覧の条件(Optional.empty(), Optional.empty(), Optional.of(仕訳の状態.下書き));
    }
}
