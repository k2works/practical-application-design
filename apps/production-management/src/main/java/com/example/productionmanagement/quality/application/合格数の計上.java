package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.quality.domain.検査;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査に合格した数を、ロットごとの製品在庫に載せる。検査の登録と同じ処理の中で行う。 */
@Service
public class 合格数の計上 {

    private final 製品在庫リポジトリ 在庫の保管庫;

    public 合格数の計上(製品在庫リポジトリ 在庫の保管庫) {
        this.在庫の保管庫 = 在庫の保管庫;
    }

    @Transactional
    public void 計上する(検査 検査, LocalDateTime 今) {
        在庫の鍵 鍵 = new 在庫の鍵(検査.製品(), new 在庫のロット(検査.ロット().値()));
        int 合格数 = 検査.内容().数().合格();
        製品在庫 計上後 = 在庫の保管庫.押さえて読む(鍵, 検査.検査日()).計上する(合格数);
        在庫の保管庫.入庫を記録する(new 検査入庫(計上後.鍵(), 合格数, 検査.番号().値(), 今));
    }
}
