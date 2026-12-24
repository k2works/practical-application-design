package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 在庫の残数（導出）。入庫 − 引当 + 引当取消。履歴を足し合わせて求め、列には持たない。
 */
@Service
public final class 在庫の残数 {

    private 在庫の残数() {
    }

    public static 残数 導く(List<在庫の動き> 履歴) {
        int 合計 = 履歴.stream().mapToInt(動き -> 動き.区分().残数への影響(動き.数量())).sum();
        if (合計 < 0) {
            throw new 業務ルール違反("残数が負になる履歴です");
        }
        return new 残数(合計);
    }
}
