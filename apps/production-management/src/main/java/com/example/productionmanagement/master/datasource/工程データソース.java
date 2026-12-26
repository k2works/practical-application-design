package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.場所;
import com.example.productionmanagement.master.domain.場所コード;
import com.example.productionmanagement.master.domain.場所一覧;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の内容;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 工程のデータソース。 */
@Repository
public class 工程データソース implements 工程リポジトリ {

    private static final String 工程の採番コード = "PROCESS";

    private final 工程Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 工程データソース(工程Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 工程一覧 すべての工程() {
        return new 工程一覧(mapper.すべての工程().stream()
                .map(行 -> new 工程(new 工程コード(行.工程コード()),
                        new 工程の内容(行.工程名(), 行.順序(), new 場所コード(行.場所コード())), 行.版()))
                .toList());
    }

    @Override
    public 場所一覧 工程を行う場所() {
        return new 場所一覧(mapper.工程を行う場所().stream()
                .map(行 -> new 場所(new 場所コード(行.場所コード()), 行.場所名()))
                .toList());
    }

    @Override
    public 工程コード 工程コードを採番する() {
        return new 工程コード(発番.発番する(工程の採番コード));
    }

    @Override
    public void 登録する(工程 工程) {
        mapper.登録する(工程, 操作者.ログインID());
    }

    @Override
    public boolean 内容を変える(工程コード コード, 工程の内容 内容, int 開いたときの版) {
        return mapper.内容を変える(コード, 内容, 開いたときの版, 操作者.ログインID()) == 1;
    }
}
