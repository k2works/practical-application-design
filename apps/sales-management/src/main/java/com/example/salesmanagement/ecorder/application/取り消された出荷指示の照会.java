package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.取り消された出荷指示;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷を指示したあとに、EC 側のキャンセルで取り消された注文（G12）。梱包を始めていたら止めるための知らせ。
 * 状態の履歴から導くので、表は足さない。個人情報は出さない。直近の件数だけを出す。
 */
@Service
public class 取り消された出荷指示の照会 {

    /** 画面に出す件数。古いものは出ないが、状態の履歴には残る。 */
    public static final int 件数 = 20;

    private final EC注文リポジトリ 注文一覧;

    public 取り消された出荷指示の照会(EC注文リポジトリ 注文一覧) {
        this.注文一覧 = 注文一覧;
    }

    @Transactional(readOnly = true)
    public List<取り消された出荷指示> 一覧() {
        return 注文一覧.取り消された出荷指示(件数);
    }
}
