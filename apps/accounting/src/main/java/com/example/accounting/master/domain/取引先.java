package com.example.accounting.master.domain;

import com.example.accounting.shared.記録の内容;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 取引先。
 * 売掛金と買掛金の相手。
 */
@AggregateRoot
public record 取引先(@Identity 取引先コード コード, マスタ名 名称, 取引先区分 区分, Optional<登録番号> 番号, boolean 有効) {

    /** 監査に残す、今の値。登録番号がなければ含めない。 */
    public 記録の内容 記録の内容() {
        Map<String, String> 項目 = new HashMap<>(Map.of(
                "取引先名", 名称.値(),
                "取引先区分", 区分.名称(),
                "有効", String.valueOf(有効)));
        番号.ifPresent(値 -> 項目.put("適格請求書発行事業者登録番号", 値.値()));
        return new 記録の内容(項目);
    }
}
