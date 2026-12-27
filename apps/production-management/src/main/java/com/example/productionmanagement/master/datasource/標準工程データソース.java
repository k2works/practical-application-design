package com.example.productionmanagement.master.datasource;

import java.util.stream.Collectors;
import java.util.Map;
import com.example.productionmanagement.master.domain.使用金型一覧;
import com.example.productionmanagement.master.domain.基準日程;
import com.example.productionmanagement.master.domain.工程の基準;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.標準段取時間;
import com.example.productionmanagement.master.domain.段取の基準;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備候補;
import com.example.productionmanagement.master.domain.金型;
import com.example.productionmanagement.master.domain.金型コード;
import com.example.productionmanagement.master.domain.金型一覧;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.stereotype.Repository;

/** 標準工程のデータソース。 */
@Repository
public class 標準工程データソース implements 標準工程リポジトリ {

    private final 標準工程Mapper mapper;
    private final 操作者の提供 操作者;

    public 標準工程データソース(標準工程Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 標準工程の設定 読む(製品コード コード) {
        List<設備候補の行> 候補 = mapper.設備候補(コード);
        return new 標準工程の設定(mapper.工程(コード).stream().map(行 -> 基準にする(行, 候補)).toList());
    }

    /** 製品の行を先に更新するので、同時に変えた後の人は、版が合わずに断られる。 */
    @Override
    public boolean 設定する(製品コード コード, 標準工程の設定 設定, int 開いたときの版) {
        String 登録者 = 操作者.ログインID();
        if (mapper.製品の版を進める(コード, 開いたときの版, 登録者) == 0) {
            return false;
        }
        mapper.操作者を渡す(登録者);
        mapper.設備候補を除く(コード);
        mapper.工程を除く(コード);
        IntStream.range(0, 設定.値().size())
                .mapToObj(位置 -> new 登録する工程(コード, 位置 + 1, 設定.値().get(位置), 登録者))
                .forEach(this::登録する);
        return true;
    }

    @Override
    public 金型一覧 すべての金型() {
        return new 金型一覧(mapper.すべての金型().stream()
                .map(行 -> new 金型(new 金型コード(行.金型コード()), 行.金型名())).toList());
    }

    @Override
    public 使用金型一覧 使用金型(List<製品コード> 製品) {
        if (製品.isEmpty()) {
            return new 使用金型一覧(Map.of());
        }
        return new 使用金型一覧(mapper.使用金型(製品.stream().map(製品コード::値).toList()).stream()
                .collect(Collectors.groupingBy(行 -> new 製品コード(行.品目コード()),
                        Collectors.toMap(行 -> new 工程コード(行.工程コード()), 使用金型の行::金型名, (前, 後) -> 前))));
    }

    private void 登録する(登録する工程 工程) {
        mapper.工程を登録する(工程);
        工程.基準().設備候補().値().forEach(設備 -> mapper.設備候補を登録する(工程, 設備));
    }

    private static 工程の基準 基準にする(工程表の行 行, List<設備候補の行> 候補) {
        return new 工程の基準(new 工程コード(行.工程コード()),
                new 設備候補(候補.stream().filter(一候補 -> 一候補.工程コード().equals(行.工程コード()))
                        .map(一候補 -> new 設備コード(一候補.設備コード())).toList()),
                Optional.ofNullable(行.基準加工数()).map(基準日程::new).orElse(null),
                new 段取の基準(Optional.ofNullable(行.金型コード()).map(金型コード::new).orElse(null),
                        Optional.ofNullable(行.段取時間()).map(標準段取時間::new).orElse(null)));
    }
}
