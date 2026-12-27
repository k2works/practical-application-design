package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 納期に遅れた納品の理由を残す。後から書き直せる。 */
@Service
public class 遅れの理由の登録 {

    private static final int 最大の文字数 = 200;

    private final 出荷リポジトリ 出荷の保管庫;
    private final 監査の記録 監査;

    public 遅れの理由の登録(出荷リポジトリ 出荷の保管庫, 監査の記録 監査) {
        this.出荷の保管庫 = 出荷の保管庫;
        this.監査 = 監査;
    }

    @Transactional
    public void 登録する(出荷番号 番号, String 入力) {
        String 理由 = new 入力の文字列("遅れた理由", 入力).必須().以内(最大の文字数).値();
        出荷の状況 状況 = 出荷の保管庫.状況(番号).filter(出荷の状況::納期に遅れた)
                .orElseThrow(() -> new 業務ルール違反("納期に遅れた納品だけ、理由を登録できます"));
        出荷の保管庫.遅れの理由を記録する(番号, 理由);
        監査.訂正した(new 監査の対象("出荷データ", 番号.値()), "遅れた理由: " + 理由
                + (状況.遅れの理由() == null ? "" : "（前の理由: " + 状況.遅れの理由() + "）"));
    }
}
