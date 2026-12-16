package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 利用者 1 人の端末。Cookie と CSRF のトークンを持ち、画面と API を HTTP で呼ぶ。
 *
 * <p>呼び出しの形はここだけに置く。商品と販売の API の形は仮で、作る Bolt で確定する。
 */
final class 店舗の端末 {

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .build();
    private final JsonMapper json = JsonMapper.shared();

    店舗の端末(int port) {
        this.baseUrl = "http://localhost:" + port;
    }

    void ログインする(String loginId, String password) throws IOException, InterruptedException {
        HttpResponse<String> page = 画面を開く("/login");
        assertThat(page.statusCode()).as("ログインの画面 GET /login").isEqualTo(200);
        String form = "username=" + encode(loginId) + "&password=" + encode(password)
                + "&_csrf=" + encode(トークン(page.body()));
        HttpResponse<String> response = send(request("/login")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)));
        assertThat(response.headers().firstValue("Location").orElse(""))
                .as("ログインに成功した後の遷移先")
                .endsWith("/");
    }

    /** ログインを試み、入れたかを答える。失敗はログインの画面へ戻る。 */
    boolean ログインを試みる(String loginId, String password) throws IOException, InterruptedException {
        String form = "username=" + encode(loginId) + "&password=" + encode(password)
                + "&_csrf=" + encode(トークン(画面を開く("/login").body()));
        HttpResponse<String> response = send(request("/login")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)));
        return !response.headers().firstValue("Location").orElse("").contains("/login");
    }

    /** 画面のトークンを付けて、フォームを送る。 */
    HttpResponse<String> フォームを送る(String 画面, String 送り先, Map<String, String> 項目)
            throws IOException, InterruptedException {
        String token = トークン(画面を開く(画面).body());
        String body = "_csrf=" + encode(token) + (項目.isEmpty() ? "" : "&" + フォーム(項目));
        return send(request(送り先)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    HttpResponse<String> 画面を開く(String path) throws IOException, InterruptedException {
        return send(request(path).GET());
    }

    /** 加工品を、商品登録の画面で個数売り・冷蔵・外税・軽減税率で登録し、商品コードを返す。 */
    String 加工品を登録する(String 商品名, int 単価) throws IOException, InterruptedException {
        String token = トークン(画面を開く("/products/new").body());
        HttpResponse<String> response = send(request("/products")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(フォーム(Map.of(
                        "_csrf", token,
                        "category", "加工品",
                        "name", 商品名,
                        "kana", "よみ",
                        "saleUnit", "個数売り",
                        "temperatureZone", "冷蔵",
                        "taxType", "外税",
                        "taxRateType", "軽減税率",
                        "rounding", "切り捨て",
                        "retailUnitPrice", String.valueOf(単価))))));
        String 遷移先 = response.headers().firstValue("Location").orElse("");
        assertThat(遷移先).as("商品の登録の後の遷移先").contains("registered=PD");
        return 遷移先.substring(遷移先.indexOf("registered=") + "registered=".length());
    }

    String 計量売りを登録する(String 商品名, int 単価) throws IOException, InterruptedException {
        String token = トークン(画面を開く("/products/new").body());
        HttpResponse<String> response = send(request("/products")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(フォーム(Map.of(
                        "_csrf", token,
                        "category", "食肉",
                        "name", 商品名,
                        "kana", "よみ",
                        "saleUnit", "計量売り",
                        "temperatureZone", "冷蔵",
                        "taxType", "外税",
                        "taxRateType", "軽減税率",
                        "rounding", "切り捨て",
                        "retailUnitPrice", String.valueOf(単価))))));
        String 遷移先 = response.headers().firstValue("Location").orElse("");
        assertThat(遷移先).as("商品の登録の後の遷移先").contains("registered=PD");
        return 遷移先.substring(遷移先.indexOf("registered=") + "registered=".length());
    }

    private static String フォーム(Map<String, String> 項目) {
        return 項目.entrySet().stream()
                .map(item -> encode(item.getKey()) + "=" + encode(item.getValue()))
                .collect(Collectors.joining("&"));
    }

    String 商品を検索する(String 名称) throws IOException, InterruptedException {
        JsonNode products = 成功した応答(
                send(request("/api/v1/products?name=" + encode(名称)).GET()), "商品の検索");
        // 名称の一部の検索なので、同じ語を含むほかの商品も返る。探している名称の商品を選ぶ。
        JsonNode 商品 = products.valueStream()
                .filter(候補 -> 名称.equals(候補.path("name").asString()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("「" + 名称 + "」が検索結果にありません: " + products));
        return 商品.path("productCode").asString();
    }

    /** 取消の画面で、販売を選んで理由つきで取り消す。成功は 302、権限がなければ 403。 */
    HttpResponse<String> 取り消す(String 販売番号, String 理由) throws IOException, InterruptedException {
        return フォームを送る("/retail-sales/cancel?selected=" + encode(販売番号), "/retail-sales/cancel",
                Map.of("number", 販売番号, "reason", 理由));
    }

    /** 後入力の画面から、1 行の控えを入力する。成功は 302、重複などは 422、権限がなければ 403。 */
    HttpResponse<String> 後入力する(Map<String, String> 控え) throws IOException, InterruptedException {
        return フォームを送る("/retail-sales/backfill", "/retail-sales/backfill", 控え);
    }

    /** 販売を確定する。同じ確定要求 ID と内容で呼ぶと、再送になる。 */
    JsonNode 販売を確定する(String 確定要求ID, String 商品コード, int 個数) throws IOException, InterruptedException {
        var body = json.createObjectNode().put("requestId", 確定要求ID);
        body.putArray("lines").addObject().put("productCode", 商品コード).put("quantity", 個数);
        return 成功した応答(更新する("/api/v1/retail-sales", body.toString()), "販売の確定");
    }

    /** 顧客を付けて販売を確定する。 */
    JsonNode 顧客に販売を確定する(String 確定要求ID, String 商品コード, int 個数, String 顧客番号)
            throws IOException, InterruptedException {
        var body = json.createObjectNode().put("requestId", 確定要求ID).put("customerNumber", 顧客番号);
        body.putArray("lines").addObject().put("productCode", 商品コード).put("quantity", 個数);
        return 成功した応答(更新する("/api/v1/retail-sales", body.toString()), "顧客つきの販売の確定");
    }

    private HttpResponse<String> 更新する(String path, String body) throws IOException, InterruptedException {
        String token = トークン(画面を開く("/retail-sales").body());
        return send(request(path)
                .header("Content-Type", "application/json")
                .header("X-CSRF-TOKEN", token)
                .POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private JsonNode 成功した応答(HttpResponse<String> response, String 操作) {
        assertThat(response.statusCode()).as("%sの応答", 操作).isBetween(200, 299);
        return json.readTree(response.body());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String トークン(String html) {
        Matcher matcher = CSRF.matcher(html);
        assertThat(matcher.find()).as("画面の CSRF のトークン").isTrue();
        return matcher.group(1);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
