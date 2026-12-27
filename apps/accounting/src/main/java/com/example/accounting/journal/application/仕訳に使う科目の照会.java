package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.明細の科目の確認;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先リポジトリ;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品リポジトリ;
import com.example.accounting.master.domain.税区分の一覧;
import com.example.accounting.master.domain.税区分リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳に使う科目の照会。
 * 明細で選べる科目・税区分・取引先・製品を答える。
 */
@Service
public class 仕訳に使う科目の照会 {

    private final 勘定科目リポジトリ 科目の記録;
    private final 税区分リポジトリ 税区分の記録;

    private final 取引先リポジトリ 取引先の記録;
    private final 製品リポジトリ 製品の記録;

    public 仕訳に使う科目の照会(
            勘定科目リポジトリ 科目の記録, 税区分リポジトリ 税区分の記録, 取引先リポジトリ 取引先の記録, 製品リポジトリ 製品の記録) {
        this.取引先の記録 = 取引先の記録;
        this.製品の記録 = 製品の記録;
        this.科目の記録 = 科目の記録;
        this.税区分の記録 = 税区分の記録;
    }

    @Transactional(readOnly = true)
    public 勘定科目の一覧 選べる科目() {
        return 科目の記録.すべての科目().仕訳に使える科目();
    }

    @Transactional(readOnly = true)
    public 税区分の一覧 選べる税区分() {
        return 税区分の記録.有効な税区分();
    }

    @Transactional(readOnly = true)
    public 取引先の一覧 選べる取引先() {
        return 取引先の記録.すべての取引先().使える();
    }

    @Transactional(readOnly = true)
    public 製品の一覧 選べる製品() {
        return 製品の記録.すべての製品().使える();
    }

    /** 過去の仕訳の表示に使う。無効にしたものの名称も引けるように、すべてを返す。 */
    @Transactional(readOnly = true)
    public 勘定科目の一覧 すべての科目() {
        return 科目の記録.すべての科目();
    }

    @Transactional(readOnly = true)
    public 取引先の一覧 すべての取引先() {
        return 取引先の記録.すべての取引先();
    }

    @Transactional(readOnly = true)
    public 製品の一覧 すべての製品() {
        return 製品の記録.すべての製品();
    }

    @Transactional(readOnly = true)
    public 明細の科目の確認 今の科目で確認する() {
        return new 明細の科目の確認(科目の記録.すべての科目(), 税区分の記録.有効な税区分(),
                取引先の記録.すべての取引先(), 製品の記録.すべての製品());
    }
}
