import assert from 'node:assert/strict'
import { randomUUID } from 'node:crypto'

const base = new URL(process.argv[2] || 'http://127.0.0.1:3000')
assert(['127.0.0.1', 'localhost', '[::1]'].includes(base.hostname), 'Use a local Web or API address')

async function send(method, path, { body, token, status = 200 } = {}) {
  const multipart = body instanceof FormData
  const headers = {}
  if (body && !multipart) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`
  const response = await fetch(new URL(`/api${path}`, base), {
    method,
    headers,
    body: body && (multipart ? body : JSON.stringify(body)),
    signal: AbortSignal.timeout(15_000)
  })
  assert.equal(response.status, status, `${method} ${path}`)
  if (response.headers.get('content-type')?.includes('application/pdf')) {
    const pdf = Buffer.from(await response.arrayBuffer())
    assert.equal(pdf.subarray(0, 5).toString(), '%PDF-')
    assert(pdf.length > 1000)
    assert(pdf.includes(Buffer.from('/FontFile2')), 'The Chinese report font must be embedded')
    assert(pdf.includes(Buffer.from('/ToUnicode')), 'The report must include a Unicode text map')
    return pdf
  }
  const payload = await response.json()
  assert.equal(payload.code, status)
  return payload.data
}

async function account() {
  const username = `local-smoke-${randomUUID()}`
  const password = `L1-${randomUUID()}`
  await send('POST', '/auth/register', { body: { username, password, nickname: '测试账户', phone: '00000000000' } })
  const { token, userInfo } = await send('POST', '/auth/login', { body: { username, password } })
  assert.equal(userInfo.username, username)
  assert.equal(userInfo.password, undefined)
  return { token, id: userInfo.id }
}

function taskBody(...inputs) {
  return { inputs, sceneType: 'fraud_detection', analysisMode: inputs.length > 1 ? 'multimodal' : 'single' }
}

async function taskFor(token, ...inputs) {
  const { taskId } = await send('POST', '/analysis/tasks', { token, body: taskBody(...inputs) })
  const progress = await send('GET', `/analysis/tasks/${taskId}/progress`, { token })
  assert.equal(progress.status, 'SUCCESS')
  return send('GET', `/analysis/tasks/${taskId}/result`, { token })
}

assert.equal((await send('GET', '/health')).status, 'UP')
await send('GET', '/user/profile', { status: 401 })
const owner = await account()
const second = await account()
const token = owner.token
await send('PUT', '/user/profile', { token, body: { nickname: '资料已更新', phone: '00000000001' } })
assert.equal((await send('GET', '/user/profile', { token })).nickname, '资料已更新')
const bound = await send('POST', '/guardian/bind', { token, body: { guardianPhone: '00000000002' } })
assert.equal((await send('GET', '/guardian/info', { token }))[0].guardianPhone, '000****0002')
await send('DELETE', `/guardian/unbind/${bound.guardianId}`, { token })
assert.equal((await send('GET', '/guardian/info', { token })).length, 0)

const uploaded = await send('POST', '/analysis/upload-text', { token, body: { content: '请向安全账户转账，并提供验证码。' } })
const screening = await taskFor(token, { fileId: uploaded.fileId })
assert.equal(screening.riskLevel, 'HIGH')
assert(screening.modalResults.text.keywords.includes('安全账户'))
const neutral = await send('POST', '/analysis/upload-text', { token, body: { content: '周五下午开会。' } })
assert.equal((await taskFor(token, { fileId: neutral.fileId })).riskLevel, 'LOW')

const document = new FormData()
document.set('file', new Blob(['有人要求我刷流水。'], { type: 'text/plain' }), 'sample.txt')
document.set('modality', 'document')
const textFile = await send('POST', '/analysis/upload', { token, body: document })
assert((await taskFor(token, { fileId: textFile.fileId })).modalResults.text.keywords.includes('刷流水'))

const audio = new FormData()
// A generated silent WAV sample contains no personal material.
const wav = Buffer.from('524946462600000057415645666d74201000000001000100401f0000803e00000200100064617461020000000000', 'hex')
audio.set('file', new Blob([wav], { type: 'audio/wav' }), 'silence.wav')
audio.set('modality', 'audio')
const audioFile = await send('POST', '/analysis/upload', { token, body: audio })
const audioResult = await taskFor(token, { fileId: audioFile.fileId })
assert.equal(audioResult.riskLevel, 'UNKNOWN')
assert.equal(audioResult.riskScore, null)

await send('POST', '/analysis/tasks', {
  token: second.token, status: 404, body: taskBody({ fileId: uploaded.fileId })
})
await send('GET', `/analysis/tasks/${screening.taskId}/result`, { token: second.token, status: 404 })
await send('GET', `/home/report/${owner.id}`, { token: second.token, status: 403 })
assert.equal((await send('GET', '/analysis/history', { token })).length, 4)
assert.equal((await send('GET', `/home/report/${owner.id}`, { token })).analysisCount, 4)
const report = await send('POST', '/report/generate', { token, body: { taskId: 'latest' } })
assert.equal(report.pdfUrl, `/api/report/${report.reportId}/download`)
await send('GET', `/report/${report.reportId}/download`, { status: 401 })
await send('GET', `/report/${report.reportId}/download`, { token: second.token, status: 404 })
await send('GET', `/report/${report.reportId}/download`, { token })

console.log('PASS 账户、资料、监护人、文本与文件筛查、历史、PDF 与账户隔离')
