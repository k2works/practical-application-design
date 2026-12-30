package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.一覧の期間;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳の条件;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.明細の条件;
import com.example.accounting.journal.domain.金額の範囲;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 一覧の絞り込み。
 * 画面の指定。空や読めない指定は、絞らない。
 */
public record 一覧の絞り込み(Map<String, String> 指定) {

    private static final String 状態の欄 = "status";
    private static final String 区分の欄 = "category";
    private static final String 科目の欄 = "account";
    private static final String 取引先の欄 = "partner";
    private static final String 製品の欄 = "product";
    private static final String ページの欄 = "page";
    private static final Set<String> 知っている欄 = Set.of(
            "from", "to", 状態の欄, 区分の欄, "description", 科目の欄, 取引先の欄, 製品の欄, "min", "max",
            ページの欄);

    public 一覧の絞り込み {
        // ログインし直した後の "continue" などは、絞り込みの指定ではない。
        指定 = Map.copyOf(指定.entrySet().stream().filter(欄 -> 知っている欄.contains(欄.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }

    public String 値(String 欄) {
        return 指定.getOrDefault(欄, "").strip();
    }

    /** 何も指定せずに開いたときは、当月の仕訳とすべての下書きを出す。 */
    boolean 初めの表示() {
        return 指定.keySet().stream().allMatch(ページの欄::equals);
    }

    /** 指定されたのに読めない欄の見出し。黙って外すと、条件より広い結果を出してしまう。 */
    List<String> 読めない欄() {
        return Stream.of(
                読めなければ("from", "起票日（始まり）", 読む("from", LocalDate::parse)),
                読めなければ("to", "起票日（終わり）", 読む("to", LocalDate::parse)),
                読めなければ(状態の欄, "状態", 列挙(仕訳の状態.values(), 状態の欄)),
                読めなければ(区分の欄, "区分", 列挙(仕訳区分.values(), 区分の欄)),
                読めなければ(科目の欄, "勘定科目", 読む(科目の欄, 勘定科目コード::new)),
                読めなければ(取引先の欄, "取引先", 読む(取引先の欄, 取引先コード::new)),
                読めなければ(製品の欄, "製品", 読む(製品の欄, 製品コード::new)),
                読めなければ("min", "金額（下限）", 読む("min", 一覧の絞り込み::金額を読む)),
                読めなければ("max", "金額（上限）", 読む("max", 一覧の絞り込み::金額を読む)))
                .flatMap(Function.identity()).toList();
    }

    /** 読めない欄があるときに、利用者に示す文。 */
    Optional<String> 読めない条件の文() {
        return Optional.of(読めない欄()).filter(欄 -> !欄.isEmpty())
                .map(欄 -> "次の検索条件を読めません：%s。その欄を直して、もう一度検索してください。".formatted(String.join("、", 欄)));
    }

    private Stream<String> 読めなければ(String 欄, String 見出し, Optional<?> 読んだ) {
        return Stream.of(見出し).filter(_ -> !値(欄).isEmpty() && 読んだ.isEmpty());
    }

    int ページ() {
        return 読む(ページの欄, Integer::valueOf).filter(番号 -> 番号 > 0).orElse(1);
    }

    /** 条件を保ったまま、別のページを開くための問い合わせ文字列。 */
    String 問い合わせ(int ページ) {
        Stream<String> 条件の欄 = 指定.entrySet().stream()
                .filter(欄 -> !ページの欄.equals(欄.getKey())).sorted(Map.Entry.comparingByKey())
                .map(欄 -> 欄.getKey() + "=" + URLEncoder.encode(欄.getValue(), StandardCharsets.UTF_8));
        return "?" + Stream.concat(条件の欄, Stream.of(ページの欄 + "=" + ページ)).collect(Collectors.joining("&"));
    }

    /** 監査に残す、画面で指定した絞り込み。ページと、空の欄は含めない。 */
    String 指定の表記() {
        String 表記 = 指定.keySet().stream().sorted()
                .filter(欄 -> !ページの欄.equals(欄) && !値(欄).isEmpty())
                .map(欄 -> 欄 + "=" + 値(欄))
                .collect(Collectors.joining("、"));
        if (初めの表示()) {
            return "指定なし（当月の仕訳と、すべての下書き）";
        }
        return 表記.isEmpty() ? "指定なし（すべての仕訳）" : 表記;
    }

    一覧の条件 条件(LocalDate 今日) {
        return new 一覧の条件(期間(今日),
                new 仕訳の条件(列挙(仕訳の状態.values(), 状態の欄), 列挙(仕訳区分.values(), 区分の欄), 値("description")),
                new 明細の条件(読む(科目の欄, 勘定科目コード::new),
                        new 内訳(読む(取引先の欄, 取引先コード::new), 読む(製品の欄, 製品コード::new))),
                new 金額の範囲(読む("min", 一覧の絞り込み::金額を読む), 読む("max", 一覧の絞り込み::金額を読む)));
    }

    private 一覧の期間 期間(LocalDate 今日) {
        if (初めの表示()) {
            YearMonth 当月 = YearMonth.from(今日);
            return new 一覧の期間(Optional.of(当月.atDay(1)), Optional.of(当月.atEndOfMonth()), true);
        }
        return new 一覧の期間(読む("from", LocalDate::parse), 読む("to", LocalDate::parse), false);
    }

    private <T extends Enum<T>> Optional<T> 列挙(T[] 値の一覧, String 欄) {
        return Arrays.stream(値の一覧).filter(一つ -> 一つ.name().equals(値(欄))).findFirst();
    }

    private <T> Optional<T> 読む(String 欄, Function<String, T> 変換) {
        try {
            return Optional.of(値(欄)).filter(文字 -> !文字.isEmpty()).map(変換);
        } catch (IllegalArgumentException | DateTimeParseException | 業務ルール違反 _) {
            return Optional.empty();
        }
    }

    private static 金額 金額を読む(String 文字) {
        return new 金額(new BigDecimal(文字.replace(",", "")));
    }
}
