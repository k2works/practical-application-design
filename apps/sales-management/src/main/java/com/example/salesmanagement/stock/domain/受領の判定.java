package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Service;

/**
 * 受領の判定（Rule）。受入数量と期限から、受領区分を決める。
 * 受領と一部受領は、期限が必須で、今日より前の期限は記録できない（不受領にする）。
 */
@Service
public final class 受領の判定 {

    private 受領の判定() {
    }

    public static 受領区分 判定する(int 入荷数量, int 受入数量, 期限 期限, LocalDate 今日) {
        if (入荷数量 <= 0) {
            throw new 業務ルール違反("入荷数量は 1 以上で入力してください");
        }
        if (受入数量 < 0) {
            throw new 業務ルール違反("受入数量は 0 以上で入力してください");
        }
        if (受入数量 > 入荷数量) {
            throw new 業務ルール違反("受入数量が入荷数量を超えています");
        }
        if (受入数量 == 0) {
            return 受領区分.不受領;
        }
        if (期限 == null) {
            throw new 業務ルール違反("受領するときは期限を入力してください");
        }
        if (期限.切れている(今日)) {
            throw new 業務ルール違反("期限が切れています。受領ではなく、不受領にしてください");
        }
        return 受入数量 == 入荷数量 ? 受領区分.受領 : 受領区分.一部受領;
    }
}
