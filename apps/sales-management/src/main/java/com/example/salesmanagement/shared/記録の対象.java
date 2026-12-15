package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査ログに残す対象の表と行。個人情報ではなく、行を指す値を渡す。
 */
@ValueObject
public record 記録の対象(String テーブル名, String レコードID) {

    private static final int レコードIDの長さ = 100;

    public 記録の対象 {
        レコードID = レコードID.substring(0, Math.min(レコードIDの長さ, レコードID.length()));
    }
}
