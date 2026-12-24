package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.testsupport.販売の仕込み;
import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

/** 店頭販売のデモ項目。業務の判断は書かず、端末を操作して結果を確かめる。 */
public class 店頭販売Steps {

    @LocalServerPort
    private int port;

    /** IT1 には販売と売上を照会する画面が無いので、件数は DB で確かめる。 */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private 店舗の端末 専務;
    private 店舗の端末 店舗スタッフ;
    private final String 確定要求ID = UUID.randomUUID().toString();
    private String 商品コード;
    private JsonNode 販売;
    private HttpResponse<String> 画面;
    private HttpResponse<String> 取消の応答;
    private String 販売番号;

    @Autowired
    private Clock 時計;

    @前提("専務がログインしている")
    public void 専務がログインしている() throws IOException, InterruptedException {
        専務 = ログインした端末("senmu");
    }

    @かつ("加工品「{word}」を個数売り 1 個 {int} 円で登録している")
    public void 加工品を登録している(String 商品名, int 単価) throws IOException, InterruptedException {
        商品コード = 専務.加工品を登録する(商品名, 単価);
    }

    @かつ("計量売りの「{word}」を 100 g {int} 円（外税、軽減税率、切り捨て）で登録している")
    public void 計量売りを登録している(String 商品名, int 単価) throws IOException, InterruptedException {
        商品コード = 専務.計量売りを登録する(商品名, 単価);
    }

