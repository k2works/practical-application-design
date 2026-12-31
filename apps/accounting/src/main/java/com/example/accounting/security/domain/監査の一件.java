package com.example.accounting.security.domain;

import com.example.accounting.shared.記録の内容;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.jmolecules.ddd.annotation.ValueObject;

/** 監査ログに残った 1 件。対象と備考は、ない操作では空文字。 */
@ValueObject
public record 監査の一件(int 番号, LocalDateTime 操作日時, String ログインID, String 操作, String 結果,
        String 対象, String 対象の番号, String 備考, Optional<記録の内容> 変更前, Optional<記録の内容> 変更後) {

    /** 項目の変更前の値。なければ空文字。 */
    public String 変更前の値(String 項目) {
        return 値(変更前, 項目);
    }

    /** 項目の変更後の値。なければ空文字。 */
    public String 変更後の値(String 項目) {
        return 値(変更後, 項目);
    }

    private static String 値(Optional<記録の内容> 内容, String 項目) {
        return 内容.map(一つ -> 一つ.項目().getOrDefault(項目, "")).orElse("");
    }

    /** 変更の前か後にある項目の名前。 */
    public 変更の項目名 変更の項目() {
        Set<String> 名前 = new TreeSet<>();
        変更前.ifPresent(内容 -> 名前.addAll(内容.項目().keySet()));
        変更後.ifPresent(内容 -> 名前.addAll(内容.項目().keySet()));
        return new 変更の項目名(List.copyOf(名前));
    }
}
