package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当番号;
import com.example.salesmanagement.stock.domain.呼び出し元;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文へ、在庫の引当を答える。共有の窓口を、在庫のコンテキストで満たす（既存の引当の規則をそのまま使う）。 */
@Component
public class 在庫の引当の受け口 implements 在庫の引当の窓口 {

    private final 引当の記録 記録;

    public 在庫の引当の受け口(引当の記録 記録) {
        this.記録 = 記録;
    }

    @Override
    @Transactional(readOnly = true)
    public int 不足数量(商品コード 商品, int 数量) {
        return 記録.見込みを作る(商品, 数量).見込み().stream().mapToInt(引当の見込み::不足数量).sum();
    }

    @Override
    @Transactional
    public 引当番号の一覧 引き当てる(商品コード 商品, int 数量, String 注文番号) {
        return new 引当番号の一覧(記録.引当を求める(new 引当の依頼(商品, 数量, new 呼び出し元(呼び出し元の種別, 注文番号)))
                .引当().stream().map(引当::番号).map(引当番号::値).toList());
    }

    @Override
    @Transactional
    public void 取り消す(String 引当番号) {
        記録.取り消す(new 引当番号(引当番号));
    }
}
