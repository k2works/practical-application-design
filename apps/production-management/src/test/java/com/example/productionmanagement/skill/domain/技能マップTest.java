package com.example.productionmanagement.skill.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.master.domain.担当者コード;
import java.util.List;
import org.junit.jupiter.api.Test;

class 技能マップTest {

    @Test
    void 単独で作業できる人数は_単独と指導可を数える() {
        技能番号 組立 = new 技能番号(1);
        技能マップ map = new 技能マップ(new 技能一覧(List.of(new 技能(組立, "組立"))), new 習熟一覧(List.of(
                new 習熟(組立, new 担当者コード("A"), 技能レベル.指導付き),
                new 習熟(組立, new 担当者コード("B"), 技能レベル.単独),
                new 習熟(組立, new 担当者コード("C"), 技能レベル.指導可))));

        assertThat(map.単独以上の人数(組立)).isEqualTo(2);
        assertThat(map.単独以上の人数(new 技能番号(2))).isZero();
    }
}
