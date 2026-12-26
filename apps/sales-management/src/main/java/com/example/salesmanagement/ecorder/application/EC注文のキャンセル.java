package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** EC 側のキャンセルを反映する（US-36）。再送は何もしない（冪等）。監査には、注文番号だけを残す。 */
@Service
public class EC注文のキャンセル {

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final 監査の記録 監査;

    public EC注文のキャンセル(EC注文リポジトリ 注文一覧, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.監査 = 監査;
    }

    @Transactional
    public キャンセルの結果 取り消す(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        Optional<EC注文> 注文 = 注文一覧.探す(番号);
        if (注文.isEmpty()) {
            return キャンセルの結果.注文なし;
        }
        if (注文.get().状態() == EC注文の状態.キャンセル) {
            return キャンセルの結果.すでにキャンセル;
        }
        注文一覧.状態を記録する(番号, 注文.get().キャンセルする().状態());
        監査.記録する(監査操作.取消, new 記録の対象(対象表, 番号.値()), "EC 側のキャンセルを反映した");
        return キャンセルの結果.キャンセル済み;
    }
}
