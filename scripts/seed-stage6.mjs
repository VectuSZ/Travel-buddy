#!/usr/bin/env node
// Przygotowuje stan wyjściowy prób odbioru etapu 6 przez publiczne API aplikacji.
// Tylko fikcyjne konta @example.test. Niczego nie kasuje; istniejące konta i wyprawy są użyte ponownie.
//
// Użycie (aplikacja musi już działać, patrz docs/ACCEPTANCE.md, etap 6):
//   SEED_PASSWORD='...' SEED_DB=travel_buddy_6_manual_1203 \
//     node scripts/seed-stage6.mjs [accounts|trips|group|proposal]
//
// Poziomy są skumulowane:
//   accounts  konta ADMIN, A, B, C z profilem i kontaktem (początek 6-A, kroki 1-2)
//   trips     + "Sudety 6 OPEN" (otwarta) i "Beskidy 6 CLOSED" (zamknięta) (6-A, krok 3)
//   group     + B i C zgłoszeni z zgodą grupową, B przyjęty (6-A, krok 4, bez propozycji)
//   proposal  + A proponuje tytuł "Sudety po zmianie" (pełny stan końca 6-A)
//
// Zmienne: SEED_PASSWORD (wymagane, min. 12 znaków, nie jest zapisywane w repozytorium),
// SEED_DB (wymagane tylko do nadania roli ADMIN przez docker compose + psql),
// SEED_BASE_URL (domyślnie http://localhost:3166).
// Zgłoszeń nadużyć (6-B) nie tworzy: limit 5 prób/h/IP należy do prób autora.
import { execFileSync } from 'node:child_process'

const levels = ['accounts', 'trips', 'group', 'proposal']
const level = process.argv[2] ?? 'proposal'
if (!levels.includes(level)) fail(`Nieznany poziom "${level}". Dozwolone: ${levels.join(', ')}`)
const rank = levels.indexOf(level)
const base = (process.env.SEED_BASE_URL ?? 'http://localhost:3166').replace(/\/$/, '')
const password = process.env.SEED_PASSWORD ?? ''
if (password.length < 12) fail('Ustaw SEED_PASSWORD (min. 12 znaków) w środowisku.')
const db = process.env.SEED_DB ?? ''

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
  async ok(method, path, data, expected = [200, 201, 204]) {
    const response = await this.call(method, path, data)
    if (!expected.includes(response.status)) fail(`${this.name}: ${method} ${path} -> ${response.status} ${await response.text()}`)
    return response.status === 204 ? null : response.json().catch(() => null)
  }
}

async function account(name, email, displayName) {
  const s = new Session(name)
  const reg = await s.call('POST', '/api/v1/auth/register', {
    email, password, passwordConfirmation: password, locale: 'pl', acceptTerms: true, termsVersion: 'local-draft-2',
  })
  if (reg.status === 201 || reg.status === 200) console.log(`  utworzono konto ${email}`)
  else {
    const login = await s.call('POST', '/api/v1/auth/login', { email, password })
    if (login.status !== 200) fail(`${email}: rejestracja ${reg.status}, logowanie ${login.status}. Konto istnieje z innym hasłem? Użyj właściwego SEED_PASSWORD.`)
    console.log(`  użyto istniejącego konta ${email}`)
  }
  const me = await (await s.call('GET', '/api/v1/me')).json()
  if (displayName && !me.profile?.displayName) {
    await s.ok('PATCH', '/api/v1/me/profile', { version: me.profile?.version ?? 0, displayName, age: 30, languages: ['pl'], travelStyles: ['trekking'], bio: 'Lubię góry' })
    await s.ok('PUT', '/api/v1/me/contacts', { contactEmail: email.replace('@', '-kontakt@') })
  }
  return { s, id: me.userId, email }
}

