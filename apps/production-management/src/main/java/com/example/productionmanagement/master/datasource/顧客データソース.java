package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.日数;
import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納品先の内容;
import com.example.productionmanagement.master.domain.納品先一覧;
import com.example.productionmanagement.master.domain.納期条件;
import com.example.productionmanagement.master.domain.納期条件区分;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.master.domain.顧客区分;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 顧客のデータソース。 */
@Repository
public class 顧客データソース implements 顧客リポジトリ {

    private static final String 顧客の採番コード = "CUSTOMER";

    private final 顧客Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 顧客データソース(顧客Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 顧客一覧 すべての顧客() {
        Map<String, List<納品先>> 納品先 = mapper.すべての納品先().stream()
                .collect(Collectors.groupingBy(納品先の行::取引先コード,
                        Collectors.mapping(顧客データソース::納品先にする, Collectors.toList())));
        return new 顧客一覧(mapper.すべての顧客().stream()
                .map(行 -> 顧客にする(行, 納品先.getOrDefault(行.取引先コード(), List.of())))
                .toList());
    }

    @Override
    public 顧客コード 顧客コードを採番する() {
        return new 顧客コード(発番.発番する(顧客の採番コード));
    }

    /** 顧客マスタは納品先を参照するので、納品先の後に登録する。 */
    @Override
    public void 登録する(顧客 顧客) {
        mapper.取引先を登録する(顧客, 操作者.ログインID());
        顧客.納品先().値().forEach(納品先 -> 納品先を足す(顧客.コード(), 納品先));
        mapper.顧客を登録する(顧客, 操作者.ログインID());
    }

    @Override
    public boolean 内容を変える(顧客コード コード, 顧客の内容 内容, int 既定の番号, int 開いたときの版) {
        if (mapper.名称を変える(コード, 内容.名称(), 開いたときの版, 操作者.ログインID()) == 0) {
            return false;
        }
        mapper.発注条件を変える(コード, 内容, 既定の番号, 操作者.ログインID());
        return true;
    }

    @Override
    public boolean 版を進める(顧客コード コード, int 開いたときの版) {
        return mapper.版を進める(コード, 開いたときの版, 操作者.ログインID()) == 1;
    }

    @Override
    public void 納品先を足す(顧客コード コード, 納品先 納品先) {
        mapper.納品先を足す(コード, 納品先, 操作者.ログインID());
    }

    @Override
    public void 納品先を変える(顧客コード コード, 納品先 納品先) {
        mapper.納品先を変える(コード, 納品先, 操作者.ログインID());
    }

    private static 納品先 納品先にする(納品先の行 行) {
        return new 納品先(行.納品先番号(), new 納品先の内容(行.納品先名(), 日数にする(行.納品リードタイム日数())));
    }

    private static 顧客 顧客にする(顧客の行 行, List<納品先> 納品先) {
        顧客の内容 内容 = new 顧客の内容(行.取引先名(), 顧客区分.valueOf(行.顧客区分()), 発注方式.valueOf(行.発注方式()),
                new 納期条件(納期条件区分.valueOf(行.納期条件区分()), 日数にする(行.納期日数())));
        return new 顧客(new 顧客コード(行.取引先コード()), 内容, new 納品先一覧(納品先),
                Objects.requireNonNullElse(行.既定納品先番号(), 0), 行.版());
    }

    private static 日数 日数にする(Integer 値) {
        return 値 == null ? null : new 日数(値);
    }
}
