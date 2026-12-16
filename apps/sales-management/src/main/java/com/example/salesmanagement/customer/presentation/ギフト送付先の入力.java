package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.domain.ギフト送付先;
import com.example.salesmanagement.customer.domain.住所;
import com.example.salesmanagement.customer.domain.宛名;
import com.example.salesmanagement.customer.domain.電話番号;

/** ギフト送付先の入力。画面の文字列のまま持ち、検査はドメインの型に任せる。 */
public record ギフト送付先の入力(String name, String address, String phone) {

    public ギフト送付先の入力 {
        name = name == null ? "" : name;
        address = address == null ? "" : address;
        phone = phone == null ? "" : phone;
    }

    static ギフト送付先の入力 空() {
        return new ギフト送付先の入力("", "", "");
    }

    ギフト送付先 送付先にする() {
        return new ギフト送付先(0, new 宛名(name), new 住所(address), new 電話番号(phone), true);
    }
}
