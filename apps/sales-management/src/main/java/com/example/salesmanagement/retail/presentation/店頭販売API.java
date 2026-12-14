package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.下書きの評価の照会;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店頭販売の API。
 */
@RestController
@RequestMapping("/api/v1/retail-sales")
public class 店頭販売API {

    private final 下書きの評価の照会 評価の照会;

    public 店頭販売API(下書きの評価の照会 評価の照会) {
        this.評価の照会 = 評価の照会;
    }

    /** 下書きを評価する。何も記録しない。 */
    @PostMapping("/preview")
    public 下書きの応答 評価する(@RequestBody 下書きの要求 要求) {
        return 下書きの応答.から(評価の照会.評価する(要求.下書き()));
    }
}
