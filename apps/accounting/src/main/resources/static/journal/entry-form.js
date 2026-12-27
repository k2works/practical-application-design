// 入力した値の読み取りと足し算。確定できるかの判断はサーバーが行い、ここでは行わない（ADR-007）。

/** 全角の数字と桁区切りも読めるように、半角の数字だけの文字にそろえる。 */
const normalize = (text) => text.normalize('NFKC').replace(/[,\s]/g, '');

/** 円単位の整数だけを読む。合計にも送信にも同じ読み方を使い、画面とサーバーの額を食い違わせない。 */
const yen = (text) => {
  const value = normalize(text);
  return /^-?\d+$/.test(value) ? BigInt(value) : null;
};

/** サーバーに送る額。読めない入力は null にし、理由はサーバーが返す。 */
export const amountToSend = (text) => {
  const value = yen(text);
  return value === null ? null : Number(value);
};

export const isBlank = (line) => !line.side && !line.accountCode && !line.amount.trim() && !line.taxCode
  && !line.partnerCode && !line.productCode;

export const totals = (lines) => {
  const sum = (side) => lines
    .filter((line) => line.side === side)
    .reduce((total, line) => total + (yen(line.amount) ?? 0n), 0n);
  const debitTotal = sum('借方');
  const creditTotal = sum('貸方');
  return { debitTotal, creditTotal, difference: debitTotal - creditTotal };
};
