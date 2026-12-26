package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;

public class 製品Steps {

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 役割の利用者 利用者;

    @前提("生産管理課の利用者がログインしている")
    public void 生産管理課の利用者がログインしている() throws IOException, InterruptedException {
        利用者.替わる("生産管理課");
    }

    @前提("プレス加工製品「{}」を登録している")
    public void プレス加工製品を登録している(String 製品名) throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 画面.送信する("/masters/products/new", "/masters/products",
                Map.of("name", 製品名, "category", "プレス加工製品", "material", "アルミ"));

        assertThat(応答.body()).contains("を登録しました", 製品名);
    }
}
