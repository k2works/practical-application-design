package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.価格帯;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.材質;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品の状態;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.製品名;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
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
        String 登録者 = 操作者.ログインID();
        mapper.登録する(製品, 登録者);
        List<工程コード> 工程 = 製品.内容().区分().標準工程().値();
        IntStream.range(0, 工程.size())
                .forEach(位置 -> mapper.標準工程を登録する(製品.コード(), 位置 + 1, 工程.get(位置), 登録者));
    }

    @Override
    public 製品一覧 すべての製品() {
        return new 製品一覧(mapper.すべての製品().stream().map(製品データソース::製品にする).toList());
    }

    @Override
    public boolean 内容を変える(製品コード コード, 製品の内容 内容, int 開いたときの版) {
        return mapper.内容を変える(コード, 内容, 開いたときの版, 操作者.ログインID()) == 1;
    }

    @Override
    public void 停止する(製品コード コード, LocalDate 停止日) {
        mapper.停止する(コード, 停止日, 操作者.ログインID());
    }

    @Override
    public void 再開する(製品コード コード) {
        mapper.再開する(コード, 操作者.ログインID());
    }

    @Override
    public 標準工程 標準工程(製品コード コード) {
        return new 標準工程(mapper.標準工程(コード).stream().map(工程コード::new).toList());
    }

    private static 製品 製品にする(製品の行 行) {
        return new 製品(new 製品コード(行.品目コード()), new 製品の内容(
                new 製品名(行.品名()),
                製品区分.valueOf(行.製品区分()),
                new 材質(行.材質()),
                new 価格帯(Objects.requireNonNullElse(行.価格帯(), ""))),
                new 製品の状態(行.停止中(), 行.版()));
    }
}
