package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * EC への出荷通知の送り口（契約。H19・G7）。実装は EC 基盤の製品が決まってから、別の項目で作る。
 * 送信の失敗が出荷の記録を巻き戻さない形にする（通知は出荷の記録のあとで、取引の外で送る）。
 */
@Service
@FunctionalInterface
public interface 出荷通知の窓口 {

    void 通知する(出荷通知 通知);
}
