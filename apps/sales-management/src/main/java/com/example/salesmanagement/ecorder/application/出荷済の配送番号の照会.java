package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷を記録した注文の配送番号の一覧（G13）。取り違えた番号を見つけて訂正できるように、直近の出荷を新しい順に出す。
 * 配送番号は、訂正があればいまの番号。顧客の情報は出さない。
 */
@Service
public class 出荷済の配送番号の照会 {

    /** 画面に出す件数。古い出荷は出ないが、記録には残る。 */
    public static final int 件数 = 20;

    private final EC出荷リポジトリ 出荷一覧;

    public 出荷済の配送番号の照会(EC出荷リポジトリ 出荷一覧) {
        this.出荷一覧 = 出荷一覧;
    }

    @Transactional(readOnly = true)
    public List<EC出荷> 一覧() {
        return 出荷一覧.直近の出荷(件数);
    }
}
