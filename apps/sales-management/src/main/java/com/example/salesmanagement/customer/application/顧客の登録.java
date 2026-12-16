package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.重複の候補がある;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客の一覧;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 顧客を登録する（US-07）。同一人物かもしれない顧客がいれば、登録せずに候補を示す。
 * 氏名と電話番号は個人情報なので、監査の備考には書かない。
 */
@Service
public class 顧客の登録 {

    private final 顧客リポジトリ 顧客一覧;
    private final 監査の記録 監査;

    public 顧客の登録(顧客リポジトリ 顧客一覧, 監査の記録 監査) {
        this.顧客一覧 = 顧客一覧;
        this.監査 = 監査;
    }

    @Transactional
    public 顧客 登録する(顧客名 名前, 顧客識別 識別) {
        return 保存する(名前, 識別, 案内可否.不可);
    }

    @Transactional
    public 顧客 登録する(顧客名 名前, 顧客識別 識別, 案内可否 希望) {
        return 保存する(名前, 識別, 希望);
    }

    private 顧客 保存する(顧客名 名前, 顧客識別 識別, 案内可否 希望) {
        顧客の一覧 候補 = 顧客一覧.同じ識別の顧客を探す(識別);
        if (!識別.別人として登録できる(候補)) {
            throw new 重複の候補がある(候補);
        }
        顧客 新しい顧客 = new 顧客(顧客一覧.顧客番号を採番する(), 名前, 識別, 希望);
        顧客一覧.登録する(新しい顧客);
        監査.記録する(監査操作.登録, new 記録の対象("顧客マスタ", 新しい顧客.顧客番号().値()), "顧客を登録しました");
        return 新しい顧客;
    }
}
