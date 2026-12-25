// 入力した値の読み取りと足し算。確定できるかの判断はサーバーが行い、ここでは行わない（ADR-007）。

/** 全角の数字と桁区切りも読めるように、半角の数字だけの文字にそろえる。 */
const normalize = (text) => text.normalize('NFKC').replace(/[,\s]/g, '');

/** 合計に足す額。整数として読めない入力は、合計に入れない。 */
const yen = (text) => {
  const value = normalize(text);
  return /^-?\d+$/.test(value) ? BigInt(value) : 0n;
};

/** サーバーに送る額。数として読めない入力は null にし、理由はサーバーが返す。 */
export const amountToSend = (text) => {
  const value = normalize(text);
  return /^-?\d+(\.\d+)?$/.test(value) ? Number(value) : null;
};

export const isBlank = (line) => !line.side && !line.accountCode && !line.amount.trim() && !line.taxCode;

export const totals = (lines) => {
  const sum = (side) => lines
    .filter((line) => line.side === side)
    .reduce((total, line) => total + yen(line.amount), 0n);
  const debitTotal = sum('借方');
  const creditTotal = sum('貸方');
  return { debitTotal, creditTotal, difference: debitTotal - creditTotal };
};
