export const adminDemoEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_ADMIN_DEMO === 'true'

async function run(method, path, body, config) {
  if (!adminDemoEnabled) throw new Error('后台演示未开启')
  const { runAdminDemo } = await import('./adminFixtures')
  const response = runAdminDemo(method, path, body, config?.params)
  if (response.code !== 200) throw new Error(response.message)
  return response
}

export const requestAdminDemo = {
  get: (path, config) => run('GET', path, undefined, config),
  post: (path, body) => run('POST', path, body),
  put: (path, body) => run('PUT', path, body),
  patch: (path, body) => run('PATCH', path, body),
  delete: (path) => run('DELETE', path)
}
