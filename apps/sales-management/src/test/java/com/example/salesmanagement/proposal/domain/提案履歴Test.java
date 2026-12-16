package com.example.salesmanagement.proposal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 提案の規則。商品が 1 つ以上、重複なし。調理法とメモは長さを守る。反応は 4 つから選ぶ（US-16）。 */
class 提案履歴Test {

    private static final LocalDateTime 日時 = LocalDateTime.of(2030, 4, 1, 10, 0);

    private static List<商品コード> 商品(String... コード) {
        return java.util.Arrays.stream(コード).map(商品コード::new).toList();
    }

    @Test
    void 商品と調理法と反応を持つ提案を記録できる() {
        提案履歴 提案 = new 提案履歴(
                new 提案番号("PR2030040001"), new 顧客番号("CST000001"), 日時, "EMP-002",
                new 提案の内容(new 提案商品の一覧(商品("PD000001")), "焼く", null),
                new 反応の記録(反応.喜んだ, "また来る"));

        assertThat(提案.調理法()).contains("焼く");
        assertThat(提案.販売番号()).isEmpty();
        assertThat(提案.最初の反応().反応()).isEqualTo(反応.喜んだ);
    }

    @Test
    void 購入なしの提案は販売番号を持たない() {
        提案履歴 提案 = new 提案履歴(
                new 提案番号("PR2030040002"), new 顧客番号("CST000001"), 日時, "EMP-002",
                new 提案の内容(new 提案商品の一覧(商品("PD000001")), null, null),
                new 反応の記録(反応.未確認, null));

        assertThat(提案.調理法()).isEmpty();
        assertThat(提案.販売番号()).isEmpty();
    }

    @Test
    void 商品がなければ断る() {
        List<商品コード> なし = List.of();

        assertThatThrownBy(() -> new 提案商品の一覧(なし))
                .isInstanceOf(業務ルール違反.class).hasMessage("提案する商品を 1 つ以上選んでください");
    }

    @Test
    void 同じ商品を重ねては選べない() {
        List<商品コード> 重複 = 商品("PD000001", "PD000001");

        assertThatThrownBy(() -> new 提案商品の一覧(重複))
                .isInstanceOf(業務ルール違反.class).hasMessage("同じ商品が重なっています");
    }

    @Test
    void 調理法は空なら無しとして扱い_長すぎれば断る() {
        assertThat(new 提案の内容(new 提案商品の一覧(商品("PD000001")), "  ", null).調理法()).isEmpty();
        提案商品の一覧 商品 = new 提案商品の一覧(商品("PD000001"));
        String 長い = "あ".repeat(51);

        assertThatThrownBy(() -> new 提案の内容(商品, 長い, null))
                .isInstanceOf(業務ルール違反.class).hasMessage("調理法は 50 文字までです");
    }

    @Test
    void メモは空なら無しとして扱い_長すぎれば断る() {
        assertThat(new 反応の記録(反応.ふつう, " ").メモ()).isEmpty();
        String 長い = "あ".repeat(201);

        assertThatThrownBy(() -> new 反応の記録(反応.ふつう, 長い))
                .isInstanceOf(業務ルール違反.class).hasMessage("メモは 200 文字までです");
    }

    @ParameterizedTest
    @ValueSource(strings = {"喜んだ", "ふつう", "合わなかった", "未確認"})
    void 反応は名称から選べる(String 名称) {
        assertThat(反応.名称から(名称).name()).isEqualTo(名称);
    }

    @Test
    void 知らない反応は断る() {
        assertThatThrownBy(() -> 反応.名称から("怒った"))
                .isInstanceOf(業務ルール違反.class).hasMessage("反応は、喜んだ・ふつう・合わなかった・未確認から選んでください");
    }
}
