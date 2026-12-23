export default defineEventHandler(async event => {
  const path = getRouterParam(event, 'path') || ''
  const publicRead = event.method === 'GET' && /^trips(?:\/[0-9a-f-]+)?$/i.test(path)
  const authRead = event.method === 'GET' && /^auth\/(csrf|session|google\/(config|consent|methods|link|authorize|callback|error))$/.test(path)
  const authWrite = event.method === 'POST' && /^auth\/(register|login|logout|reauthenticate|google\/(start|consent|link)|password-reset\/(request|confirm))$/.test(path)
  const profileRead = event.method === 'GET' && (path === 'me' || /^profiles\/[0-9a-f-]+$/i.test(path))
  const profileWrite = (event.method === 'DELETE' && path === 'me') || (event.method === 'PATCH' && (path === 'me/profile' || path === 'me')) || (event.method === 'PUT' && path === 'me/contacts') || (event.method === 'POST' && path === 'me/password')
  const tripRead = event.method === 'GET' && /^me\/trips(?:\/[0-9a-f-]+)?$/i.test(path)
  const tripWrite = (event.method === 'POST' && (path === 'trips' || /^trips\/[0-9a-f-]+\/(publish|unpublish|close)$/i.test(path))) || (['PATCH', 'DELETE'].includes(event.method) && /^trips\/[0-9a-f-]+$/i.test(path))
  const photoRead=event.method==='GET' && /^(trips|profiles)\/[0-9a-f-]+\/photos\/[0-9a-f-]+$/i.test(path)
  if (photoRead || profileRead || profileWrite || tripRead || tripWrite) setHeader(event, 'Cache-Control', 'private, no-store')
  const applications = (event.method === 'GET' && (path === 'me/applications' || /^trips\/[0-9a-f-]+\/(applications|participants|group|proposal|proposal\/photos\/[0-9a-f-]+|contacts\/[0-9a-f-]+)$/i.test(path))) || (event.method === 'POST' && (/^trips\/[0-9a-f-]+\/(applications|group-consent|proposal\/[0-9a-f-]+\/(approve|decline|cancel))$/i.test(path) || /^applications\/[0-9a-f-]+\/(accept|reject|withdraw)$/i.test(path)))
  const notifications = (event.method==='GET' && path==='me/notifications') ||
    (event.method==='POST' && /^me\/notifications\/(read-all|[0-9]+\/read)$/.test(path))
  // 8A1 e-mail confirmation and 8A2 phone confirmation (the backend answers 404 while the phone feature is off).
  const verification = (path === 'me/email-verification' && ['GET', 'POST'].includes(event.method)) || (path === 'auth/email-verification/confirm' && event.method === 'POST') ||
    (path === 'me/phone-verification' && ['POST', 'DELETE'].includes(event.method)) || (path === 'me/phone-verification/confirm' && event.method === 'POST')
  if (applications || notifications || verification) setHeader(event, 'Cache-Control', 'private, no-store')
  const moderation = (event.method === 'GET' && /^(reports\/config|admin\/(access|reports))$/.test(path)) || (event.method === 'POST' && (/^reports(?:\/challenge)?$/.test(path) || /^admin\/(reports\/[0-9a-f-]+\/resolve|trips\/[0-9a-f-]+\/(hide|unhide)|users\/[0-9a-f-]+\/(block|unblock))$/i.test(path)))
  if (moderation) setHeader(event, 'Cache-Control', 'private, no-store')
  if (!verification && !notifications && !photoRead && !moderation && !applications && !publicRead && !authRead && !authWrite && !profileRead && !profileWrite && !tripRead && !tripWrite) throw createError({ statusCode: 404 })
  if (authRead || authWrite) setHeader(event, 'Cache-Control', 'no-store')
  // Never promote client-supplied forwarding headers to a trusted client IP.
  for (const header of ['forwarded', 'x-forwarded-for', 'x-real-ip']) delete event.node.req.headers[header]
  return proxyRequest(event, `${useRuntimeConfig(event).backendUrl}/api/v1/${path}${getRequestURL(event).search}`, { fetchOptions: { redirect: 'manual' } })
})
