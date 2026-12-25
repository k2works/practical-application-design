package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.確定の記録;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * 仕訳に残す確定の行。
 */
public record 確定の行(
        int id, String journalNumber, String requestId, String requestHash, String confirmedBy,
        LocalDateTime confirmedAt) {

    static 確定の行 仕訳から作る(確定仕訳 仕訳) {
        確定の記録 確定 = 仕訳.確定();
        return new 確定の行(仕訳.番号().値(), 仕訳.通し番号().値(), 確定.要求().値(),
                ハッシュ(String.valueOf(仕訳.番号().値())), 確定.確定者().ログインID(), 確定.日時());
    }

    確定の記録 記録() {
        return new 確定の記録(new 確定要求ID(requestId), new 操作者(confirmedBy), confirmedAt);
    }

    private static String ハッシュ(String 要求の内容) {
        try {
            byte[] 値 = MessageDigest.getInstance("SHA-256").digest(要求の内容.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(値);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 が使えません。", e);
        }
    }
}
