package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.stock.application.在庫の商品名;
import java.util.Map;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 在庫の画面（棚卸、在庫照会、期限の通知）に、商品コードと商品名の対応を渡す。画面は、コードの横に名前を出す。 */
@ControllerAdvice(assignableTypes = {棚卸画面.class, 在庫照会画面.class, 期限通知画面.class})
public class 在庫の画面の商品名 {

    private final 在庫の商品名 商品名;

    public 在庫の画面の商品名(在庫の商品名 商品名) {
        this.商品名 = 商品名;
    }

    @ModelAttribute("names")
    public Map<String, String> names() {
        return 商品名.名前の表();
    }
}
