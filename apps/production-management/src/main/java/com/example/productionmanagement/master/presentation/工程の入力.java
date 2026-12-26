package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.場所コード;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の内容;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Objects;

/** 工程の画面で入力された値。送られなかった項目は、空として扱う。 */
public record 工程の入力(String name, String order, String place, Integer version) {

    static final 工程の入力 最初の値 = new 工程の入力("", "", "", 0);

    public 工程の入力 {
        name = Objects.requireNonNullElse(name, "");
        order = Objects.requireNonNullElse(order, "");
        place = Objects.requireNonNullElse(place, "");
        version = Objects.requireNonNullElse(version, 0);
    }

    static 工程の入力 いまの値(工程 工程) {
        工程の内容 内容 = 工程.内容();
        return new 工程の入力(内容.名称(), String.valueOf(内容.順序()), 内容.場所().値(), 工程.版());
    }

    工程の内容 内容() {
        return new 工程の内容(name, 順序(), new 場所コード(place));
    }

    private int 順序() {
        try {
            return Integer.parseInt(order.strip());
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) new 業務ルール違反("順序は、1〜999 の整数で入力してください").initCause(例外);
        }
    }
}
