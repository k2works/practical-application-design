package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目コードの重複;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.master.domain.集計区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 勘定科目のデータソース。
 */
@Repository
public class 勘定科目データソース implements 勘定科目リポジトリ {

    private final 勘定科目Mapper mapper;

    public 勘定科目データソース(勘定科目Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 勘定科目の一覧 すべての科目() {
        return new 勘定科目の一覧(mapper.すべての科目().stream().map(勘定科目データソース::科目にする).toList());
    }

    @Override
    public void 新しい科目を残す(勘定科目 科目, 操作者 操作者) {
        try {
            mapper.科目を足す(新しい勘定科目の行.科目から作る(科目, 操作者));
        } catch (DuplicateKeyException e) {
            throw new 勘定科目コードの重複(科目.コード(), e);
        }
        mapper.階層を足す(科目.コード().値(), 科目.パス(), 操作者.ログインID());
    }

    @Override
    public Optional<Integer> 版を読む(勘定科目コード コード) {
        return Optional.ofNullable(mapper.版を読む(コード.値()));
    }

    @Override
    public void 変更を残す(勘定科目 科目, int 版, 操作者 操作者) {
        int 件数 = mapper.科目を変える(新しい勘定科目の行.科目から作る(科目, 操作者), 科目.有効(), 版);
        if (件数 == 0) {
            throw new 更新の競合();
        }
    }

    private static 勘定科目 科目にする(勘定科目の行 行) {
        return new 勘定科目(
                new 勘定科目コード(行.勘定科目コード()),
                new 勘定科目名(行.勘定科目名()),
                new 科目の分類(
                        取引要素区分の値.業務の区分(行.取引要素区分()),
                        Optional.ofNullable(行.費用区分()).map(費用区分::valueOf)),
                集計区分.valueOf(行.集計区分()),
                new 表示順(行.表示順()),
                行.有効(),
                行.取引先必須());
    }
}
