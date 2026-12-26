package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.顧客の表示;
import java.util.List;

/** 1 つの注文の統合の画面の内容。氏名と電話（一部を伏せたもの）まで。メールと住所は含めない。統合先は、統合していなければ null。 */
public record 統合の詳細(EC注文番号 番号, EC注文の状態 状態, String 氏名, String 電話の伏せた表示, List<候補の表示> 候補,
        顧客の表示 統合先) {

    public 統合の詳細 {
        候補 = List.copyOf(候補);
    }
}
