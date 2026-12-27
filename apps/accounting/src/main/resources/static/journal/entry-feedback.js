// 理由の表示と、日付に記帳できるかの表示。仕訳の入力と訂正で使う。
import { fieldOf, lines } from './entry-lines.js';
import { askEntryDate } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const entryDate = byId('entryDate');
const result = byId('result');

export const clearError = () => {
  byId('entry-error')?.remove();
  document.querySelectorAll('[aria-invalid]').forEach((field) => {
    field.removeAttribute('aria-invalid');
    field.removeAttribute('aria-describedby');
  });
};

/** 理由を place の後ろに出し、直す欄があれば、そこへ移る。 */
export const showError = (content, place, fields = []) => {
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

export const showRejected = ({ code, detail, line }) => {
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

export const loginMessage = () => {
  const link = document.createElement('a');
  link.href = '/login';
  link.target = '_blank';
  link.rel = 'noopener';
  link.textContent = '別のタブでログイン';
  return ['ログインの期限が切れました。入力は残っています。', link, 'してから、この画面でもう一度送ってください。'];
};

export const paragraph = (text) => {
  const element = document.createElement('p');
  element.textContent = text;
  return element;
};

export const link = (href, text) => {
  const element = document.createElement('a');
  element.href = href;
  element.textContent = text;
  return element;
};

/** 起票日を入れた時点で、記帳できるかを示す。 */
export const checkEntryDate = async () => {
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
