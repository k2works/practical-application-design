package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 実在庫を数える 1 回の棚卸。確定するまで、在庫は変えない。 */
@AggregateRoot
public record 棚卸(@Identity String 番号, LocalDate 棚卸日, 棚卸状態 状態, int 版, 棚卸明細一覧 明細) {

    public boolean 確定前() {
        return 状態 != 棚卸状態.確定;
    }

    public 棚卸 入力する(棚卸明細一覧 入力) {
        確定していないことを確かめる();
        return new 棚卸(番号, 棚卸日, 棚卸状態.入力済, 版, 明細.入力する(入力));
    }

    /** 帳簿の数を取り直した明細は、数える前に戻る。 */
    public 棚卸 数え直す(棚卸明細一覧 取り直した) {
        確定していないことを確かめる();
        return new 棚卸(番号, 棚卸日, 棚卸状態.入力済, 版, 明細.数え直す(取り直した));
    }

    public 棚卸 確定する() {
        確定していないことを確かめる();
        if (明細.数え終えていない()) {
            throw new 業務ルール違反("すべての製品の実在庫数を入力してください");
        }
        if (明細.理由が足りない()) {
            throw new 業務ルール違反("差異のある製品には、理由を入力してください");
        }
        return new 棚卸(番号, 棚卸日, 棚卸状態.確定, 版, 明細);
    }

    private void 確定していないことを確かめる() {
        if (状態 == 棚卸状態.確定) {
            throw new 業務ルール違反("確定した棚卸は、変えられません");
        }
    }
}
