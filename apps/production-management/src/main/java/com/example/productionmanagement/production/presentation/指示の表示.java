package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.production.application.現場の選択肢;
import com.example.productionmanagement.production.domain.工程の進み;
import com.example.productionmanagement.production.domain.生産指示;

/** 画面に出す、1 つの工程の作業。 */
public record 指示の表示(
        String lot, String product, String quantity, int sequence, String step, String date, int order, String status,
        boolean ready, boolean done, boolean setup,
        String mold, String previousStep, boolean changed) {

    private static final int 最初の工順 = 1;

    /** 実績の画面では、使用金型と変更の印を出さない。 */
    static 指示の表示 作る(生産指示 指示, 現場の選択肢 選択肢) {
        return 作る(指示, 選択肢, "", false);
    }

    static 指示の表示 作る(生産指示 指示, 現場の選択肢 選択肢, String 金型, boolean 変更) {
        return new 指示の表示(指示.ロット().値(), 選択肢.製品().選ぶ(指示.製品()).内容().名称().値(), 数の文(指示), 指示.工順(),
                選択肢.工程().名称(指示.工程()), 指示.予定().予定日().toString(), 指示.予定().段取順(), 状態の文(指示),
                指示.進み().完了を登録できる(), 指示.進み().終わった(), 選択肢.設備().選ぶ(指示.予定().設備()).内容().段取あり(),
                金型, 前工程(指示), 変更);
    }

    /** この工程で作る数。前の工程が少なく終わったときは、ロットの数量も添える。 */
    private static String 数の文(生産指示 指示) {
        return 指示.予定数() == 指示.数量() ? String.valueOf(指示.数量())
                : "%d（ロット %d）".formatted(指示.予定数(), 指示.数量());
    }

    private static String 状態の文(生産指示 指示) {
        if (指示.進み() == 工程の進み.一部完了) {
            return "一部完了（残り " + 指示.残数() + " 個）";
        }
        if (指示.進み() == 工程の進み.続行中) {
            return "続行中（残り " + 指示.残数() + " 個）";
        }
        if (指示.進み() == 工程の進み.手直し中) {
            return "手直し中（" + 指示.残数() + " 個）";
        }
        return 指示.進み().name();
    }

    private static String 前工程(生産指示 指示) {
        if (指示.工順() == 最初の工順) {
            return "なし";
        }
        if (指示.進み() == 工程の進み.前工程未完了) {
            return "前工程未完了";
        }
        return 指示.前が一部完了() ? "一部完了（%d 個）".formatted(指示.予定数()) : "完了";
    }
}
