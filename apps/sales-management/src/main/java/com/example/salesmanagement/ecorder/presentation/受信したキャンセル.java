package com.example.salesmanagement.ecorder.presentation;

/** EC から受け取るキャンセルの形。注文番号だけ。 */
record 受信したキャンセル(String orderNumber) {
}
