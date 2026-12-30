package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** いつ、何をしたか。 */
@ValueObject
public record 実施の内容(LocalDate 実施日, String 内容) {

    private static final int 最大の文字数 = 500;

    public 実施の内容 {
        内容 = 内容 == null ? "" : 内容.replace("\r\n", "\n").strip();
        if (内容.isEmpty() || 内容.length() > 最大の文字数) {
            throw new 業務ルール違反("内容は、1〜500 文字で入力してください");
        }
    }

    public void 確かめる(LocalDate 今日) {
        if (実施日.isAfter(今日)) {
            throw new 業務ルール違反("実施日は、今日までの日付にしてください");
        }
    }
}
