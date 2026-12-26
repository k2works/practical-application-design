package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** どの在庫から、どの受注明細に、いくつ割り当てるか。 */
@ValueObject
public record 引当の割り当て(在庫の鍵 鍵, 引当先 先, int 数) {
}
