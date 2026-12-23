import { test, expect, type Page } from '@playwright/test'
import { execFileSync } from 'node:child_process'

// Stage B2: deleting a draft and an open trip, the refusal with a participant, and what the moderator still sees.
const mailpit = process.env.E2E_MAILPIT_URL || 'http://localhost:8025'
const appName = process.env.NUXT_PUBLIC_APP_NAME || 'Travel Buddy'

for (const language of ['pl', 'en']) {
  test('trip deletion ' + language, async ({ browser }) => {
    test.skip(process.env.E2E_SETUP_ADMIN !== '1', 'Requires explicit local test admin setup')
    test.setTimeout(120_000)
    const en = language === 'en', prefix = en ? '/en' : '', text = (pl: string, english: string) => en ? english : pl
    const baseURL = process.env.E2E_BASE_URL || 'http://localhost:3000', stamp = Date.now()
    const names = ['owner', 'traveler', 'moderator'] as const
    const contexts = await Promise.all(names.map(() => browser.newContext({ baseURL, viewport: { width: en ? 390 : 1100, height: 844 } })))
    const pages = await Promise.all(contexts.map(c => c.newPage()))
    const [owner, traveler, moderator] = pages as [Page, Page, Page]
    const address = (page: Page) => `deletion-${names[pages.indexOf(page)]}-${stamp}-${language}@example.test`
    async function api(page: Page, method: 'POST' | 'PATCH', path: string, data: unknown) {
      const { token } = await (await page.request.get('/api/v1/auth/csrf')).json()
      const response = await page.request.fetch('/api/v1/' + path, { method, data, headers: { Origin: baseURL, 'X-CSRF-TOKEN': token } })
      expect(response.ok(), `${method} ${path}: ${response.status()}`).toBe(true)
      return response.json().catch(() => null)
    }
    async function publish(title: string) {
      const draft = await api(owner, 'POST', 'trips', { title, itinerary: 'Walk plan', lookingFor: 'Walkers', contentLanguage: language, dateMode: 'EXACT', dateFrom: '2027-08-12', dateTo: '2027-08-15', targetPeople: 4, budgetMin: 500, budgetMax: 900, styles: ['trekking'], locations: [{ countryCode: 'PL' }] })
      await api(owner, 'POST', `trips/${draft.id}/publish`, { version: draft.version })
      return draft.id as string
    }
    const remove = text('Usuń wyprawę', 'Delete trip')
    const card = (title: string) => owner.locator('article').filter({ hasText: title })
    const psql = (sql: string) => execFileSync('docker', ['compose', 'exec', '-T', ...(process.env.E2E_POSTGRES_DB ? ['-e', 'POSTGRES_DB=' + process.env.E2E_POSTGRES_DB] : []), 'postgres', 'sh', '-c', 'psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'], { cwd: '..', input: sql, stdio: ['pipe', 'pipe', 'pipe'] })
    let adminId = ''
    try {
      for (const [index, page] of pages.entries()) {
        await api(page, 'POST', 'auth/register', { email: address(page), password: 'Travel buddy testing 2027!', passwordConfirmation: 'Travel buddy testing 2027!', locale: language, acceptTerms: true, termsVersion: 'local-draft-2' })
        await api(page, 'PATCH', 'me', { contacts: { contactEmail: 'contact-' + address(page) }, profile: { version: 0, displayName: 'Person ' + names[index], age: 30, languages: ['pl'], travelStyles: ['trekking'], bio: 'Walks' } })
      }
      const id = (await (await moderator.request.get('/api/v1/me')).json()).userId as string
      expect(id).toMatch(/^[0-9a-f-]{36}$/)
      // Promote only this freshly registered fixture, never an existing account.
      psql(`UPDATE users SET role='ADMIN' WHERE id='${id}' AND email='${address(moderator)}';`)
      adminId = id

      await api(owner, 'POST', 'trips', { title: 'Draft ' + stamp })
      const open = await publish('Open ' + stamp), full = await publish('Full ' + stamp)
      await api(traveler, 'POST', `trips/${open}/applications`, { message: 'Private message' })
      const accepted = await api(traveler, 'POST', `trips/${full}/applications`, { message: 'Private message' })
      await api(owner, 'POST', `applications/${accepted.id}/accept`, {})
      const { token } = await api(traveler, 'POST', 'reports/challenge', {})
      await api(traveler, 'POST', 'reports', { targetTripId: open, targetUrl: `/trips/${open}`, category: 'SPAM', description: 'Suspicious trip ' + stamp, goodFaith: true, token })

      // Draft: cancel keeps it, confirming deletes it.
      await owner.goto(prefix + '/my-trips')
      const dialog = owner.getByRole('dialog')
      await card('Draft ' + stamp).getByRole('button', { name: remove }).click()
      await expect(dialog).toContainText(text('Usuniemy szkic', 'We will delete the draft'))
      await dialog.getByRole('button', { name: text('Anuluj', 'Cancel') }).click()
      await expect(card('Draft ' + stamp)).toBeVisible()
      await card('Draft ' + stamp).getByRole('button', { name: remove }).click()
      await dialog.getByRole('button', { name: remove }).click()
      await expect(owner.getByRole('status').filter({ hasText: 'Draft ' + stamp })).toBeVisible()
      await expect(owner.locator('article h2', { hasText: 'Draft ' + stamp })).toHaveCount(0)

      // A trip with a participant explains why it stays.
      await expect(card('Full ' + stamp).getByRole('button', { name: remove })).toBeDisabled()
      await expect(card('Full ' + stamp)).toContainText(text('bo ma przyjętych uczestników', 'because it has accepted participants'))

      // Open trip with a pending application. Nothing tells the organizer about the report.
      await card('Open ' + stamp).getByRole('button', { name: remove }).click()
      await expect(dialog).toContainText('Open ' + stamp)
      await expect(dialog).toContainText(text('nie można cofnąć', 'cannot be undone'))
      await dialog.getByRole('button', { name: remove }).click()
      await expect(owner.getByRole('status').filter({ hasText: 'Open ' + stamp })).toBeVisible()
      await expect(owner.locator('article h2', { hasText: 'Open ' + stamp })).toHaveCount(0)
      await expect(owner.locator('main')).not.toContainText('Suspicious')
      expect((await traveler.goto(prefix + '/trips/' + open))!.status()).toBe(404)
      await traveler.goto(prefix + '/my-applications')
      await expect(traveler.locator('main')).toContainText('Full ' + stamp)
      await expect(traveler.locator('main')).not.toContainText('Open ' + stamp)

      const mails = async (page: Page) => (await (await page.request.get(mailpit + '/api/v1/search?query=' + encodeURIComponent(`to:"${address(page)}"`))).json()).messages as { ID: string; Subject: string }[]
      const subject = appName + text(': organizator usunął wyprawę', ': the organizer deleted the trip')
      await expect.poll(async () => (await mails(traveler)).filter(m => m.Subject === subject).length).toBe(1)
      const body = (await (await traveler.request.get(mailpit + '/api/v1/message/' + (await mails(traveler)).find(m => m.Subject === subject)!.ID)).json()).Text as string
      expect(body).toContain('Open ' + stamp)
      expect(body).not.toContain('Private message')
      expect((await traveler.goto(new URL(/https?:\S+/.exec(body)![0]).pathname))!.status()).toBe(200)
      expect((await mails(owner)).filter(m => m.Subject === subject)).toHaveLength(0)

      // The moderator still sees what was reported and whose it was, and can decide.
      await moderator.goto(prefix + '/moderation')
      const report = moderator.locator('article').filter({ hasText: 'Suspicious trip ' + stamp })
      await expect(report.getByRole('heading')).toHaveText('Open ' + stamp)
      await expect(report).toContainText(text('Usunięta przez organizatora', 'Deleted by the organizer'))
      await expect(report.getByRole('link', { name: 'Person owner' })).toBeVisible()
      await report.locator('summary').click()
      await expect(report.locator('details')).toContainText('Walk plan')
      const resolve = text('Rozstrzygnij', 'Resolve')
      await report.getByRole('button', { name: resolve }).click()
      await moderator.getByRole('dialog').locator('[name=reason]').fill('Reviewed')
      await moderator.getByRole('dialog').getByRole('button', { name: resolve }).click()
      await expect(report).toHaveCount(0)

      // Someone may have been accepted after the list was loaded: the server refuses and the page says why.
      const race = await publish('Race ' + stamp)
      const pending = await api(traveler, 'POST', `trips/${race}/applications`, { message: 'Private message' })
      await owner.goto(prefix + '/my-trips')
      await expect(card('Race ' + stamp).getByRole('button', { name: remove })).toBeEnabled()
      await api(owner, 'POST', `applications/${pending.id}/accept`, {})
      await card('Race ' + stamp).getByRole('button', { name: remove }).click()
      await dialog.getByRole('button', { name: remove }).click()
      await expect(owner.getByRole('alert')).toContainText(text('bo ma przyjętych uczestników', 'because it has accepted participants'))
      await expect(card('Race ' + stamp).getByRole('button', { name: remove })).toBeDisabled()
    } finally {
      if (adminId) psql(`UPDATE users SET role='USER' WHERE id='${adminId}' AND email='${address(moderator)}';`)
      await Promise.all(contexts.map(c => c.close()))
    }
  })
}
