// 仕訳入力の画面。行の追加と削除、合計の表示、保存と確定の結果の表示を行う。
import { amountToSend, isBlank, totals } from './entry-form.js';
import { askEntryDate, confirmDraft, deleteDraft, saveDraft, updateDraft } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const inputs = byId('inputs');
const entryDate = byId('entryDate');
const lines = byId('lines');
const result = byId('result');
const buttons = Object.fromEntries(
  ['save', 'save-confirm', 'confirm', 'retry', 'next'].map((id) => [id, byId(id)]));

/** 下書きを直すときは、その番号と、画面を開いたときの版がある。 */
const { id: draftId, version } = byId('entry').dataset;
/** この入力の番号と、確定の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
const confirmRequestId = crypto.randomUUID();
/** 前に送った結果が分からない間は、もう一度送る処理が入る。内容を変えずに送り直す。 */
let resend = null;
/** 結果が分からないことが続いた回数。 */
let unknownCount = 0;
/** 保存したと分かったら true。画面を離れても、入力は失われない。 */
let saved = false;

const fieldOf = (row, name) => row.querySelector(`[data-field=${name}]`);
const readLine = (row) => Object.fromEntries(
  [...row.querySelectorAll('[data-field]')].map((field) => [field.dataset.field, field.value]));

const showTotals = ({ debitTotal, creditTotal, difference }) => {
  const absolute = difference < 0 ? -difference : difference;
  byId('debitTotal').textContent = debitTotal.toLocaleString('ja-JP');
  byId('creditTotal').textContent = creditTotal.toLocaleString('ja-JP');
  byId('difference').textContent = absolute.toLocaleString('ja-JP');
  const note = byId('difference-note');
  note.hidden = absolute.toString() === '0';
  note.textContent = `差額あり（${difference < 0 ? '貸方' : '借方'}が多い）`;
};
const refreshTotals = () => showTotals(totals([...lines.rows].map(readLine)));

const renumber = () => [...lines.rows].forEach((row, index) => {
  const name = `${index + 1} 行目`;
  row.querySelector('[data-number]').textContent = index + 1;
  row.querySelectorAll('[data-field]').forEach((field) => {
    field.setAttribute('aria-label', `${name}の${field.dataset.label}`);
  });
  row.querySelector('[data-remove]').setAttribute('aria-label', `${name}を削除`);
});

/** 科目に合わせて、製品の欄を開き、取引先が必須かを示す。判断はサーバーでも行う。 */
const applyAccount = (row) => {
  const account = fieldOf(row, 'accountCode').selectedOptions[0];
  const product = fieldOf(row, 'productCode');
  product.disabled = account?.dataset.product !== 'true';
  if (product.disabled) {
    product.value = '';
  }
  // 費用の行で製品を選ばなければ、製品別の損益では共通費になる。
  const expense = !product.disabled && account.dataset.revenue !== 'true';
  product.options[0].textContent = expense ? '指定しない（共通費）' : '指定しない';
  const partner = fieldOf(row, 'partnerCode');
  const required = account?.dataset.partner === 'true';
  partner.required = required;
  partner.options[0].textContent = required ? '選んでください' : '指定しない';
};

/** 製品に既定の税区分があれば、売上の行に入れる。利用者は選び直せる。 */
const applyProduct = (row) => {
  const tax = fieldOf(row, 'productCode').selectedOptions[0]?.dataset.tax;
  if (tax && fieldOf(row, 'accountCode').selectedOptions[0]?.dataset.revenue === 'true') {
    fieldOf(row, 'taxCode').value = tax;
  }
};

const addLine = () => {
  lines.append(byId('line-template').content.cloneNode(true));
  renumber();
  return lines.lastElementChild;
};

const removeLine = (row) => {
  const next = row.nextElementSibling ?? row.previousElementSibling;
  row.remove();
  const target = next ?? addLine();
  renumber();
  refreshTotals();
  fieldOf(target, 'side').focus();
};

/** 空の行を消してから送る。サーバーが示す行の番号と、画面の行の番号をそろえるため。 */
const removeBlankLines = () => {
  [...lines.rows].filter((row) => isBlank(readLine(row))).forEach((row) => row.remove());
  renumber();
};

