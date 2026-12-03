export function required(value, message = 'Обов’язкове поле') {
  return value === null || value === undefined || String(value).trim() === '' ? message : ''
}

export function maxLength(value, max) {
  return value && String(value).length > max ? `Не більше ${max} символів` : ''
}

export function email(value) {
  return value && !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(value) ? 'Некоректна адреса електронної пошти' : ''
}