    @もし("店舗スタッフが「{word}」を {int} g で確定する")
    public void 重量で確定する(String 商品名, int 重量) throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
        販売 = 店舗スタッフ.販売を確定する(確定要求ID, 店舗スタッフ.商品を検索する(商品名), 重量);
    }

    @ならば("本体は {int} 円、合計は税込 {int} 円で表示される")
    public void 本体と合計が表示される(int 本体, int 合計) {
        assertThat(販売.path("subtotal").asInt()).isEqualTo(本体);
        assertThat(販売.path("totalIncludingTax").asInt()).isEqualTo(合計);
    }

    @かつ("販売の記録に重量 {int} g が残る")
    public void 重量が残る(int 重量) {
        assertThat(jdbcTemplate.queryForList(
                        "SELECT CAST(d.\"数量\" AS INTEGER) || d.\"単位\" FROM \"店頭販売明細\" d"
                                + " JOIN \"店頭販売データ\" r ON r.\"ID\" = d.\"店頭販売ID\""
                                + " WHERE r.\"確定要求ID\" = CAST(? AS UUID)",
                        String.class,
                        確定要求ID))
                .containsExactly(重量 + "g");
    }

    @もし("店舗スタッフが「{word}」を検索して {int} 個を確定する")
    public void 検索して確定する(String 商品名, int 個数) throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
        販売 = 店舗スタッフ.販売を確定する(確定要求ID, 店舗スタッフ.商品を検索する(商品名), 個数);
    }

    @ならば("販売が 1 件記録され、合計は税込 {int} 円で表示される")
    public void 販売が記録される(int 合計) {
        assertThat(販売.path("totalIncludingTax").asInt()).isEqualTo(合計);
        assertThat(販売の件数()).isEqualTo(1);
    }

    @かつ("「{word}」の売上が 1 件計上される")
    public void 売上が計上される(String 販路) {
        assertThat(jdbcTemplate.queryForObject(
                        "SELECT count(*) FROM \"売上データ\" s JOIN \"店頭販売データ\" r ON s.\"発生元の伝票番号\" = r.\"店頭販売番号\""
                                + " WHERE r.\"確定要求ID\" = ? AND CAST(s.\"販路\" AS VARCHAR) = ?",
                        Integer.class,
                        確定要求ID,
                        販路))
                .isEqualTo(1);
    }

    @前提("店舗スタッフが明細を入力して確定している")
    public void 明細を入力して確定している() throws IOException, InterruptedException {
        専務がログインしている();
        加工品を登録している("ベーコン", 800);
        店舗スタッフ = ログインした端末("staff");
        店舗スタッフ.販売を確定する(確定要求ID, 商品コード, 1);
    }

    @かつ("確定の応答が端末に届かなかった")
    public void 応答が届かなかった() {
        // 端末は応答を受け取っていないものとして、何も覚えない。同じ確定要求 ID を持ち続ける。
    }

    @もし("同じ内容をもう一度送る")
    public void もう一度送る() throws IOException, InterruptedException {
        販売 = 店舗スタッフ.販売を確定する(確定要求ID, 商品コード, 1);
    }

    @ならば("販売は 1 件だけ記録されている")
    public void 販売は1件だけ() {
        assertThat(販売の件数()).isEqualTo(1);
    }

    @もし("ログインせずに店頭販売の画面を開く")
    public void ログインせずに開く() throws IOException, InterruptedException {
        画面 = new 店舗の端末(port).画面を開く("/retail-sales");
    }

    @ならば("ログインの画面が表示される")
    public void ログインの画面が表示される() {
        assertThat(画面.statusCode()).as("ログインせずに開いた GET /retail-sales").isEqualTo(302);
        assertThat(画面.headers().firstValue("Location").orElse("")).endsWith("/login");
    }

    @前提("店舗スタッフが当日の販売を確定している")
    public void 当日の販売を確定している() throws IOException, InterruptedException {
        専務がログインしている();
        加工品を登録している("取消のベーコン", 800);
        店舗スタッフ = ログインした端末("staff");
        販売番号 = 店舗スタッフ.販売を確定する(確定要求ID, 商品コード, 1).path("saleNumber").asString();
    }

    @前提("前日に確定した販売がある")
    public void 前日に確定した販売がある() throws IOException, InterruptedException {
        専務がログインしている();
        加工品を登録している("前日のベーコン", 800);
        販売番号 = 販売の仕込み.仕込む(jdbcTemplate, 商品コード, LocalDateTime.now(時計).minusDays(1));
    }

    @もし("店舗スタッフが理由「{word}」を選んで、その販売を取り消す")
    public void 理由を選んで取り消す(String 理由) throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
        取消の応答 = 店舗スタッフ.取り消す(販売番号, 理由);
    }

    @ならば("元の販売は削除されず「取消」として残る")
    public void 元の販売は残る() {
        assertThat(取消の応答.statusCode()).as("取消の応答").isEqualTo(302);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Integer.class, 販売番号)).isEqualTo(1);
        assertThat(取消の件数()).isEqualTo(1);
    }

    @かつ("売上に打ち消し（マイナス）の伝票が 1 件でき、元の売上も残る")
    public void 売上が打ち消される() {
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"売上データ\" u JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                        + " WHERE s.\"店頭販売番号\" = ? AND u.\"売上合計\" > 0", Integer.class, 販売番号)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"売上データ\" r JOIN \"売上データ\" u ON u.\"売上番号\" = r.\"元伝票番号\""
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                        + " WHERE s.\"店頭販売番号\" = ? AND r.\"売上合計\" < 0", Integer.class, 販売番号)).isEqualTo(1);
    }

    @もし("店舗スタッフがその販売を取り消そうとする")
    public void 取り消そうとする() throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
        取消の応答 = 店舗スタッフ.取り消す(販売番号, "客の都合");
    }

    @ならば("権限がないため断られる")
    public void 断られる() {
        assertThat(取消の応答.statusCode()).as("店舗スタッフが前日の販売を取り消した応答").isEqualTo(403);
        assertThat(取消の件数()).isZero();
    }

    @かつ("専務なら、同じ販売を取り消せる")
    public void 専務なら取り消せる() throws IOException, InterruptedException {
        取消の応答 = 専務.取り消す(販売番号, "客の都合");
        assertThat(取消の応答.statusCode()).as("専務が前日の販売を取り消した応答").isEqualTo(302);
        assertThat(取消の件数()).isEqualTo(1);
    }

    private int 取消の件数() {
        return Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"店頭販売取消データ\" c JOIN \"店頭販売データ\" s ON s.\"ID\" = c.\"店頭販売ID\""
                        + " WHERE s.\"店頭販売番号\" = ?", Integer.class, 販売番号));
    }

    private 店舗の端末 ログインした端末(String loginId) throws IOException, InterruptedException {
        店舗の端末 端末 = new 店舗の端末(port);
        端末.ログインする(loginId, CucumberSpringConfiguration.PASSWORD);
        return 端末;
    }

    private int 販売の件数() {
        return Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"店頭販売データ\" WHERE \"確定要求ID\" = ?", Integer.class, 確定要求ID));
    }
}
