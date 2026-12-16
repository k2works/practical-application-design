package com.example.salesmanagement.retail.domain;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売の確定の記録。確定要求 ID は、端末が確定の操作ごとに発行する。
 */
@ValueObject
public record 販売の記録(
        UUID 確定要求ID, LocalDateTime 販売日時, String 担当者コード, boolean 後入力, String 控え番号) {

    /** 控え番号の外部システムの名前。POS の取込と同じ組（外部システム、外部伝票番号）に持つ。 */
    public static final String 控えの外部システム = "紙の控え";

    /** その場で確定した販売。 */
    public 販売の記録(UUID 確定要求ID, LocalDateTime 販売日時, String 担当者コード) {
        this(確定要求ID, 販売日時, 担当者コード, false, null);
    }

    /** 紙の控えから、あとで入力した販売。控え番号のない控えは null。 */
    public static 販売の記録 後入力(UUID 確定要求ID, LocalDateTime 販売日時, String 担当者コード, String 控え番号) {
        return new 販売の記録(確定要求ID, 販売日時, 担当者コード, true, 控え番号);
    }
}