const readDraft = () => ({
  requestId,
  version: Number(version ?? 0),
  entryDate: entryDate.value,
  type: '通常',
  description: byId('description').value,
  lines: [...lines.rows].map(readLine).map((line) => ({ ...line, amount: amountToSend(line.amount) })),
});

/** 画面を開いたときの入力。変えていなければ、離れるときに確かめない。 */
const snapshot = () => JSON.stringify([entryDate.value, byId('description').value.trim(),
  [...lines.rows].map(readLine).filter((line) => !isBlank(line))]);
let initialInput = '';

const hasUnsavedInput = () => !saved && snapshot() !== initialInput;

const clearError = () => {
  byId('entry-error')?.remove();
  document.querySelectorAll('[aria-invalid]').forEach((field) => {
    field.removeAttribute('aria-invalid');
    field.removeAttribute('aria-describedby');
  });
};

/** 理由を place の後ろに出し、直す欄があれば、そこへ移る。 */
const showError = (content, place, fields = []) => {
  const error = document.createElement('p');
  error.id = 'entry-error';
  error.className = 'error';
  error.setAttribute('role', 'alert');
  error.append(...content);
  place.after(error);
  fields.forEach((field) => {
    field.setAttribute('aria-invalid', 'true');
    field.setAttribute('aria-describedby', error.id);
  });
  fields[0]?.focus();
};

const showRejected = ({ code, detail, line }) => {
  const reason = [detail ?? '保存できませんでした。入力を確かめてください。'];
  if (code === 'ENTRY_DATE') {
    showError(reason, entryDate, [entryDate]);
  } else if (code === 'LINE') {
    const row = lines.rows[line - 1];
    showError(reason, fieldOf(row, 'side').closest('table'), [...row.querySelectorAll('[data-field]')]);
  } else {
    showError(reason, result);
  }
};

const loginMessage = () => {
  const link = document.createElement('a');
  link.href = '/login';
  link.target = '_blank';
  link.rel = 'noopener';
  link.textContent = '別のタブでログイン';
  return ['ログインの期限が切れました。入力は残っています。', link, 'してから、この画面でもう一度送ってください。'];
};

const paragraph = (text) => {
  const element = document.createElement('p');
  element.textContent = text;
  return element;
};

/** 今できる操作のボタンだけを出し、最初のボタンへ移る。 */
const offer = (...ids) => {
  Object.entries(buttons).forEach(([id, button]) => {
    button.hidden = !ids.includes(id);
    button.disabled = false;
  });
  buttons[ids[0]].focus();
};

/** 送っている間は、入力もボタンも止める。二度押しで 2 回送らないため。 */
const stopWhileSending = () => {
  clearError();
  inputs.disabled = true;
  Object.values(buttons).forEach((button) => { button.disabled = true; });
};

const askToResend = (action, target) => {
  resend = action;
  unknownCount += 1;
  const reason = `${target}できたか確認できません。入力は残っています。「もう一度送る」を押して確かめてください。同じ仕訳が 2 件になることはありません。`;
  if (unknownCount === 1) {
    offer('retry');
    showError([reason], result);
  } else {
    // 何度送っても直らない障害のとき、この画面から抜けられるようにする。
    offer('retry', 'next');
    showError([reason, '続くときは、システムの管理者に連絡してください。'], result);
  }
};

const showConfirmed = ({ id, journalNumber }, draftNumber = id) => {
  const number = document.createElement('p');
  number.innerHTML = '<label for="journalNumber">仕訳番号</label> <output id="journalNumber"></output>';
  number.querySelector('output').textContent = journalNumber;
  result.replaceChildren(
    paragraph(`仕訳 ${journalNumber} を確定しました。`), number, paragraph('確定した仕訳は、変更も削除もできません。'),
    copyLink(draftNumber));
  offer('next');
};

const link = (href, text) => {
  const element = document.createElement('a');
  element.href = href;
  element.textContent = text;
  return element;
};

const copyLink = (id) => link(`/journals/${id}/copy`, '複製して入力');

