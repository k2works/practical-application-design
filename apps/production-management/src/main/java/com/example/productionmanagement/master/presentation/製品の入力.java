package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.価格帯;
import com.example.productionmanagement.master.domain.材質;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.製品名;
import java.util.Objects;

/** 製品の登録の画面で入力された値。送られなかった項目は、空として扱う。 */
public record 製品の入力(String name, String category, String material, String priceRange) {

    static final 製品の入力 最初の値 = new 製品の入力("", "", "", "");

    public 製品の入力 {
        name = Objects.requireNonNullElse(name, "");
        category = Objects.requireNonNullElse(category, "");
        material = Objects.requireNonNullElse(material, "");
        priceRange = Objects.requireNonNullElse(priceRange, "");
    }

    製品の内容 内容() {
        return new 製品の内容(new 製品名(name), 製品区分.選ぶ(category), new 材質(material), new 価格帯(priceRange));
    }
}
