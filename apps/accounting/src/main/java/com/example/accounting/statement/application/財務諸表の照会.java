package com.example.accounting.statement.application;

import com.example.accounting.ledger.application.期首からの残高;
import com.example.accounting.ledger.application.期首からの残高の照会;
import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.statement.domain.損益計算書;
import com.example.accounting.statement.domain.財務諸表の行;
import com.example.accounting.statement.domain.貸借対照表;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 財務諸表の照会。
 */
@Service
public class 財務諸表の照会 {

    private final 期首からの残高の照会 残高の照会;
    private final 勘定科目リポジトリ 科目の記録;

    public 財務諸表の照会(期首からの残高の照会 残高の照会, 勘定科目リポジトリ 科目の記録) {
        this.残高の照会 = 残高の照会;
        this.科目の記録 = 科目の記録;
    }

    @Transactional(readOnly = true)
    public List<LocalDate> 選べる月の末日() {
        return 残高の照会.選べる月の末日();
    }

    @Transactional(readOnly = true)
    public Optional<LocalDate> 初めに示す末日(LocalDate 今日) {
        return 残高の照会.締めていない最初の月の末日(今日);
    }

    /** 末日の月が締め済でなければ、数字は未確定。 */
    @Transactional(readOnly = true)
    public boolean 未確定(LocalDate 末日) {
        return !残高の照会.照会する(末日).締め済();
    }

    /**
     * 指定した末日の月の損益計算書と、比較の対象。累計は、期首からの分。
     * 前年度は 1 年分の累計なので、月次では比べない。
     */
    @Transactional(readOnly = true)
    public 損益計算書の照会結果 損益計算書を作る(LocalDate 末日, 集計の範囲 範囲, List<比較の対象> 対象) {
        期首からの残高 残高 = 残高の照会.照会する(末日);
        boolean 累計 = 範囲 == 集計の範囲.累計;
        List<比較の対象> 比べる対象 = 対象.stream().filter(一つ -> 累計 || 一つ != 比較の対象.前年度).toList();
        勘定科目の一覧 科目 = 科目の記録.すべての科目();
        Function<期首からの残高, 科目の増減の一覧> 集計 = 累計 ? 期首からの残高::増減 : 期首からの残高::当月の増減;
        List<比較の列<期首からの残高>> 列 = 比較の残高(末日, 残高.期首(), 比べる対象);
        Set<勘定科目コード> 示す = 行のある科目(Stream.concat(Stream.of(残高), 列.stream().flatMap(一つ -> 一つ.表().stream()))
                .flatMap(一つ -> 損益計算書.作る(科目, 集計.apply(一つ)).行().stream()));
        return new 損益計算書の照会結果(損益計算書.作る(科目, 集計.apply(残高), 示す),
                累計 ? 残高.期首() : 残高.月初(), !残高.締め済(),
                列.stream().map(一つ -> 表にする(一つ, 値 -> 損益計算書.作る(科目, 集計.apply(値), 示す),
                        表 -> 表.行().stream())).toList());
    }

    /** 指定した末日の月までの貸借対照表と、比較の対象。締めていない月の数字は、暫定になる。 */
    @Transactional(readOnly = true)
    public 貸借対照表の照会結果 貸借対照表を作る(LocalDate 末日, List<比較の対象> 対象) {
        期首からの残高 残高 = 残高の照会.照会する(末日);
        勘定科目の一覧 科目 = 科目の記録.すべての科目();
        List<比較の列<期首からの残高>> 列 = 比較の残高(末日, 残高.期首(), 対象);
        Set<勘定科目コード> 示す = 行のある科目(Stream.concat(Stream.of(残高), 列.stream().flatMap(一つ -> 一つ.表().stream()))
                .flatMap(一つ -> 貸借対照表.作る(科目, 一つ.増減()).すべての行()));
        return new 貸借対照表の照会結果(貸借対照表.作る(科目, 残高.増減(), 示す), 残高.期首(), !残高.締め済(),
                列.stream().map(一つ -> 表にする(一つ, 値 -> 貸借対照表.作る(科目, 値.増減(), 示す),
                        貸借対照表::すべての行)).toList());
    }

    /** 会計期間にない月の対象は、残高なしにする。 */
    private List<比較の列<期首からの残高>> 比較の残高(LocalDate 末日, LocalDate 期首, List<比較の対象> 対象) {
        List<LocalDate> 月 = 残高の照会.選べる月の末日();
        return 対象.stream().map(一つ -> {
            LocalDate 対象の末日 = 一つ.末日(末日, 期首);
            return new 比較の列<>(一つ, 対象の末日, Optional.of(対象の末日).filter(月::contains).map(残高の照会::照会する));
        }).toList();
    }

    private static Set<勘定科目コード> 行のある科目(Stream<財務諸表の行> 行) {
        return 行.flatMap(一つ -> 一つ.科目().stream()).collect(Collectors.toSet());
    }

    /** すべての行がゼロの表は、比較する残高がないので示さない。 */
    private static <T> 比較の列<T> 表にする(比較の列<期首からの残高> 列, Function<期首からの残高, T> 作り方,
            Function<T, Stream<財務諸表の行>> 行) {
        return new 比較の列<>(列.対象(), 列.末日(), 列.表().map(作り方)
                .filter(表 -> 行.apply(表).anyMatch(一つ -> !一つ.金額().ゼロである())));
    }
}
