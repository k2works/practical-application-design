package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット工程一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import com.example.productionmanagement.planning.domain.製品ごとの数量;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 生産ロットのデータソース。 */
@Repository
public class 生産ロットデータソース implements 生産ロットリポジトリ {

    private static final String ロットの採番コード = "WORK_ORDER";

    private final 生産ロットMapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 生産ロットデータソース(生産ロットMapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public ロット番号 ロット番号を採番する(LocalDate 作成日) {
        return new ロット番号(発番.発番する(ロットの採番コード, 作成日));
    }

    @Override
    public void 登録する(生産ロット ロット) {
        String 登録者 = 操作者.ログインID();
        mapper.ロットを登録する(ロット, 登録者);
        ロット.工程().値().forEach(工程 -> mapper.工程を登録する(ロット.番号(), 工程, 登録者));
        mapper.対応を登録する(ロット, 登録者);
    }

    @Override
    public 製品ごとの数量 未完成ロットの対応数量() {
        return new 製品ごとの数量(mapper.未完成ロットの対応数量().stream()
                .collect(Collectors.toMap(行 -> new 製品コード(行.品目コード()), 対応数量の行::数量)));
    }

    @Override
    public Optional<生産ロット> 読む(ロット番号 番号) {
        return 番号で読む(List.of(番号.値())).値().stream().findFirst();
    }

    @Override
    public ロット一覧 週のロット(対象週 週) {
        return ロットにまとめる(mapper.週のロット(週));
    }

    @Override
    public ロット一覧 予定のないロット() {
        return ロットにまとめる(mapper.予定のないロット());
    }

    @Override
    public ロット一覧 仕上完了のロット() {
        return ロットにまとめる(mapper.仕上完了のロット());
    }

    /** 押さえた後に読み直すので、待っている間に他の人が変えた内容も読める。 */
    @Override
    public ロット一覧 週のロットを押さえて読む(対象週 週) {
        return 番号で読む(mapper.週のロットを押さえる(週));
    }

    @Override
    public Optional<生産ロット> 押さえて読む(ロット番号 番号) {
        return 番号で読む(mapper.ロットを押さえる(番号.値())).値().stream().findFirst();
    }

    @Override
    public int 次の段取順(ロット番号 番号, 工程の予定 予定) {
        return mapper.最後の段取順(番号.値(), 予定) + 1;
    }

    @Override
    public void 予定を保存する(生産ロット ロット) {
        String 更新者 = 操作者.ログインID();
        try {
            ロット.工程().値().forEach(工程 -> mapper.工程の予定を保存する(ロット.番号(), 工程, 更新者));
        } catch (DuplicateKeyException 例外) {
            throw (業務ルール違反) new 業務ルール違反(
                    "同じ設備、同じ日に、同じ段取順のロットがあります。段取順を変えるか、空にしてください").initCause(例外);
        }
        mapper.状態を保存する(ロット, 更新者);
    }

    @Override
    public void 状態を保存する(生産ロット ロット) {
        mapper.状態を保存する(ロット, 操作者.ログインID());
    }

    private ロット一覧 番号で読む(List<String> 番号) {
        return 番号.isEmpty() ? new ロット一覧(List.of()) : ロットにまとめる(mapper.番号のロット(番号));
    }

    private static ロット一覧 ロットにまとめる(List<ロットの行> 行) {
        return new ロット一覧(行.stream()
                .collect(Collectors.groupingBy(ロットの行::作業指示番号, LinkedHashMap::new, Collectors.toList()))
                .values().stream().map(生産ロットデータソース::ロットにする).toList());
    }

    private static 生産ロット ロットにする(List<ロットの行> 工程の行) {
        ロットの行 行 = 工程の行.getFirst();
        return new 生産ロット(new ロット番号(行.作業指示番号()), 行.作業指示日(), new 製品コード(行.品目コード()), 行.作業指示数(),
                生産ロット状態.valueOf(行.ステータス()),
                new 対応受注明細(new 受注明細番号(new 受注番号(行.受注番号()), 行.受注行番号()), 行.対応数量()),
                new ロット工程一覧(工程の行.stream().map(生産ロットデータソース::工程にする).toList()), 行.バージョン());
    }

    private static ロット工程 工程にする(ロットの行 行) {
        設備コード 設備 = Optional.ofNullable(行.設備コード()).map(設備コード::new).orElse(null);
        return new ロット工程(行.工順(), new 工程コード(行.工程コード()),
                new 工程の予定(行.予定日(), 設備, 行.段取順()));
    }
}
