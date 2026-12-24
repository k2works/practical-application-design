package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.取消の記録;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * 売上を赤伝で打ち消し、取消を記録する。片方だけが残らないように、呼ぶ側のトランザクションで行う。
 */
@Component
public class 取消の記録先 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 売上リポジトリ 売上一覧;
    private final 監査の記録 監査;

    public 取消の記録先(店頭販売リポジトリ 販売一覧, 売上リポジトリ 売上一覧, 監査の記録 監査) {
        this.販売一覧 = 販売一覧;
        this.売上一覧 = 売上一覧;
        this.監査 = 監査;
    }

    /** 備考の自由記述は、個人情報が混ざり得るので監査ログに書かない。書くのは理由の区分まで。 */
    public void 記録する(取消の記録 記録, String 販売番号) {
        try {
            long 赤伝 = 売上一覧.打ち消す(発生元の伝票.店頭販売(販売番号), 記録.取消日時().toLocalDate(), 記録.取消者コード());
            販売一覧.取り消す(記録, 赤伝);
            監査.記録する(監査操作.取消, new 記録の対象("店頭販売データ", 販売番号), "理由：" + 記録.内容().理由().name());
        } catch (DuplicateKeyException 同時の取消) {
            // 同時に別の操作が先に取り消した。一意制約が二重の打ち消しを止める。
            throw new 業務ルール違反("この販売はすでに取り消されています", 同時の取消);
        }
    }
}
