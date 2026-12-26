package com.example.salesmanagement.customer.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 顧客の SQL。 */
@Mapper
public interface 顧客Mapper {

    List<仕入先の行> 仕入先を探す();

    void 取引先を登録する(@Param("行") 顧客の行 行, @Param("操作者") String 操作者);

    void 案内可否を変える(@Param("顧客番号") String 顧客番号, @Param("案内可否") boolean 可, @Param("操作者") String 操作者);

    void 顧客を登録する(@Param("行") 顧客の行 行, @Param("操作者") String 操作者);

    List<顧客の行> 顧客番号で探す(@Param("顧客番号") String 顧客番号);

    List<String> 読みを探す(@Param("顧客番号") String 顧客番号);

    List<顧客の行> 探す(@Param("種類") String 種類, @Param("値") String 値);

    List<顧客の行> 案内可の顧客を探す(@Param("顧客番号") List<String> 顧客番号);

    List<顧客の行> 同じ識別を探す(@Param("電話番号") String 電話番号, @Param("会員番号") String 会員番号);
}
