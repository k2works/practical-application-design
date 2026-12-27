package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.統合の候補;
import com.example.salesmanagement.shared.出荷後の統合解除の権限;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** EC 顧客を既存の顧客に統合する（候補・統合・新規登録・解除）。個人情報は監査に出さない（US-37）。 */
@SpringBootTest
@ActiveProfiles("dev")
class EC顧客の統合Test {

    private static final String 氏名 = "統合テスト 花子";

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC顧客の統合候補 候補探し;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 顧客リポジトリ 顧客一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private 出荷後の統合解除の権限 出荷後の権限;

    @Autowired
    private PlatformTransactionManager 取引管理;

    private <T> T 操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            return new TransactionTemplate(取引管理).execute(状態 -> 処理.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 操作者として実行(Runnable 処理) {
        操作者として(() -> {
            処理.run();
            return true;
        });
    }

    private static String 新しい電話() {
        return "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }

    private EC注文番号 取り込む(String 電話, String メール, boolean 同意, String EC商品) {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る(氏名, メール, 電話, 同意), List.of(EC注文明細.作る(EC商品, 1, 500)));
        操作者として(() -> 取込.取り込む(番号, 内容));
        return 番号;
    }

    private EC注文番号 取込済の注文(String 電話, String メール, boolean 同意) {
        String 商品 = "SKU-" + UUID.randomUUID();
        操作者として(() -> 対応の登録.登録する(
                new com.example.salesmanagement.ecorder.domain.EC商品コード(商品),
                new com.example.salesmanagement.shared.商品コード("PD000001")));
        return 取り込む(電話, メール, 同意, 商品);
    }

    private 顧客番号 顧客を登録する(String 電話) {
        return 操作者として(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 注文.探す(番号).orElseThrow().状態();
    }

    private java.util.Optional<顧客番号> 統合先(EC注文番号 番号) {
        return 候補探し.統合先(番号);
    }

    private static String メール() {
        return "m-" + UUID.randomUUID() + "@example.com";
    }

    @Test
    void 電話番号が一致する顧客が_候補に出る() {
        String 電話 = 新しい電話();
        顧客番号 既存 = 顧客を登録する(電話);
        EC注文番号 番号 = 取込済の注文(電話, メール(), true);

        var 候補 = 操作者として(() -> 候補探し.探す(番号));

        assertThat(候補.候補()).containsExactly(new 統合の候補(既存, true, false));
    }

    @Test
    void 一致する顧客が無ければ_候補は空() {
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);

        assertThat(操作者として(() -> 候補探し.探す(番号)).空か()).isTrue();
    }

    @Test
    void 統合した顧客と同じメールの注文には_メールの一致で候補が出る() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        String メール = メール();
        EC注文番号 最初 = 取込済の注文(新しい電話(), メール, true);
        操作者として実行(() -> 統合.統合する(最初, 既存));

        EC注文番号 次 = 取込済の注文(新しい電話(), メール.toUpperCase(java.util.Locale.ROOT), true);

        assertThat(操作者として(() -> 候補探し.探す(次)).候補()).containsExactly(new 統合の候補(既存, false, true));
    }

    @Test
    void 統合すると_統合先が決まり_状態は変わらず_監査に個人情報が出ない() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        String メール = メール();
        EC注文番号 番号 = 取込済の注文("090-1111-2222", メール, true);

