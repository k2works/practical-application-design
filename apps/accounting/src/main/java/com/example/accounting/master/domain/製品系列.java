package com.example.accounting.master.domain;

import com.example.accounting.shared.記録の内容;
import java.util.Map;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 製品系列。
 * 基礎化粧品、サプリメントなどの製品のまとまり。
 */
@AggregateRoot
public record 製品系列(@Identity 製品系列コード コード, マスタ名 名称) {

    /** 監査に残す、今の値。 */
    public 記録の内容 記録の内容() {
        return new 記録の内容(Map.of("製品系列名", 名称.値()));
    }
}
