#!/usr/bin/env node
// Przygotowuje stan wyjściowy ręcznego odbioru etapów 8.0 i 8A1 (nazwa produktu, potwierdzenie e-maila)
// przez publiczne API aplikacji i API Mailpit. Tylko fikcyjne konta @example.test. Niczego nie kasuje;
// istniejące konta i wyprawy są użyte ponownie. Nie zmienia ról ani niczego w bazie poza API.
//
// Użycie (aplikacja musi już działać z włączonym wymogiem potwierdzenia, patrz docs/ACCEPTANCE.md, etap 8.0 i 8A1):
//   SEED_PASSWORD='...' SEED_BASE_URL=http://localhost:3169 SEED_MAILPIT_URL=http://localhost:8025 \
//     SEED_IDS_FILE=../odbior-narzedzia/tester8a1/ids.json node scripts/seed-stage8a1.mjs
//
// Stan po skrypcie:
//   V odbior8a1-v ("Wiktor8A", PL): adres POTWIERDZONY (link z Mailpit), wyprawy "Odbiór 8A1 Tatry" (PL, OPEN)
//     i "Odbiór 8A1 Porto walk" (EN, OPEN)
//   U odbior8a1-u ("Ula8A", PL): adres NIEPOTWIERDZONY, profil i kontakt gotowe, szkic "Odbiór 8A1 Beskidy (szkic Uli)"
//   W odbior8a1-w ("Wera8A", PL): adres NIEPOTWIERDZONY, profil i kontakt gotowe (próby linków i limitu)
//   E odbior8a1-en ("Emma8A", EN): adres NIEPOTWIERDZONY, profil i kontakt gotowe, szkic "Odbiór 8A1 Lake walk draft"
// U, W i E nie dostają żadnego linku od skryptu: pierwszy link wysyła autor w odbiorze.
// Rejestrację nowego konta (próba 8A1-01) wykonuje autor ręcznie.
//
// Zmienne: SEED_PASSWORD (wymagane, min. 12 znaków, nie jest zapisywane w repozytorium),
// SEED_BASE_URL (domyślnie http://localhost:3169), SEED_MAILPIT_URL (domyślnie http://localhost:8025),
// SEED_IDS_FILE (opcjonalnie: plik JSON z identyfikatorami dla ściągacza).
import { writeFileSync } from 'node:fs'

const base = (process.env.SEED_BASE_URL ?? 'http://localhost:3169').replace(/\/$/, '')
const mailpit = (process.env.SEED_MAILPIT_URL ?? 'http://localhost:8025').replace(/\/$/, '')
const password = process.env.SEED_PASSWORD ?? ''
if (password.length < 12) fail('Ustaw SEED_PASSWORD (min. 12 znaków) w środowisku.')

function fail(message) { console.error(message); process.exit(1) }
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

class Session {
  constructor(name) { this.name = name; this.cookies = new Map() }
  async call(method, path, data) {
    const headers = { Origin: base, Cookie: [...this.cookies].map(([k, v]) => `${k}=${v}`).join('; ') }
    if (method !== 'GET') {
      const csrf = await this.raw('GET', '/api/v1/auth/csrf', undefined, headers)
      headers['X-CSRF-TOKEN'] = (await csrf.json()).token
      headers.Cookie = [...this.cookies].map(([k, v]) => `${k}=${v}`).join('; ')
    }
    return this.raw(method, path, data, headers)
  }
  async raw(method, path, data, headers) {
    const response = await fetch(base + path, {
      method, redirect: 'manual',
      headers: { ...headers, ...(data === undefined ? {} : { 'Content-Type': 'application/json' }) },
      body: data === undefined ? undefined : JSON.stringify(data),
    })
    for (const line of response.headers.getSetCookie()) {
      const [pair] = line.split(';'); const i = pair.indexOf('=')
      this.cookies.set(pair.slice(0, i), pair.slice(i + 1))
    }
    return response
  }
  async ok(method, path, data, expected = [200, 201, 202, 204]) {
    const response = await this.call(method, path, data)
    if (!expected.includes(response.status)) fail(`${this.name}: ${method} ${path} -> ${response.status} ${await response.text()}`)
    return response.status === 204 || response.status === 202 ? null : response.json().catch(() => null)
  }
}

async function account(name, email, displayName, locale = 'pl') {
  const s = new Session(name)
  const reg = await s.call('POST', '/api/v1/auth/register', {
    email, password, passwordConfirmation: password, locale, acceptTerms: true, termsVersion: 'local-draft-2',
  })
  if (reg.status === 201 || reg.status === 200) console.log(`  utworzono konto ${email}`)
  else {
    const login = await s.call('POST', '/api/v1/auth/login', { email, password })
    if (![200, 204].includes(login.status)) fail(`${email}: rejestracja ${reg.status}, logowanie ${login.status}. Konto istnieje z innym hasłem?`)
    console.log(`  użyto istniejącego konta ${email}`)
  }
  let me = await (await s.call('GET', '/api/v1/me')).json()
  if (!me.profile?.displayName) {
    await s.ok('PATCH', '/api/v1/me/profile', { version: me.profile?.version ?? 0, displayName, age: 30, languages: [locale], travelStyles: ['trekking'], bio: locale === 'en' ? 'I like long walks' : 'Lubię góry' })
    await s.ok('PUT', '/api/v1/me/contacts', { contactEmail: email.replace('@', '-kontakt@') })
    me = await (await s.call('GET', '/api/v1/me')).json()
  }
  return { s, id: me.userId, email, me }
}

