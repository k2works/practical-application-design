package com.example.productionmanagement.skill.datasource;

import java.time.LocalDate;

record 計画の行(int 番号, String 担当, String 指導者, int 技能, String レベル, LocalDate 開始, LocalDate 終了) {
}
