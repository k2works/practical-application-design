package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロケーションの一覧;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸;
import com.example.salesmanagement.stock.domain.棚卸リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸番号;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/**
 * 棚卸の画面を開くときの、選択肢と数える表を集める。
 */
@Service
public class 棚卸の準備 {

    private final 入荷リポジトリ 保管場所一覧;
    private final 棚卸リポジトリ 棚卸一覧;
    private final Clock 時計;

    public 棚卸の準備(入荷リポジトリ 保管場所一覧, 棚卸リポジトリ 棚卸一覧, Clock 時計) {
        this.保管場所一覧 = 保管場所一覧;
        this.棚卸一覧 = 棚卸一覧;
        this.時計 = 時計;
    }

    public ロケーションの一覧 保管場所の選択肢() {
        return 保管場所一覧.保管場所の一覧();
    }

    /** 数える表を開く。帳簿は、開くたびに今の残数を履歴から導く。 */
    public 棚卸の表 表を開く(String 番号) {
        棚卸番号 識別子 = new 棚卸番号(番号);
        棚卸 対象 = 棚卸一覧.探す(識別子).orElseThrow(() -> new 業務ルール違反("棚卸 " + 番号 + " がありません"));
        return new 棚卸の表(対象, 棚卸一覧.帳簿を探す(対象.場所()), LocalDate.now(時計), 棚卸一覧.確定済みか(識別子));
    }
}
