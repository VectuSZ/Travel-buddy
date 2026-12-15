#!/usr/bin/env node
// Przygotowuje stan wyjściowy ręcznego odbioru etapu 7B (dokumenty, cookies, SEO) przez publiczne API aplikacji.
// Tylko fikcyjne konta @example.test. Niczego nie kasuje; istniejące konta i wyprawy są użyte ponownie.
//
// Użycie (aplikacja musi już działać, patrz docs/ACCEPTANCE.md, etap 7B):
//   SEED_PASSWORD='...' SEED_DB=travel_buddy_7b_manual_1213 SEED_BASE_URL=http://localhost:3168 \
//     node scripts/seed-stage7b.mjs
//
// Stan po skrypcie:
//   M odbior7b-admin (ADMIN, "Moderator7B")
//   A odbior7b-a ("Agata7B"): "Odbiór 7B Bieszczady" (PL, OPEN, B przyjęty), "Odbiór 7B Lisbon walk" (EN, OPEN),
//     "Odbiór 7B Mazury" (PL, CLOSED), "Odbiór 7B szkic" (DRAFT)
//   B odbior7b-b ("Borys7B"): uczestnik Bieszczad; "Odbiór 7B ukryta" (PL, ukryta przez M)
// Limit 3 publikacji dziennie na organizatora (trips.publish-per-day), dlatego ukrytą wyprawę publikuje B.
// Rejestracje z prób 7B-00 i 7B-06 wykonuje autor ręcznie.
//
// Zmienne: SEED_PASSWORD (wymagane, min. 12 znaków, nie jest zapisywane w repozytorium),
// SEED_DB (wymagane do nadania roli ADMIN przez docker compose + psql),
// SEED_BASE_URL (domyślnie http://localhost:3168).
import { execFileSync } from 'node:child_process'

const base = (process.env.SEED_BASE_URL ?? 'http://localhost:3168').replace(/\/$/, '')
const password = process.env.SEED_PASSWORD ?? ''
if (password.length < 12) fail('Ustaw SEED_PASSWORD (min. 12 znaków) w środowisku.')
const db = (process.env.SEED_DB ?? '').replace(/[^A-Za-z0-9_]/g, '')
if (!db) fail('Ustaw SEED_DB (baza odbioru), potrzebne do nadania roli ADMIN.')

function fail(message) { console.error(message); process.exit(1) }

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
    return response.status === 204 ? null : response.json().catch(() => null)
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
  const me = await (await s.call('GET', '/api/v1/me')).json()
  if (!me.profile?.displayName) {
    await s.ok('PATCH', '/api/v1/me/profile', { version: me.profile?.version ?? 0, displayName, age: 30, languages: [locale], travelStyles: ['trekking'], bio: 'Lubię góry' })
    await s.ok('PUT', '/api/v1/me/contacts', { contactEmail: email.replace('@', '-kontakt@') })
  }
  return { s, id: me.userId, email }
}

const trips = {
  bieszczady: { title: 'Odbiór 7B Bieszczady', lang: 'pl', country: 'PL', city: 'Ustrzyki Górne', itinerary: 'Połonina Wetlińska i Caryńska, nocleg w schronisku.', lookingFor: 'Dwie osoby z doświadczeniem w górach', state: 'OPEN' },
  lisbon: { title: 'Odbiór 7B Lisbon walk', lang: 'en', country: 'PT', city: 'Lisbon', itinerary: 'Three days walking through Alfama, Belém and the coast.', lookingFor: 'Relaxed walkers', state: 'OPEN' },
  mazury: { title: 'Odbiór 7B Mazury', lang: 'pl', country: 'PL', city: 'Giżycko', itinerary: 'Spływ kajakowy po jeziorach.', lookingFor: 'Osoby lubiące wodę', state: 'CLOSED' },
  szkic: { title: 'Odbiór 7B szkic', lang: 'pl', country: 'PL', city: 'Kraków', itinerary: 'Wersja robocza.', lookingFor: 'Nikogo jeszcze', state: 'DRAFT' },
  ukryta: { title: 'Odbiór 7B ukryta', lang: 'pl', country: 'PL', city: 'Zakopane', itinerary: 'Wyprawa ukryta przez moderację.', lookingFor: 'Nikogo', state: 'HIDDEN' },
}

async function ensureTrip(owner, t, admin) {
  const mine = (await owner.s.ok('GET', '/api/v1/me/trips')) ?? []
  const found = mine.find((x) => x.title === t.title)
  if (found) { console.log(`  wyprawa "${t.title}" już istnieje (${found.id})`); return found.id }
  const draft = await owner.s.ok('POST', '/api/v1/trips', {
    title: t.title, itinerary: t.itinerary, lookingFor: t.lookingFor, contentLanguage: t.lang,
    dateMode: 'EXACT', dateFrom: '2027-09-10', dateTo: '2027-09-13', targetPeople: 4,
    budgetMin: 500, budgetMax: 900, styles: ['trekking'], locations: [{ countryCode: t.country, city: t.city }],
  })
  if (t.state !== 'DRAFT') {
    const published = await owner.s.ok('POST', `/api/v1/trips/${draft.id}/publish`, { version: draft.version })
    if (t.state === 'CLOSED') await owner.s.ok('POST', `/api/v1/trips/${draft.id}/close`, { version: published.version })
    if (t.state === 'HIDDEN') await admin.s.ok('POST', `/api/v1/admin/trips/${draft.id}/hide`, { reason: 'Odbiór 7B: wyprawa ukryta do sprawdzenia 404' })
  }
  console.log(`  utworzono "${t.title}" (${t.state}): ${draft.id}`)
  return draft.id
}

console.log(`Aplikacja: ${base}, baza: ${db}`)
const m = await account('M', 'odbior7b-admin@example.test', 'Moderator7B')
const a = await account('A', 'odbior7b-a@example.test', 'Agata7B')
const b = await account('B', 'odbior7b-b@example.test', 'Borys7B')

const sql = `UPDATE users SET role='ADMIN' WHERE id='${m.id}' AND email='${m.email}' RETURNING id, role;`
const out = execFileSync('docker', ['compose', 'exec', '-T', 'postgres', 'sh', '-c', `psql -U "$POSTGRES_USER" -d '${db}'`], { input: sql, encoding: 'utf8' })
console.log('  ADMIN:', out.trim().split('\n').slice(-3).join(' | '))

const ids = {}
for (const [key, t] of Object.entries(trips)) ids[key] = await ensureTrip(key === 'ukryta' ? b : a, t, m)

const mineB = (await b.s.ok('GET', '/api/v1/me/applications')) ?? []
let appB = mineB.find((x) => x.tripId === ids.bieszczady)
if (!appB) appB = await b.s.ok('POST', `/api/v1/trips/${ids.bieszczady}/applications`, { message: 'Chętnie pojadę w Bieszczady', groupConsent: true })
if (appB.status === 'PENDING') await a.s.ok('POST', `/api/v1/applications/${appB.id}/accept`, undefined)
console.log(`  B przyjęty na Bieszczady (zgłoszenie ${appB.id})`)

console.log('\nIdentyfikatory (do ściągacza):')
console.log(JSON.stringify({ ...ids, profileA: a.id, profileB: b.id, profileM: m.id }))
console.log('Gotowe.')
