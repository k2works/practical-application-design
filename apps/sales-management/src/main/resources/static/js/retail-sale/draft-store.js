// @ts-check
/** 入力中の販売（下書き）の保持。画面と通信を知らない。金額は持たない。 */

const 保存の鍵 = 'retail-sale-draft';
const 形式の版 = 1;

/** @typedef {{ productCode: string, name: string, quantity: number }} 明細 */
/** @typedef {{ version: number, 利用者: string, 営業日: string, requestId: string, lines: 明細[] }} 下書き */

export class 下書きの保持 {
  /**
   * @param {{ storage: Pick<Storage, 'getItem' | 'setItem' | 'removeItem'>, 利用者: string, 営業日: string,
   *   新しいID?: () => string }} 依存
   */
  constructor({ storage, 利用者, 営業日, 新しいID = () => crypto.randomUUID() }) {
    this.storage = storage;
    this.利用者 = 利用者;
    this.営業日 = 営業日;
    this.新しいID = 新しいID;
    this.下書き = this.#復元する() ?? this.#空の下書き();
  }

  /** @param {明細} 行 */
  明細を加える(行) {
    this.#変える([...this.下書き.lines, 行]);
  }

  /** @param {number} 位置 */
  明細を削除する(位置) {
    this.#変える(this.下書き.lines.filter((_, 番) => 番 !== 位置));
  }

  破棄する() {
    this.下書き = this.#空の下書き();
    this.storage.removeItem(保存の鍵);
  }

  /** 評価と確定で送る内容。 */
  要求() {
    return {
      requestId: this.下書き.requestId,
      lines: this.下書き.lines.map(({ productCode, quantity }) => ({ productCode, quantity })),
    };
  }

  /** 内容が変わったら、確定要求 ID も新しくする。 @param {明細[]} lines */
  #変える(lines) {
    this.下書き = { ...this.下書き, requestId: this.新しいID(), lines };
    this.storage.setItem(保存の鍵, JSON.stringify(this.下書き));
  }

  /** @returns {下書き} */
  #空の下書き() {
    return { version: 形式の版, 利用者: this.利用者, 営業日: this.営業日, requestId: this.新しいID(), lines: [] };
  }

  /** @returns {下書き | null} */
  #復元する() {
    try {
      const 保存 = JSON.parse(this.storage.getItem(保存の鍵) ?? 'null');
      const 使える = 保存?.version === 形式の版 && 保存.利用者 === this.利用者
        && 保存.営業日 === this.営業日 && Array.isArray(保存.lines);
      return 使える ? 保存 : null;
    } catch {
      return null;
    }
  }
}
