package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕入先。画面で選ぶための、コードと名称だけ。
 */
@ValueObject
public record 仕入先(String コード, String 名称) {
}
