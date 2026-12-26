package com.example.productionmanagement.steps;

import io.cucumber.spring.ScenarioScope;
import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.boot.test.web.server.LocalServerPort;

/** 1 つのシナリオの中で、ログインしたまま画面を開き、フォームを送る。 */
@ScenarioScope
public class 画面の操作 {

    private static final Pattern トークン = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    private final Map<String, HttpClient> 端末 = new HashMap<>();
    private String 使う人 = "";

    @LocalServerPort
    private int port;

    /** 使う人ごとに、別の端末でログインしたままにする。 */
    public void 使う人を替える(String 名前) {
        使う人 = 名前;
    }

    public HttpResponse<String> 開く(String パス) throws IOException, InterruptedException {
        return 送る(HttpRequest.newBuilder(場所(パス)));
    }

    /** フォームのある画面を開き、その画面のトークンを付けて送る。 */
    public HttpResponse<String> 送信する(String 画面, String 送り先, Map<String, String> 入力)
            throws IOException, InterruptedException {
        return 並べて送信する(画面, 送り先, 入力.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, 項目 -> List.of(項目.getValue()))));
    }

    /** 同じ名前の項目が並ぶフォームを送る。 */
    public HttpResponse<String> 並べて送信する(String 画面, String 送り先, Map<String, List<String>> 入力)
            throws IOException, InterruptedException {
        Matcher 見つけた値 = トークン.matcher(開く(画面).body());
        if (!見つけた値.find()) {
            throw new IllegalStateException(画面 + " に、送信用のトークンがありません");
        }
        Map<String, List<String>> 値 = new HashMap<>(入力);
        値.put("_csrf", List.of(見つけた値.group(1)));
        String 本文 = 値.entrySet().stream()
                .flatMap(項目 -> 項目.getValue().stream()
                        .map(一つ -> 項目.getKey() + "=" + URLEncoder.encode(一つ, StandardCharsets.UTF_8)))
                .collect(Collectors.joining("&"));
        return 送る(HttpRequest.newBuilder(場所(送り先))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(本文)));
    }

    private HttpResponse<String> 送る(HttpRequest.Builder 要求) throws IOException, InterruptedException {
        return 使う人の端末().send(要求.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpClient 使う人の端末() {
        return 端末.computeIfAbsent(使う人, _ -> HttpClient.newBuilder()
                .cookieHandler(new CookieManager()).followRedirects(Redirect.NORMAL).build());
    }

    private URI 場所(String パス) {
        return URI.create("http://localhost:" + port + パス);
    }
}
