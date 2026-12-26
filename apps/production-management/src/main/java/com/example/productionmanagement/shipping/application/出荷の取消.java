package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 納品する前の出荷指示を取り消し、受注明細を引当済に戻す。 */
@Service
public class 出荷の取消 {

    private final 受注明細の確保 確保;
    private final 出荷リポジトリ 出荷の保管庫;
    private final 監査の記録 監査;

    public 出荷の取消(受注明細の確保 確保, 出荷リポジトリ 出荷の保管庫, 監査の記録 監査) {
        this.確保 = 確保;
        this.出荷の保管庫 = 出荷の保管庫;
        this.監査 = 監査;
    }

    @Transactional
    public void 取り消す(出荷番号 番号) {
        出荷 対象 = 出荷の保管庫.読む(番号).orElseThrow(() -> new 業務ルール違反("出荷を選び直してください"));
        var 明細 = 確保.押さえる(対象.受注明細().値());
        出荷 取消後 = 出荷の保管庫.押さえて読む(番号).orElseThrow().取り消す();
        出荷の保管庫.取消を記録する(番号);
        確保.保存する(明細.stream().map(受注明細::出荷指示を取り消す).toList());
        監査.取り消した(new 監査の対象("出荷データ", 番号.値()), 取消後.受注明細().表記() + "の出荷指示を取り消し");
    }
}
