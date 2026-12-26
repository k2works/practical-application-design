package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** ロットの検査の記録。書き換えない。 */
@AggregateRoot
public record 検査(
        @Identity 検査番号 番号, ロット番号 ロット, 製品コード 製品, 工程コード 工程, LocalDate 検査日, 検査の内容 内容) {

    /** 応答が届かずに送り直された登録かどうか。要求の番号と、入力した内容がすべて同じときだけ、そうみなす。 */
    public boolean 同じ登録である(ロット番号 相手のロット, 検査の内容 相手の内容) {
        return ロット.equals(相手のロット) && 内容.equals(相手の内容);
    }
}
