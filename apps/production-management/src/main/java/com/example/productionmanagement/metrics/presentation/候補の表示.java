package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.絞り込みの候補;

/** 絞り込みの選択肢。 */
public record 候補の表示(String code, String name) {

    static 候補の表示 作る(絞り込みの候補 候補) {
        return new 候補の表示(候補.コード(), 候補.コード() + " " + 候補.名称());
    }
}
