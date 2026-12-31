package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 残した取り込みの記録。確定した件数は、その取り込みの仕訳のうち確定したもの。 */
@ValueObject
public record 取込の記録(取込番号 番号, 取込種別 種別, String ファイル名, LocalDateTime 日時, int 件数, 金額 合計金額,
        取込状態 状態, String 取込者, int 確定した件数) {

    public boolean 取り消せる() {
        return 状態 == 取込状態.取込済 && 確定した件数 == 0;
    }

    /** @throws 業務ルール違反 取り消せないとき */
    public void 取り消しを確かめる() {
        if (状態 == 取込状態.取消) {
            throw new 業務ルール違反("この取り込みは、取り消し済みです。");
        }
        if (!取り消せる()) {
            throw new 業務ルール違反("確定した仕訳があるので、取り消せません。");
        }
    }
}
