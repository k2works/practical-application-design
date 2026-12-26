package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.計画の版;
import java.time.format.DateTimeFormatter;

/** 確定した計画の版の見出し。 */
public record 版の表示(int number, String confirmedAt, String confirmedBy, int lots, int changes) {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm");

    static 版の表示 作る(計画の版 版, int 違いの数) {
        return new 版の表示(版.番号().番号(), 日時の形.format(版.確定日時()), 版.確定者(), 版.行().ロット数(), 違いの数);
    }
}
