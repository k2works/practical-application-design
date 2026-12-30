package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.一括の確定;
import com.example.accounting.journal.application.一括確定の結果;
import com.example.accounting.journal.application.仕訳に使う科目の照会;
import com.example.accounting.journal.application.仕訳一覧の照会;
import com.example.accounting.journal.application.確定の指示;
import com.example.accounting.journal.domain.一覧の期間;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳の条件;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.明細の条件;
import com.example.accounting.journal.domain.金額の範囲;
import com.example.accounting.master.domain.集計区分;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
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

    static final String 戻り先の欄 = "journalListQuery";

    private static final String 利用者の欄 = "loginId";

    private static final String 誤りの欄 = "error";

    private static final int 一ページの件数 = 50;

    private final 仕訳一覧の照会 照会;
    private final 一括の確定 確定;
    private final 確認の内容の組み立て 確認;
    private final 仕訳に使う科目の照会 選択肢;

    仕訳一覧画面(仕訳一覧の照会 照会, 一括の確定 確定, 確認の内容の組み立て 確認, 仕訳に使う科目の照会 選択肢) {
        this.選択肢 = 選択肢;
        this.照会 = 照会;
        this.確定 = 確定;
        this.確認 = 確認;
    }

    @必要な操作(操作.仕訳の照会)
    @GetMapping("/journals")
    String 表示する(@RequestParam Map<String, String> 指定, HttpServletRequest request, Model model,
            HttpServletResponse response) {
        一覧の絞り込み 絞り込み = new 一覧の絞り込み(指定);
        一覧の条件 条件 = 絞り込み.条件(照会.今日());
        boolean 読めた = 絞り込み.読めない欄().isEmpty();
        絞り込み.読めない条件の文().ifPresent(文 -> {
            model.addAttribute(誤りの欄, 文);
            response.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        });
        int 件数 = 読めた ? 照会.件数を見る(条件) : 0;
        int ページ = Math.min(絞り込み.ページ(), ページ数(件数));
        戻り先を覚える(request, 指定.isEmpty() ? "" : 絞り込み.問い合わせ(ページ));
        条件を足す(model, 絞り込み);
        選択肢を足す(model);
        ページを足す(model, 絞り込み, 件数, ページ);
        model.addAttribute("rows", Stream.of(条件).filter(_ -> 読めた)
                .flatMap(一つ -> 照会.一覧を見る(一つ, (ページ - 1) * 一ページの件数, 一ページの件数).値().stream()).map(一覧の行の表示::仕訳から作る).toList());
        model.addAttribute(利用者の欄, request.getUserPrincipal().getName());
        return "journal/list";
    }

    private static void 条件を足す(Model model, 一覧の絞り込み 絞り込み) {
        model.addAttribute("filter", 絞り込み);
        model.addAttribute("csv", 絞り込み.問い合わせ(1));
    }

    /** 詳細から一覧へ戻るときに、同じ検索条件を開けるようにする。 */
    private static void 戻り先を覚える(HttpServletRequest request, String 問い合わせ) {
        request.getSession().setAttribute(戻り先の欄, 問い合わせ);
    }

    private static int ページ数(int 件数) {
        return Math.max(1, Math.ceilDiv(件数, 一ページの件数));
    }

    private static void ページを足す(Model model, 一覧の絞り込み 絞り込み, int 件数, int ページ) {
        int 全ページ = ページ数(件数);
        model.addAttribute("total", 件数);
        model.addAttribute("page", ページ);
        model.addAttribute("pages", 全ページ);
        model.addAttribute("previous", ページ > 1 ? 絞り込み.問い合わせ(ページ - 1) : null);
        model.addAttribute("next", ページ < 全ページ ? 絞り込み.問い合わせ(ページ + 1) : null);
    }

    private void 選択肢を足す(Model model) {
        model.addAttribute("accounts", 名称の表(選択肢.すべての科目().値().stream()
                .filter(科目 -> 科目.集計() == 集計区分.計上科目),
                科目 -> 科目.コード().値(), 科目 -> 科目.コード().値() + " " + 科目.名称().値()));
        model.addAttribute("partners", 名称の表(選択肢.すべての取引先().値().stream(),
                取引先 -> 取引先.コード().値(), 取引先 -> 取引先.名称().値()));
        model.addAttribute("products", 名称の表(選択肢.すべての製品().値().stream(),
                製品 -> 製品.コード().値(), 製品 -> 製品.名称().値()));
        model.addAttribute("categories", 仕訳区分.values());
    }

    private static <T> Map<String, String> 名称の表(
            Stream<T> 並び, Function<T, String> コード, Function<T, String> 名称) {
        return 並び.collect(Collectors.toMap(コード, 名称, (先, 後) -> 先, LinkedHashMap::new));
    }

    /** 確定は取り消せないので、件数と内容を見せてから確定する。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/journals/confirm-check")
    String 確定を確かめる(
            @RequestParam(name = "id", required = false) List<Integer> ids, HttpServletRequest request, Model model,
            HttpServletResponse response) {
        if (ids == null) {
            model.addAttribute(誤りの欄, "確定する下書きを選んでください。");
            return 表示する(Map.of(), request, model, response);
        }
        List<一覧の行の表示> 対象 = 下書きの行().stream().filter(行 -> ids.contains(行.id())).toList();
        List<確認の下書き> 読んだ下書き = 確認.組み立てる(対象);
        model.addAttribute("targets", 読んだ下書き);
        model.addAttribute("unbalanced", 読んだ下書き.stream().filter(確認の下書き::unbalanced).count());
        model.addAttribute("gone", ids.size() - 対象.size());
        model.addAttribute("requestIds", 対象.stream().map(行 -> UUID.randomUUID().toString()).toList());
        model.addAttribute(利用者の欄, request.getUserPrincipal().getName());
        return "journal/confirm-check";
    }

    /** 同じ確認の画面から送り直しても、要求 ID が同じなので、二重に確定しない。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/journals/confirm")
    String まとめて確定する(一括確定の入力 入力, HttpServletRequest request, Model model,
            HttpServletResponse response) {
        List<確定の指示> 指示;
        try {
            指示 = 入力.指示();
        } catch (業務ルール違反 e) {
            model.addAttribute(誤りの欄, e.getMessage());
            return 表示する(Map.of(), request, model, response);
        }
        一括確定の結果 結果 = 確定.まとめて確定する(指示, new 操作者(request.getUserPrincipal().getName()));
        model.addAttribute("confirmed", 結果.確定した().stream().map(仕訳 -> 仕訳.通し番号().値()).toList());
        model.addAttribute("failures", 失敗の表示.結果から作る(結果, 下書きの行()));
        model.addAttribute(利用者の欄, request.getUserPrincipal().getName());
        return "journal/confirm-result";
    }

    private List<一覧の行の表示> 下書きの行() {
        return 照会.一覧を見る(下書きのすべて()).値().stream().map(一覧の行の表示::仕訳から作る).toList();
    }

    private static 一覧の条件 下書きのすべて() {
        return new 一覧の条件(new 一覧の期間(Optional.empty(), Optional.empty(), false),
                new 仕訳の条件(Optional.of(仕訳の状態.下書き), Optional.empty(), ""),
                new 明細の条件(Optional.empty(), 内訳.なし()), new 金額の範囲(Optional.empty(), Optional.empty()));
    }
}
