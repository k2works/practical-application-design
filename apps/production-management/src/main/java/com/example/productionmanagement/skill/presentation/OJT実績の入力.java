package com.example.productionmanagement.skill.presentation;

import java.util.Objects;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.skill.domain.OJT番号;
import com.example.productionmanagement.skill.domain.受け持ち工程;
import com.example.productionmanagement.skill.domain.実施の内容;
import com.example.productionmanagement.skill.domain.新しいOJT実績;

/** OJT の実績を記録する入力。 */
record OJT実績の入力(String request, String date, String text, String step) {

    OJT実績の入力 {
        request = Objects.toString(request, "");
        date = Objects.toString(date, "");
        text = Objects.toString(text, "");
        step = Objects.toString(step, "");
    }

    新しいOJT実績 実績(int 計画) {
        return new 新しいOJT実績(確定要求ID.読む(request), new OJT番号(計画),
                new 実施の内容(画面の日付.読む("実施日", date), text), new 受け持ち工程(step));
    }
}
