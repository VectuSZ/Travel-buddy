#!/usr/bin/env node
// Przygotowuje stan wyjściowy ręcznego odbioru etapu 7A (usuwanie konta) przez publiczne API aplikacji.
// Tylko fikcyjne konta @example.test. Niczego nie kasuje; istniejące konta, wyprawy i zgłoszenia są użyte ponownie.
//
// Użycie (aplikacja musi już działać, patrz docs/ACCEPTANCE.md, etap 7A):
//   SEED_PASSWORD='...' SEED_DB=travel_buddy_7a_manual_1211 SEED_BASE_URL=http://localhost:3167 \
//     node scripts/seed-stage7a.mjs
//
// Stan po skrypcie:
//   M odbior7a-admin  (ADMIN, profil "Moderator7A")
//   A odbior7a-a      ("Anna7A"): "Odbiór 7A Tatry" (OPEN, limit 2 łącznie z A, B przyjęty, propozycja tytułu
//                     "Tatry po zmianie" czeka na głos B) oraz "Odbiór 7A Pieniny" (OPEN, limit 4, bez uczestników)
//   B odbior7a-b      ("Bartek7A"): uczestnik Tatr; zgłosił nadużycie wyprawy "Odbiór 7A Pieniny"
//   C odbior7a-c      ("Celina7A"): bez zgłoszeń na wyprawy; zgłosiła nadużycie profilu B
//   E odbior7a-e      ("Bart7A", interfejs EN): własna wyprawa "7A English trip" (OPEN)
//
// Zmienne: SEED_PASSWORD (wymagane, min. 12 znaków, nie jest zapisywane w repozytorium),
// SEED_DB (wymagane do nadania roli ADMIN przez docker compose + psql),
// SEED_BASE_URL (domyślnie http://localhost:3167).
// Zgłoszenia nadużyć zużywają 2 z 5 prób/h/IP; restart backendu zeruje licznik.
import { execFileSync } from 'node:child_process'

const base = (process.env.SEED_BASE_URL ?? 'http://localhost:3167').replace(/\/$/, '')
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

async function ensureTrip(owner, title, targetPeople, lang = 'pl') {
  const mine = (await owner.s.ok('GET', '/api/v1/me/trips')) ?? []
  const found = mine.find((t) => t.title === title)
  if (found) { console.log(`  wyprawa "${title}" już istnieje (${found.id})`); return found.id }
  const draft = await owner.s.ok('POST', '/api/v1/trips', {
    title, itinerary: lang === 'en' ? 'A walk in the valley' : 'Przejście doliną i grań', lookingFor: lang === 'en' ? 'Hiking partners' : 'Towarzysze marszu',
    contentLanguage: lang, dateMode: 'EXACT', dateFrom: '2027-08-14', dateTo: '2027-08-16', targetPeople,
    budgetMin: 200, budgetMax: 600, styles: ['trekking'], locations: [{ countryCode: 'PL', city: 'Zakopane' }],
  })
  await owner.s.ok('POST', `/api/v1/trips/${draft.id}/publish`, { version: draft.version })
  console.log(`  utworzono "${title}" (OPEN, limit ${targetPeople}): ${draft.id}`)
  return draft.id
}

async function report(who, target) {
  const { token } = await who.s.ok('POST', '/api/v1/reports/challenge', {})
  await who.s.ok('POST', '/api/v1/reports', {
    reporterName: '', reporterEmail: '', category: 'OTHER', goodFaith: true, token,
    description: target.description, targetTripId: target.trip ?? null, targetUserId: target.user ?? null,
    targetUrl: target.trip ? `/trips/${target.trip}` : `/profiles/${target.user}`,
  })
  console.log(`  zgłoszenie nadużycia: ${target.description}`)
}

console.log(`Aplikacja: ${base}, baza: ${db}`)
const m = await account('M', 'odbior7a-admin@example.test', 'Moderator7A')
const a = await account('A', 'odbior7a-a@example.test', 'Anna7A')
const b = await account('B', 'odbior7a-b@example.test', 'Bartek7A')
const c = await account('C', 'odbior7a-c@example.test', 'Celina7A')
const e = await account('E', 'odbior7a-e@example.test', 'Bart7A', 'en')

// Rola ADMIN tylko dla jednego konta z tego skryptu, dopasowanie po UUID i e-mailu.
const sql = `UPDATE users SET role='ADMIN' WHERE id='${m.id}' AND email='${m.email}' RETURNING id, role;`
const out = execFileSync('docker', ['compose', 'exec', '-T', 'postgres', 'sh', '-c', `psql -U "$POSTGRES_USER" -d '${db}'`], { input: sql, encoding: 'utf8' })
console.log('  ADMIN:', out.trim().split('\n').slice(-3).join(' | '))

const tatry = await ensureTrip(a, 'Odbiór 7A Tatry', 2)
const pieniny = await ensureTrip(a, 'Odbiór 7A Pieniny', 4)
await ensureTrip(e, '7A English trip', 3, 'en')

const mineB = (await b.s.ok('GET', '/api/v1/me/applications')) ?? []
let appB = mineB.find((x) => x.tripId === tatry)
if (!appB) appB = await b.s.ok('POST', `/api/v1/trips/${tatry}/applications`, { message: 'Chętnie dołączę, mam doświadczenie w Tatrach', groupConsent: true })
if (appB.status === 'PENDING') await a.s.ok('POST', `/api/v1/applications/${appB.id}/accept`, undefined)
console.log(`  B przyjęty na Tatry (zgłoszenie ${appB.id})`)

const trip = await a.s.ok('GET', `/api/v1/me/trips/${tatry}`)
if (trip.title === 'Odbiór 7A Tatry') {
  const r = await a.s.call('PATCH', `/api/v1/trips/${tatry}`, { version: trip.version, title: 'Tatry po zmianie' })
  console.log(`  propozycja tytułu "Tatry po zmianie": HTTP ${r.status}`)
}

const reports = (await m.s.ok('GET', '/api/v1/admin/reports?type=ALL&status=ALL&target=ALL')) ?? []
if (!reports.some((x) => x.description === '7A: B zgłasza Pieniny')) await report(b, { trip: pieniny, description: '7A: B zgłasza Pieniny' })
if (!reports.some((x) => x.description === '7A: C zgłasza profil B')) await report(c, { user: b.id, description: '7A: C zgłasza profil B' })

console.log('\nAdresy:')
console.log(`  Tatry:   ${base}/trips/${tatry}`)
console.log(`  Pieniny: ${base}/trips/${pieniny}`)
console.log(`  profile: A ${base}/profiles/${a.id}  B ${base}/profiles/${b.id}  C ${base}/profiles/${c.id}  E ${base}/profiles/${e.id}`)
console.log('Gotowe.')
