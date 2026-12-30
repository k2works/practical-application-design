package com.example.productionmanagement.skill.presentation;

import java.util.Objects;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能番号;
import com.example.productionmanagement.skill.domain.指導の組;
import com.example.productionmanagement.skill.domain.新しいOJT計画;
import com.example.productionmanagement.skill.domain.育成の期間;
import com.example.productionmanagement.skill.domain.育成の目標;

/** OJT の計画を作る入力。 */
record OJT計画の入力(String request, String worker, String trainer, String skill, String level, String from,
        String to) {

    OJT計画の入力 {
        request = Objects.toString(request, "");
        worker = Objects.toString(worker, "");
        trainer = Objects.toString(trainer, "");
        skill = Objects.toString(skill, "");
        from = Objects.toString(from, "");
        to = Objects.toString(to, "");
    }

    新しいOJT計画 計画() {
        if (worker.isBlank() || trainer.isBlank() || !skill.matches("\\d{1,9}")) {
            throw new 業務ルール違反("担当者、指導者、技能を選んでください");
        }
        return new 新しいOJT計画(確定要求ID.読む(request),
                new 指導の組(new 担当者コード(worker), new 担当者コード(trainer)),
                new 育成の目標(new 技能番号(Integer.parseInt(skill)), 技能レベル.選ぶ(level)),
                new 育成の期間(画面の日付.読む("開始日", from), 画面の日付.読む("終了日", to)));
    }
}
