package com.example.productionmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Service;

/** 業務番号の発番。番号の形は、採番の定義で決まる。登録に失敗したときに番号も戻るよう、登録と同じ処理の中で呼ぶ。 */
@Service
public interface 採番 {

    /** 区切らない連番。 */
    String 発番する(String 採番コード);

    /** 年月か年月日で区切る連番。区切りの単位は、採番の定義で決まる。 */
    String 発番する(String 採番コード, LocalDate 基準日);
}
