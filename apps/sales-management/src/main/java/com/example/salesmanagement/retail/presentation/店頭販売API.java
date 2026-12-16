package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.下書きの評価の照会;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店頭販売の API。
 */
@GuidedTour(rank = 20,
        description = "画面とサーバーの境界。要求を下書きに変換して確定を依頼し、販売番号と金額を返す。")
@RestController
@RequestMapping("/api/v1/retail-sales")
public class 店頭販売API {

    private final 下書きの評価の照会 評価の照会;

    private final 店頭販売の確定 確定;

    public 店頭販売API(下書きの評価の照会 評価の照会, 店頭販売の確定 確定) {
        this.評価の照会 = 評価の照会;
        this.確定 = 確定;
    }

    /** 販売を確定して記録する。 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public 販売の応答 確定する(@RequestBody 確定の要求 要求) {
        return 販売の応答.から(確定.確定する(要求.requestId(), 要求.下書き(), 要求.付帯()));
    }

    /** 下書きを評価する。何も記録しない。 */
    @PostMapping("/preview")
    public 下書きの応答 評価する(@RequestBody 下書きの要求 要求) {
        return 下書きの応答.から(評価の照会.評価する(要求.下書き()));
    }
}