const showSaved = (draft) => {
  showTotals(draft);
  const next = paragraph('');
  next.append(link(`/journals/${draft.id}/edit`, 'この下書きを直す'), ' ', copyLink(draft.id));
  result.replaceChildren(paragraph('下書きを保存しました。まだ確定していないので、残高には入っていません。'), next);
  // Enter の押し続けで確定しないように、確定のボタンへは移らない。
  offer('next', 'confirm');
};

/** 確定できない理由を示し、確定のボタンと結び付ける。確定を求められていたら、警告として示す。 */
const showNotConfirmable = ({ reasons }, wantsConfirm) => {
  const reason = document.createElement('span');
  reason.id = 'confirm-reason';
  reason.textContent = reasons.join('');
  if (wantsConfirm) {
    showError(['確定していません。', reason], result);
  } else {
    const item = paragraph('');
    item.append(reason);
    result.append(item);
  }
  result.append(paragraph('「この下書きを直す」から、内容を直せます。'));
  buttons.confirm.disabled = true;
  buttons.confirm.setAttribute('aria-describedby', reason.id);
};

const confirm = async (id, savedVersion) => {
  stopWhileSending();
  const answer = await confirmDraft(id, savedVersion, confirmRequestId);
  if (answer.kind === 'done') {
    showConfirmed(answer.journal, id);
  } else if (answer.kind === 'unknown') {
    askToResend(() => confirm(id, savedVersion), '確定');
  } else if (answer.problem?.code === 'VERSION_CONFLICT') {
    offer('next');
    showError([answer.problem.detail, link(`/journals/${id}/edit`, '今の内容を読み込む')], result);
  } else {
    offer('confirm', 'next');
    showError(answer.kind === 'login'
      ? loginMessage()
      : [answer.problem.detail ?? '確定できませんでした。下書きは残っています。'], result);
  }
};

const afterSave = async (draft, wantsConfirm) => {
  if (draft.journalNumber) {
    showTotals(draft);
    showConfirmed(draft);
    return;
  }
  showSaved(draft);
  buttons.confirm.onclick = () => confirm(draft.id, draft.version);
  if (!draft.confirmable) {
    showNotConfirmable(draft, wantsConfirm);
  } else if (wantsConfirm) {
    await confirm(draft.id, draft.version);
  } else {
    result.append(paragraph('この仕訳は確定できる状態です。'));
  }
};

/** ほかの人の操作が先にあったときは、今の内容を読み直してもらう。 */
const showStale = ({ detail }) => {
  offer('next');
  showError([detail, link(`/journals/${draftId}/edit`, '今の内容を読み込む')], result);
};

const askToDelete = (asking) => {
  byId('delete-confirm').hidden = !asking;
  byId('delete').hidden = asking;
  byId(asking ? 'delete-cancel' : 'delete').focus();
};

const remove = async () => {
  stopWhileSending();
  byId('delete-confirm').hidden = true;
  const answer = await deleteDraft(draftId, version);
  // 結果が分からずに送り直して「見つからない」なら、削除できている。
  if (answer.kind === 'done' || answer.problem?.code === 'NOT_FOUND') {
    saved = true;
    result.replaceChildren(paragraph('下書きを削除しました。'));
    offer('next');
  } else if (answer.problem) {
    showStale(answer.problem);
  } else {
    inputs.disabled = false;
    offer('save', 'save-confirm');
    byId('delete').hidden = false;
    showError(answer.kind === 'login' ? loginMessage()
      : ['削除できたか確認できません。もう一度「削除する」を押して確かめてください。'], result);
  }
};

