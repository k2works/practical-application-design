package com.example.accounting.master.application;

import com.example.accounting.master.domain.製品リポジトリ;
import com.example.accounting.master.domain.製品系列;
import com.example.accounting.master.domain.製品系列の一覧;
import com.example.accounting.master.domain.製品系列の指定;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;

/**
 * 製品系列の決定。
 * 指定された系列を今ある系列から選ぶか、新しく追加する。製品の登録と変更が、同じ取引の中で使う。
 */
final class 製品系列の決定 {

    private final 製品リポジトリ 製品の記録;
    private final 監査ログ 監査;

    製品系列の決定(製品リポジトリ 製品の記録, 監査ログ 監査) {
        this.製品の記録 = 製品の記録;
        this.監査 = 監査;
    }

    製品系列コード 決める(製品系列の指定 指定, 操作者 操作者) {
        製品系列の一覧 今の系列 = 製品の記録.すべての系列();
        return 指定.追加する名称()
                .map(名称 -> 今の系列.名称で探す(名称).map(製品系列::コード)
                        .orElseGet(() -> 追加する(今の系列.新しい系列(名称), 操作者)))
                .orElseGet(() -> 指定.選んだ系列()
                        .filter(今の系列::含む)
                        .orElseThrow(() -> new 業務ルール違反("製品系列を選び直してください。")));
    }

    private 製品系列コード 追加する(製品系列 系列, 操作者 操作者) {
        製品の記録.新しい系列を残す(系列, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.登録,
                new 監査の対象("製品系列マスタ", 系列.コード().値()), 変更の前後.新しく作った(系列.記録の内容())));
        return 系列.コード();
    }
}
