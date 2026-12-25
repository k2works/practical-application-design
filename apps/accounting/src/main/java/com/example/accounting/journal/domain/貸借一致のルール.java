package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * 貸借一致のルール。
 * 借方の合計と貸方の合計が等しい。
 */
@Service
final class 貸借一致のルール implements 仕訳のルール {

    @Override
    public 判定結果 判定する(仕訳の内容 内容) {
        貸借差額 差額 = 内容.明細().差額();
        return 差額.一致している() ? 判定結果.満たす() : 判定結果.満たさない("貸借が一致していません。" + 差額.説明());
    }
}
