package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.企画の商品登録の窓口;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.値付け;
import java.util.Arrays;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 商品企画へ、商品の登録を答える。共有の窓口を、商品のコンテキストで満たす。登録は、既存の商品登録と同じ規則で行う。 */
@Component
public class 企画からの商品登録 implements 企画の商品登録の窓口 {

    private final 商品の登録 登録;
    private final 商品リポジトリ 商品一覧;

    public 企画からの商品登録(商品の登録 登録, 商品リポジトリ 商品一覧) {
        this.登録 = 登録;
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean ギフトセットである(商品コード 商品) {
        return 商品一覧.今の構成を探す(商品).isPresent();
    }

    @Override
    @Transactional
    public 商品コード 登録する(String 名称, 取扱の指定 取扱, 課税の指定 課税, 値付け 値付け) {
        商品の内容 内容 = new 商品の内容(
                new 商品名(名称, 名称),
                new 取扱区分(選ぶ(商品区分.class, 取扱.商品区分名(), "商品区分"), 取扱.単位(),
                        選ぶ(温度帯.class, 取扱.温度帯名(), "温度帯")),
                new 税の扱い(課税.区分(), 課税.税率(), 課税.丸め方()),
                new 規格と原価(null, 値付け.標準原価()));
        return 登録.登録する(内容, new 単価(値付け.店頭の単価())).商品コード();
    }

    private static <E extends Enum<E>> E 選ぶ(Class<E> 型, String 名前, String 項目) {
        return Arrays.stream(型.getEnumConstants()).filter(候補 -> 候補.name().equals(名前)).findFirst()
                .orElseThrow(() -> new 業務ルール違反(項目 + "を選んでください"));
    }
}
