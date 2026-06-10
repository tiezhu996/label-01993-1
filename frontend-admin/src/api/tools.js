import request from './request'

export function getToolsWithCategories() {
  return request({ url: '/tools', method: 'get' })
}

export function getCategories() {
  return request({ url: '/tools/categories', method: 'get' })
}

// Text tools
export function caseConvert(data) {
  return request({ url: '/tools/text/case-convert', method: 'post', data })
}

export function base64Process(data) {
  return request({ url: '/tools/text/base64', method: 'post', data })
}

export function urlEncode(data) {
  return request({ url: '/tools/text/url-encode', method: 'post', data })
}

export function hashGenerate(data) {
  return request({ url: '/tools/text/hash', method: 'post', data })
}

export function regexTest(data) {
  return request({ url: '/tools/text/regex-test', method: 'post', data })
}

// File tools
export function wordToPdf(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/tools/file/word-to-pdf',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000
  })
}

export function getDownloadUrl(fileId) {
  const base = process.env.VUE_APP_API_BASE || '/api'
  return base + '/tools/file/download/' + fileId
}

// Crypto tools
export function aesProcess(data) {
  return request({ url: '/tools/crypto/aes', method: 'post', data })
}

export function desProcess(data) {
  return request({ url: '/tools/crypto/des', method: 'post', data })
}

export function md5Digest(data) {
  return request({ url: '/tools/crypto/md5', method: 'post', data })
}
