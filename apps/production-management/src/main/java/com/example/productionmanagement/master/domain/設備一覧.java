package com.example.productionmanagement.master.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** すべての設備。無効な設備も含む。 */
@ValueObject
public record 設備一覧(List<設備> 値) {

    public 設備一覧 {
        値 = List.copyOf(値);
    }

    /** その工程で、新しく使える設備。 */
    public 設備一覧 工程の設備(工程コード 工程) {
        return 割り当てられる設備(工程, null);
    }

    /** その工程に割り当てられる設備。いま割り当ててある設備は、無効になっていても含む。 */
    public 設備一覧 割り当てられる設備(工程コード 工程, 設備コード いまの設備) {
        return new 設備一覧(値.stream().filter(設備 -> 設備.割り当てられる(工程, いまの設備)).toList());
    }

    public Optional<設備> 探す(設備コード コード) {
        return 値.stream().filter(設備 -> 設備.コード().equals(コード)).findFirst();
    }

    public 設備 選ぶ(設備コード コード) {
        return 探す(コード).orElseThrow(() -> new IllegalStateException("設備マスタにない設備です: " + コード.値()));
    }

    public String 名称(設備コード コード) {
        return 選ぶ(コード).名称();
    }

    public boolean 含む(設備コード コード) {
        return 探す(コード).isPresent();
    }
}
