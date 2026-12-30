package com.example.accounting.statement.application;

import com.example.accounting.ledger.application.期首からの残高;
import com.example.accounting.ledger.application.期首からの残高の照会;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.statement.domain.損益計算書;
import com.example.accounting.statement.domain.貸借対照表;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 財務諸表の照会。
 */
@Service
public class 財務諸表の照会 {

    private final 期首からの残高の照会 残高の照会;
    private final 勘定科目リポジトリ 科目の記録;

    public 財務諸表の照会(期首からの残高の照会 残高の照会, 勘定科目リポジトリ 科目の記録) {
        this.残高の照会 = 残高の照会;
        this.科目の記録 = 科目の記録;
    }

    @Transactional(readOnly = true)
    public List<LocalDate> 選べる月の末日() {
        return 残高の照会.選べる月の末日();
    }

    @Transactional(readOnly = true)
    public Optional<LocalDate> 初めに示す末日(LocalDate 今日) {
        return 残高の照会.締めていない最初の月の末日(今日);
    }

    /** 指定した末日の月の損益計算書。累計は、期首からの分。 */
    @Transactional(readOnly = true)
    public 損益計算書の照会結果 損益計算書を作る(LocalDate 末日, 集計の範囲 範囲) {
        期首からの残高 残高 = 残高の照会.照会する(末日);
        boolean 累計 = 範囲 == 集計の範囲.累計;
        損益計算書 表 = 損益計算書.作る(科目の記録.すべての科目(), 累計 ? 残高.増減() : 残高.当月の増減());
        return new 損益計算書の照会結果(表, 累計 ? 残高.期首() : 残高.月初(), !残高.締め済());
    }

    /** 指定した末日の月までの貸借対照表。締めていない月の数字は、暫定になる。 */
    @Transactional(readOnly = true)
    public 貸借対照表の照会結果 貸借対照表を作る(LocalDate 末日) {
        期首からの残高 残高 = 残高の照会.照会する(末日);
        return new 貸借対照表の照会結果(貸借対照表.作る(科目の記録.すべての科目(), 残高.増減()),
                残高.期首(), !残高.締め済());
    }
}
