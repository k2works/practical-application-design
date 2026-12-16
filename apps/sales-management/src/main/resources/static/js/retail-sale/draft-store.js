// @ts-check
/** 入力中の販売（下書き）の保持。画面と通信を知らない。金額は持たない。 */

const 保存の鍵 = 'retail-sale-draft';
const 形式の版 = 1;

/** @typedef {{ productCode: string, name: string, quantity: number, unit?: string }} 明細 */
/** 端末には顧客番号だけを持つ。氏名・電話番号は残さない（共用タブレット。NFR-S-13）。 @typedef {{ number: string }} 顧客 */
/** @typedef {{ version: number, 利用者: string, 営業日: string, requestId: string, lines: 明細[],
 *   customer?: 顧客 | null, paymentMethod?: string | null, 状態: '未送信' | '確認中' }} 下書き */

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

  /** 確定を送ったが、記録できたか分からない。内容を変えられない。 */
  get 確認中() {
    return this.下書き.状態 === '確認中';
  }

  /** 送る前に確認中にして保存する。送信の途中で画面が閉じても、同じ ID で確かめられる。 */
  送信する() {
    this.#保存する({ ...this.下書き, 状態: '確認中' });
  }

  /** サーバーが記録していないと分かったとき。 */
  未送信に戻す() {
    this.#保存する({ ...this.下書き, 状態: '未送信' });
  }

  /** @param {明細} 行 */
  明細を加える(行) {
    this.#変える([...this.下書き.lines, 行]);
  }

  /** @param {number} 位置 */
  明細を削除する(位置) {
    this.#変える(this.下書き.lines.filter((_, 番) => 番 !== 位置));
  }

  /** 顧客を付ける。null で匿名に戻す。番号だけを保存する。内容が変わるので確定要求 ID も新しくする。 @param {顧客 | null} 顧客 */
  顧客を決める(顧客) {
    this.#付帯を変える({ customer: 顧客 ? { number: 顧客.number } : null });
  }

  /** 支払手段を選ぶ。null で未選択に戻す。 @param {string | null} 手段 */
  支払手段を決める(手段) {
    this.#付帯を変える({ paymentMethod: 手段 });
  }

  破棄する() {
    this.下書き = this.#空の下書き();
    this.storage.removeItem(保存の鍵);
  }

  /** 評価と確定で送る内容。顧客と支払手段は、選んだときだけ含める。 */
  要求() {
    const { customer, paymentMethod } = this.下書き;
    return {
      requestId: this.下書き.requestId,
      lines: this.下書き.lines.map(({ productCode, quantity }) => ({ productCode, quantity })),
      ...(customer ? { customerNumber: customer.number } : {}),
      ...(paymentMethod ? { paymentMethod } : {}),
    };
  }

  /** @param {{ customer?: 顧客 | null, paymentMethod?: string | null }} 変更 */
  #付帯を変える(変更) {
    if (this.確認中) return;
    this.#保存する({ ...this.下書き, ...変更, requestId: this.新しいID() });
  }

  /** 内容が変わったら、確定要求 ID も新しくする。 @param {明細[]} lines */
  #変える(lines) {
    if (this.確認中) return;
    this.#保存する({ ...this.下書き, requestId: this.新しいID(), lines });
  }

  /** @param {下書き} 下書き */
  #保存する(下書き) {
    this.下書き = 下書き;
    this.storage.setItem(保存の鍵, JSON.stringify(下書き));
  }

  /** @returns {下書き} */
  #空の下書き() {
    return {
      version: 形式の版,
      利用者: this.利用者,
      営業日: this.営業日,
      requestId: this.新しいID(),
      lines: [],
      状態: '未送信',
    };
  }

  /** 古い形式で氏名つきに保存された顧客から、氏名を取り除いて保存し直す。 @param {下書き} 保存 */
  #氏名を取り除く(保存) {
    if (!保存.customer || Object.keys(保存.customer).every((キー) => キー === 'number')) return 保存;
    const 取り除いた = { ...保存, customer: { number: 保存.customer.number } };
    this.storage.setItem(保存の鍵, JSON.stringify(取り除いた));
    return 取り除いた;
  }

  /** @returns {下書き | null} */
  #復元する() {
    try {
      const 保存 = JSON.parse(this.storage.getItem(保存の鍵) ?? 'null');
      // 確認中の下書きは、結果が分かるまで、担当や営業日が変わっても残す。
      const 同じ担当と日 = 保存?.利用者 === this.利用者 && 保存?.営業日 === this.営業日;
      const 使える = 保存?.version === 形式の版 && Array.isArray(保存.lines)
        && (同じ担当と日 || 保存.状態 === '確認中');
      return 使える ? this.#氏名を取り除く(保存) : null;
    } catch {
      return null;
    }
  }
}
