package com.example.salesmanagement.database;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Queue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 負荷の計測で、1 人の利用者として動く。ログインし、在庫の照会・期限の通知・引当の見込み・引当の確定を繰り返す。
 * ブラウザは使わず、JDK の HTTP クライアントで、画面と同じ要求を送る（CSRF のトークンと再送防止の識別子は、画面から読む）。
 */
final class 負荷の利用者 {

    /** 1 巡で送る要求の数（ログインは含まない）。 */
    static final int 一巡の要求数 = 4;

    private static final Pattern トークン = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");
    private static final Pattern 識別子 = Pattern.compile("name=\"requestId\"[^>]*value=\"([^\"]+)\"");

    private final String 基点;
    private final String パスワード;
    private final int 番;
    private final Queue<負荷の計測値> 計測;
    private final HttpClient クライアント = HttpClient.newBuilder()
            .cookieHandler(new CookieManager()).followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10)).build();

    負荷の利用者(String 基点, String パスワード, int 番, Queue<負荷の計測値> 計測) {
        this.基点 = 基点;
        this.パスワード = パスワード;
        this.番 = 番;
        this.計測 = 計測;
    }

    void 繰り返す(String 商品, int 回数) throws IOException, InterruptedException {
        ログインする();
        for (int 回 = 0; 回 < 回数; 回++) {
            取る("在庫の照会", "/stock/inventory");
            取る("期限の通知", "/stock/expiry-alerts");
            String 画面 = 取る("引当の画面", "/stock/allocations/new");
            送る("引当の確定", "/stock/allocations", Map.of(
                    "product", 商品, "quantity", "1", "purposeType", "出庫指示",
                    "purposeNumber", "LOAD-" + 番 + "-" + 回, "requestId", 読む(識別子, 画面),
                    "_csrf", 読む(トークン, 画面)));
        }
    }

    private void ログインする() throws IOException, InterruptedException {
        String 画面 = 取る("ログインの画面", "/login");
        送る("ログイン", "/login", Map.of("username", "senmu", "password", パスワード, "_csrf", 読む(トークン, 画面)));
        計測.removeIf(値 -> 値.種類().startsWith("ログイン"));
    }

    private String 取る(String 種類, String パス) throws IOException, InterruptedException {
        return 送る(種類, HttpRequest.newBuilder(URI.create(基点 + パス)).GET().build());
    }

    private String 送る(String 種類, String パス, Map<String, String> 入力) throws IOException, InterruptedException {
        String 本文 = 入力.entrySet().stream()
                .map(項目 -> URLEncoder.encode(項目.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(項目.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return 送る(種類, HttpRequest.newBuilder(URI.create(基点 + パス))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(本文)).build());
    }

    private String 送る(String 種類, HttpRequest 要求) throws IOException, InterruptedException {
        long 開始 = System.nanoTime();
        HttpResponse<String> 応答 = クライアント.send(要求, HttpResponse.BodyHandlers.ofString());
        long ミリ秒 = (System.nanoTime() - 開始) / 1_000_000;
        boolean 成功 = 応答.statusCode() == 200 && !応答.uri().getPath().startsWith("/login");
        計測.add(new 負荷の計測値(種類, ミリ秒, 成功));
        return 応答.body();
    }

    private static String 読む(Pattern パターン, String 画面) {
        Matcher 一致 = パターン.matcher(画面);
        if (!一致.find()) {
            throw new IllegalStateException("画面に " + パターン.pattern() + " がありません");
        }
        return 一致.group(1);
    }
}