        操作者として実行(() -> 統合.統合する(番号, 既存));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(統合先(番号)).contains(既存);
        List<String> 備考 = jdbc.queryForList(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC顧客名寄せデータ' AND \"レコードID\" = ?",
                String.class, 番号.値());
        assertThat(備考).hasSize(1);
        assertThat(備考.get(0)).contains(既存.値()).doesNotContain(氏名, メール, "09011112222", "090-1111-2222", "東京都");
    }

    @Test
    void 統合済みの注文は_もう一度統合できない() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(番号, 既存));

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.統合する(番号, 既存))).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 保留の注文と_存在しない顧客は_統合できない() {
        EC注文番号 保留 = 取り込む(新しい電話(), メール(), true, "SKU-" + UUID.randomUUID());
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 取込済 = 取込済の注文(新しい電話(), メール(), true);

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.統合する(保留, 既存))).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 操作者として実行(() -> 統合.統合する(取込済, new 顧客番号("CST999999"))))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("顧客が見つかりません");
        assertThat(状態(取込済)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 解除すると_統合先が外れ_別の顧客に統合し直せる() {
        顧客番号 最初 = 顧客を登録する(新しい電話());
        顧客番号 次 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(番号, 最初));

        操作者として実行(() -> 統合.解除する(番号));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(統合先(番号)).isEmpty();

        操作者として実行(() -> 統合.統合する(番号, 次));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(統合先(番号)).contains(次);
    }

    @Test
    void キャンセルした注文を解除しても_キャンセルのまま_取込済に戻らない() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(番号, 既存));
        操作者として実行(() -> 注文.状態を記録する(番号, EC注文の状態.キャンセル));

        操作者として実行(() -> 統合.解除する(番号));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.キャンセル);
        assertThat(統合先(番号)).isEmpty();
    }

    @Test
    void 履歴に昔の顧客確定の行があっても_状態は取込済のまま() {
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        jdbc.update("INSERT INTO \"EC注文状態履歴データ\" (\"EC注文ID\", \"状態\", \"作成者\", \"更新者\")"
                + " SELECT \"ID\", '顧客確定', 'senmu', 'senmu' FROM \"EC注文データ\" WHERE \"EC注文番号\" = ?", 番号.値());

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 統合していない注文は_解除できない() {
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.解除する(番号)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("統合していません");
    }

    @Test
    void 新規の顧客として登録すると_同意に従う案内可否で顧客ができ_統合先になる() {
        String 電話 = 新しい電話();
        EC注文番号 同意あり = 取込済の注文(電話, メール(), true);
        EC注文番号 同意なし = 取込済の注文(新しい電話(), メール(), false);

        顧客番号 作った = 操作者として(() -> 統合.新規の顧客として登録する(同意あり));
        顧客番号 作った2 = 操作者として(() -> 統合.新規の顧客として登録する(同意なし));

        assertThat(顧客一覧.顧客番号で探す(作った).orElseThrow().案内()).isEqualTo(案内可否.可);
        assertThat(顧客一覧.顧客番号で探す(作った2).orElseThrow().案内()).isEqualTo(案内可否.不可);
        assertThat(統合先(同意あり)).contains(作った);
    }

    @Test
    void 電話番号の無い注文は_新規の顧客にできない() {
        EC注文番号 番号 = 取込済の注文(null, メール(), true);

        assertThatThrownBy(() -> 操作者として(() -> 統合.新規の顧客として登録する(番号)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("電話番号");
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 解除と新規登録も_監査に残り_個人情報は出ない() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        String メール = メール();
        EC注文番号 解除する注文 = 取込済の注文("090-3333-4444", メール, true);
        操作者として実行(() -> 統合.統合する(解除する注文, 既存));
        操作者として実行(() -> 統合.解除する(解除する注文));
        EC注文番号 新規にする注文 = 取込済の注文("090-5555-6666", メール, true);
        操作者として実行(() -> 統合.新規の顧客として登録する(新規にする注文));

        List<String> 解除 = jdbc.queryForList("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC顧客名寄せデータ'"
                + " AND \"レコードID\" = ? AND \"操作\" = '取消'", String.class, 解除する注文.値());
        List<String> 新規 = jdbc.queryForList("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC顧客名寄せデータ'"
                + " AND \"レコードID\" = ? AND \"操作\" = '更新'", String.class, 新規にする注文.値());
        assertThat(解除).hasSize(1);
        assertThat(新規).hasSize(1);
        assertThat(解除.get(0) + 新規.get(0)).doesNotContain(氏名, メール, "09033334444", "090-3333-4444",
                "09055556666", "090-5555-6666", "東京都");
    }

    @Test
    void キャンセルした注文は_対応表の登録で取込済に戻らず_統合も新規登録もできない() {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 保留 = 取り込む(新しい電話(), メール(), true, 商品);
        操作者として(() -> キャンセル.取り消す(保留));

        操作者として(() -> 対応の登録.登録する(
                new com.example.salesmanagement.ecorder.domain.EC商品コード(商品),
                new com.example.salesmanagement.shared.商品コード("PD000001")));

        assertThat(状態(保留)).isEqualTo(EC注文の状態.キャンセル);
        顧客番号 既存 = 顧客を登録する(新しい電話());
        assertThatThrownBy(() -> 操作者として実行(() -> 統合.統合する(保留, 既存))).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 操作者として(() -> 統合.新規の顧客として登録する(保留))).isInstanceOf(業務ルール違反.class);
    }

    private EC注文番号 出荷済に統合した注文() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(番号, 既存));
        操作者として実行(() -> 注文.状態を記録する(番号, EC注文の状態.出荷済));
        return 番号;
    }

    private String 理由の列(EC注文番号 番号) {
        return jdbc.queryForObject("SELECT n.\"理由\" FROM \"EC顧客名寄せデータ\" n JOIN \"EC注文データ\" o ON o.\"ID\" = n.\"EC注文ID\""
                + " WHERE o.\"EC注文番号\" = ? AND n.\"種類\" = '解除'", String.class, 番号.値());
    }

    @Test
    void 出荷前は_権限が無くても解除でき_理由は省けて_書けば残る() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 理由なし = 取込済の注文(新しい電話(), メール(), true);
        EC注文番号 理由あり = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(理由なし, 既存));
        操作者として実行(() -> 統合.統合する(理由あり, 既存));

        操作者として実行(() -> 統合.解除する(理由なし, ""));
        操作者として実行(() -> 統合.解除する(理由あり, " 別の人と取り違えた "));

        assertThat(統合先(理由なし)).isEmpty();
        assertThat(統合先(理由あり)).isEmpty();
        assertThat(理由の列(理由なし)).isNull();
        assertThat(理由の列(理由あり)).isEqualTo("別の人と取り違えた");
    }

    @Test
    void 出荷後は_管理者でなければ解除できず_統合先は残る() {
        when(出荷後の権限.持つ()).thenReturn(false);
        EC注文番号 番号 = 出荷済に統合した注文();

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.解除する(番号, "誤り")))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("管理者だけ");

        assertThat(統合先(番号)).isPresent();
    }

    @Test
    void 出荷後は_管理者でも理由が無ければ解除できない() {
        when(出荷後の権限.持つ()).thenReturn(true);
        EC注文番号 番号 = 出荷済に統合した注文();

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.解除する(番号, " ")))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");

        assertThat(統合先(番号)).isPresent();
    }

    @Test
    void 出荷後に管理者が理由を書いて解除すると_統合先が外れ_理由が残り_監査に理由は出ない() {
        when(出荷後の権限.持つ()).thenReturn(true);
        EC注文番号 番号 = 出荷済に統合した注文();

        操作者として実行(() -> 統合.解除する(番号, "取り違え確認のため"));

        assertThat(統合先(番号)).isEmpty();
        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷済);
        assertThat(理由の列(番号)).isEqualTo("取り違え確認のため");
        List<String> 備考 = jdbc.queryForList("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC顧客名寄せデータ'"
                + " AND \"レコードID\" = ? AND \"操作\" = '取消'", String.class, 番号.値());
        assertThat(備考).hasSize(1);
        assertThat(備考.get(0)).contains("出荷後").doesNotContain("取り違え確認のため");
    }

    @Test
    void 理由が二百一文字なら_解除できない() {
        顧客番号 既存 = 顧客を登録する(新しい電話());
        EC注文番号 番号 = 取込済の注文(新しい電話(), メール(), true);
        操作者として実行(() -> 統合.統合する(番号, 既存));

        assertThatThrownBy(() -> 操作者として実行(() -> 統合.解除する(番号, "あ".repeat(201))))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("200 文字");
    }
}
