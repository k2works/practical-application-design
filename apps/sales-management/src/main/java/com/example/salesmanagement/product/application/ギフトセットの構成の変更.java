package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.ギフトセット構成;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.構成の候補;
import com.example.salesmanagement.product.domain.構成の履歴;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ギフトセットの構成を、新しい版として足す（US-05）。前の版は書き換えない。
 */
@Service
public class ギフトセットの構成の変更 {

    private final 商品リポジトリ 商品一覧;
    private final 構成の組み立て 組み立て;
    private final 監査の記録 監査;

    public ギフトセットの構成の変更(商品リポジトリ 商品一覧, 構成の組み立て 組み立て, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.組み立て = 組み立て;
        this.監査 = 監査;
    }

    /** 元の版は、画面を開いたときの版。その後に版が増えていたら、上書きしない。 */
    @Transactional
    public void 変更する(商品コード ギフト商品コード, int 元の版, 構成明細の一覧 指定) {
        商品 ギフト = 商品一覧.商品コードで探す(ギフト商品コード)
                .orElseThrow(() -> new 業務ルール違反("商品が見つかりません: " + ギフト商品コード.値()));
        ギフトセット構成 今 = 商品一覧.今の構成を探す(ギフト商品コード)
                .orElseThrow(() -> new 業務ルール違反("ギフトセットではありません"));
        if (今.版() != 元の版) {
            throw new 業務ルール違反(構成の履歴.競合の理由);
        }
        if (Set.copyOf(今.内訳().明細()).equals(Set.copyOf(指定.明細()))) {
            throw new 業務ルール違反("構成が変わっていません");
        }
        構成の候補 候補 = 組み立て.候補(指定);
        商品一覧.構成を登録する(ギフト商品コード, 候補.構成(今.版() + 1));
        商品 変更後 = ギフト.温度帯を構成に合わせる(候補.温度帯を決める());
        if (!変更後.equals(ギフト)) {
            商品一覧.更新する(ギフト, 変更後);
        }
        監査.記録する(監査操作.更新, new 記録の対象("ギフトセット構成データ", ギフト商品コード.値()),
                "構成の版: " + (今.版() + 1) + "、構成商品 " + 指定.明細().size() + " 件");
    }
}
