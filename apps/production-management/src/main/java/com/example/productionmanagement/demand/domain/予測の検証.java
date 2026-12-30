package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の対応一覧;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販売予測ファイルの全行を確かめた結果。誤りが 1 行でもあれば、取り込まない。 */
@ValueObject
public record 予測の検証(予測の明細一覧 明細, 予測の誤り一覧 誤り) {

    private static final Pattern 数量の形 = Pattern.compile("\\d{1,7}");

    /** 読み替えに使う、顧客の製品の対応と、自社の製品。 */
    public record 照合先(製品の対応一覧 対応, 製品一覧 製品, LocalDate 今日) {
    }

    public static 予測の検証 確かめる(予測ファイル ファイル, 照合先 先) {
        List<予測の明細> 明細 = new ArrayList<>();
        List<予測の誤り> 誤り = new ArrayList<>();
        Set<String> 出た組 = new HashSet<>();
        for (予測の行 行 : ファイル.行().値()) {
            try {
                予測の明細 一つ = 読み替える(行, 先);
                if (!出た組.add(一つ.製品().値() + " " + 一つ.月())) {
                    throw new 業務ルール違反("同じ製品と対象月の行があります");
                }
                明細.add(一つ);
            } catch (業務ルール違反 違反) {
                誤り.add(new 予測の誤り(行.行番号(), 違反.getMessage()));
            }
        }
        return new 予測の検証(new 予測の明細一覧(明細), new 予測の誤り一覧(誤り));
    }

    public boolean 取り込める() {
        return 誤り.値().isEmpty();
    }

    private static 予測の明細 読み替える(予測の行 行, 照合先 先) {
        製品 対象 = 先.対応().値().stream()
                .filter(対応 -> 対応.顧客側().値().equals(行.コード()))
                .findFirst()
                .flatMap(対応 -> 先.製品().使える製品().探す(対応.製品()))
                .orElseThrow(() -> new 業務ルール違反("顧客側製品コード " + 行.コード() + " に対応する製品がありません"));
        LocalDate 月 = 対象月(行.月());
        if (月.isBefore(先.今日().withDayOfMonth(1))) {
            throw new 業務ルール違反("対象月は、今月より後にしてください");
        }
        return new 予測の明細(対象.コード(), 月, 数量を読む(行.数量()));
    }

    private static LocalDate 対象月(String 文) {
        try {
            return YearMonth.parse(文).atDay(1);
        } catch (DateTimeParseException 例外) {
            throw (業務ルール違反) new 業務ルール違反("対象月は、2027-04 の形で入力してください").initCause(例外);
        }
    }

    private static int 数量を読む(String 文) {
        if (!数量の形.matcher(文).matches()) {
            throw new 業務ルール違反("数量は、0〜9,999,999 の整数で入力してください");
        }
        return Integer.parseInt(文);
    }
}
