package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品コード;
import org.jmolecules.ddd.annotation.Service;

/**
 * 明細の内訳の確認。
 * 明細の取引先と製品が、その科目の仕訳に使えるものかを確かめる。
 */
@Service
final class 明細の内訳の確認 {

    private final 取引先の一覧 取引先の候補;
    private final 製品の一覧 製品の候補;

    明細の内訳の確認(取引先の一覧 取引先の候補, 製品の一覧 製品の候補) {
        this.取引先の候補 = 取引先の候補;
        this.製品の候補 = 製品の候補;
    }

    void 確かめる(行番号 番号, 勘定科目 科目, 内訳 内訳) {
        if (科目.取引先必須() && 内訳.取引先().isEmpty()) {
            throw new 明細の誤り(番号, "%sは取引先を選んでください。".formatted(呼び名(科目)));
        }
        内訳.取引先().ifPresent(コード -> 取引先を確かめる(番号, コード));
        内訳.製品().ifPresent(コード -> 製品を確かめる(番号, 科目, コード));
    }

    private void 取引先を確かめる(行番号 番号, 取引先コード コード) {
        取引先 相手 = 取引先の候補.探す(コード)
                .orElseThrow(() -> new 明細の誤り(番号, "取引先 " + コード.値() + " は登録されていません。"));
        if (!相手.有効()) {
            throw new 明細の誤り(番号,
                    "取引先 %s（%s）は無効にされているので、仕訳に使えません。".formatted(コード.値(), 相手.名称().値()));
        }
    }

    private void 製品を確かめる(行番号 番号, 勘定科目 科目, 製品コード コード) {
        if (!科目.製品を選べる()) {
            throw new 明細の誤り(番号, "%sの明細には、製品を選べません。".formatted(呼び名(科目)));
        }
        製品 対象 = 製品の候補.探す(コード)
                .orElseThrow(() -> new 明細の誤り(番号, "製品 " + コード.値() + " は登録されていません。"));
        if (!対象.有効()) {
            throw new 明細の誤り(番号,
                    "製品 %s（%s）は無効にされているので、仕訳に使えません。".formatted(コード.値(), 対象.名称().値()));
        }
    }

    private static String 呼び名(勘定科目 科目) {
        return "科目 %s（%s）".formatted(科目.コード().値(), 科目.名称().値());
    }
}
