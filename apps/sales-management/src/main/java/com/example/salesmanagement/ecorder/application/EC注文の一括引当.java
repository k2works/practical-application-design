package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.在庫不足;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.stereotype.Service;

/**
 * 複数の EC 注文を、1 件ずつ別の取引で引き当てる。1 件が断られても、ほかの注文には響かない。
 * 結果は、注文ごとに、引当済・引当待ち・対象外（理由つき）。
 * 断りは 3 つに分ける。足りると見たあとの同時の引当で在庫が足りなくなった注文は、対象外でなく引当待ち。
 * 同時の操作との衝突（鍵の待ち・デッドロック）は、その注文だけ「もう一度」と返し、ほかの注文は続ける。
 * それ以外の例外（不具合・接続の障害）は、隠さずそのまま上げる。
 */
@Service
public class EC注文の一括引当 {

    private final EC注文の引当 引当;

    public EC注文の一括引当(EC注文の引当 引当) {
        this.引当 = 引当;
    }

    public 一括引当の結果 引き当てる(List<EC注文番号> 番号) {
        return new 一括引当の結果(番号.stream().map(this::一件).toList());
    }

    private 引当の行結果 一件(EC注文番号 番号) {
        try {
            return new 引当の行結果(番号, 引当.引き当てる(番号).name());
        } catch (在庫不足 不足) {
            return 引当待ちにする(番号);
        } catch (業務ルール違反 断り) {
            return new 引当の行結果(番号, "対象外：" + 断り.getMessage());
        } catch (ConcurrencyFailureException 衝突) {
            return 重なった(番号);
        }
    }

    /** 足りると見たあとで足りなくなった注文。引当待ちにする側でも、同時の操作と重なることがあるので、その注文だけ「もう一度」にする。 */
    private 引当の行結果 引当待ちにする(EC注文番号 番号) {
        try {
            return new 引当の行結果(番号, 引当.引当待ちにする(番号).name());
        } catch (ConcurrencyFailureException 衝突) {
            return 重なった(番号);
        }
    }

    private 引当の行結果 重なった(EC注文番号 番号) {
        return new 引当の行結果(番号, "対象外：ほかの操作と重なりました。もう一度お試しください");
    }
}
