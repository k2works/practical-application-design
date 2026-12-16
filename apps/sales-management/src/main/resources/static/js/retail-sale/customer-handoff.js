// @ts-check
/** 顧客の画面から店頭販売の画面へ、選んだ顧客を 1 回だけ渡す。画面を知らない。 */

const 鍵 = 'retail-sale-customer';

export const 顧客の受け渡し = {
  /** @param {Pick<Storage, 'setItem'>} storage @param {{ number: string }} 顧客 */
  渡す(storage, 顧客) {
    // 氏名は渡さない。端末には顧客番号だけを持つ（NFR-S-13）。
    storage.setItem(鍵, JSON.stringify({ number: 顧客.number }));
  },

  /** 受け取ったら消す。無いか壊れていれば null。 @param {Pick<Storage, 'getItem' | 'removeItem'>} storage */
  受け取る(storage) {
    const 値 = storage.getItem(鍵);
    storage.removeItem(鍵);
    try {
      const 顧客 = JSON.parse(値 ?? 'null');
      return typeof 顧客?.number === 'string' && 顧客.number ? { number: 顧客.number } : null;
    } catch {
      return null;
    }
  },
};
