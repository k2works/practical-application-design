package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 名寄せの SQL。EC 顧客名寄せデータと、メールを読む EC 顧客データだけを書く。 */
@Mapper
public interface 名寄せMapper {

    List<名寄せ記録の行> 履歴を探す(@Param("番号") String 番号);

    void 追記する(@Param("番号") String 番号, @Param("顧客") String 顧客, @Param("種類") String 種類,
            @Param("操作者") String 操作者);

    List<String> メールが一致する統合済みの顧客(@Param("メール") String メール);
}
