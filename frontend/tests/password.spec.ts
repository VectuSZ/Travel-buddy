import { test, expect } from '@playwright/test'

// Stage B2: password change in account settings. The other browser is signed out, this one stays signed in.
const mailpit = process.env.E2E_MAILPIT_URL || 'http://localhost:8025'
const appName = process.env.NUXT_PUBLIC_APP_NAME || 'Travel Buddy'

for (const language of ['pl', 'en']) {
  test('password change ' + language, async ({ browser }) => {
    const en = language === 'en', prefix = en ? '/en' : '', text = (pl: string, english: string) => en ? english : pl
    const baseURL = process.env.E2E_BASE_URL || 'http://localhost:3000'
    const email = `password-${Date.now()}-${language}@example.test`, old = 'Travel buddy testing 2027!', next = 'Another travel password 2028!'
    const contexts = await Promise.all([0, 1].map(() => browser.newContext({ baseURL, viewport: { width: en ? 390 : 1100, height: 844 } })))
    const [here, other] = await Promise.all(contexts.map(c => c.newPage())) as [import('@playwright/test').Page, import('@playwright/test').Page]
    const signIn = async (password: string) => {
      const { token } = await (await other.request.get('/api/v1/auth/csrf')).json()
      return (await other.request.post('/api/v1/auth/login', { data: { email, password }, headers: { Origin: baseURL, 'X-CSRF-TOKEN': token } })).status()
    }
    try {
      const { token } = await (await here.request.get('/api/v1/auth/csrf')).json()
      const registered = await here.request.post('/api/v1/auth/register', { data: { email, password: old, passwordConfirmation: old, locale: language, acceptTerms: true, termsVersion: 'local-draft-2' }, headers: { Origin: baseURL, 'X-CSRF-TOKEN': token } })
      expect(registered.status()).toBe(201)
      expect(await signIn(old)).toBe(204)

      await here.goto(prefix + '/account')
      const section = here.locator('#password')
      const fill = async (current: string, password: string, confirmation: string) => {
        await section.locator('[name=currentPassword]').fill(current)
        await section.locator('[name=newPassword]').fill(password)
        await section.locator('[name=newPasswordConfirmation]').fill(confirmation)
        await section.getByRole('button', { name: text('Zmień hasło', 'Change password') }).click()
      }
      await fill(old, 'short', 'short')
      await expect(section.getByRole('alert')).toContainText(text('od 12 do 1024', 'between 12 and 1024'))
      await fill(old, next, next + 'x')
      await expect(section.getByRole('alert')).toContainText(text('muszą być takie same', 'must match'))
      await fill('Not the current password', next, next)
      await expect(section.getByRole('alert')).toContainText(text('Aktualne hasło jest nieprawidłowe', 'current password is incorrect'))
      expect((await other.request.get('/api/v1/auth/session')).status()).toBe(200)

      await fill(old, next, next)
      await expect(section.getByRole('status')).toContainText(text('Hasło zostało zmienione', 'Your password has been changed'))
      await expect(section.locator('[name=currentPassword]')).toHaveValue('')
      expect((await here.request.get('/api/v1/auth/session')).status()).toBe(200)
      expect((await other.request.get('/api/v1/auth/session')).status()).toBe(401)
      await other.goto(prefix + '/account')
      await expect(other).toHaveURL(url => url.pathname === prefix + '/login')
      expect(await signIn(old)).toBe(401)
      expect(await signIn(next)).toBe(204)

      const search = async () => (await (await here.request.get(mailpit + '/api/v1/search?query=' + encodeURIComponent(`to:"${email}"`))).json()).messages as { ID: string; Subject: string }[]
      await expect.poll(async () => (await search()).map(m => m.Subject)).toEqual([appName + text(': hasło zostało zmienione', ': your password was changed')])
      const body = (await (await here.request.get(mailpit + '/api/v1/message/' + (await search())[0]!.ID)).json()).Text as string
      for (const secret of ['http', old, next]) expect(body).not.toContain(secret)
    } finally { await Promise.all(contexts.map(c => c.close())) }
  })
}
