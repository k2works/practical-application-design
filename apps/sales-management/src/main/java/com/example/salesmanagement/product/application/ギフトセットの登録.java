package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.構成の候補;
import com.example.salesmanagement.product.domain.構成の選択;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ギフトセットを、商品と構成を一度に登録する（US-05）。構成のないギフトセットは作らない。
 */
@Service
public class ギフトセットの登録 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public ギフトセットの登録(商品リポジトリ 商品一覧, Clock 時計, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    /** 温度帯は構成商品から決める。店頭の単価は、登録した日から適用する。 */
    @Transactional
    public 商品 登録する(ギフトセットの内容 内容) {
        LocalDate 今日 = LocalDate.now(時計);
        構成の候補 候補 = new 構成の候補(内容.構成().明細().stream().map(指定 -> 選択(指定, 今日)).toList());
        取扱区分 扱い = new 取扱区分(商品区分.ギフトセット, 販売単位.個数売り, 候補.温度帯を決める());
        商品 ギフト = new 商品(
                商品一覧.商品コードを採番する(),
                new 商品の内容(内容.名称(), 扱い, 内容.税(), 内容.規格()),
                new 販売条件の履歴(new 販路別販売条件(販路.直営小売, 内容.店頭の単価(), 今日)));
        商品一覧.登録する(ギフト);
        商品一覧.構成を登録する(ギフト.商品コード(), 候補.構成(1));
        監査.記録する(監査操作.登録, new 記録の対象("ギフトセット構成データ", ギフト.商品コード().値()),
                "ギフトセット: " + 内容.名称().名称() + "、構成商品 " + 内容.構成().明細().size() + " 件");
        return ギフト;
    }

    private 構成の選択 選択(構成明細 指定, LocalDate 今日) {
        商品 構成商品 = 商品一覧.商品コードで探す(指定.構成商品コード())
                .orElseThrow(() -> new 業務ルール違反("商品が見つかりません: " + 指定.構成商品コード().値()));
        return 構成商品.構成に入れる(指定.数量(), 今日);
    }
}
