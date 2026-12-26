package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.場所一覧;
import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.工程一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 工程と、工程を行う場所の照会。 */
@Service
public class 工程の照会 {

    private final 工程リポジトリ 保管庫;

    public 工程の照会(工程リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional(readOnly = true)
    public 工程一覧 すべての工程() {
        return 保管庫.すべての工程();
    }

    @Transactional(readOnly = true)
    public 場所一覧 工程を行う場所() {
        return 保管庫.工程を行う場所();
    }
}
