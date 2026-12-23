import { test, expect, type Page } from '@playwright/test'

// Stage B1: every application step reaches the other side in the bell and by e-mail, with a working link.
// Accounts and trips are created through the API; every step under test goes through the interface.
const mailpit = process.env.E2E_MAILPIT_URL || 'http://localhost:8025'
const appName = process.env.NUXT_PUBLIC_APP_NAME || 'Travel Buddy'

for (const language of ['pl', 'en']) {
  test('application notifications in the bell and by e-mail ' + language, async ({ browser }) => {
    test.setTimeout(120_000)
    const en = language === 'en', prefix = en ? '/en' : '', text = (pl: string, english: string) => en ? english : pl
    const baseURL = process.env.E2E_BASE_URL || 'http://localhost:3000', stamp = Date.now(), title = 'Notices ' + stamp
    const names = ['owner', 'joiner', 'rejected', 'waiting'] as const
    const contexts = await Promise.all(names.map(() => browser.newContext({ baseURL, viewport: { width: en ? 390 : 1100, height: 844 } })))
    const pages = await Promise.all(contexts.map(c => c.newPage()))
    const [owner, joiner, rejected, waiting] = pages as [Page, Page, Page, Page]
    const address = (page: Page) => `notices-${names[pages.indexOf(page)]}-${stamp}-${language}@example.test`

    async function api(page: Page, method: 'POST' | 'PATCH', path: string, data: unknown) {
      const { token } = await (await page.request.get('/api/v1/auth/csrf')).json()
      const response = await page.request.fetch('/api/v1/' + path, { method, data, headers: { Origin: baseURL, 'X-CSRF-TOKEN': token } })
      expect(response.ok(), `${method} ${path}: ${response.status()}`).toBe(true)
      return response.json().catch(() => null)
    }
    async function mails(page: Page) {
      const found = await (await page.request.get(mailpit + '/api/v1/search?query=' + encodeURIComponent(`to:"${address(page)}"`))).json()
      return found.messages as { ID: string; Subject: string }[]
    }
    /** The newest message is the expected one, the total rules out duplicates, and its link opens the right screen. */
    async function expectMail(page: Page, total: number, subject: string, path: string) {
      await expect.poll(async () => (await mails(page)).length).toBe(total)
      const [newest] = await mails(page)
      expect(newest!.Subject).toBe(appName + ': ' + subject)
      const body = (await (await page.request.get(mailpit + '/api/v1/message/' + newest!.ID)).json()).Text as string
      expect(body).toContain(title)
      for (const secret of ['Private message', '@example.test', 'Person ']) expect(body).not.toContain(secret)
      expect(new URL(/https?:\S+/.exec(body)![0]).pathname).toBe(prefix + path)
    }
    /** Opens the bell, checks the newest entry and follows its link. */
    async function followBell(page: Page, unread: number, label: string, path: string) {
      const bell = page.getByRole('button', { name: /Powiadomienia|Notifications/ })
      await expect(async () => {
        if (await bell.getAttribute('aria-expanded') === 'true') await bell.click()
        await bell.click()
        await expect(bell).toContainText(`(${unread})`, { timeout: 1000 })
      }).toPass({ timeout: 15_000 })
      const link = page.locator('.inbox li a').first()
      await expect(link).toHaveText(`${title} · ${label}`)
      const box = (await page.locator('.inbox').boundingBox())!
      expect(box.x + box.width).toBeLessThanOrEqual(page.viewportSize()!.width)
      await link.click()
      await expect(page).toHaveURL(url => url.pathname === prefix + path)
    }
    async function apply(page: Page) {
      await page.goto(prefix + '/trips/' + id)
      await page.locator('[name=applicationMessage]').fill('Private message')
      await page.locator('[name=applicationConsent]').check()
      await page.getByRole('button', { name: text('Wyślij zgłoszenie', 'Apply'), exact: true }).click()
      await expect(page.locator('main')).toContainText(text('Oczekujące', 'Pending'))
    }
    const row = (name: string) => owner.locator('article').filter({ hasText: 'Person ' + name })
    let id = ''

    try {
      for (const [index, page] of pages.entries()) {
        await api(page, 'POST', 'auth/register', { email: address(page), password: 'Travel buddy testing 2027!', passwordConfirmation: 'Travel buddy testing 2027!', locale: language, acceptTerms: true, termsVersion: 'local-draft-2' })
        await api(page, 'PATCH', 'me', { contacts: { contactEmail: 'contact-' + address(page) }, profile: { version: 0, displayName: 'Person ' + names[index], age: 30, languages: ['pl'], travelStyles: ['trekking'], bio: 'Walks' } })
      }
      const draft = await api(owner, 'POST', 'trips', { title, itinerary: 'Walk', lookingFor: 'Walkers', contentLanguage: language, dateMode: 'EXACT', dateFrom: '2027-08-12', dateTo: '2027-08-15', targetPeople: 4, budgetMin: 500, budgetMax: 900, styles: ['trekking'], locations: [{ countryCode: 'PL' }] })
      id = draft.id
      await api(owner, 'POST', `trips/${id}/publish`, { version: draft.version })
      const incoming = '/my-trips/applications/' + id, own = '/my-applications'

      await apply(joiner)
      await expectMail(owner, 1, text('nowe zgłoszenie na Twoją wyprawę', 'new application to your trip'), incoming)
      await owner.goto(prefix + '/my-trips')
      await followBell(owner, 1, text('Nowe zgłoszenie na wyprawę', 'New application to your trip'), incoming)
      await row('joiner').getByRole('button', { name: text('Akceptuj', 'Accept'), exact: true }).click()
      await owner.getByRole('dialog').getByRole('button', { name: text('Akceptuj', 'Accept'), exact: true }).click()
      await expect(row('joiner')).toContainText(text('Zaakceptowane', 'Accepted'))

      await expectMail(joiner, 1, text('Twoje zgłoszenie zostało przyjęte', 'your application was accepted'), own)
      await followBell(joiner, 1, text('Organizator przyjął Twoje zgłoszenie', 'The organizer accepted your application'), own)
      await expect(joiner.locator('main')).toContainText(text('Zaakceptowane', 'Accepted'))
      const withdraw = text('Wycofaj zgłoszenie', 'Withdraw application')
      await joiner.getByRole('button', { name: withdraw }).click()
      await joiner.getByRole('dialog').getByRole('button', { name: withdraw }).click()
      await expect(joiner.locator('main')).toContainText(text('Wycofane', 'Withdrawn'))

      // The organizer still has the applications page open: the link must refresh the list, not only the address.
      await expectMail(owner, 2, text('uczestnik zrezygnował z wyprawy', 'a participant left your trip'), incoming)
      await followBell(owner, 2, text('Uczestnik zrezygnował z wyprawy', 'A participant left your trip'), incoming)
      await expect(row('joiner')).toContainText(text('Wycofane', 'Withdrawn'))

      await apply(rejected)
      await expectMail(owner, 3, text('nowe zgłoszenie na Twoją wyprawę', 'new application to your trip'), incoming)
      await followBell(owner, 3, text('Nowe zgłoszenie na wyprawę', 'New application to your trip'), incoming)
      await row('rejected').getByRole('button', { name: text('Odrzuć', 'Reject'), exact: true }).click()
      await expect(row('rejected')).toContainText(text('Odrzucone', 'Rejected'))
      await expectMail(rejected, 1, text('Twoje zgłoszenie zostało odrzucone', 'your application was rejected'), own)
      await followBell(rejected, 1, text('Organizator odrzucił Twoje zgłoszenie', 'The organizer rejected your application'), own)

      await apply(waiting)
      await owner.goto(prefix + '/my-trips')
      const close = text('Zamknij wyprawę', 'Close trip')
      await owner.getByRole('button', { name: close }).click()
      await owner.getByRole('dialog').getByRole('button', { name: close }).click()
      await expect(owner.locator('#trip-' + id)).toContainText(text('Zamknięta', 'Closed'))
      await expectMail(waiting, 1, text('nabór na wyprawę został zamknięty', 'trip applications are closed'), own)
      await followBell(waiting, 1, text('Nabór został zamknięty przed rozpatrzeniem Twojego zgłoszenia', 'Applications closed before yours was considered'), own)
      await expect(waiting.locator('main')).toContainText(text('Odrzucone', 'Rejected'))

      // Nobody received anything beyond the steps above.
      for (const [page, total] of [[owner, 4], [joiner, 1], [rejected, 1], [waiting, 1]] as const) {
        expect(await mails(page)).toHaveLength(total)
        expect(await (await page.request.get('/api/v1/me/notifications')).json()).toHaveLength(total)
      }

      // The e-mail link opened after signing out asks to sign in instead of claiming that the trip does not exist.
      await owner.getByRole('button', { name: text('Wyloguj', 'Log out') }).click()
      await expect(owner.getByRole('button', { name: /Powiadomienia|Notifications/ })).toHaveCount(0)
      await owner.goto(prefix + incoming)
      await expect(owner.locator('main').getByRole('alert')).toContainText(text('Zaloguj się.', 'Sign in.'))
      expect(await (await owner.request.get(prefix + incoming)).text()).not.toContain(title)
    } finally { await Promise.all(contexts.map(c => c.close())) }
  })
}
