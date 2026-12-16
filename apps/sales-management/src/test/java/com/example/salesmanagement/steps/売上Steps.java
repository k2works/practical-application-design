package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 売上の集計のデモ項目。ほかの場面の販売も同じ日に入るので、合計は「始める前の合計との差」で確かめる。
 * 画面は専務が開き、内訳と CSV の合計が売上の合計と一致することを確かめる。
 */
public class 売上Steps {

    private static final int 税込の金額 = 864;

    @LocalServerPort
    private int port;

    @Autowired
    private Clock 時計;

    private 店舗の端末 専務;
    private 店舗の端末 店舗スタッフ;
    private long 始める前の合計;
    private String 販売番号;
    private HttpResponse<String> 画面;

    @前提("店舗スタッフが当日に 2 件の販売を確定している")
    public void 二件の販売を確定している() throws IOException, InterruptedException {
        専務 = new 店舗の端末(port);
        専務.ログインする("senmu", CucumberSpringConfiguration.PASSWORD);
        始める前の合計 = 今日の合計();
        String 商品コード = 専務.加工品を登録する("集計のハム-" + UUID.randomUUID().toString().substring(0, 8), 800);
        店舗スタッフ = new 店舗の端末(port);
        店舗スタッフ.ログインする("staff", CucumberSpringConfiguration.PASSWORD);
        店舗スタッフ.販売を確定する(UUID.randomUUID().toString(), 商品コード, 1);
        販売番号 = 店舗スタッフ.販売を確定する(UUID.randomUUID().toString(), 商品コード, 1).path("saleNumber").asString();
    }

    @かつ("そのうち 1 件を取り消している")
    public void 一件を取り消している() throws IOException, InterruptedException {
        assertThat(店舗スタッフ.取り消す(販売番号, "客の都合").statusCode()).as("取消の応答").isEqualTo(302);
    }

    @もし("専務が今日の売上を開く")
    public void 今日の売上を開く() throws IOException, InterruptedException {
        画面 = 専務.画面を開く("/sales-dashboard");
        assertThat(画面.statusCode()).isEqualTo(200);
    }

    @ならば("売上の合計は、取り消していない販売の合計と一致する")
    public void 合計が一致する() throws IOException, InterruptedException {
        assertThat(今日の合計()).isEqualTo(始める前の合計 + 税込の金額);
        assertThat(画面.body()).contains("内訳の合計は、売上の合計と一致しています");
    }

    @かつ("商品区分別と商品別の内訳が出る")
    public void 内訳が出る() {
        assertThat(画面.body()).contains("商品区分別").contains("商品別").contains("加工品");
    }

    @かつ("明細を CSV で出力できる")
    public void 明細を出力できる() throws IOException, InterruptedException {
        String 今日 = LocalDate.now(時計).toString();
        HttpResponse<String> 応答 = 専務.画面を開く("/api/v1/sales/details.csv?from=" + 今日 + "&to=" + 今日);
        assertThat(応答.statusCode()).isEqualTo(200);
        assertThat(応答.body()).startsWith("﻿日付,商品区分,商品コード,商品名,数量または重量,金額（税込）,単位");
        long 合計 = 応答.body().lines().skip(1)
                .mapToLong(行 -> Long.parseLong(行.split(",")[5]))
                .sum();
        assertThat(合計).isEqualTo(始める前の合計 + 税込の金額);
    }

    private long 今日の合計() throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 専務.画面を開く("/api/v1/sales/summary?unit=day&date=" + LocalDate.now(時計));
        assertThat(応答.statusCode()).isEqualTo(200);
        JsonNode 集計 = JsonMapper.shared().readTree(応答.body());
        return 集計.path("total").asLong();
    }
}
