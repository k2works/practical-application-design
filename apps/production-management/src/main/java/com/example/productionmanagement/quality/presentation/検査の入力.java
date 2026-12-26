package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.production.domain.確定要求ID;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査数;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Objects;
import java.util.UUID;

/** 検査の結果として、画面から送られた値。 */
public record 検査の入力(String request, String passed, String failed, String inspector) {

    public 検査の入力 {
        request = Objects.requireNonNullElse(request, "");
        passed = Objects.requireNonNullElse(passed, "");
        failed = Objects.requireNonNullElse(failed, "");
        inspector = Objects.requireNonNullElse(inspector, "");
    }

    static 検査の入力 空() {
        return new 検査の入力(UUID.randomUUID().toString(), "", "", "");
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    検査の入力 入れ直す() {
        return new 検査の入力(UUID.randomUUID().toString(), passed, failed, inspector);
    }

    検査の内容 内容() {
        確定要求ID 要求 = new 確定要求ID(番号にする(request));
        return new 検査の内容(検査数.読む(passed, failed), new 担当者コード(inspector), 要求);
    }

    private static UUID 番号にする(String 入力) {
        try {
            return UUID.fromString(入力);
        } catch (IllegalArgumentException 例外) {
            throw (業務ルール違反) new 業務ルール違反("画面を開き直して、もう一度入力してください").initCause(例外);
        }
    }
}
