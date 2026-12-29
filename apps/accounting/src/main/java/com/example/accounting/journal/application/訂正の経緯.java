package com.example.accounting.journal.application;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * 訂正の経緯。
 * この仕訳を作った訂正と、この仕訳が受けた訂正。黒伝を訂正すると、両方がある。
 */
public record 訂正の経緯(Optional<訂正の説明> 作った訂正, Optional<訂正の説明> 受けた訂正, boolean 訂正の対象外) {

    public Stream<訂正の説明> 古い順() {
        return Stream.concat(作った訂正.stream(), 受けた訂正.stream());
    }

    /** 確定した仕訳について聞く。赤伝、期首残高、訂正済の仕訳は訂正できない。 */
    public boolean 訂正できる() {
        return !訂正の対象外 && 受けた訂正.isEmpty();
    }
}
