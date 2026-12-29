package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 注文の出荷の記録の SQL。 */
@Mapper
public interface EC出荷Mapper {

    void 追記する(@Param("行") EC出荷の追記 行);

    EC出荷の行 探す(@Param("番号") String 番号);

    /** 番号が空でないときだけ呼ぶ（IN の括弧が空になる）。 */
    List<EC注文別の出荷の行> まとめて探す(@Param("番号") List<String> 番号);
}
