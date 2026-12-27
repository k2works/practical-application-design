package com.example.productionmanagement.planning.datasource;

import java.time.LocalDateTime;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.planning.domain.版番号;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import com.example.productionmanagement.planning.domain.計画の版;
import com.example.productionmanagement.planning.domain.計画行;
import com.example.productionmanagement.planning.domain.計画行一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 生産計画のデータソース。 */
@Repository
public class 生産計画データソース implements 生産計画リポジトリ {

    private final 生産計画Mapper mapper;

    public 生産計画データソース(生産計画Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 版一覧 すべての版(対象週 週) {
        return new 版一覧(mapper.週の版(週.開始日()).stream()
                .collect(Collectors.groupingBy(版の行::版番号, LinkedHashMap::new, Collectors.toList()))
                .values().stream().map(行 -> 版にする(週, 行)).toList());
    }

    /** 別のロットの確定が先に終わっていると、版番号が重なる。 */
    @Override
    public void 登録する(計画の版 版) {
        try {
            mapper.版を登録する(版);
        } catch (DuplicateKeyException 例外) {
            throw (業務ルール違反) new 業務ルール違反(
                    "他の人が先に確定しました。画面を開き直して、最新の内容を確かめてください").initCause(例外);
        }
        版.行().値().forEach(行 -> mapper.行を登録する(版.番号(), 行, 版.確定者()));
    }

    private static 計画の版 版にする(対象週 週, List<版の行> 行) {
        版の行 先頭 = 行.getFirst();
        return new 計画の版(new 版番号(週, 先頭.版番号()), 先頭.確定日時(), 先頭.作成者(),
                new 計画行一覧(行.stream().map(生産計画データソース::計画行にする).toList()));
    }

    private static 計画行 計画行にする(版の行 行) {
        return new 計画行(new ロット番号(行.作業指示番号()), 行.工順(), 行.作業指示数(),
                new 工程の予定(行.予定日(), new 設備コード(行.設備コード()), 行.段取順()));
    }

    @Override
    public boolean 確定がある(LocalDateTime 以後) {
        return mapper.確定がある(以後);
    }
}
