package com.example.productionmanagement.skill.presentation;

import java.util.Objects;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能番号;
import com.example.productionmanagement.skill.domain.習熟;

/** レベルを記録する入力。 */
record 習熟の入力(String skill, String worker, String level) {

    習熟の入力 {
        skill = Objects.toString(skill, "");
        worker = Objects.toString(worker, "");
    }

    習熟 記録() {
        if (!skill.matches("\\d{1,9}")) {
            throw new 業務ルール違反("技能を選んでください");
        }
        if (worker.isBlank()) {
            throw new 業務ルール違反("担当者を選んでください");
        }
        return new 習熟(new 技能番号(Integer.parseInt(skill)), new 担当者コード(worker), 技能レベル.選ぶ(level));
    }
}
