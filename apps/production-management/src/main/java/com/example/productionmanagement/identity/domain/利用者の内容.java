package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 管理者が決める、利用者の内容。 */
@ValueObject
public record 利用者の内容(利用者名 名前, 部門コード 部門, 役割の集まり 役割, boolean 共用端末) {

    /** 登録と変更の前に確かめる。 */
    public void 確かめる() {
        if (役割.値().isEmpty()) {
            throw new 業務ルール違反("役割を 1 つ以上選んでください");
        }
        if (共用端末 && !役割.現場の一つだけである()) {
            throw new 業務ルール違反("共用端末の利用者の役割は、製造課か品質管理課のどちらか 1 つだけにしてください");
        }
    }
}
