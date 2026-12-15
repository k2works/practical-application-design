package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.固定した時計;
import io.cucumber.java.After;
import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 価格と顧客のデモ項目（IT3）。日付は、テストの時計（固定）からの相対で書く。
 * 価格の登録、顧客の検索と登録、商品の検索の URL は案。作る Bolt で確定する。
 */
public class 商品と顧客Steps {

    private static final String 共通の電話番号 = "090-5550-4321";
    private static final String 顧客1 = "テスト 花子";
    private static final String 顧客2 = "テスト 次郎";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Autowired
    private Clock 時計;

    private 店舗の端末 専務;
    private 店舗の端末 店舗スタッフ;
    private String 商品の番号;
    private String 商品名;
    private int 変更前の履歴;
    private int 変更前の監査;
    private HttpResponse<String> 応答;

    // ---- 価格 ----

    @前提("直営小売の価格が今日から {int} 円の個数売りの商品がある")
    public void 価格のある商品がある(int 単価) throws IOException, InterruptedException {
        専務 = ログインした端末("senmu");
        商品の番号 = 専務.加工品を登録する("価格のテスト商品-" + UUID.randomUUID(), 単価);
    }

    @もし("専務が {int} 日後から {int} 円の価格を登録する")
    public void 価格を登録する(int 日後, int 単価) throws IOException, InterruptedException {
        変更前の履歴 = 件数("SELECT count(*) FROM \"変更履歴データ\" WHERE \"テーブル名\" = '販路別販売単価'");
        変更前の監査 = 件数("SELECT count(*) FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = '価格変更'");
        応答 = 価格を送る(日後, 単価);
        assertThat(応答.statusCode()).as("価格の登録 POST /products/{商品コード}/prices の応答").isEqualTo(302);
    }

    @ならば("{int} 日後までは {int} 円、{int} 日後からは {int} 円で計算される")
    public void 日付で価格が切り替わる(int 前の日, int 前の単価, int 後の日, int 後の単価) {
        assertThat(単価(前の日)).as("%d 日後の単価", 前の日).isEqualTo(前の単価);
        assertThat(単価(後の日)).as("%d 日後の単価", 後の日).isEqualTo(後の単価);
    }

    @かつ("価格の変更が、変更履歴と監査ログに残っている")
    public void 価格の変更が残る() {
        assertThat(件数("SELECT count(*) FROM \"変更履歴データ\" WHERE \"テーブル名\" = '販路別販売単価'"))
                .as("価格の変更履歴（前の価格を閉じた更新と、新しい価格の追加）").isEqualTo(変更前の履歴 + 2);
        assertThat(件数("SELECT count(*) FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = '価格変更'"))
                .as("価格変更の監査ログ").isEqualTo(変更前の監査 + 1);
    }

    @もし("専務が {int} 日後から始まる価格を、同じ販路に登録しようとする")
    public void 重なる価格を登録しようとする(int 日後) throws IOException, InterruptedException {
        応答 = 価格を送る(日後, 1100);
    }

    @ならば("期間が重なるため登録できず、理由が表示される")
    public void 重なりは登録できない() {
        assertThat(応答.statusCode()).as("重なる価格の登録の応答").isNotEqualTo(302);
        assertThat(応答.body()).contains("重なり");
    }

    // ---- 顧客 ----

    @前提("電話番号が同じ顧客が {int} 人登録されている")
    public void 同じ電話番号の顧客がいる(int 人数) {
        assertThat(人数).isEqualTo(2);
        顧客を用意する("CTT001", 顧客1, "M-T0001");
        顧客を用意する("CTT002", 顧客2, "M-T0002");
    }

