package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.割り当て済みの数;
import com.example.productionmanagement.master.domain.取引のある製品;
import com.example.productionmanagement.master.domain.受注した製品の照会;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.domain.似た受注明細;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注残;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.sales.domain.明細の内容一覧;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 受注のデータソース。 */
@Repository
public class 受注データソース implements 受注リポジトリ, 受注した製品の照会 {

    private static final String 受注の採番コード = "ORDER";

    private final 受注Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 受注データソース(受注Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 受注番号 受注番号を採番する(LocalDate 受注日) {
        return new 受注番号(発番.発番する(受注の採番コード, 受注日));
    }

    @Override
    public void 登録する(受注 受注) {
        String 登録者 = 操作者.ログインID();
        mapper.受注を登録する(受注, 登録者);
        受注.明細().値().forEach(明細 -> mapper.明細を登録する(受注, 明細, 登録者));
    }

    @Override
    public 似た受注明細 似た受注明細(顧客コード 顧客コード, 明細の内容一覧 明細) {
        return new 似た受注明細(
                mapper.似た受注明細(顧客コード, 明細.値()).stream().map(受注データソース::明細にする).toList());
    }

    @Override
    public 受注残 受注残() {
        return new 受注残(mapper.受注残().stream().map(受注データソース::明細にする).toList());
    }

    @Override
    public Optional<受注明細> 押さえて読む(受注明細番号 番号) {
        mapper.行を押さえる(番号);
        return Optional.ofNullable(mapper.押さえて読む(番号)).map(受注データソース::明細にする);
    }

    @Override
    public void 状態を保存する(受注明細 明細) {
        mapper.状態を保存する(明細, 操作者.ログインID());
    }

    @Override
    public 割り当て済みの数 割り当て済みの数(受注明細番号 番号) {
        return mapper.割り当て済みの数(番号);
    }

    @Override
    public void 変更を保存する(受注明細 明細) {
        mapper.変更を保存する(明細, 操作者.ログインID());
    }

    private static 受注明細 明細にする(受注明細の行 行) {
        return new 受注明細(new 受注明細番号(new 受注番号(行.受注番号()), 行.受注行番号()), new 製品コード(行.品目コード()),
                new 受注数量(行.受注数量()), 行.納期(), 行.納品先番号(), 受注明細状態.valueOf(行.ステータス()), 行.出荷済数());
    }

    @Override
    public 取引のある製品 受注した製品(顧客コード 顧客) {
        return new 取引のある製品(mapper.受注した製品(顧客.値()).stream().map(製品コード::new).toList());
    }
}
