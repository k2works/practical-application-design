package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット番号;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 工程の完了の記録。書き換えない。 */
@AggregateRoot
public record 工程実績(@Identity 実績番号 番号, ロット番号 ロット, int 工順, LocalDateTime 日時, 完了の内容 内容, boolean 手直し)
        implements 工程の記録 {

    工程実績 合わせる(工程実績 前) {
        return new 工程実績(番号, ロット, 工順, 日時, 内容.合わせる(前.内容), 手直し);
    }

    /** 応答が届かずに送り直された登録かどうか。要求の番号と、入力した内容がすべて同じときだけ、そうみなす。 */
    public boolean 同じ登録である(ロット番号 相手のロット, int 相手の工順, 完了の内容 相手の内容) {
        return ロット.equals(相手のロット) && 工順 == 相手の工順 && 内容.equals(相手の内容);
    }
}