// Link weryfikacyjny trafia do Mailpit; token jest w fragmencie adresu (#token=...).
async function verifyViaMailpit(acc) {
  if (acc.me.emailVerified) { console.log(`  ${acc.email}: adres już potwierdzony`); return }
  const since = Date.now()
  const sent = await acc.s.call('POST', '/api/v1/me/email-verification')
  if (sent.status !== 202) fail(`${acc.email}: wysyłka linku -> ${sent.status} ${await sent.text()}`)
  for (let attempt = 0; attempt < 20; attempt++) {
    await sleep(500)
    const search = await fetch(`${mailpit}/api/v1/search?query=${encodeURIComponent(`to:"${acc.email}"`)}&limit=5`)
    if (!search.ok) fail(`Mailpit ${mailpit} nie odpowiada (${search.status}). Czy kontener mailpit działa?`)
    const fresh = ((await search.json()).messages ?? []).filter((m) => Date.parse(m.Created) >= since - 2000)
    for (const m of fresh) {
      const body = await (await fetch(`${mailpit}/api/v1/message/${m.ID}`)).json()
      const token = /#token=([A-Za-z0-9_-]{43})/.exec(body.Text ?? '')?.[1]
      if (!token) continue
      await new Session('confirm').ok('POST', '/api/v1/auth/email-verification/confirm', { token })
      console.log(`  ${acc.email}: adres potwierdzony linkiem z Mailpit`)
      return
    }
  }
  fail(`${acc.email}: w Mailpit nie ma linku potwierdzającego po 10 s.`)
}

const trips = {
  tatry: { owner: 'v', title: 'Odbiór 8A1 Tatry', lang: 'pl', country: 'PL', city: 'Zakopane', itinerary: 'Dolina Pięciu Stawów i Rysy, dwa noclegi w schronisku.', lookingFor: 'Osoby z doświadczeniem w górach', state: 'OPEN' },
  porto: { owner: 'v', title: 'Odbiór 8A1 Porto walk', lang: 'en', country: 'PT', city: 'Porto', itinerary: 'Three days along the Douro and the old town.', lookingFor: 'Relaxed walkers', state: 'OPEN' },
  beskidy: { owner: 'u', title: 'Odbiór 8A1 Beskidy (szkic Uli)', lang: 'pl', country: 'PL', city: 'Szczyrk', itinerary: 'Skrzyczne i Barania Góra w jeden weekend.', lookingFor: 'Dwie osoby na weekend', state: 'DRAFT' },
  lake: { owner: 'e', title: 'Odbiór 8A1 Lake walk draft', lang: 'en', country: 'IT', city: 'Como', itinerary: 'Walking around Lake Como for four days.', lookingFor: 'One or two walkers', state: 'DRAFT' },
}

async function ensureTrip(owner, t) {
  const mine = (await owner.s.ok('GET', '/api/v1/me/trips')) ?? []
  const found = mine.find((x) => x.title === t.title)
  if (found) { console.log(`  wyprawa "${t.title}" już istnieje (${found.id})`); return found.id }
  const draft = await owner.s.ok('POST', '/api/v1/trips', {
    title: t.title, itinerary: t.itinerary, lookingFor: t.lookingFor, contentLanguage: t.lang,
    dateMode: 'EXACT', dateFrom: '2027-08-12', dateTo: '2027-08-15', targetPeople: 4,
    budgetMin: 500, budgetMax: 900, styles: ['trekking'], locations: [{ countryCode: t.country, city: t.city }],
  })
  if (t.state === 'OPEN') await owner.s.ok('POST', `/api/v1/trips/${draft.id}/publish`, { version: draft.version })
  console.log(`  utworzono "${t.title}" (${t.state}): ${draft.id}`)
  return draft.id
}

console.log(`Aplikacja: ${base}, Mailpit: ${mailpit}`)
const acc = {
  v: await account('V', 'odbior8a1-v@example.test', 'Wiktor8A'),
  u: await account('U', 'odbior8a1-u@example.test', 'Ula8A'),
  w: await account('W', 'odbior8a1-w@example.test', 'Wera8A'),
  e: await account('E', 'odbior8a1-en@example.test', 'Emma8A', 'en'),
}
if (!acc.u.me.emailVerificationRequired) fail('Backend działa bez wymogu potwierdzenia e-maila. Uruchom go z -Dauth.email-verification.required=true (ACCEPTANCE.md).')
for (const k of ['u', 'w', 'e']) if (acc[k].me.emailVerified) console.warn(`  UWAGA: ${acc[k].email} ma już potwierdzony adres; scenariusze z tym kontem będą nieaktualne.`)
await verifyViaMailpit(acc.v)

const ids = {}
for (const [key, t] of Object.entries(trips)) ids[key] = await ensureTrip(acc[t.owner], t)
ids.profileV = acc.v.id; ids.profileU = acc.u.id; ids.profileW = acc.w.id; ids.profileE = acc.e.id

console.log('\nIdentyfikatory (do ściągacza):')
console.log(JSON.stringify(ids))
if (process.env.SEED_IDS_FILE) { writeFileSync(process.env.SEED_IDS_FILE, JSON.stringify(ids, null, 1) + '\n'); console.log(`Zapisano ${process.env.SEED_IDS_FILE}`) }
console.log('Gotowe.')
