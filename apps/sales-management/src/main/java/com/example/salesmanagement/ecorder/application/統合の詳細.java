package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.顧客の表示;
import java.util.List;

/**
 * 1 つの注文の統合の画面の内容。氏名と電話（一部を伏せたもの）と、注文の中身（商品・数量・金額）まで。
 * メールと住所は含めない。統合先は、統合していなければ null。
 */
public record 統合の詳細(EC注文番号 番号, EC注文の状態 状態, String 氏名, String 電話の伏せた表示, List<明細の表示> 明細,
        long 合計の円, List<候補の表示> 候補, 顧客の表示 統合先) {

    public 統合の詳細 {
        明細 = List.copyOf(明細);
        候補 = List.copyOf(候補);
    }

    /** 出荷後か。出荷後の解除は、管理者だけが、理由を書いてできる。 */
    public boolean 出荷後か() {
        return 状態.出荷後();
    }

    /** 統合の候補を出せるか（統合先が無く、顧客を結べる状態）。画面が状態名で判定しないための窓口。 */
    public boolean 候補を出せる() {
        return 統合先 == null && 状態.顧客を結べる();
    }
}
