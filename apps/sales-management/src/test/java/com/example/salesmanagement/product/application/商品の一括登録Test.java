package com.example.salesmanagement.product.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** 一括登録の分け方を、データベースなしで確かめる（US-06）。 */
class 商品の一括登録Test {

    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    private final Set<String> 登録済みの名称 = new HashSet<>();
    private final List<String> 備考 = new ArrayList<>();
    private final 商品の一括登録 一括登録 = 一括登録を作る();

    @Test
    void 備考に一括登録の行番号を残す() {
        取込の結果 結果 = 一括登録.登録する(ファイル(行(2, "ハム")), 登録の仕方.全部の行が正しいときだけ);

        assertThat(結果.登録件数()).isEqualTo(1);
        assertThat(備考).containsExactly("CSV 一括登録 2 行目、商品名: ハム、店頭の単価: 1200 円");
    }

    @Test
    void ファイルの中の同じ商品名は2回目を誤りにする() {
        取込の結果 結果 = 一括登録.登録する(ファイル(行(2, "ハム"), 行(3, "ハム")), 登録の仕方.誤りの行以外);

        assertThat(結果.登録件数()).isEqualTo(1);
        assertThat(結果.誤り()).extracting(行の誤り::理由).containsExactly("2 行目と同じ商品名です");
    }

    @Test
    void 登録済みの商品名は誤りにする() {
        登録済みの名称.add("ハム");

        取込の結果 結果 = 一括登録.登録する(ファイル(行(2, "ハム")), 登録の仕方.誤りの行以外);

        assertThat(結果.登録件数()).isZero();
        assertThat(結果.誤り()).extracting(行の誤り::理由).containsExactly("同じ商品名の商品が登録されています");
    }

    @Test
    void 誤りの行は商品名を押さえず同じ名前の正しい行は登録する() {
        取込の商品 ギフト = new 取込の商品(2, 内容(商品区分.ギフトセット, "ハム"), new 単価(new 金額(1200)));

        取込の結果 結果 = 一括登録.登録する(ファイル(ギフト, 行(3, "ハム")), 登録の仕方.誤りの行以外);

        assertThat(結果.登録件数()).isEqualTo(1);
        assertThat(結果.誤り()).extracting(行の誤り::行番号).containsExactly(2);
        assertThat(備考).containsExactly("CSV 一括登録 3 行目、商品名: ハム、店頭の単価: 1200 円");
    }

    @Test
    void 誤りがあるとき全部の行が正しいときだけなら何も登録しない() {
        取込の結果 結果 = 一括登録.登録する(ファイル(行(2, "ハム"), 行(3, "ハム")), 登録の仕方.全部の行が正しいときだけ);

        assertThat(結果.登録件数()).isZero();
        assertThat(結果.誤り().件数()).isEqualTo(1);
        assertThat(備考).isEmpty();
        assertThat(登録済みの名称).isEmpty();
    }

    private 商品の一括登録 一括登録を作る() {
        AtomicInteger 採番 = new AtomicInteger();
        商品リポジトリ 商品一覧 = (商品リポジトリ) Proxy.newProxyInstance(
                Thread.currentThread().getContextClassLoader(), new Class<?>[] {商品リポジトリ.class},
                (代理, メソッド, 引数) -> switch (メソッド.getName()) {
                    case "商品コードを採番する" -> new 商品コード("P" + 採番.incrementAndGet());
                    case "登録する" -> 登録済みの名称.add(((商品) 引数[0]).内容().名称().名称());
                    case "同じ名称の商品がある" -> 登録済みの名称.contains(引数[0]);
                    default -> throw new UnsupportedOperationException(メソッド.getName());
                });
        Clock 時計 = Clock.fixed(Instant.parse("2030-04-01T01:00:00Z"), ZoneId.of("Asia/Tokyo"));
        商品の登録 登録 = new 商品の登録(商品一覧, 時計, (操作, 対象, 備考の文) -> 備考.add(備考の文));
        return new 商品の一括登録(登録, 商品一覧);
    }

    private static 取込のファイル ファイル(取込の商品... 商品) {
        return new 取込のファイル(new 取込の商品一覧(List.of(商品)), new 行の誤り一覧(List.of()));
    }

    private static 取込の商品 行(int 行番号, String 名称) {
        return new 取込の商品(行番号, 内容(商品区分.加工品, 名称), new 単価(new 金額(1200)));
    }

    private static 商品の内容 内容(商品区分 区分, String 名称) {
        return new 商品の内容(new 商品名(名称, "よみ"), new 取扱区分(区分, 販売単位.個数売り, 温度帯.冷蔵), 税);
    }
}
