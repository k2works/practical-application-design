package com.example.accounting.master.domain;

import com.example.accounting.shared.記録の内容;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 製品。
 * 仕訳にひも付けて、製品別の損益を出す単位。
 */
@AggregateRoot
public record 製品(@Identity 製品コード コード, マスタ名 名称, 製品系列コード 系列, Optional<税区分コード> 既定の税区分,
                 boolean 有効) {

    /** 監査に残す、今の値。既定の税区分がなければ含めない。 */
    public 記録の内容 記録の内容() {
        Map<String, String> 項目 = new HashMap<>(Map.of(
                "製品名", 名称.値(),
                "製品系列コード", 系列.値(),
                "有効", String.valueOf(有効)));
        既定の税区分.ifPresent(区分 -> 項目.put("既定の課税取引コード", 区分.値()));
        return new 記録の内容(項目);
    }
}
