package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.domain.変更の影響;
import com.example.productionmanagement.diemaking.domain.変更の発生元;
import com.example.productionmanagement.diemaking.domain.案件の工程;
import com.example.productionmanagement.diemaking.domain.案件の記録;
import com.example.productionmanagement.diemaking.domain.記録の区分;

/** 仕様の確定、設計変更、試作確認の画面の入力。画面にない項目は null。 */
record 記録の入力(String date, String content, String source, String process, String days) {

    案件の記録 仕様確定() {
        return new 案件の記録(記録の区分.仕様確定, 画面の値.日付("確認日", date), content, 変更の影響.なし);
    }

    案件の記録 設計変更() {
        return new 案件の記録(記録の区分.設計変更, 画面の値.日付("変更日", date), content,
                new 変更の影響(変更の発生元.選ぶ(source), 案件の工程.選ぶ(process), 画面の値.追加日数(days)));
    }

    案件の記録 試作確認(boolean 承認) {
        return new 案件の記録(承認 ? 記録の区分.試作承認 : 記録の区分.試作不承認, 画面の値.日付("確認日", date), content, 変更の影響.なし);
    }
}
