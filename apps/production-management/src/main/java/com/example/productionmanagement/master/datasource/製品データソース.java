package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.価格帯;
import com.example.productionmanagement.master.domain.材質;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.製品名;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.Objects;
import org.springframework.stereotype.Repository;

/** 製品のデータソース。 */
@Repository
public class 製品データソース implements 製品リポジトリ {

    private static final String 製品の採番コード = "ITEM";

    private final 製品Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 製品データソース(製品Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 製品コード 製品コードを採番する() {
        return new 製品コード(発番.発番する(製品の採番コード));
    }

    @Override
    public void 登録する(製品 製品) {
        mapper.登録する(製品, 操作者.ログインID());
    }

    @Override
    public 製品一覧 すべての製品() {
        return new 製品一覧(mapper.すべての製品().stream().map(製品データソース::製品にする).toList());
    }

    private static 製品 製品にする(製品の行 行) {
        return new 製品(new 製品コード(行.品目コード()), new 製品の内容(
                new 製品名(行.品名()),
                製品区分.valueOf(行.製品区分()),
                new 材質(行.材質()),
                new 価格帯(Objects.requireNonNullElse(行.価格帯(), ""))));
    }
}
