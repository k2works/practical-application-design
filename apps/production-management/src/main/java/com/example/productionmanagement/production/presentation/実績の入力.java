package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.production.domain.確定要求ID;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Objects;
import java.util.UUID;

/** 工程の完了として、画面から送られた値。 */
public record 実績の入力(String request, String quantity, String setup, String worker) {

    public 実績の入力 {
        request = Objects.requireNonNullElse(request, "");
        quantity = Objects.requireNonNullElse(quantity, "");
        setup = Objects.requireNonNullElse(setup, "");
        worker = Objects.requireNonNullElse(worker, "");
    }

    static 実績の入力 空() {
        return new 実績の入力(UUID.randomUUID().toString(), "", "", "");
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    実績の入力 入れ直す() {
        return new 実績の入力(UUID.randomUUID().toString(), quantity, setup, worker);
    }

    完了の内容 内容() {
        確定要求ID 要求 = new 確定要求ID(番号にする(request));
        return new 完了の内容(加工数.読む(quantity), setup.isBlank() ? null : 段取時間.読む(setup),
                new 担当者コード(worker), 要求);
    }

    private static UUID 番号にする(String 入力) {
        try {
            return UUID.fromString(入力);
        } catch (IllegalArgumentException 例外) {
            throw (業務ルール違反) new 業務ルール違反("画面を開き直して、もう一度入力してください").initCause(例外);
        }
    }
}
