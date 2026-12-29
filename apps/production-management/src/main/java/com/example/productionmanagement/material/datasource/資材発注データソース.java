package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.発注の内容;
import com.example.productionmanagement.material.domain.発注の期日;
import com.example.productionmanagement.material.domain.発注の状態;
import com.example.productionmanagement.material.domain.発注数量;
import com.example.productionmanagement.material.domain.発注番号;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材発注;
import com.example.productionmanagement.material.domain.資材発注リポジトリ;
import com.example.productionmanagement.material.domain.資材発注一覧;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 資材発注のデータソース。 */
@Repository
public class 資材発注データソース implements 資材発注リポジトリ {

    private static final String 発注の採番コード = "PURCHASE";

    private final 資材発注Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 資材発注データソース(資材発注Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 発注番号 発注番号を採番する(LocalDate 発注日) {
        return new 発注番号(発番.発番する(発注の採番コード, 発注日));
    }

    @Override
    public boolean 登録する(発注番号 番号, 発注の内容 内容, 確定要求ID 要求) {
        return mapper.登録する(番号, 内容, 要求, 操作者.ログインID()) == 1;
    }

    @Override
    public 資材発注一覧 すべての発注() {
        return new 資材発注一覧(mapper.すべての発注().stream().map(資材発注データソース::発注にする).toList());
    }

    @Override
    public boolean 取り消す(発注番号 番号, int 開いたときの版) {
        return mapper.取り消す(番号, 開いたときの版, 操作者.ログインID()) == 1;
    }

    private static 資材発注 発注にする(発注の行 行) {
        return new 資材発注(new 発注番号(行.発注番号()), new 発注の内容(
                new 資材コード(行.資材コード()),
                new 発注数量(行.発注数量()),
                new 発注の期日(行.発注日(), 行.納期()),
                行.仕入先名()),
                発注の状態.valueOf(行.状態()), 行.版());
    }
}
