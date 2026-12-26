package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.検査時引当;
import com.example.productionmanagement.inventory.domain.製品出庫;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 製品在庫のマッパー。 */
@Mapper
public interface 製品在庫Mapper {

    void なければ作る(@Param("鍵") 在庫の鍵 鍵, @Param("開始日") LocalDate 開始日, @Param("操作者") String 操作者);

    int 押さえる(@Param("鍵") 在庫の鍵 鍵);

    在庫の数 数を読む(@Param("在庫ID") int 在庫ID);

    void 入庫を記録する(@Param("入庫") 検査入庫 入庫, @Param("操作者") String 操作者);

    void 引当を登録する(@Param("引当") 検査時引当 引当, @Param("操作者") String 操作者);

    void 引当を受払に記録する(@Param("引当") 検査時引当 引当, @Param("操作者") String 操作者);

    void 出庫を記録する(@Param("出庫") 製品出庫 出庫, @Param("操作者") String 操作者);

    int 引当数(@Param("先") 引当先 先);

    List<引当の残りの行> 引当の内訳(@Param("先") 引当先 先);

    List<引当数の行> 受注明細ごとの引当数();

    List<製品別在庫の行> 製品別の在庫();
}