    @もし("店舗スタッフが電話番号の下 4 桁で探す")
    public void 下4桁で探す() throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
        応答 = 店舗スタッフ.画面を開く("/customers?q=" + 共通の電話番号.substring(共通の電話番号.length() - 4));
    }

    @ならば("2 人が、氏名・会員番号・最終来店日つきで候補に出る")
    public void 候補に出る() {
        assertThat(応答.body()).contains(顧客1, 顧客2, "M-T0001", "M-T0002", "最終来店日");
    }

    @もし("店舗スタッフが、同じ電話番号の新しい顧客を登録しようとする")
    public void 同じ電話番号で登録しようとする() throws IOException, InterruptedException {
        応答 = 店舗スタッフ.フォームを送る("/retail-sales", "/customers",
                Map.of("name", "テスト 三郎", "phone", 共通の電話番号));
    }

    @ならば("既存の顧客が提示され、同一人物ならその顧客を選べる")
    public void 既存の顧客が提示される() {
        assertThat(応答.body()).contains(顧客1, 顧客2, "同一人物");
    }

    // ---- 商品の検索 ----

    @前提("販売したことのある商品がある")
    public void 販売したことのある商品がある() throws IOException, InterruptedException {
        専務 = ログインした端末("senmu");
        商品名 = "終了のテスト商品-" + UUID.randomUUID();
        商品の番号 = 専務.加工品を登録する(商品名, 500);
        店舗スタッフ = ログインした端末("staff");
        店舗スタッフ.販売を確定する(UUID.randomUUID().toString(), 商品の番号, 1);
    }

    @もし("専務が販売終了日を今日に設定する")
    public void 販売終了日を設定する() throws IOException, InterruptedException {
        応答 = 専務.フォームを送る("/retail-sales", "/products/" + 商品の番号 + "/end-of-sale",
                Map.of("endDate", LocalDate.now(時計).toString()));
        assertThat(応答.statusCode()).as("販売終了日の設定 POST /products/{商品コード}/end-of-sale の応答")
                .isEqualTo(302);
    }

    @もし("店舗スタッフが終了日の翌日に、その商品の区分を開く")
    public void 翌日に区分を開く() throws IOException, InterruptedException {
        固定した時計.進める(Duration.ofDays(1));
        応答 = 店舗スタッフ.画面を開く("/api/v1/products?name=" + URLEncoder.encode(商品名, StandardCharsets.UTF_8)
                + "&category=" + URLEncoder.encode("加工品", StandardCharsets.UTF_8));
        assertThat(応答.statusCode()).as("商品の検索 GET /api/v1/products の応答").isEqualTo(200);
    }

    @ならば("その商品は一覧に出ない")
    public void 一覧に出ない() {
        assertThat(応答.body()).doesNotContain(商品の番号);
    }

    @かつ("過去の販売記録は、そのまま参照できる")
    public void 過去の販売記録が残る() {
        assertThat(件数("SELECT count(*) FROM \"店頭販売明細\" WHERE \"商品コード\" = '" + 商品の番号 + "'"))
                .isEqualTo(1);
        assertThat(件数("SELECT count(*) FROM \"商品マスタ\" WHERE \"商品コード\" = '" + 商品の番号 + "'"))
                .isEqualTo(1);
    }

    /** 時計を戻し、顧客の行を消す。商品と監査の行は、ほかのテストと同じく残す。 */
    @After
    public void 後始末() {
        固定した時計.戻す();
        jdbcTemplate.update("DELETE FROM \"顧客マスタ\" WHERE \"取引先コード\" IN ('CTT001', 'CTT002')");
        jdbcTemplate.update("DELETE FROM \"取引先マスタ\" WHERE \"取引先コード\" IN ('CTT001', 'CTT002')");
    }

    private HttpResponse<String> 価格を送る(int 日後, int 単価) throws IOException, InterruptedException {
        return 専務.フォームを送る("/retail-sales", "/products/" + 商品の番号 + "/prices", Map.of(
                "channel", "直営小売",
                "unitPrice", String.valueOf(単価),
                "startDate", LocalDate.now(時計).plusDays(日後).toString()));
    }

    private long 単価(int 日後) {
        return 商品一覧.店頭の商品を探す(new 商品コード(商品の番号), LocalDate.now(時計).plusDays(日後))
                .orElseThrow(() -> new AssertionError(日後 + " 日後に、販売できる単価がありません"))
                .単価().金額().円();
    }

    private void 顧客を用意する(String 取引先コード, String 氏名, String 会員番号) {
        jdbcTemplate.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\","
                + " \"作成者\", \"更新者\") VALUES (?, ?, CAST('顧客' AS \"取引先区分\"), 'test', 'test')", 取引先コード, 氏名);
        jdbcTemplate.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\", \"顧客名\","
                + " \"電話番号\", \"会員番号\", \"作成者\", \"更新者\")"
                + " VALUES (?, '00', CAST('最終消費者' AS \"顧客区分\"), ?, ?, ?, 'test', 'test')",
                取引先コード, 氏名, 共通の電話番号, 会員番号);
    }

    private int 件数(String sql) {
        Integer 件数 = jdbcTemplate.queryForObject(sql, Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private 店舗の端末 ログインした端末(String loginId) throws IOException, InterruptedException {
        店舗の端末 端末 = new 店舗の端末(port);
        端末.ログインする(loginId, CucumberSpringConfiguration.PASSWORD);
        return 端末;
    }
}
