package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.移行在庫;
import com.example.productionmanagement.inventory.domain.移行在庫リポジトリ;
import com.example.productionmanagement.inventory.domain.製品の集まり;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 導入時の在庫のデータソース。 */
@Repository
public class 移行在庫データソース implements 移行在庫リポジトリ {

    private final 移行在庫Mapper mapper;
    private final 製品在庫Mapper 在庫のmapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 移行在庫データソース(移行在庫Mapper mapper, 製品在庫Mapper 在庫のmapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.在庫のmapper = 在庫のmapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 製品の集まり 押さえて在庫のある製品を読む() {
        mapper.移行を待たせる();
        return new 製品の集まり(mapper.在庫のある製品().stream().map(製品コード::new).collect(Collectors.toSet()));
    }

    @Override
    public void 受け入れる(移行在庫 一件, LocalDateTime 日時) {
        String ロット = 発番.発番する("MIGRATION_LOT", 日時.toLocalDate());
        String ログインID = 操作者.ログインID();
        mapper.ロットを登録する(ロット, 一件, 日時, ログインID);
        在庫のmapper.なければ作る(new 在庫の鍵(一件.製品(), new 在庫のロット(ロット)), 日時.toLocalDate(), ログインID);
        mapper.受払を記録する(ロット, 一件, 日時, ログインID);
    }
}
