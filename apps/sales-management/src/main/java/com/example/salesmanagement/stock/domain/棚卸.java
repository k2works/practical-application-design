package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 棚卸（集約ルート・コト）。保管場所ごとに開始する。開始は、番号・保管場所・開始日の記録だけ。
 * 確定のときに、数えた結果を現在の帳簿と突き合わせて、差異の調整と廃棄を決める。
 */
@AggregateRoot
public record 棚卸(@Identity 棚卸番号 番号, 保管場所 場所, LocalDate 開始日) {

    public static 棚卸 開始する(棚卸番号 番号, 保管場所 場所, LocalDate 今日) {
        return new 棚卸(番号, 場所, 今日);
    }

    /** 数えた結果を、現在の帳簿と突き合わせて確定する。誤りがあれば、何も確定せず業務ルール違反にする。 */
    public 棚卸の確定 確定する(帳簿の一覧 帳簿, 数えた結果の一覧 数えた結果, LocalDate 今日) {
        return 調整ポリシー.確定を決める(番号, 帳簿, 数えた結果, 今日);
    }
}
