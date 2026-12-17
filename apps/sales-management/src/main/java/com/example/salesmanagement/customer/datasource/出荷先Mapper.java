package com.example.salesmanagement.customer.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 出荷先マスタの SQL。 */
@Mapper
public interface 出荷先Mapper {

    List<出荷先の行> 顧客の送付先(@Param("顧客") String 顧客);

    int 足す(@Param("顧客") String 顧客, @Param("行") 出荷先の行 行, @Param("操作者") String 操作者,
            @Param("上限") int 上限);

    int 直す(@Param("顧客") String 顧客, @Param("行") 出荷先の行 行, @Param("操作者") String 操作者);

    int 戻す(@Param("顧客") String 顧客, @Param("番号") int 番号, @Param("操作者") String 操作者,
            @Param("上限") int 上限);

    int 無効にする(@Param("顧客") String 顧客, @Param("番号") int 番号, @Param("操作者") String 操作者);
}