const save = async (wantsConfirm) => {
  if (!resend) {
    removeBlankLines();
  }
  const draft = readDraft();
  stopWhileSending();
  if (byId('delete')) {
    byId('delete').hidden = true;
    byId('delete-confirm').hidden = true;
  }
  const answer = draftId ? await updateDraft(draftId, draft) : await saveDraft(draft);
  if (answer.kind === 'done') {
    saved = true;
    unknownCount = 0;
    await afterSave(answer.journal, wantsConfirm);
    return;
  }
  if (lines.rows.length === 0) {
    addLine();
  }
  if (answer.kind === 'unknown') {
    askToResend(() => save(wantsConfirm), '保存');
    return;
  }
  if (answer.kind === 'login' && resend) {
    // 前に送った結果がまだ分からないので、内容は変えさせない。
    offer('retry');
    showError(loginMessage(), result);
    return;
  }
  if (draftId && ['VERSION_CONFLICT', 'ALREADY_CONFIRMED', 'NOT_FOUND'].includes(answer.problem?.code)) {
    showStale(answer.problem);
    return;
  }
  if (answer.problem?.code === 'REQUEST_ID_CONFLICT') {
    // 番号を作り直して送ると、同じ仕訳が 2 件になりうる。この画面からは送らせない。
    offer('next');
    showError([answer.problem.detail], result);
    return;
  }
  resend = null;
  unknownCount = 0;
  inputs.disabled = false;
  offer('save', 'save-confirm');
  if (byId('delete')) {
    byId('delete').hidden = false;
  }
  if (answer.kind === 'login') {
    showError(loginMessage(), result);
  } else {
    showRejected(answer.problem);
  }
};

/** 起票日を入れた時点で、記帳できるかを示す。 */
const checkEntryDate = async () => {
  const status = byId('entryDate-status');
  const date = entryDate.value;
  status.className = '';
  status.textContent = date ? '確認中' : '';
  if (!date) {
    return;
  }
  const answer = await askEntryDate(date);
  if (entryDate.value !== date) {
    return;
  }
  status.className = answer?.open === false ? 'error' : '';
  status.textContent = answer ? answer.reason || '記帳できる日付です。' : '';
};

entryDate.addEventListener('change', checkEntryDate);
lines.addEventListener('input', refreshTotals);
lines.addEventListener('change', (event) => {
  const row = event.target.closest('tr');
  if (event.target.dataset.field === 'accountCode') {
    applyAccount(row);
  } else if (event.target.dataset.field === 'productCode') {
    applyProduct(row);
  }
});
lines.addEventListener('click', (event) => {
  if (event.target.closest('[data-remove]')) {
    removeLine(event.target.closest('tr'));
  }
});
lines.addEventListener('keydown', (event) => {
  const row = event.target.closest('tr');
  if (event.key === 'Enter' && !event.isComposing
      && event.target.dataset.field === 'amount' && row === lines.lastElementChild) {
    event.preventDefault();
    fieldOf(addLine(), 'side').focus();
  }
});
// Enter を押しただけで保存しないようにする。
byId('entry').addEventListener('submit', (event) => event.preventDefault());
byId('add-line').addEventListener('click', () => fieldOf(addLine(), 'side').focus());
buttons.save.addEventListener('click', () => save(false));
buttons['save-confirm'].addEventListener('click', () => save(true));
buttons.retry.addEventListener('click', () => resend());
buttons.next.addEventListener('click', () => location.assign('/journals/new'));

byId('delete')?.addEventListener('click', () => askToDelete(true));
byId('delete-cancel')?.addEventListener('click', () => askToDelete(false));
byId('delete-run')?.addEventListener('click', remove);

window.addEventListener('beforeunload', (event) => {
  if (hasUnsavedInput()) {
    event.preventDefault();
  }
});

/** 修正と複製では、元の明細を行に入れる。今は使えない科目などは選べないので、空になる。 */
const fill = (row, source) => {
  const missed = [];
  const set = (name) => {
    const field = fieldOf(row, name);
    // 値のない属性は、画面に出ない。
    const value = source[name] ?? '';
    field.value = value;
    if (field.value !== value) {
      field.value = '';
      missed.push(value);
    }
  };
  ['side', 'accountCode'].forEach(set);
  applyAccount(row);
  ['amount', 'taxCode', 'partnerCode', 'productCode'].forEach(set);
  return missed;
};

const missed = [...byId('source-lines').children].flatMap((item) => fill(addLine(), item.dataset));
if (lines.rows.length === 0) {
  addLine();
} else {
  refreshTotals();
}
if (missed.length > 0) {
  result.replaceChildren(paragraph(`今は使えない ${[...new Set(missed)].join('、')} は、空にしています。選び直してください。`));
}
initialInput = snapshot();
checkEntryDate();
