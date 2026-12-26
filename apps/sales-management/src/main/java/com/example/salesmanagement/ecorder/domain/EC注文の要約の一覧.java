package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の要約の集まり（保留を先頭に、新しい順）。 */
@ValueObject
public record EC注文の要約の一覧(List<EC注文の要約> 並び) {

    public EC注文の要約の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC注文の要約> 要約() {
        return 並び.stream();
    }

    /** その状態の注文だけを、元の並びのまま残す。 */
    public EC注文の要約の一覧 絞る(EC注文の状態 状態) {
        return new EC注文の要約の一覧(並び.stream().filter(要約 -> 要約.状態() == 状態).toList());
    }

    /** 統合待ち。まだ顧客を結んでいない、保留・キャンセルでない注文（引当済・出荷済でも、結べていなければ出す）。 */
    public EC注文の要約の一覧 統合待ち() {
        return new EC注文の要約の一覧(並び.stream().filter(要約 -> !要約.顧客を結んだ() && 要約.顧客を結べる()).toList());
    }

    /** 統合済み。顧客を結んだ、キャンセル前の注文。引当・出荷の状態は問わない。 */
    public EC注文の要約の一覧 統合済み() {
        return new EC注文の要約の一覧(並び.stream().filter(要約 -> 要約.顧客を結んだ() && 要約.状態() != EC注文の状態.キャンセル).toList());
    }

    /** 引当の対象。顧客を結んだ、取込済か引当待ちの注文（結んでいない注文は、顧客統合へ回す）。 */
    public EC注文の要約の一覧 引当の対象() {
        return new EC注文の要約の一覧(並び.stream()
                .filter(要約 -> 要約.顧客を結んだ() && (要約.状態() == EC注文の状態.取込済 || 要約.状態() == EC注文の状態.引当待ち))
                .toList());
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
