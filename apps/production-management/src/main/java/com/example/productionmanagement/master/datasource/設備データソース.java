package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.利用の状態;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備の内容;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 設備のデータソース。 */
@Repository
public class 設備データソース implements 設備リポジトリ {

    private final 設備Mapper mapper;
    private final 操作者の提供 操作者;

    public 設備データソース(設備Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 設備一覧 すべての設備() {
        return new 設備一覧(mapper.すべての設備().stream()
                .map(行 -> new 設備(new 設備コード(行.設備コード()),
                        new 設備の内容(行.設備名(), new 工程コード(行.工程コード()), 行.段取あり()),
                        new 利用の状態(行.停止中(), 行.版())))
                .toList());
    }

    @Override
    public boolean 登録する(設備 設備) {
        return mapper.登録する(設備, 操作者.ログインID()) == 1;
    }

    @Override
    public boolean 内容を変える(設備コード コード, 設備の内容 内容, int 開いたときの版) {
        return mapper.内容を変える(コード, 内容, 開いたときの版, 操作者.ログインID()) == 1;
    }

    @Override
    public void 停止する(設備コード コード, LocalDate 停止日) {
        mapper.停止する(コード, 停止日, 操作者.ログインID());
    }

    @Override
    public void 再開する(設備コード コード) {
        mapper.再開する(コード, 操作者.ログインID());
    }
}
