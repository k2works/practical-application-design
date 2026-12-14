// @ts-check
/** 評価の応答の金額を、下書きの行に対応づける。計算はしない。 */

/**
 * 販売できない行は応答の明細に含まれないため、行の位置ではなく、商品と個数で対応づける。
 * 同じ商品で同じ個数の行は、同じ金額になる。
 * @param {{ productCode: string, quantity: number }[]} 下書きの行
 * @param {{ productCode: string, quantity: number, amount: number }[]} 評価の行
 * @returns {(number | null)[]} 下書きの行の順。販売できない行は null
 */
export function 行の金額(下書きの行, 評価の行) {
  return 下書きの行.map((行) =>
    評価の行.find((評価) => 評価.productCode === 行.productCode && 評価.quantity === 行.quantity)?.amount ?? null);
}
