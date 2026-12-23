#!/usr/bin/env node
// Przygotowuje stan wyjściowy wspólnego ręcznego odbioru etapów beta (B0, B1, kolejne)
// przez publiczne API aplikacji i API Mailpit. Tylko fikcyjne konta @example.test. Niczego nie kasuje:
// istniejące konta, profile, wyprawy i zgłoszenia zostają bez zmian, więc można go uruchamiać wielokrotnie.
//
// Uruchamia go ./scripts/odbior-beta.sh.
//
// Stan po skrypcie (każde konto ma profil i kontakt):
//   Wiktor (PL, potwierdzony): otwarte „Tatry na weekend”, „Bieszczady jesienią” i „Porto walking days” (EN)
//   Pola   (PL, potwierdzona): oczekujące zgłoszenia na Tatry i Bieszczady; preferencje publiczne (tempo, doświadczenie)
//                              i dawne „tylko do porównań” (wydatki, motywacje)
//   Emma   (EN, NIEPOTWIERDZONA): szkic „Lake Como walk”; pierwszy link wysyła autor
// Konto Niny rejestruje autor w odbiorze.
//
// Nowy etap: dopisz konto, wyprawę albo zgłoszenie do list niżej. Nie zmieniaj istniejących adresów i tytułów,
// bo po nich skrypt rozpoznaje dane, które już są w bazie autora.
//
// Zmienne: SEED_PASSWORD (wymagane, min. 12 znaków), SEED_BASE_URL, SEED_MAILPIT_URL, SEED_IDS_FILE (dane dla ściągacza).
import { writeFileSync } from 'node:fs'

const base = (process.env.SEED_BASE_URL ?? 'http://localhost:3170').replace(/\/$/, '')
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

