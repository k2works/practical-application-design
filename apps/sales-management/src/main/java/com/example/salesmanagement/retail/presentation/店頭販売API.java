package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.下書きの評価の照会;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.application.店頭販売の後入力;
import com.example.salesmanagement.shared.権限違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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
    private final 店頭販売の後入力 後入力;
    private final 監査の記録 監査;

    public 店頭販売API(下書きの評価の照会 評価の照会, 店頭販売の確定 確定, 店頭販売の後入力 後入力, 監査の記録 監査) {
        this.評価の照会 = 評価の照会;
        this.確定 = 確定;
        this.後入力 = 後入力;
        this.監査 = 監査;
    }

    /** 販売を確定して記録する。 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public 販売の応答 確定する(@RequestBody 確定の要求 要求) {
        return 販売の応答.から(確定.確定する(要求.requestId(), 要求.下書き(), 要求.付帯()));
    }

    /** 紙の控えの販売を、過去の日時と紙の金額で記録する（US-47）。権限がなければ 403 で断り、拒否を監査に残す。 */
    @PostMapping("/backfill")
    @ResponseStatus(HttpStatus.CREATED)
    public 販売の応答 後入力する(@RequestBody 後入力の要求 要求) {
        try {
            return 販売の応答.から(後入力.後入力する(要求.内容()));
        } catch (権限違反 違反) {
            監査.記録する(監査操作.拒否, new 記録の対象("店頭販売データ", "後入力 " + 要求.saleDateTime().toLocalDate()), 違反.getMessage());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 違反.getMessage(), 違反);
        }
    }

    /** 下書きを評価する。何も記録しない。 */
    @PostMapping("/preview")
    public 下書きの応答 評価する(@RequestBody 下書きの要求 要求) {
        return 下書きの応答.から(評価の照会.評価する(要求.下書き()));
    }
}
