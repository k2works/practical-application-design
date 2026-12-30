package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** どんな不良が、何個あったか。 */
@ValueObject
public record 不良の内容(String 説明, int 数量) {

    private static final int 最大の文字数 = 200;

    public 不良の内容 {
        説明 = 説明 == null ? "" : 説明.strip();
        if (説明.isEmpty() || 説明.length() > 最大の文字数) {
            throw new 業務ルール違反("不良内容は、1〜200 文字で入力してください");
        }
        if (数量 <= 0) {
            throw new 業務ルール違反("数量は、1 以上の整数で入力してください");
        }
    }
}
