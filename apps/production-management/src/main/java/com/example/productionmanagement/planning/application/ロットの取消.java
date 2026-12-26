package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出来高の照会;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ロットや、その残りを取り消し、足りない分を受注の不足に戻す。 */
@Service
public class ロットの取消 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 出来高の照会 出来高;
    private final 受注明細の計画 明細の計画;

    public ロットの取消(生産ロットリポジトリ ロットの保管庫, 出来高の照会 出来高, 受注明細の計画 明細の計画) {
        this.ロットの保管庫 = ロットの保管庫;
        this.出来高 = 出来高;
        this.明細の計画 = 明細の計画;
    }

    @Transactional
    public void 取り消す(ロット番号 番号, int 読んだバージョン) {
        生産ロット ロット = 押さえて読む(番号);
        ロットの保管庫.取り消しを保存する(ロット.取り消す(読んだバージョン));
        明細の計画.数え直す(ロット.対応());
    }

    @Transactional
    public void 残りを取り消す(ロット番号 番号, int 読んだバージョン) {
        生産ロット ロット = 押さえて読む(番号);
        ロットの保管庫.数量を保存する(ロット.残りを取り消す(読んだバージョン, 出来高.出来高(List.of(番号)).できた数(ロット)));
        明細の計画.数え直す(ロット.対応());
    }

    private 生産ロット 押さえて読む(ロット番号 番号) {
        return ロットの保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
    }
}