const tripFields = (title) => ({
  title, itinerary: 'Spacer doliną', lookingFor: 'Towarzysze marszu', contentLanguage: 'pl',
  dateMode: 'EXACT', dateFrom: '2027-07-10', dateTo: '2027-07-12', targetPeople: 3,
  budgetMin: 100, budgetMax: 300, styles: ['trekking'], locations: [{ countryCode: 'PL', city: 'Karpacz' }],
})

async function ensureTrip(a, title, close) {
  const mine = (await a.s.ok('GET', '/api/v1/me/trips')) ?? []
  const found = mine.find((t) => t.title === title)
  if (found) { console.log(`  wyprawa "${title}" już istnieje (${found.id})`); return found.id }
  const draft = await a.s.ok('POST', '/api/v1/trips', tripFields(title))
  const published = await a.s.ok('POST', `/api/v1/trips/${draft.id}/publish`, { version: draft.version })
  if (close) await a.s.ok('POST', `/api/v1/trips/${draft.id}/close`, { version: published.version })
  console.log(`  utworzono "${title}"${close ? ' (CLOSED)' : ' (OPEN)'}: ${draft.id}`)
  return draft.id
}

console.log(`Poziom: ${level}, aplikacja: ${base}`)
const admin = await account('M', 'odbior6-admin@example.test', null)
const a = await account('A', 'odbior6-a@example.test', 'Ada6')
const b = await account('B', 'odbior6-b@example.test', 'Bartek6')
const c = await account('C', 'odbior6-c@example.test', 'Celina6')

if (db) {
  // Rola ADMIN tylko dla jednego konta z tego skryptu, dopasowanie po UUID i e-mailu.
  const sql = `UPDATE users SET role='ADMIN' WHERE id='${admin.id}' AND email='${admin.email}' RETURNING id, role;`
  const out = execFileSync('docker', ['compose', 'exec', '-T', 'postgres', 'sh', '-c', `psql -U "$POSTGRES_USER" -d '${db.replace(/[^A-Za-z0-9_]/g, '')}'`], { input: sql, encoding: 'utf8' })
  console.log('  ADMIN:', out.trim().split('\n').slice(-3).join(' | '))
} else console.log('  SEED_DB nie ustawiono: rolę ADMIN nadaj ręcznie (docs/ACCEPTANCE.md, "Przygotowanie innego lokalnego ADMIN").')

if (rank >= 1) {
  var sudety = await ensureTrip(a, 'Sudety 6 OPEN', false)
  await ensureTrip(a, 'Beskidy 6 CLOSED', true)
}
if (rank >= 2) {
  for (const [who, message] of [[b, 'Mam mapę'], [c, 'Znam szlak']]) {
    await who.s.ok('POST', `/api/v1/trips/${sudety}/applications`, { message, groupConsent: true }, [200, 201, 409])
  }
  const list = (await a.s.ok('GET', `/api/v1/trips/${sudety}/applications`)) ?? []
  const mineB = (await b.s.ok('GET', '/api/v1/me/applications')) ?? []
  const appB = mineB.find((x) => x.tripId === sudety)
  if (!appB) fail('Nie znaleziono zgłoszenia B (sprawdź kształt odpowiedzi /me/applications).')
  if (appB.status === 'PENDING') await a.s.ok('POST', `/api/v1/applications/${appB.id}/accept`, undefined)
  console.log(`  B: zgłoszenie ${appB.id}, C oczekuje (zgłoszeń widocznych dla A: ${list.length})`)
}
if (rank >= 3) {
  const trip = await a.s.ok('GET', `/api/v1/me/trips/${sudety}`)
  const r = await a.s.call('PATCH', `/api/v1/trips/${sudety}`, { version: trip.version, title: 'Sudety po zmianie' })
  console.log(`  propozycja tytułu "Sudety po zmianie": HTTP ${r.status}`)
}
console.log('Gotowe. Zaloguj się w osobnych profilach przeglądarki kontami odbior6-*@example.test.')
