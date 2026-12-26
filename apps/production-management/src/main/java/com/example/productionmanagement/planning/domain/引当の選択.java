package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫を引き当てるために選んだ、1 つの製品の受注明細。 */
@ValueObject
public record 引当の選択(製品コード 製品, 選んだ受注明細 明細, 確定要求ID 要求) {

    /** 1 回の要求が、いくつもの引当になる。送り直しでも同じ番号になるように、要求と受注明細と順番から決める。 */
    public UUID 引当の要求(受注明細番号 番号, int 順番) {
        String もと = 要求.値() + "/" + 番号.表記() + "/" + 順番;
        return UUID.nameUUIDFromBytes(もと.getBytes(StandardCharsets.UTF_8));
    }
}
