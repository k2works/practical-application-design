package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット工程一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出荷期限一覧;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対応受注明細一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.段取の入れ替え;
import com.example.productionmanagement.planning.domain.段取の行;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import com.example.productionmanagement.planning.domain.製品ごとの数量;
import com.example.productionmanagement.planning.domain.計画中の数一覧;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    public void 登録する(生産ロット ロット, 確定要求ID 要求) {
        String 登録者 = 操作者.ログインID();
        try {
            mapper.ロットを登録する(ロット, 要求.値(), 登録者);
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) new 登録済み("このロットは、すでに作っています。計画中の数を確かめてください").initCause(例外);
        }
        ロット.工程().値().forEach(工程 -> mapper.工程を登録する(ロット.番号(), 工程, 登録者));
        ロット.対応().値().forEach(対応 -> mapper.対応を登録する(ロット.番号(), 対応, 登録者));
    }

    @Override
    public 製品ごとの数量 未完成ロットの対応数量() {
        return new 製品ごとの数量(mapper.未完成ロットの対応数量().stream()
                .collect(Collectors.toMap(行 -> new 製品コード(行.品目コード()), 対応数量の行::数量)));
    }

    @Override
    public int 見込で計画中の数(製品コード 製品) {
        return mapper.未完成ロットの見込の数(製品.値());
    }

    @Override
    public 出荷期限一覧 未完成ロットの出荷期限() {
        return new 出荷期限一覧(mapper.未完成ロットの出荷期限().stream().map(出荷期限の行::期限).toList());
    }

    @Override
    public ロット一覧 未完成のロット() {
        return ロットにまとめる(mapper.未完成のロット());
    }

    @Override
    public void 段取順を入れ替える(段取の入れ替え 入れ替え) {
        String 更新者 = 操作者.ログインID();
        List<段取の行> 行 = List.of(入れ替え.先(), 入れ替え.後());
        行.forEach(一つ -> mapper.段取順を空ける(一つ.ロット(), 一つ.工順()));
        行.forEach(一つ -> mapper.段取順を付ける(一つ.ロット(), 一つ.工順(), 一つ.予定().段取順(), 更新者));
        行.stream().map(段取の行::ロット).distinct().forEach(番号 -> mapper.バージョンを進める(番号, 更新者));
    }

    @Override
    public void 取り消しを保存する(生産ロット ロット) {
        ロット.工程().値().forEach(工程 -> mapper.段取順を空ける(ロット.番号(), 工程.工順()));
        状態を保存する(ロット);
    }

    @Override
    public void 数量を保存する(生産ロット ロット) {
        String 更新者 = 操作者.ログインID();
        mapper.数量を更新する(ロット, 更新者);
        mapper.対応を消す(ロット.番号());
        ロット.対応().値().forEach(対応 -> mapper.対応を登録する(ロット.番号(), 対応, 更新者));
        状態を保存する(ロット);
    }

    @Override
    public void 持越元を記録する(ロット番号 分けた先, ロット番号 元) {
        mapper.持越元を記録する(分けた先, 元);
    }

    @Override
    public 計画中の数一覧 受注明細ごとの計画中の数() {
        return new 計画中の数一覧(mapper.未完成ロットの対応().stream()
                .collect(Collectors.toMap(対応の行::番号, 対応の行::対応数量, Integer::sum)));
    }

    @Override
    public Optional<生産ロット> 読む(ロット番号 番号) {
        return 番号で読む(List.of(番号.値())).値().stream().findFirst();
    }

    @Override
    public ロット一覧 まとめて読む(List<ロット番号> 番号) {
        return 番号で読む(番号.stream().map(ロット番号::値).toList());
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
    public ロット一覧 処置待ちのロット() {
        return ロットにまとめる(mapper.処置待ちのロット());
    }

    @Override
    public ロット一覧 手直し中のロット() {
        return ロットにまとめる(mapper.手直し中のロット());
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
        ロット.工程().値().forEach(工程 -> mapper.続行を保存する(ロット.番号(), 工程, 操作者.ログインID()));
    }

    private ロット一覧 番号で読む(List<String> 番号) {
        return 番号.isEmpty() ? new ロット一覧(List.of()) : ロットにまとめる(mapper.番号のロット(番号));
    }

    private ロット一覧 ロットにまとめる(List<ロットの行> 行) {
        List<String> 番号 = 行.stream().map(ロットの行::作業指示番号).distinct().toList();
        Map<String, List<対応受注明細>> 対応 = 番号.isEmpty() ? Map.of() : mapper.対応(番号).stream().collect(
                Collectors.groupingBy(対応の行::作業指示番号, Collectors.mapping(対応の行::対応, Collectors.toList())));
        return new ロット一覧(行.stream()
                .collect(Collectors.groupingBy(ロットの行::作業指示番号, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(工程の行 -> ロットにする(工程の行, 対応.getOrDefault(工程の行.getFirst().作業指示番号(), List.of()))).toList());
    }

    private static 生産ロット ロットにする(List<ロットの行> 工程の行, List<対応受注明細> 対応) {
        ロットの行 行 = 工程の行.getFirst();
        return new 生産ロット(new ロット番号(行.作業指示番号()), 行.作業指示日(), new 製品コード(行.品目コード()), 行.作業指示数(),
                生産ロット状態.valueOf(行.ステータス()), new 対応受注明細一覧(対応),
                new ロット工程一覧(工程の行.stream().map(生産ロットデータソース::工程にする).toList()), 行.バージョン());
    }

    private static ロット工程 工程にする(ロットの行 行) {
        設備コード 設備 = Optional.ofNullable(行.設備コード()).map(設備コード::new).orElse(null);
        return new ロット工程(行.工順(), new 工程コード(行.工程コード()),
                new 工程の予定(行.予定日(), 設備, 行.段取順()), 行.残数続行(), 行.手直し数());
    }
}
