package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

/** EC 顧客。氏名・メール・電話は個人情報なので、文字列表現に出さない。 */
class EC顧客Test {

    @Test
    void 文字列表現に_氏名_メール_電話を出さない() {
        EC顧客 顧客 = EC顧客.作る("山田 太郎", "taro@example.com", "090-1234-5678", true);

        String 表現 = 顧客.toString();

        assertThat(表現).doesNotContain("山田").doesNotContain("taro").doesNotContain("example")
                .doesNotContain("090").doesNotContain("5678");
    }

    @Test
    void 電話は_ハイフンを取り除いて持ち_無くてもよい() {
        assertThat(EC顧客.作る("山田 太郎", "taro@example.com", "090-1234-5678", false).電話番号())
                .hasValueSatisfying(番号 -> assertThat(番号.値()).isEqualTo("09012345678"));
        assertThat(EC顧客.作る("山田 太郎", "taro@example.com", " ", false).電話番号()).isEmpty();
    }

    @Test
    void 氏名とメールが要り_メールの形を検査する() {
        assertThatThrownBy(() -> EC顧客.作る("", "taro@example.com", null, false))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("氏名がありません");
        assertThatThrownBy(() -> EC顧客.作る("山田 太郎", "taro-at-example", null, false))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("メールアドレスの形");
        assertThatThrownBy(() -> EC顧客.作る("山田 太郎", "taro@example.com", "12-34", false))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("電話番号は 10 桁か 11 桁");
    }
}
