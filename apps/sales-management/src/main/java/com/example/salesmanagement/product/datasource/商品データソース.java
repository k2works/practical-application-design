package com.example.salesmanagement.product.datasource;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 商品のデータソース。
 */
@Repository
public class 商品データソース implements 商品リポジトリ {

    private final 商品Mapper mapper;
    private final 操作者の提供 操作者;

    private final 採番 発番;
    private final Clock 時計;

    public 商品データソース(商品Mapper mapper, 操作者の提供 操作者, 採番 発番, Clock 時計) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.発番 = 発番;
        this.時計 = 時計;
    }

    @Override
    public 商品コード 商品コードを採番する() {
        return new 商品コード(発番.発番する("PRODUCT", LocalDate.now(時計)));
    }

    @Override
    public void 登録する(商品 商品) {
        for (販路別販売条件 条件 : 商品.販売条件().条件()) {
            商品の行 行 = 行にする(商品, 条件);
            商品区分 区分 = 商品.内容().扱い().区分();
            mapper.商品を登録する(行, 区分.会計区分(), 区分.在庫を管理する(), 操作者.ログインID());
            mapper.単価を登録する(行, 操作者.ログインID());
        }
    }

    @Override
    public Optional<商品> 商品コードで探す(商品コード 商品コード) {
        return mapper.商品コードで探す(商品コード.値()).stream().map(商品データソース::商品にする).findFirst();
    }

    @Override
    public 商品の一覧 店頭で販売できる商品を探す(String 名称の一部, LocalDate 指定日) {
        String 条件 = 名称の一部.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        List<商品> 商品 = mapper.販売できる商品を探す(条件, 指定日).stream().map(商品データソース::商品にする).toList();
        return new 商品の一覧(商品);
    }

    private static 商品の行 行にする(商品 商品, 販路別販売条件 条件) {
        商品の内容 内容 = 商品.内容();
        return new 商品の行(
                商品.商品コード().値(),
                内容.名称().名称(),
                内容.名称().読み(),
                内容.扱い().区分().分類コード(),
                内容.扱い().販売単位().name(),
                内容.扱い().温度帯().name(),
                内容.税().税区分().name(),
                内容.税().税率区分().name(),
                内容.税().丸め方().name(),
                条件.単価().金額().円(),
                条件.適用開始日(),
                内容.規格と原価().規格(),
                Optional.ofNullable(内容.規格と原価().原価()).map(金額::円).orElse(null));
    }

    private static 商品 商品にする(商品の行 行) {
        商品区分 区分 = Arrays.stream(商品区分.values())
                .filter(候補 -> 候補.分類コード().equals(行.商品分類コード()))
                .findFirst()
                .orElseThrow();
        商品の内容 内容 = new 商品の内容(
                new 商品名(行.商品名(), 行.商品名カナ()),
                new 取扱区分(区分, 販売単位.valueOf(行.販売単位()), 温度帯.valueOf(行.温度帯())),
                new 税の扱い(税区分.valueOf(行.税区分()), 税率区分.valueOf(行.税率区分()), 円未満の丸め方.valueOf(行.円未満丸め())),
                new 規格と原価(行.規格(), Optional.ofNullable(行.標準原価()).map(金額::new).orElse(null)));
        販路別販売条件 条件 = new 販路別販売条件(販路.直営小売, new 単価(new 金額(行.販売単価())), 行.適用開始日());
        return new 商品(new 商品コード(行.商品コード()), 内容, new 販売条件の履歴(条件));
    }
}
