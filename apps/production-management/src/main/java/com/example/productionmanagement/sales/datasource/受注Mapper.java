package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.割り当て済みの数;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.明細の内容;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 受注のマッパー。 */
@Mapper
public interface 受注Mapper {

    void 受注を登録する(@Param("受注") 受注 受注, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("受注") 受注 受注, @Param("明細") 受注明細 明細, @Param("操作者") String 操作者);

    List<受注明細の行> 似た受注明細(@Param("顧客") 顧客コード 顧客, @Param("明細") List<明細の内容> 明細);

    List<受注明細の行> 受注残();

    Long 行を押さえる(@Param("番号") 受注明細番号 番号);

    受注明細の行 押さえて読む(@Param("番号") 受注明細番号 番号);

    割り当て済みの数 割り当て済みの数(@Param("番号") 受注明細番号 番号);

    void 変更を保存する(@Param("明細") 受注明細 明細, @Param("操作者") String 操作者);

    void 状態を保存する(@Param("明細") 受注明細 明細, @Param("操作者") String 操作者);

    List<String> 受注した製品(@Param("顧客") String 顧客);
}
