package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.価格帯;
import com.example.productionmanagement.master.domain.材質;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品名;
import com.example.productionmanagement.master.domain.製品区分;
import java.util.Objects;

/** 製品の変更の画面で入力された値。送られなかった項目は、空として扱う。製品区分は変えられない。 */
public record 製品の変更の入力(String name, String material, String priceRange, Integer version) {

    public 製品の変更の入力 {
        name = Objects.requireNonNullElse(name, "");
        material = Objects.requireNonNullElse(material, "");
        priceRange = Objects.requireNonNullElse(priceRange, "");
        version = Objects.requireNonNullElse(version, 0);
    }

    static 製品の変更の入力 いまの値(製品 製品) {
        製品の内容 内容 = 製品.内容();
        return new 製品の変更の入力(内容.名称().値(), 内容.材質().値(), 内容.価格帯().値(), 製品.状態().版());
    }

    製品の内容 内容(製品区分 区分) {
        return new 製品の内容(new 製品名(name), 区分, new 材質(material), new 価格帯(priceRange));
    }
}
