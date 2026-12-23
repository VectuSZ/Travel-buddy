import { test, expect, type Page } from '@playwright/test'

// Stage 8A1 / B0: refusal banner -> link from Mailpit -> publishing and applying succeed.
// Needs a backend started with -Dauth.email-verification.required=true.
const mailpit = process.env.E2E_MAILPIT_URL || 'http://localhost:8025'
const appName = process.env.NUXT_PUBLIC_APP_NAME || 'Travel Buddy'

for (const language of ['pl', 'en']) {
  test('unverified e-mail blocks publishing and applying until confirmed ' + language, async ({ browser }) => {
    test.skip(process.env.E2E_EMAIL_VERIFICATION !== '1', 'Requires a backend with auth.email-verification.required=true')
    test.setTimeout(120_000)
    const en = language === 'en', prefix = en ? '/en' : '', text = (pl: string, english: string) => en ? english : pl
    const baseURL = process.env.E2E_BASE_URL || 'http://localhost:3000', stamp = Date.now()
    const contexts = await Promise.all([1, 2].map(() => browser.newContext({ baseURL, viewport: { width: en ? 390 : 1100, height: 844 } })))
    const [owner, traveler] = await Promise.all(contexts.map(c => c.newPage())) as [Page, Page]
    const address = (who: string) => `verify-${who}-${stamp}-${language}@example.test`

    async function register(page: Page, who: string) {
      await page.goto(prefix + '/register')
      await page.locator('[name=email]').fill(address(who))
      for (const field of ['password', 'confirmation']) await page.locator('[name=' + field + ']').fill('Travel buddy testing 2027!')
      await page.locator('[type=checkbox]').check(); await page.locator('[type=submit]').click()
      await page.locator('[name=displayName]').fill('Verify ' + who)
      await page.locator('[name=age]').fill('32'); await page.locator('[name=languages][value=pl]').check()
      await page.locator('[name=travelStyles][value=trekking]').check()
      await page.locator('[name=contactEmail]').fill('contact-' + address(who))
      await page.locator('#contacts [type=submit]').click(); await expect(page.locator('#contacts [role=status]')).toBeVisible()
      expect((await (await page.request.get('/api/v1/me/email-verification')).json()).required).toBe(true)
    }
    const banner = (page: Page) => page.locator('.verification-banner')
    async function expectBanner(page: Page, message: string) {
      await expect(banner(page).getByRole('alert')).toHaveText(message)
      await expect(banner(page).getByTestId('verification-limit')).toHaveText(text('Pozostało wysyłek: 3 z 3 na godzinę.', 'Emails left: 3 of 3 per hour.'))
      const box = (await banner(page).boundingBox())!
      expect(box.x).toBeGreaterThanOrEqual(0); expect(box.x + box.width).toBeLessThanOrEqual(page.viewportSize()!.width)
    }
    async function confirmFromMailpit(page: Page, who: string) {
      const send = banner(page).getByTestId('send-verification')
      await expect(send).toHaveText(text('Wyślij link potwierdzający', 'Send confirmation link'))
      await send.click()
      await expect(banner(page).getByRole('status')).toContainText(text('Wysłaliśmy link.', 'We sent a link.'))
      await expect(banner(page).getByTestId('verification-limit')).toHaveText(text('Pozostało wysyłek: 2 z 3 na godzinę.', 'Emails left: 2 of 3 per hour.'))
      await expect(send).toHaveText(text('Wyślij link ponownie', 'Send the link again'))
      let id = ''
      await expect.poll(async () => {
        const found = await (await page.request.get(mailpit + '/api/v1/search?query=' + encodeURIComponent(`to:"${address(who)}"`))).json()
        id = found.messages[0]?.ID ?? ''; return found.messages.length
      }).toBe(1)
      const mail = await (await page.request.get(mailpit + '/api/v1/message/' + id)).json()
      expect(mail.Subject).toBe(text(appName + ': potwierdź adres e-mail', 'Confirm your ' + appName + ' email address'))
      const link = /https?:\S+\/verify-email#token=[A-Za-z0-9_-]{43}/.exec(mail.Text)![0]
      expect(new URL(link).pathname).toBe(prefix + '/verify-email')
      // The link opens in another tab; the banner notices the change when the user returns.
      const tab = await page.context().newPage()
      await tab.goto(link)
      await expect(tab.getByRole('status')).toHaveText(text('Adres e-mail został potwierdzony.', 'Your email address is confirmed.'))
      expect(tab.url()).not.toContain('token=')
      await tab.close()
      await page.evaluate(() => document.dispatchEvent(new Event('visibilitychange')))
      await expect(banner(page).getByRole('status')).toContainText(text('Adres e-mail jest potwierdzony.', 'Your email address is confirmed.'))
      await expect(send).toHaveCount(0)
    }

    try {
      await register(owner, 'owner'); await register(traveler, 'traveler')

      await owner.goto(prefix + '/my-trips/edit')
      for (const [field, value] of Object.entries({ title: 'Verified ' + stamp, lookingFor: 'Walkers', itinerary: 'Walk together', dateFrom: '2027-07-01', dateTo: '2027-07-03', targetPeople: '3', budgetMin: '100', budgetMax: '300' })) await owner.locator('[name=' + field + ']').fill(value)
      await owner.getByRole('button', { name: text('Dodaj lokalizację', 'Add location') }).click()
      await owner.locator('[name=countryCode]').fill('PL'); await owner.getByRole('option', { name: text('Polska', 'Poland'), exact: true }).click()
      await owner.locator('[name=contentLanguage]').selectOption(language); await owner.locator('[name=dateMode]').selectOption('EXACT')
      await owner.locator('[name=styles][value=trekking]').check()
      const publish = async () => {
        await owner.getByRole('button', { name: text('Opublikuj', 'Publish'), exact: true }).click()
        await owner.getByRole('dialog').getByRole('button', { name: text('Opublikuj wyprawę', 'Publish trip') }).click()
      }
      await publish()
      await expectBanner(owner, text('Przed publikacją potwierdź adres e-mail.', 'Confirm your email address before publishing.'))
      const id = new URL(owner.url()).searchParams.get('id')!
      expect((await owner.request.get('/api/v1/trips/' + id)).status()).toBe(404)
      await confirmFromMailpit(owner, 'owner')
      await publish()
      await expect(owner.locator('a[href*="/trips/"]').first()).toBeVisible()
      await expect(banner(owner)).toHaveCount(0)
      expect((await (await owner.request.get('/api/v1/trips/' + id)).json()).title).toBe('Verified ' + stamp)

      await traveler.goto(prefix + '/trips/' + id)
      await traveler.locator('[name=applicationMessage]').fill('Message kept after refusal')
      await traveler.locator('[name=applicationConsent]').check()
      const apply = traveler.getByRole('button', { name: text('Wyślij zgłoszenie', 'Apply'), exact: true })
      await apply.click()
      await expectBanner(traveler, text('Przed wysłaniem zgłoszenia potwierdź adres e-mail.', 'Confirm your email address before sending a request.'))
      await expect(traveler.locator('[name=applicationMessage]')).toHaveValue('Message kept after refusal')
      expect(await (await traveler.request.get('/api/v1/me/applications')).json()).toHaveLength(0)
      await confirmFromMailpit(traveler, 'traveler')
      await apply.click()
      await expect(traveler.locator('main')).toContainText(text('Oczekujące', 'Pending'))
      expect(await (await traveler.request.get('/api/v1/me/applications')).json()).toHaveLength(1)
    } finally { await Promise.all(contexts.map(c => c.close())) }
  })

  test('resend limit shows a countdown and blocks the button ' + language, async ({ page }) => {
    const en = language === 'en', prefix = en ? '/en' : ''
    await page.goto(prefix + '/register')
    await page.locator('[name=email]').fill(`verify-limit-${Date.now()}-${language}@example.test`)
    for (const field of ['password', 'confirmation']) await page.locator('[name=' + field + ']').fill('Travel buddy testing 2027!')
    await page.locator('[type=checkbox]').check(); await page.locator('[type=submit]').click()
    const section = page.locator('section#email'), send = section.getByTestId('send-verification'), limit = section.getByTestId('verification-limit')
    for (const left of [2, 1]) {
      await send.click()
      await expect(limit).toHaveText(en ? `Emails left: ${left} of 3 per hour.` : `Pozostało wysyłek: ${left} z 3 na godzinę.`)
    }
    await send.click()
    await expect(limit).toHaveText(en ? /You can send another link in (60:00|59:\d\d)\.$/ : /Kolejny link możesz wysłać za (60:00|59:\d\d)\.$/)
    await expect(send).toBeDisabled()
    const before = await limit.innerText()
    await expect(limit).not.toHaveText(before)
    await page.reload()
    await expect(send).toBeDisabled()
    await expect(limit).toContainText('59:')
  })
}
