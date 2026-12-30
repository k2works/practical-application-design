package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.application.下書きの保存;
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
import com.example.accounting.shared.勘定科目コード;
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
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT5 のデモ項目。記帳の準備はアプリケーションの窓口で行い、財務諸表は画面で確かめる。 */
public class 締めと財務諸表Steps {

    private static final 操作者 経理 = new 操作者("keiri");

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

    private 利用者の端末 端末;
    private String 貸借対照表;
    private String 損益計算書;

    @Before("@demo-IT5")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        端末 = new 利用者の端末(port);
    }

    @After("@demo-IT5")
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
