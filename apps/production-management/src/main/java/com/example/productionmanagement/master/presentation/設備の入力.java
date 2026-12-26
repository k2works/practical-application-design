package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備の内容;
import com.example.productionmanagement.master.domain.設備コード;
import java.util.Objects;

/** 設備の画面で入力された値。送られなかった項目は、空として扱う。変更の画面からは、コードと工程は送られない。 */
public record 設備の入力(String code, String name, String process, Boolean setup, Integer version) {

    static final 設備の入力 最初の値 = new 設備の入力("", "", "", false, 0);

    public 設備の入力 {
        code = Objects.requireNonNullElse(code, "");
        name = Objects.requireNonNullElse(name, "");
        process = Objects.requireNonNullElse(process, "");
        setup = Objects.requireNonNullElse(setup, false);
        version = Objects.requireNonNullElse(version, 0);
    }

    static 設備の入力 いまの値(設備 設備) {
        設備の内容 内容 = 設備.内容();
        return new 設備の入力(設備.コード().値(), 内容.名称(), 内容.工程().値(), 内容.段取あり(), 設備.状態().版());
    }

    設備 新しい設備() {
        return 設備.新しく作る(設備コード.新しく付ける(code), 内容(new 工程コード(process)));
    }

    設備の内容 内容(工程コード 工程) {
        return new 設備の内容(name, 工程, setup);
    }
}
