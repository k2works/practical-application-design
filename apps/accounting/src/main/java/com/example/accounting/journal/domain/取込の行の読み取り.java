package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.Service;

/**
 * 取込の行の読み取り。
 * 欄を仕訳の言葉にして、起票日の期間と、明細の科目・税区分・取引先・製品を確かめる。
 */
@Service
final class 取込の行の読み取り {

    private static final Pattern 金額の形 = Pattern.compile("\\d{1,14}");
    private static final int 伝票番号の上限 = 30;

    private final 明細の科目の確認 科目の確認;
    private final Consumer<起票日> 期間の確認;

    取込の行の読み取り(明細の科目の確認 科目の確認, Consumer<起票日> 期間の確認) {
        this.科目の確認 = 科目の確認;
        this.期間の確認 = 期間の確認;
    }

    /** @throws 業務ルール違反 行が取り込めないとき。最初の理由を持つ。 */
    取込の明細 読む(取込の行 行) {
        if (行.欄().値().size() != 取込ファイル.列の数()) {
            throw new 業務ルール違反("列の数が違います（%d 列にしてください）。".formatted(取込ファイル.列の数()));
        }
        String 伝票番号 = 行.欄の値(0);
        if (伝票番号.isEmpty() || 伝票番号.length() > 伝票番号の上限) {
            throw new 業務ルール違反("伝票番号を、%d 文字までで入力してください。".formatted(伝票番号の上限));
        }
        LocalDate 日付 = 日付(行.欄の値(1));
        期間の確認.accept(new 起票日(日付));
        仕訳貸借明細 明細 = 明細(行);
        科目の確認.誤りを調べる(明細).ifPresent(理由 -> {
            throw new 業務ルール違反(理由);
        });
        return new 取込の明細(行.番号(), 伝票番号, 日付, 明細, 行.欄の値(8));
    }

    private static 仕訳貸借明細 明細(取込の行 行) {
        貸借区分 側 = Stream.of(貸借区分.values()).filter(一つ -> 一つ.name().equals(行.欄の値(2))).findFirst()
                .orElseThrow(() -> new 業務ルール違反("貸借は、「借方」か「貸方」を入力してください。"));
        return new 仕訳貸借明細(側, new 勘定科目コード(行.欄の値(3)), 仕訳金額(行.欄の値(4)), new 税区分コード(行.欄の値(5)),
                new 内訳(任意(行.欄の値(6), 取引先コード::new), 任意(行.欄の値(7), 製品コード::new)));
    }

    private static <T> Optional<T> 任意(String 欄, Function<String, T> 作り方) {
        return Optional.of(欄).filter(値 -> !値.isEmpty()).map(作り方);
    }

    private static 仕訳金額 仕訳金額(String 欄) {
        if (!金額の形.matcher(欄).matches()) {
            throw new 業務ルール違反("金額は、1 以上の整数で入力してください。");
        }
        return new 仕訳金額(金額.円(Long.parseLong(欄)));
    }

    /** 表計算ソフトは、日付を「2027/4/1」の形で保存することがある。 */
    private static LocalDate 日付(String 欄) {
        try {
            return LocalDate.parse(欄.replace('/', '-'),
                    DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("起票日は、2027-04-01 の形の日付で入力してください。", e);
        }
    }
}
