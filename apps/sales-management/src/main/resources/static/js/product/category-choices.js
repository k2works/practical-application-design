// 商品区分で選べない販売単位と温度帯を、選べなくする。区分の条件は、サーバーが data-categories に出す。
const category = document.getElementById('category');

function narrow() {
  for (const select of document.querySelectorAll('select:has(option[data-categories])')) {
    for (const option of select.options) {
      option.disabled = !option.dataset.categories.split(' ').includes(category.value);
    }
    if (select.selectedOptions[0]?.disabled) {
      select.value = [...select.options].find((option) => !option.disabled).value;
    }
  }
}

category.addEventListener('change', narrow);
narrow();
