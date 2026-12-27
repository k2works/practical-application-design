package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.steps.仕訳の入力.行;
import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT3 のデモ項目。業務の判断は書かず、端末を操作して結果を確かめる。 */
public class 仕訳と内訳Steps {

    private static final LocalDate 起票日 = LocalDate.of(2027, 4, 10);
    private static final 見本の科目 売掛金 = 見本の科目.名前で選ぶ("売掛金");
    private static final 見本の科目 売上高 = 見本の科目.名前で選ぶ("売上高");

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private 経理の端末 端末;
    private String 仕訳番号;

    /** どのシナリオも、科目と会計年度がある状態で始める。 */
    @Before("@demo-IT3")
    public void 科目と会計年度を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        端末 = new 経理の端末(port);
        端末.ログインする("keiri", CucumberSpringConfiguration.PASSWORD);
        端末.取引先が必須の勘定科目を登録する(売掛金);
        端末.勘定科目を登録する(売上高);
        try (経理の端末 責任者の端末 = new 経理の端末(port)) {
            責任者の端末.ログインする("sekinin", CucumberSpringConfiguration.責任者のパスワード);
            責任者の端末.会計年度を作る(LocalDate.of(2027, 4, 1));
        }
    }

    @After("@demo-IT3")
    public void 端末を片付ける() {
        端末.close();
    }

    @前提("経理担当者が、製品 {int} 件と取り扱い店 {int} 件を登録した")
    public void 製品と取り扱い店を登録した(int 製品数, int 店の数) {
        端末.製品を登録する("P-001", "見本の化粧水", "見本の系列");
        端末.製品を登録する("P-002", "見本の乳液", "見本の系列");
        端末.取引先を登録する("C-001", "見本の取り扱い店", "取り扱い店");
    }

    @もし("売掛金に取引先を、売上高の {int} 行にそれぞれ製品を選んで確定する")
    public void 取引先と製品を選んで確定する(int 行数) {
        仕訳番号 = 端末.確定する(new 仕訳の入力(起票日, List.of(
                new 行("借方", 売掛金, 300, "C-001", ""),
                new 行("貸方", 売上高, 100, "", "P-001"),
                new 行("貸方", 売上高, 200, "", "P-002"))));
    }

    @ならば("仕訳番号が付き、試算表に反映される")
    public void 試算表に反映される() {
        assertThat(仕訳番号).matches("J-\\d{4}-\\d{6}");
        assertThat(端末.試算表の合計(YearMonth.from(起票日))).containsExactly("300", "300");
    }

    @もし("取引先を選ばずに、売掛金の仕訳を保存する")
    public void 取引先を選ばずに保存する() {
        端末.下書きを保存する(new 仕訳の入力(起票日, List.of(new 行("借方", 売掛金, 100))));
    }

    @前提("下書きが {int} 件あり、{int} 件は貸借が一致しない")
    public void 下書きを用意する(int 件数, int 不一致の件数) {
        端末.取引先を登録する("C-001", "見本の取り扱い店", "取り扱い店");
        for (int 件 = 0; 件 < 件数; 件++) {
            int 貸方 = 件 < 不一致の件数 ? 90 : 100;
            端末.下書きを保存する(new 仕訳の入力(起票日, List.of(
                    new 行("借方", 売掛金, 100, "C-001", ""), new 行("貸方", 売上高, 貸方))));
            端末.下書きの保存を待つ();
        }
    }

    @もし("{int} 件をまとめて確定する")
    public void まとめて確定する(int 件数) {
        端末.一覧の下書きをすべて選んでまとめて確定する();
    }

    @ならば("{int} 件が確定し、{int} 件は理由とともに下書きに残る")
    public void 一部が確定する(int 確定, int 残り) {
        assertThat(端末.本文()).contains(確定 + " 件を確定しました。", 残り + " 件は確定できませんでした。下書きに残っています。", "貸借が一致していません。");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '下書き'", Integer.class)).isEqualTo(残り);
    }

    @ならば("理由が表示され、入力した内容が残る")
    public void 理由が表示され入力が残る() {
        assertThat(端末.保存できない理由()).contains("取引先を選んでください");
        assertThat(端末.入力されている摘要()).isEqualTo("見本の売上");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class)).isZero();
    }
}
