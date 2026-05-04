// src/utils/export.js
export function downloadFile(url, params, fileName) {
  const queryString = new URLSearchParams(params).toString();
  const fullUrl = queryString ? `${url}?${queryString}` : url;

  const link = document.createElement('a');
  link.href = fullUrl;
  link.setAttribute('download', fileName);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  return Promise.resolve();
}
