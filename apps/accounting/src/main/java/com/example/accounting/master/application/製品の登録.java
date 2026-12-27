package com.example.accounting.master.application;

import com.example.accounting.master.domain.新しい製品;
import com.example.accounting.master.domain.税区分の一覧;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.税区分リポジトリ;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品リポジトリ;
import com.example.accounting.master.domain.製品系列の一覧;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 製品の登録。
 */
@Service
public class 製品の登録 {

    private final 製品リポジトリ 製品の記録;
    private final 税区分リポジトリ 税区分の記録;
    private final 監査ログ 監査;
    private final 製品系列の決定 系列の決定;

    public 製品の登録(製品リポジトリ 製品の記録, 税区分リポジトリ 税区分の記録, 監査ログ 監査) {
        this.製品の記録 = 製品の記録;
        this.税区分の記録 = 税区分の記録;
        this.監査 = 監査;
        this.系列の決定 = new 製品系列の決定(製品の記録, 監査);
    }

    @Transactional(readOnly = true)
    public 製品の一覧 製品の一覧を見る() {
        return 製品の記録.すべての製品();
    }

    @Transactional(readOnly = true)
    public 製品系列の一覧 製品系列の一覧を見る() {
        return 製品の記録.すべての系列();
    }

    @Transactional(readOnly = true)
    public 税区分の一覧 税区分の一覧を見る() {
        return 税区分の記録.有効な税区分();
    }

    /** 系列を追加してから製品を残す。製品を残せなければ、系列の追加も取り消す。 */
    @Transactional
    public void 登録する(新しい製品 内容, 操作者 操作者) {
        内容.既定の税区分().ifPresent(this::使える税区分か確かめる);
        製品系列コード 系列 = 系列の決定.決める(内容.系列(), 操作者);
        製品 登録する製品 = new 製品(内容.コード(), 内容.名称(), 系列, 内容.既定の税区分(), true);
        製品の記録.新しい製品を残す(登録する製品, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.登録,
                new 監査の対象("製品マスタ", 内容.コード().値()), 変更の前後.新しく作った(登録する製品.記録の内容())));
    }

    private void 使える税区分か確かめる(税区分コード コード) {
        if (!税区分の記録.有効な税区分().含む(コード)) {
            throw new 業務ルール違反("税区分を選んでください。");
        }
    }
}
