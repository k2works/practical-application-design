package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.もし;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;

public class 出荷Steps {

    private static final Pattern 出荷番号 = Pattern.compile("出荷番号は (SH-\\d{6}-\\d{4})");

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 受注Steps 受注;

    @もし("出荷を指示し、納品実績を登録する")
    public void 出荷を指示し_納品する() throws IOException, InterruptedException {
        String 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).toString();
        String 指示の画面 = "/shipping-instructions/" + 受注.登録した受注番号() + "/1";
        Matcher 番号 = 出荷番号.matcher(画面.送信する(指示の画面, 指示の画面,
                Map.of("request", UUID.randomUUID().toString(), "shipDate", 今日)).body());
        assertThat(番号.find()).as("出荷の指示").isTrue();

        String 納品の画面 = "/deliveries/" + 番号.group(1);
        assertThat(画面.送信する(納品の画面, 納品の画面, Map.of("request", UUID.randomUUID().toString(),
                "shippedOn", 今日, "deliveredOn", 今日)).body()).contains("製品在庫から 100 個を出荷しました");
    }
}
