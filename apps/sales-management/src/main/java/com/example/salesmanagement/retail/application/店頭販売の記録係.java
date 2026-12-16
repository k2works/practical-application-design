package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの評価;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の組み立て;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 販売を組み立てて記録する。販売の記録と売上の計上は、同じトランザクションで行う。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "トランザクションの境界。販売と売上の整合性は、ドメインではなく、この層で守る。")
@GuidedTour(rank = 40,
        description = "ここからが 1 つのトランザクション。画面の金額は使わず販売を組み立て直し、番号を取って記録先に渡す。")
@Component
public class 店頭販売の記録係 {

    private final 販売の組み立て 組み立て;
    private final 記録先 記録先;
    private final 販売の番号と人 番号と人;
    private final Clock 時計;

    public 店頭販売の記録係(販売の組み立て 組み立て, 記録先 記録先, 販売の番号と人 番号と人, Clock 時計) {
        this.組み立て = 組み立て;
        this.記録先 = 記録先;
        this.番号と人 = 番号と人;
        this.時計 = 時計;
    }

    @Transactional
    public 記録した販売 記録する(UUID 確定要求ID, 下書き 下書き, 会計の付帯 付帯) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        下書きの評価 評価 = 組み立て.評価する(下書き, 今.toLocalDate());
        if (!評価.確定できる()) {
            throw new 業務ルール違反(評価.理由().最初の理由());
        }
        店頭販売 販売 = new 店頭販売(
                番号と人.番号(今.toLocalDate()), 番号と人.記録(確定要求ID, 今), 評価.明細(), 付帯);
        記録先.記録する(販売);
        return new 記録した販売(販売.番号(), 下書き, 付帯, 販売.明細().金額());
    }
}
