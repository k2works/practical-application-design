package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.production.domain.不足理由;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.Objects;
import java.util.UUID;

/** 工程の完了として、画面から送られた値。 */
public record 実績の入力(String request, String quantity, String setup, String worker, String acceptOver, String reason) {

    public 実績の入力 {
        request = Objects.requireNonNullElse(request, "");
        quantity = Objects.requireNonNullElse(quantity, "");
        setup = Objects.requireNonNullElse(setup, "");
        worker = Objects.requireNonNullElse(worker, "");
        acceptOver = Objects.requireNonNullElse(acceptOver, "");
        reason = Objects.requireNonNullElse(reason, "");
    }

    static 実績の入力 空() {
        return new 実績の入力(UUID.randomUUID().toString(), "", "", "", "", "");
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    実績の入力 入れ直す() {
        return new 実績の入力(UUID.randomUUID().toString(), quantity, setup, worker, "", reason);
    }

    /** 超えた分を見込在庫にする確認に、チェックが付いている。 */
    boolean 超過を承知() {
        return Boolean.parseBoolean(acceptOver);
    }

    完了の内容 内容() {
        確定要求ID 要求 = 確定要求ID.読む(request);
        return new 完了の内容(加工数.読む(quantity), setup.isBlank() ? null : 段取時間.読む(setup),
                new 担当者コード(worker), 要求, 不足理由.読む(reason));
    }
}
