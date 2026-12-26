package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.工程実績;
import java.time.format.DateTimeFormatter;

/** 登録済みの完了の内容。段取時間は、記録しない工程では空にする。 */
public record 実績の表示(String number, String completedAt, int quantity, String setup, String worker) {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    static 実績の表示 作る(工程実績 実績, String 担当者) {
        完了の内容 内容 = 実績.内容();
        return new 実績の表示(実績.番号().値(), 実績.日時().format(日時の形), 内容.加工数().値(),
                内容.段取時間() == null ? "" : 内容.段取時間().分() + " 分", 担当者);
    }
}
