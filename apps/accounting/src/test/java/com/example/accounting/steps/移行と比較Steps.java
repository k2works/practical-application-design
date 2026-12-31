package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT7 のデモ項目。会計年度と科目はアプリケーションの窓口で用意し、ほかはすべて画面で操作する。 */
public class 移行と比較Steps {

    private static final 見本の科目 売掛金 = 見本の科目.名前で選ぶ("売掛金");
    private static final 見本の科目 売上高 = 見本の科目.名前で選ぶ("売上高");
    private static final 見本の科目 仮受消費税 = 見本の科目.名前で選ぶ("仮受消費税");

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    private 経理の端末 経理;
    private 利用者の端末 社長;

    @Before("@demo-IT7")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        経理 = new 経理の端末(port);
        社長 = new 利用者の端末(port);
    }

    @After("@demo-IT7")
    public void 端末を片付ける() {
        経理.close();
        社長.close();
        記録の初期化.戻す(jdbcTemplate);
    }

    @前提("期首残高を画面で登録している")
    public void 期首残高を登録している() {
        準備.用意する();
        経理.ログインする("keiri", CucumberSpringConfiguration.PASSWORD);
        経理.期首残高を確定する("11410 売掛金", 1_000, "21510 仮受消費税");
    }

    @もし("仕訳と決算整理を画面で入力して締めを申請し、社長が承認する")
    public void 入力して締める() {
        経理.確定する(売上("2027-04-10", 1_000));
        経理.決算整理を確定する(売上("2027-04-30", 200));
        経理.締めを申請する(2027, 1);

        社長.社長としてログインする(port);
        社長.開く("/financial-statements?to=2027-04-30");
        assertThat(社長.本文()).contains("暫定（締め前）");
        社長.開く("/closing/2027/1");
        社長.現れるまで待つ("資産の合計と、負債・純資産の合計は一致しています", "当期純利益");
        社長.確認して押す("承認する");
        assertThat(社長.本文()).contains("締めを承認しました");
    }

    @ならば("貸借対照表が期首残高と当月の仕訳の合計になり、「暫定」が消える")
    public void 貸借対照表を確かめる() {
        社長.開く("/financial-statements?to=2027-04-30");
        // 資産は、期首残高 1,000、売上 1,100、決算整理 220 の合計。
        assertThat(社長.本文()).contains("資産の合計\t2,320", "一致しています").doesNotContain("暫定");
    }

    @前提("2 か月分を締めている")
    public void 二か月分を締めている() {
        期首残高を登録している();
        社長.社長としてログインする(port);
        経理.確定する(売上("2027-04-10", 1_000));
        締めて承認する(1);
        経理.確定する(売上("2027-05-10", 2_000));
        締めて承認する(2);
    }

    @もし("財務諸表で比較の対象に前月を選ぶ")
    public void 前月を選ぶ() {
        社長.開く("/financial-statements?to=2027-05-31");
        社長.選んで表示する("前月");
    }

    @ならば("項目ごとに増減額と増減率が並ぶ")
    public void 増減を確かめる() {
        assertThat(社長.本文()).contains("前月（2027 年 4 月）", "資産の合計\t4,300\t2,100\t+2,200\t+104.76 %");
    }

    private void 締めて承認する(int 月度) {
        経理.締めを申請する(2027, 月度);
        社長.開く("/closing/2027/" + 月度);
        社長.現れるまで待つ("当期純利益");
        社長.確認して押す("承認する");
        assertThat(社長.本文()).contains("締めを承認しました");
    }

    private static 仕訳の入力 売上(String 日付, int 税抜) {
        int 消費税 = 税抜 / 10;
        return new 仕訳の入力(LocalDate.parse(日付), List.of(
                new 仕訳の入力.行("借方", 売掛金, 税抜 + 消費税),
                new 仕訳の入力.行("貸方", 売上高, 税抜),
                new 仕訳の入力.行("貸方", 仮受消費税, 消費税)));
    }
}
