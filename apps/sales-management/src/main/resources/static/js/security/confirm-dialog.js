// data-dialog を持つボタンで、確認の <dialog> を開く。
for (const button of document.querySelectorAll('button[data-dialog]')) {
  button.addEventListener('click', () => document.getElementById(button.dataset.dialog).showModal());
}