async function account(name, email, displayName, { locale = 'pl', bio, preferences, publicPreferences } = {}) {
  const s = new Session(name)
  // Najpierw logowanie: ponowne uruchomienie nie zużywa limitu rejestracji.
  const login = await s.call('POST', '/api/v1/auth/login', { email, password })
  if ([200, 204].includes(login.status)) console.log(`  użyto istniejącego konta ${email}`)
  else {
    const reg = await s.call('POST', '/api/v1/auth/register', {
      email, password, passwordConfirmation: password, locale, acceptTerms: true, termsVersion: 'local-draft-2',
    })
    if (![200, 201].includes(reg.status)) fail(`${email}: logowanie ${login.status}, rejestracja ${reg.status}. Konto istnieje z innym hasłem?`)
    console.log(`  utworzono konto ${email}`)
  }
  let me = await s.ok('GET', '/api/v1/me')
  // Tylko pusty profil: zmiany wprowadzone przez autora w odbiorze zostają.
  if (!me.profile) {
    me = await s.ok('PATCH', '/api/v1/me', {
      contacts: { contactEmail: email.replace('@', '-kontakt@') },
      profile: {
        version: 0, displayName, age: 30, languages: [locale], travelStyles: ['trekking'], bio,
        ...(preferences ? { preferences, publicPreferences } : {}),
      },
    })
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
  tatry: { owner: 'wiktor', title: 'Tatry na weekend', lang: 'pl', country: 'PL', city: 'Zakopane', from: '2027-06-11', to: '2027-06-13', itinerary: 'Dolina Pięciu Stawów i Szpiglasowa Przełęcz, dwa noclegi w schronisku.', lookingFor: 'Osoby, które lubią długie podejścia i spokojne wieczory', state: 'OPEN' },
  bieszczady: { owner: 'wiktor', title: 'Bieszczady jesienią', lang: 'pl', country: 'PL', city: 'Wetlina', from: '2027-10-08', to: '2027-10-11', itinerary: 'Połonina Wetlińska, Tarnica i jeden dzień bez planu.', lookingFor: 'Dwie, trzy osoby z własnym plecakiem', state: 'OPEN' },
  porto: { owner: 'wiktor', title: 'Porto walking days', lang: 'en', country: 'PT', city: 'Porto', from: '2027-04-22', to: '2027-04-25', itinerary: 'Three days along the Douro and the old town.', lookingFor: 'Relaxed walkers', state: 'OPEN' },
  lake: { owner: 'emma', title: 'Lake Como walk', lang: 'en', country: 'IT', city: 'Como', from: '2027-05-13', to: '2027-05-16', itinerary: 'Walking around Lake Como for four days.', lookingFor: 'One or two walkers', state: 'DRAFT' },
}
const applications = [
  { who: 'pola', trip: 'tatry', message: 'Cześć! Byłam na Szpiglasowej dwa razy, chętnie wrócę w dobrym towarzystwie.' },
  { who: 'pola', trip: 'bieszczady', message: 'Szukam spokojnego wyjazdu na jesień, mam własny sprzęt.' },
]

async function ensureTrip(owner, t) {
  const mine = (await owner.s.ok('GET', '/api/v1/me/trips')) ?? []
  const found = mine.find((x) => x.title === t.title)
  if (found) { console.log(`  wyprawa "${t.title}" już istnieje (${found.id})`); return found.id }
  const draft = await owner.s.ok('POST', '/api/v1/trips', {
    title: t.title, itinerary: t.itinerary, lookingFor: t.lookingFor, contentLanguage: t.lang,
    dateMode: 'EXACT', dateFrom: t.from, dateTo: t.to, targetPeople: 4,
    budgetMin: 500, budgetMax: 900, styles: ['trekking'], locations: [{ countryCode: t.country, city: t.city }],
  })
  if (t.state === 'OPEN') await owner.s.ok('POST', `/api/v1/trips/${draft.id}/publish`, { version: draft.version })
  console.log(`  utworzono "${t.title}" (${t.state}): ${draft.id}`)
  return draft.id
}

// Zgłoszenie w dowolnym stanie (także odrzucone przez autora) oznacza, że krok już wykonano.
async function ensureApplication(who, tripId, message, title) {
  const mine = (await who.s.ok('GET', '/api/v1/me/applications')) ?? []
  if (mine.some((x) => x.tripId === tripId)) { console.log(`  zgłoszenie ${who.email} na "${title}" już istnieje`); return }
  await who.s.ok('POST', `/api/v1/trips/${tripId}/applications`, { message, groupConsent: true })
  console.log(`  utworzono zgłoszenie ${who.email} na "${title}"`)
}

console.log(`Aplikacja: ${base}, Mailpit: ${mailpit}`)
const acc = {
  wiktor: await account('Wiktor', 'beta-wiktor@example.test', 'Wiktor', { bio: 'Organizuję małe wyjazdy w góry i na długie spacery.' }),
  pola: await account('Pola', 'beta-pola@example.test', 'Pola', {
    bio: 'Góry, schroniska i dobra herbata.',
    preferences: { pace: 'calm', experience: 'experienced', spendingLevel: 'saving', motivations: ['rest'] },
    publicPreferences: ['pace', 'experience'],
  }),
  emma: await account('Emma', 'beta-emma@example.test', 'Emma', { locale: 'en', bio: 'I like long walks near water.', preferences: { pace: 'moderate' }, publicPreferences: ['pace'] }),
}
if (!acc.emma.me.emailVerificationRequired) fail('Backend działa bez wymogu potwierdzenia e-maila. Uruchom środowisko przez ./scripts/odbior-beta.sh.')
await verifyViaMailpit(acc.wiktor)
await verifyViaMailpit(acc.pola)

const ids = { app: base, mailpit }
for (const [key, t] of Object.entries(trips)) ids[key] = await ensureTrip(acc[t.owner], t)
for (const a of applications) await ensureApplication(acc[a.who], ids[a.trip], a.message, trips[a.trip].title)

console.log('\nIdentyfikatory (do ściągacza):')
console.log(JSON.stringify(ids))
if (process.env.SEED_IDS_FILE) { writeFileSync(process.env.SEED_IDS_FILE, JSON.stringify(ids, null, 1) + '\n'); console.log(`Zapisano ${process.env.SEED_IDS_FILE}`) }
console.log('Gotowe.')
