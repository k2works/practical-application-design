package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 検査の不合格の分についての、生産管理課の判断。書き換えない。理由は空でもよい。 */
@AggregateRoot
public record 不合格の処置(
        @Identity 検査番号 検査, 処置区分 区分, int 数量, LocalDateTime 日時, String 理由, 確定要求ID 要求) {

    public static 不合格の処置 作る(検査 対象, 処置区分 区分, LocalDateTime 日時, 処置の依頼 依頼) {
        return new 不合格の処置(対象.番号(), 区分, 対象.内容().数().不合格(), 日時, 依頼.理由().strip(), 依頼.要求());
    }
}
