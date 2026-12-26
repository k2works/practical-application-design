package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出来高の照会;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 一部完了のロットの残りを、同じロットで作る。 */
@Service
public class 残数の続行 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 出来高の照会 出来高;

    public 残数の続行(生産ロットリポジトリ ロットの保管庫, 出来高の照会 出来高) {
        this.ロットの保管庫 = ロットの保管庫;
        this.出来高 = 出来高;
    }

    @Transactional
    public void 続行する(ロット番号 番号, int 読んだバージョン) {
        生産ロット ロット = ロットの保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        int 工順 = 出来高.続行できる工順(ロット)
                .orElseThrow(() -> new 業務ルール違反("次の工程が始まっているか、残りがないので、続行できません"));
        ロットの保管庫.状態を保存する(ロット.続行する(読んだバージョン, 工順));
    }
}
