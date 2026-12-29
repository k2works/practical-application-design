package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫不足;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 引当（集約ルート・コト）。確定した引当は、出庫するか、出庫前に取り消すかの、どちらか 1 つだけ。
 * 状態は、入出庫履歴から導いて復元する。
 */
@AggregateRoot
public record 引当(
        @Identity 引当番号 番号, 商品コード 商品コード, 呼び出し元 呼び出し元,
        引当明細の一覧 明細, 引当の状態 状態) {

    /** 計画を確定する。不足があるときは、確定しない。 */
    public static 引当 確定する(引当番号 番号, 商品コード 商品コード, 呼び出し元 呼び出し元, 引当の計画 計画) {
        if (!計画.確定できる()) {
            throw new 在庫不足("在庫が足りません。不足は " + 計画.不足数量() + " です");
        }
        return new 引当(番号, 商品コード, 呼び出し元, 計画.明細(), 引当の状態.引当済み);
    }

    public 引当 出庫する() {
        引当済みであること("出庫");
        return new 引当(番号, 商品コード, 呼び出し元, 明細, 引当の状態.出庫済);
    }

    public 引当 取り消す() {
        if (状態 == 引当の状態.出庫済) {
            throw new 業務ルール違反("出庫済の引当は取り消せません");
        }
        引当済みであること("取消");
        return new 引当(番号, 商品コード, 呼び出し元, 明細, 引当の状態.取消);
    }

    private void 引当済みであること(String 操作) {
        if (状態 != 引当の状態.引当済み) {
            throw new 業務ルール違反("引当済みの引当だけ" + 操作 + "できます（今は " + 状態 + "）");
        }
    }
}
