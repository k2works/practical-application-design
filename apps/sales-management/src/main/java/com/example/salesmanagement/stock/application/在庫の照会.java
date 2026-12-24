package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロケーションの一覧;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.在庫の一覧;
import com.example.salesmanagement.stock.domain.在庫の絞り込み;
import com.example.salesmanagement.stock.domain.在庫区分;
import com.example.salesmanagement.stock.domain.在庫照会リポジトリ;
import com.example.salesmanagement.stock.domain.期限別の内訳;
import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Function;
import org.springframework.stereotype.Service;

/**
 * 在庫照会（US-34）。画面の条件（文字）を絞り込みにして、在庫の一覧と、冷凍在庫の状況を求める。読むだけ。
 */
@Service
public class 在庫の照会 {

    private final 在庫照会リポジトリ 照会;
    private final 入荷リポジトリ 保管場所一覧;
    private final Clock 時計;

    public 在庫の照会(在庫照会リポジトリ 照会, 入荷リポジトリ 保管場所一覧, Clock 時計) {
        this.照会 = 照会;
        this.保管場所一覧 = 保管場所一覧;
        this.時計 = 時計;
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }

    public ロケーションの一覧 保管場所の選択肢() {
        return 保管場所一覧.保管場所の一覧();
    }

    /** 条件に合うロットを、期限の近い順に。空の条件は絞らない。条件の誤りは業務ルール違反。 */
    public 在庫の一覧 探す(在庫の条件 条件) {
        return 照会.探す(絞り込みにする(条件), 今日());
    }

    /** 冷凍在庫の、週次推移と期限別内訳。 */
    public 冷凍の状況 冷凍の状況を求める() {
        LocalDate 今日 = 今日();
        在庫の一覧 冷凍 = 照会.探す(new 在庫の絞り込み(温度帯.冷凍, null, null, null, null), 今日);
        return new 冷凍の状況(照会.冷凍在庫の推移を求める(今日), 期限別の内訳.集計する(冷凍, 今日));
    }

    private static 在庫の絞り込み 絞り込みにする(在庫の条件 条件) {
        return new 在庫の絞り込み(
                選ぶ(条件.温度帯(), 温度帯::valueOf, "温度帯が正しくありません"),
                選ぶ(条件.区分(), 在庫区分::valueOf, "在庫区分が正しくありません"),
                選ぶ(条件.商品(), 商品コード::new, "商品コードが正しくありません"),
                選ぶ(条件.場所(), 保管場所::new, "保管場所が正しくありません"),
                選ぶ(条件.残日数(), Integer::valueOf, "残日数は数字で入力してください"));
    }

    private static <T> T 選ぶ(String 値, Function<String, T> 変換, String 誤りの説明) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return 変換.apply(値.strip());
        } catch (IllegalArgumentException 誤り) {
            throw new 業務ルール違反(誤りの説明, 誤り);
        }
    }
}
