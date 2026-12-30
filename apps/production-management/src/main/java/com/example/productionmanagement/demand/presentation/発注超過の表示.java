package com.example.productionmanagement.demand.presentation;

import com.example.productionmanagement.demand.application.需要計画の作成;
import com.example.productionmanagement.demand.domain.発注超過;
import java.util.List;
import org.springframework.stereotype.Component;

/** 予測を超えた発注を、ほかの画面の部品として出す（US-41）。発注ファイルの取込の画面が使う。 */
@Component("demandOvers")
public class 発注超過の表示 {

    private final 需要計画の作成 作成;

    発注超過の表示(需要計画の作成 作成) {
        this.作成 = 作成;
    }

    public List<発注超過> list() {
        return 作成.発注超過().値();
    }
}
