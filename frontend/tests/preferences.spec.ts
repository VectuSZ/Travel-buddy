import { test, expect } from '@playwright/test'

// Stage B0: filled "How I travel" fields are public, comparison-only values saved earlier need a confirmation,
// and phone verification is not visible anywhere. Default flags on both sides.
for (const language of ['pl', 'en']) {
  test('public travel preferences and hidden features ' + language, async ({ page, browser }) => {
    test.setTimeout(90_000)
    const en = language === 'en', prefix = en ? '/en' : '', text = (pl: string, english: string) => en ? english : pl
    const baseURL = process.env.E2E_BASE_URL || 'http://localhost:3000'
    if (en) await page.setViewportSize({ width: 390, height: 844 })
    await page.goto(prefix + '/register')
    await page.locator('[name=email]').fill(`prefs-${Date.now()}-${language}@example.test`)
    for (const field of ['password', 'confirmation']) await page.locator('[name=' + field + ']').fill('Travel buddy testing 2027!')
    await page.locator('[type=checkbox]').check(); await page.locator('[type=submit]').click()
    await page.locator('[name=displayName]').fill('Preference tester')
    await page.locator('[name=age]').fill('32'); await page.locator('[name=languages][value=pl]').check()
    await page.locator('[name=travelStyles][value=trekking]').check()
    const section = page.locator('#preferences')
    const save = async () => { await page.locator('#contacts [type=submit]').click(); await expect(page.locator('#contacts [role=status]')).toBeVisible() }

    // The editor says who sees the answers before saving and offers no visibility switch.
    await section.locator('summary').click()
    await expect(section).toContainText(text('zobaczy każdy na Twoim profilu publicznym', 'Anyone can see the fields you fill in and save'))
    await expect(section.locator('[name^=public-],[name^=publish-]')).toHaveCount(0)
    await expect(section).not.toContainText(/porównań|comparison/i)
    await section.locator('[name=pace]').selectOption('calm')
    await section.locator('[name=motivations][value=nature]').check()
    await save()

    const id = (await (await page.request.get('/api/v1/me')).json()).userId
    const guestContext = await browser.newContext({ baseURL }), guest = await guestContext.newPage()
    try {
      const dto = async () => (await (await guest.request.get('/api/v1/profiles/' + id)).json()).preferences
      const profile = guest.locator('.traveler-profile .prefs'), url = prefix + '/profiles/' + id
      expect(await dto()).toEqual({ pace: 'calm', motivations: ['nature'] })
      await guest.goto(url)
      await expect(profile).toContainText(text('Spokojne', 'Relaxed')); await expect(profile).toContainText(text('Kontakt z naturą', 'Being in nature'))

      // Clearing a field removes it from the public profile.
      await section.locator('[name=motivations][value=nature]').uncheck(); await save()
      expect(await dto()).toEqual({ pace: 'calm' })

      // A value saved earlier as "comparison only" (the API still supports it).
      const csrf = await (await page.request.get('/api/v1/auth/csrf')).json()
      const version = (await (await page.request.get('/api/v1/me')).json()).profile.version
      expect((await page.request.patch('/api/v1/me/profile', { headers: { 'X-CSRF-TOKEN': csrf.token, Origin: baseURL }, data: { version, preferences: { pace: 'calm', spendingLevel: 'saving' }, publicPreferences: ['pace'] } })).status()).toBe(200)
      await page.reload()
      const publish = section.locator('[name=publish-spendingLevel]')
      await expect(publish).toBeVisible(); await expect(publish).not.toBeChecked() // the section opens by itself
      await expect(section.locator('[name^=publish-]')).toHaveCount(1)
      await expect(section).toContainText(text('Widzisz ją tylko Ty.', 'Only you can see it.'))
      // Saving other changes, or even a new answer, is not a confirmation.
      await section.locator('[name=groupSize]').selectOption('two')
      await section.locator('[name=spendingLevel]').selectOption('comfort'); await save()
      expect(await dto()).toEqual({ pace: 'calm', groupSize: 'two' })
      const html = await (await guest.request.get(url)).text()
      expect(html).not.toMatch(/spendingLevel"|Komfortowy|Comfortable/)
      expect((await (await page.request.get('/api/v1/me')).json()).profile.preferences.spendingLevel).toBe('comfort')
      await expect(publish).toBeVisible()
      await publish.check(); await save()
      await expect(publish).toHaveCount(0)
      expect(await dto()).toEqual({ pace: 'calm', groupSize: 'two', spendingLevel: 'comfort' })
      await guest.goto(url); await expect(profile).toContainText(text('Komfortowy', 'Comfortable'))

      // Phone verification is hidden on the account page, in the policy and in the API.
      await expect(page.locator('#phone')).toHaveCount(0)
      const missing = await page.request.post('/api/v1/me/phone-verification', { headers: { 'X-CSRF-TOKEN': csrf.token, Origin: baseURL }, data: { phone: '+48600123142' } })
      expect(missing.status()).toBe(404)
      await guest.goto(prefix + '/privacy')
      await expect(guest.locator('main')).not.toContainText(text('Potwierdzenie telefonu', 'Phone confirmation'))
      await expect(guest.locator('main')).toContainText(text('widzi każdy na profilu podróżnika', 'Anyone can see the fields you fill in and save'))
      expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
    } finally { await guestContext.close() }
  })
}
