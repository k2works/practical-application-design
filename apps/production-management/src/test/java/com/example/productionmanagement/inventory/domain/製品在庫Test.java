package com.example.productionmanagement.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 合格した数の計上と、受注明細への引当（ドメインモデル 6.5、8.4）。 */
class 製品在庫Test {

    private static final 製品コード 製品A = new 製品コード("PROD-0001");
    private static final 製品コード 製品B = new 製品コード("PROD-0002");

    @Test
    void 計上すると在庫数が増え_引き当てると未引当数が減る() {
        製品在庫 計上後 = 在庫("LT-1", 0, 0).計上する(100);

        assertThat(計上後).isEqualTo(在庫("LT-1", 100, 0));
        assertThat(計上後.未引当数()).isEqualTo(100);
        assertThat(計上後.引き当てる(60)).isEqualTo(在庫("LT-1", 100, 60));
        assertThat(計上後.引き当てる(60).未引当数()).isEqualTo(40);
        assertThat(計上後.引き当てる(60).引き当てる(40).未引当数()).isZero();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 41})
    void 未引当の数を超える引当や_正でない引当は断る(int 数) {
        Supplier<製品在庫> 操作 = () -> 在庫("LT-1", 100, 60).引き当てる(数);

        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class)
                .hasMessage("引き当てられる数は、1〜40 個です");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void 正でない数は計上できない(int 数) {
        Supplier<製品在庫> 操作 = () -> 在庫("LT-1", 100, 60).計上する(数);

        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class)
                .hasMessage("在庫に計上できる数は、1 個以上です");
    }

    @Test
    void 棚卸で在庫が引当済を下回ったら_在庫を超える出荷を断る() {
        製品在庫 不足 = 在庫("LT-1", 9, 10);
        assertThatThrownBy(() -> assertThat(不足.出荷する(10)).isNull()).hasMessageContaining("引当を見直してください");
        assertThatThrownBy(() -> 在庫("LT-1", -1, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 製品ごとの未引当数を答え_載っていない製品は零にする() {
        製品別在庫一覧 一覧 = new 製品別在庫一覧(List.of(new 製品別在庫(製品A, 150, 60, LocalDate.of(2027, 1, 8))));

        assertThat(一覧.未引当数(製品A)).isEqualTo(90);
        assertThat(一覧.未引当数(製品B)).isZero();
    }

    @Test
    void 受注明細ごとの引当数を答え_引当のない明細は零にする() {
        引当数一覧 一覧 = new 引当数一覧(Map.of(new 引当先("SO-1", 1), 60));

        assertThat(一覧.数(new 引当先("SO-1", 1))).isEqualTo(60);
        assertThat(一覧.数(new 引当先("SO-1", 2))).isZero();
    }

    private static 製品在庫 在庫(String ロット, int 在庫数, int 引当済数) {
        return new 製品在庫(new 在庫の鍵(製品A, new 在庫のロット(ロット)), 在庫数, 引当済数);
    }

    @Test
    void 出荷すると_在庫数と引当済数が同じ数だけ減る() {
        製品在庫 出荷後 = 在庫("LT-1", 100, 60).出荷する(60);

        assertThat(出荷後).isEqualTo(在庫("LT-1", 40, 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 61})
    void 引き当てた数を超えては出荷できない(int 数) {
        Supplier<製品在庫> 操作 = () -> 在庫("LT-1", 100, 60).出荷する(数);

        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class).hasMessage("出荷できる数は、1〜60 個です");
    }
}
