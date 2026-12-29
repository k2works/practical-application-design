package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.application.資材の照会;
import com.example.productionmanagement.material.application.資材所要の照会;
import com.example.productionmanagement.material.domain.所要一覧;
import com.example.productionmanagement.material.domain.発注残一覧;
import com.example.productionmanagement.material.domain.在庫一覧;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 資材の所要と不足の画面（US-44）。 */
@Controller
public class 資材所要画面 {

    private final 資材の照会 資材の照会;
    private final 資材所要の照会 照会;

    public 資材所要画面(資材の照会 資材の照会, 資材所要の照会 照会) {
        this.資材の照会 = 資材の照会;
        this.照会 = 照会;
    }

    /** 所要がある資材だけを出す。 */
    @GetMapping("/materials/requirements")
    ModelAndView 表示する() {
        所要一覧 所要 = 照会.所要();
        在庫一覧 在庫 = 照会.在庫();
        発注残一覧 残 = 照会.発注残();
        return new ModelAndView("material/requirements").addObject("materials", 資材の照会.すべての資材().値().stream()
                .map(資材 -> {
                    BigDecimal 数 = 在庫.数(資材.コード());
                    return 所要の表示.作る(資材, new 所要の表示.数の組(数, 残.合計(資材.コード())),
                            所要.過不足(資材.コード(), 数, 残).値());
                })
                .filter(一つ -> !一つ.weeks().isEmpty())
                .toList());
    }
}
