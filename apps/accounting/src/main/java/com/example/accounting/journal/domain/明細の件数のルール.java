package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * 明細の件数のルール。
 * 貸借明細が 2 件以上ある。金額は 1 円以上なので、貸借が一致すれば借方と貸方が 1 件以上ずつある。
 */
@Service
final class 明細の件数のルール implements 仕訳のルール {

    private static final int 最小の件数 = 2;

    @Override
    public 判定結果 判定する(仕訳の内容 内容) {
        return 内容.明細().貸借明細の件数() >= 最小の件数
                ? 判定結果.満たす()
                : 判定結果.満たさない("借方と貸方の明細を、合わせて 2 件以上入力してください。");
    }
}
