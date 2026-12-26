package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の完了として、現場で入力した内容。段取時間は、段取のない設備では null。 */
@ValueObject
public record 完了の内容(加工数 加工数, 段取時間 段取時間, 担当者コード 担当者, 確定要求ID 要求, 不足理由 理由) {

    /** 予定どおりの完了。理由はない。 */
    public 完了の内容(加工数 加工数, 段取時間 段取時間, 担当者コード 担当者, 確定要求ID 要求) {
        this(加工数, 段取時間, 担当者, 要求, null);
    }

    /** 続行して追加した分に、前の分の加工数を足す。 */
    完了の内容 合わせる(完了の内容 前) {
        return new 完了の内容(new 加工数(加工数.値() + 前.加工数.値()), 段取時間, 担当者, 要求, 理由);
    }

    /** 段取のある設備では必ず入れ、ほかの設備では入れない。 */
    public void 段取時間を確かめる(boolean 段取あり) {
        if (段取あり && 段取時間 == null) {
            throw new 業務ルール違反("段取時間を入力してください");
        }
        if (!段取あり && 段取時間 != null) {
            throw new 業務ルール違反("段取時間は、段取のある設備だけに入力できます");
        }
    }
}
