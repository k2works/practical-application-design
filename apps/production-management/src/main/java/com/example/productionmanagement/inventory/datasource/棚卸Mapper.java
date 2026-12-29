package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫の調整;
import com.example.productionmanagement.inventory.domain.棚卸;
import com.example.productionmanagement.inventory.domain.棚卸明細;
import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface 棚卸Mapper {

    void 棚卸を登録する(@Param("番号") String 番号, @Param("棚卸日") LocalDate 棚卸日, @Param("操作者") String 操作者);

    void 明細を写す(@Param("番号") String 番号, @Param("操作者") String 操作者);

    List<棚卸の行> 棚卸(@Param("番号") String 番号);

    List<棚卸の行> すべての棚卸();

    List<棚卸明細の行> 明細(@Param("番号") String 番号);

    int 棚卸を更新する(@Param("棚卸") 棚卸 棚卸, @Param("操作者") String 操作者);

    void 明細を更新する(@Param("番号") String 番号, @Param("明細") 棚卸明細 明細, @Param("操作者") String 操作者);

    List<Integer> 製品の在庫を押さえる(@Param("製品") 製品コード 製品);

    List<調整する在庫の行> 製品の在庫(@Param("製品") 製品コード 製品);

    void 調整を登録する(@Param("記録") 調整の記録 記録, @Param("明細") 棚卸明細 明細, @Param("操作者") String 操作者);

    void 調整を受払に記録する(@Param("調整番号") String 調整番号, @Param("調整") 在庫の調整 調整,
            @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    int 引当済数(@Param("製品") 製品コード 製品);

    int 在庫数(@Param("製品") 製品コード 製品);

    int 出荷の指示中の数(@Param("製品") 製品コード 製品);
}
