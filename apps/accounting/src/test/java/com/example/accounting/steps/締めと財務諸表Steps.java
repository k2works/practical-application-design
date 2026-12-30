package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.closing.application.締めの承認;
import com.example.accounting.closing.application.締めの申請;
import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.期首残高の指示;
import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.与件の令和4年度;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT5 のデモ項目。記帳の準備はアプリケーションの窓口で行い、財務諸表は画面で確かめる。 */
public class 締めと財務諸表Steps {

    private static final 操作者 経理 = new 操作者("keiri");
    private static final 会計期間ID 四月 = new 会計期間ID(new 決算期(2027), new 月度(1));

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 勘定科目の登録 科目の登録;

    @Autowired
    private 会計年度の作成 年度の作成;

    @Autowired
    private 期首残高の登録 期首残高;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 締めの申請 申請;

    @Autowired
    private 締めの承認 承認;

    @Autowired
    private 仕訳の訂正 訂正;

    private 利用者の端末 端末;
    private 確定仕訳 決算整理の仕訳;
    private String 承認の時の貸借対照表;
    private String 承認の時の損益計算書;
    private String 貸借対照表;
    private String 損益計算書;

    @Before("@demo-IT5 or @demo-IT6")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        端末 = new 利用者の端末(port);
    }

    @After("@demo-IT5 or @demo-IT6")
    public void 端末を片付ける() {
        端末.close();
    }

    @前提("4 月に下書きの仕訳が 1 件ある")
    public void 四月に下書きがある() {
        準備.用意する();
        保存.保存する(new 保存要求ID(新しい要求()), 仕訳の例.税込の売上("2027-04-10", 1_000), 経理);
    }

    @もし("経理担当者が 4 月の締めを申請する")
    public void 四月の締めを申請する() {
        assertThat(端末.ログインしてみる("keiri", CucumberSpringConfiguration.PASSWORD)).isTrue();
        assertThat(端末.開く("/closing/2027/1")).isEqualTo("/closing/2027/1");
    }

    @ならば("申請できず、未確定の仕訳の一覧が表示される")
    public void 申請できず一覧が表示される() {
        assertThat(端末.本文()).contains("締めは申請できません", "1 件").doesNotContain("締めを申請する");
        端末.リンクを開く("未確定の仕訳の一覧");
        assertThat(端末.本文()).contains("下書き", "1,100");
    }

    @前提("4 月の決算整理仕訳を確定し、締めを申請している")
    public void 四月の締めを申請している() {
        準備.用意する();
        決算整理の仕訳 = 確定する(仕訳の例.税込の売上("2027-04-30", 1_000).決算整理にする());
        申請.申請する(四月, 経理);
    }

    @もし("社長が貸借対照表と損益計算書を確かめて承認する")
    public void 社長が確かめて承認する() {
        社長でログインする();
        端末.開く("/closing/2027/1");
        端末.画面の大きさを変える(1024, 768);
        // 読み込み前のリンクの文字ではなく、財務諸表の画面から読み込んだ表の文字を待つ。
        端末.現れるまで待つ("資産の合計と、負債・純資産の合計は一致しています", "当期純利益", "暫定（締め前）");
        端末.確認して押す("承認する");
        assertThat(端末.本文()).contains("締めを承認しました", "締め済");
    }

    @ならば("4 月は締め済になり、4 月の日付の仕訳は確定も訂正もできない")
    public void 四月には記帳できない() {
        保存要求ID 要求 = new 保存要求ID(新しい要求());
        仕訳の内容 内容 = 仕訳の例.税込の売上("2027-04-10", 100);
        assertThatThrownBy(() -> 保存.保存する(要求, 内容, 経理)).isInstanceOf(起票日の誤り.class);

        訂正の指示 指示 = new 訂正の指示(決算整理の仕訳.番号(), new 訂正の日付(LocalDate.of(2027, 4, 30)),
                new 訂正理由("金額の誤り"), new 訂正要求ID(新しい要求()), Optional.empty());
        assertThatThrownBy(() -> 訂正.訂正する(指示, 経理)).isInstanceOf(業務ルール違反.class);
    }

    @前提("4 月の仕訳を確定して締めを申請している")
    public void 四月分を申請している() {
        準備.用意する();
        確定する(仕訳の例.税込の売上("2027-04-10", 1_000));
        申請.申請する(四月, 経理);
    }

    @もし("社長が 4 月の貸借対照表を印刷する")
    public void 貸借対照表を印刷する() {
        端末.開く("/financial-statements?to=2027-04-30");
        端末.記録を待って押す("印刷する（PDF で保存）", "/financial-statements/print");
    }

    @ならば("監査ログに締めの申請、承認、印刷が残る")
    public void 監査ログに残る() {
        assertThat(jdbcTemplate.queryForList(
                "SELECT CAST(\"操作\" AS VARCHAR) || ' ' || \"対象テーブル\" FROM \"監査ログデータ\"", String.class))
                .contains("締め申請 会計期間", "締め承認 会計期間", "出力 貸借対照表");
    }

    @前提("社長が 4 月の締めを承認している")
    public void 四月を締めている() {
        準備.用意する();
        確定する(仕訳の例.税込の売上("2027-04-10", 1_000));
        申請.申請する(四月, 経理);
        承認.承認する(四月, Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT MAX(\"ID\") FROM \"会計期間履歴データ\"", Integer.class)), 経理);
        社長でログインする();
        承認の時の貸借対照表 = 財務諸表を読む("/financial-statements?to=2027-04-30");
        承認の時の損益計算書 = 財務諸表を読む("/financial-statements?to=2027-04-30&view=損益計算書");
    }

    @もし("5 月の仕訳を確定する")
    public void 五月の仕訳を確定する() {
        確定する(仕訳の例.税込の売上("2027-05-10", 5_000));
    }

    @ならば("4 月の貸借対照表と損益計算書は承認の時と同じである")
    public void 四月の数字は変わらない() {
        assertThat(財務諸表を読む("/financial-statements?to=2027-04-30")).isEqualTo(承認の時の貸借対照表)
                .contains("1,100");
        assertThat(財務諸表を読む("/financial-statements?to=2027-04-30&view=損益計算書"))
                .isEqualTo(承認の時の損益計算書).contains("1,000");
    }

    private 確定仕訳 確定する(仕訳の内容 内容) {
        var 下書き = 保存.保存する(new 保存要求ID(新しい要求()), 内容, 経理).下書き();
        return 確定.確定する(下書き.番号(), 1, new 確定要求ID(新しい要求()), 経理);
    }

    private String 財務諸表を読む(String path) {
        端末.開く(path);
        return 端末.本文();
    }

    /** 社長は、管理部門の責任者が画面で登録して、仮のパスワードを決め直す。 */
    private void 社長でログインする() {
        String 仮のパスワード;
        try (利用者の端末 責任者 = new 利用者の端末(port)) {
            assertThat(責任者.ログインしてみる("sekinin", CucumberSpringConfiguration.責任者のパスワード)).isTrue();
            仮のパスワード = 責任者.利用者を登録する("shacho", "見本の社長", "社長");
        }
        assertThat(端末.ログインしてみる("shacho", 仮のパスワード)).isTrue();
        端末.パスワードを決める(UUID.randomUUID().toString());
    }

    @前提("令和 3 年度末の残高を期首残高にして、令和 4 年度の仕訳を確定している")
    public void 令和4年度を記帳する() {
        与件の令和4年度.すべての科目().forEach(this::無ければ登録する);
        年度の作成.作る(LocalDate.of(2022, 4, 1), 経理);
        期首残高.登録する(new 期首残高の指示(new 保存要求ID(新しい要求()), 与件の令和4年度.期首残高の明細(), List.of(),
                Optional.empty()), 経理);
        var 下書き = 保存.保存する(new 保存要求ID(新しい要求()),
                仕訳の例.仕訳("2023-03-31", 与件の令和4年度.取引の明細()), 経理).下書き();
        確定.確定する(下書き.番号(), 1, new 確定要求ID(新しい要求()), 経理);
    }

    @もし("年度末の貸借対照表と累計の損益計算書を開く")
    public void 年度末の財務諸表を開く() {
        assertThat(端末.ログインしてみる("keiri", CucumberSpringConfiguration.PASSWORD)).isTrue();
        端末.開く("/financial-statements?to=2023-03-31");
        貸借対照表 = 端末.本文();
        端末.開く("/financial-statements?to=2023-03-31&view=損益計算書&span=累計");
        損益計算書 = 端末.本文();
    }

    @ならば("資産合計は {金額} 千円、売上高は {金額} 千円、営業利益は {金額} 千円になる")
    public void 与件の金額になる(Integer 資産合計, Integer 売上高, Integer 営業利益) {
        assertThat(貸借対照表).contains("資産の合計\t" + 円にする(資産合計), "一致しています");
        assertThat(損益計算書).contains("売上高\t" + 円にする(売上高), "営業利益\t" + 円にする(営業利益));
    }

    private void 無ければ登録する(与件の令和4年度.科目の金額 一件) {
        if (jdbcTemplate.queryForList(
                "SELECT 1 FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = ?", 一件.コード()).isEmpty()) {
            科目の登録.登録する(勘定科目.新しく作る(new 勘定科目コード(一件.コード()), new 勘定科目名(一件.名称()),
                    new 科目の分類(一件.区分(), Optional.of(費用区分.固定費).filter(固定 -> 一件.区分() == 取引要素区分.費用)),
                    new 表示順(Integer.parseInt(一件.コード()))), 経理);
        }
    }

    private static String 円にする(int 千円) {
        return "%,d".formatted(千円 * 1_000L);
    }

    private static String 新しい要求() {
        return UUID.randomUUID().toString();
    }
}
