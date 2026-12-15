package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.売上を起こす;
import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.店頭販売の記録先;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import org.springframework.stereotype.Component;

/**
 * 販売を記録し、その売上を計上する。片方だけが残らないように、呼ぶ側のトランザクションで行う。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "店頭販売と売上の 2 つのコンテキストがつながる場所。向きは店頭販売から売上への一方向。")
@GuidedTour(rank = 60,
        description = "店頭販売を保存してから、売上を起こして計上する。片方だけが残ることはない。")
@Component
public class 記録先 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 売上リポジトリ 売上一覧;
    private final 売上を起こす 起こし方 = new 売上を起こす();

    public 記録先(店頭販売リポジトリ 販売一覧, 売上リポジトリ 売上一覧) {
        this.販売一覧 = 販売一覧;
        this.売上一覧 = 売上一覧;
    }

    public void 記録する(店頭販売 販売) {
        店頭販売の記録先 記録先 = 販売一覧.登録する(販売);
        売上一覧.計上する(起こし方.店頭販売から(販売, 記録先));
    }
}
