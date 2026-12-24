package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 引当ポリシー（Policy）。並んだ候補の先頭から、数量を満たすまで使い切って次へ進む。
 * 足りないときは、不足数量を持つ計画を返す（分割の引当は IT28 で決める。E4）。
 */
@Service
public final class 引当ポリシー {

    private 引当ポリシー() {
    }

    public static 引当の計画 引き当てる(引当候補の一覧 候補, int 数量) {
        if (数量 <= 0) {
            throw new 業務ルール違反("引当の数量は 1 以上で入力してください");
        }
        List<引当明細> 明細 = new ArrayList<>();
        for (引当候補 一つ : 候補.候補()) {
            int 使う = Math.min(数量 - 合計(明細), 一つ.残数().値());
            if (使う > 0) {
                明細.add(new 引当明細(一つ.ロット(), 使う));
            }
        }
        return new 引当の計画(new 引当明細の一覧(明細), 数量 - 合計(明細));
    }

    private static int 合計(List<引当明細> 明細) {
        return 明細.stream().mapToInt(引当明細::数量).sum();
    }
}
