package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.steps.仕訳の入力.行;
import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT1 のデモ項目。業務の判断は書かず、端末を操作して結果を確かめる。 */
public class 仕訳と試算表Steps {

    @LocalServerPort
    private int port;

    /** 試算表の画面ができる Bolt 7 までは、試算表の元になる月次の残高を読んで確かめる。書き込みには使わない。 */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final String 確定要求ID = UUID.randomUUID().toString();
    private 経理の端末 端末;
    private String 仕訳番号;
    private String 再送で返った仕訳番号;
    private int 仕訳ID;

    @Before("@demo-IT1")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        端末 = new 経理の端末(port);
    }

    @After("@demo-IT1")
    public void 端末を片付ける() {
        端末.close();
    }

    @前提("経理担当者がログインしている")
    public void 経理担当者がログインしている() {
        端末.ログインする("keiri", CucumberSpringConfiguration.PASSWORD);
    }

    @かつ("勘定科目「{word}」「{word}」「{word}」が登録されている")
    public void 勘定科目が登録されている(String 科目1, String 科目2, String 科目3) {
        Stream.of(科目1, 科目2, 科目3).map(見本の科目::名前で選ぶ).forEach(端末::勘定科目を登録する);
    }

    @かつ("{日付} から始まる会計年度が作られている")
    public void 会計年度が作られている(LocalDate 開始日) {
        端末.会計年度を作る(開始日);
    }

    @もし("起票日 {日付}、{明細} の仕訳を入力して確定する")
    public void 仕訳を確定する(LocalDate 起票日, List<行> 明細) {
        仕訳番号 = 端末.確定する(new 仕訳の入力(起票日, 明細));
    }

    @ならば("仕訳番号が付く")
    public void 仕訳番号が付く() {
        assertThat(仕訳番号).matches("J-\\d{4}-\\d{6}");
    }

    @かつ("{int} 月の試算表の借方合計と貸方合計がどちらも {金額} になる")
    public void 試算表の合計になる(int 月, Integer 金額) {
        String 表示 = String.format("%,d", 金額);
        assertThat(端末.試算表の合計(YearMonth.of(2027, 月))).containsExactly(表示, 表示);
    }

    @もし("起票日 {日付}、{明細} の仕訳を下書きとして保存する")
    public void 下書きとして保存する(LocalDate 起票日, List<行> 明細) {
        端末.下書きを保存する(new 仕訳の入力(起票日, 明細));
    }

    @ならば("差額 {金額} が表示される")
    public void 差額が表示される(Integer 金額) {
        assertThat(端末.差額()).isEqualTo(String.format("%,d", 金額));
    }

    @かつ("確定しようとすると理由が表示され、試算表は変わらない")
    public void 確定できず試算表は変わらない() {
        端末.確定を押す();
        assertThat(端末.確定できない理由()).contains("貸借が一致しません");
        assertThat(残高の合計()).isEqualTo(Map.of("借方", 0, "貸方", 0));
    }

    @かつ("起票日 {日付}、{明細} の仕訳を確定している")
    public void 仕訳を確定している(LocalDate 起票日, List<行> 明細) {
        仕訳ID = 端末.下書きを送る(UUID.randomUUID().toString(), new 仕訳の入力(起票日, 明細));
        仕訳番号 = 端末.確定を送る(仕訳ID, 確定要求ID);
    }

    @かつ("確定の応答が端末に届かなかった")
    public void 応答が届かなかった() {
        // 端末は結果を知らないので、同じ確定要求 ID を持ち続ける。通信の遮断は Bolt 6-3 の E2E で確かめる。
        assertThat(再送で返った仕訳番号).isNull();
    }

    @もし("同じ確定をもう一度送る")
    public void もう一度送る() {
        再送で返った仕訳番号 = 端末.確定を送る(仕訳ID, 確定要求ID);
    }

    @ならば("同じ仕訳番号が返り、試算表の金額は 1 件分のままである")
    public void 一件分のままである() {
        assertThat(再送で返った仕訳番号).isEqualTo(仕訳番号);
        assertThat(残高の合計()).isEqualTo(Map.of("借方", 110_000, "貸方", 110_000));
    }

    @もし("ログインせずに仕訳入力の画面を開く")
    public void ログインせずに開く() {
        端末.開いてみる("/journals/new");
    }

    @ならば("ログインの画面が表示される")
    public void ログインの画面が表示される() {
        assertThat(端末.今の画面()).as("ログインせずに開いた後の画面").isEqualTo("/login");
    }

    private Map<String, Integer> 残高の合計() {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(\"借方金額\"), 0), COALESCE(SUM(\"貸方金額\"), 0) FROM \"月次勘定科目残高\"",
                (row, number) -> Map.of("借方", row.getInt(1), "貸方", row.getInt(2)));
    }
}
