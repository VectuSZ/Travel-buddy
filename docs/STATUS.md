# Status projektu

## 23 grudnia 2026 — etap B2 zaimplementowany, ręczny odbiór odłożony

Zmiana hasła po zalogowaniu i usuwanie wyprawy przez organizatora (PL/EN), według PLAN-BETA i zatwierdzonej decyzji D-2. Nowa migracja **V27** (`removed_trips`). Nowe endpointy `POST /me/password` i `DELETE /trips/{id}` są w proxy Nuxta. Decyzje: DECISIONS.md.

**Poprawki z próby B0/B1:** strona zgłoszeń organizatora pokazuje licznik dopiero, gdy zna obie wartości; „Wiadomość do organizatora” ma 5 wierszy i pełną szerokość; × stoi w rogu we wszystkich pływających komunikatach. Ściągacz `testerBeta` nie opisywał tych szczegółów, więc nie wymagał zmian.

**Wyniki (macOS, Docker Postgres 17.6):** backend 124/124 na nowej bazie, w tym nowe `TripDeletionTest` (11) i `PasswordChangeTest` (5). V27 zastosowana na kopii bazy `travel_buddy_6_manual_1208`, z walidacją Hibernate i bez zmiany liczby rekordów. Typecheck i build zaliczone, słowniki PL/EN 556/556. E2E na zbudowanym Nuxt, PL i EN: `password.spec.ts`, `trip-deletion.spec.ts`, `applications.spec.ts`, `notifications.spec.ts`; dodatkowo `moderation.spec.ts` przed ostatnią drobną zmianą w „Moich wyprawach”. `applications.spec.ts` PL przeszedł dopiero w powtórce na nowej bazie: za pierwszym razem panel propozycji nie pokazał się w 5 s, w tym samym kroku co przy B1 (komputer był obciążony; przyczyny nie ustalono). Główna ścieżka przejrzana na zrzutach w Chromium (PL, 1100 px); baner także na 390 px, z odmową zasymulowaną w przeglądarce. Pozostałych plików E2E nie uruchamiano.

**Ograniczenia:**
- moderator nie zobaczy zdjęć usuniętej wyprawy, bo pliki znikają w ciągu kilku godzin;
- z panelu nie da się zablokować organizatora usuniętej wyprawy; jest tylko link do jego profilu;
- nieudany e-mail nie jest ponawiany, a po usunięciu wyprawy nie ma też wpisu w dzwonku;
- wyprawę usuwa się z listy „Moje wyprawy”; w edytorze nie ma takiego przycisku.

**Punkt wznowienia:** etap B3, na polecenie autora. Zmiany B2 nie są zacommitowane (B1 i narzędzia odbioru: commit `b2abc68`). Scenariusze ręczne: ACCEPTANCE.md, „Odłożone odbiory”. Seeda i ściągacza nie rozbudowano o B2.

## 23 grudnia 2026 — narzędzia wspólnego odbioru B0 i B1 gotowe

Na polecenie autora (PLAN-BETA.md §0.1) powstał jeden zestaw do odbioru odłożonych etapów: `scripts/odbior-beta.sh`, `scripts/seed-beta.mjs` i ściągacz `../odbior-narzedzia/testerBeta` (port 3196, 33 kroki). Zastępują narzędzia B0, które zostają jako historia. Kod aplikacji bez zmian. Etapy B0 i B1 nadal **nieodebrane**.

**Próba (macOS, osobna baza, porty i Mailpit, już usunięte):** pierwszy start 67 s, kolejne 52–58 s bez budowania frontendu; ponowny start nie zmienia kont, wypraw, zgłoszeń, postępu ani uwag (ubywa tylko zużytych tokenów, dochodzą sesje); Ctrl+C zwalnia porty także w trakcie startu; w Chromium przeszły wszystkie kroki z klikaniem. Pełnych testów backendu i E2E nie uruchamiano ponownie. Środowisko wyłączone, bazy autora `travel_buddy_beta_manual` jeszcze nie utworzono.

**Znalezione w aplikacji (nie poprawiano):** żadnego błędu, który blokuje główną ścieżkę. Drobne:
- strona zgłoszeń organizatora przez chwilę pokazuje „0/4” zamiast „1/4”: licznik ma wartość 0, dopóki nie przyjdzie druga odpowiedź API (`my-trips/applications/[id].vue`, `load`);
- pole „Wiadomość do organizatora” ma domyślny rozmiar przeglądarki (dwie krótkie linijki), choć przyjmuje 2000 znaków;
- w banerze potwierdzenia e-maila przycisk × stoi w osobnym wierszu pod treścią zamiast w rogu.

**Punkt wznowienia:** autor uruchamia `./scripts/odbior-beta.sh` i odbiera B0 i B1 w ściągaczu albo zleca B2. Instrukcja, konta i zakres: ACCEPTANCE.md, „Odłożone odbiory”.

## 23 grudnia 2026 — etap B1 zaimplementowany, ręczny odbiór odłożony

Powiadomienia w dzwonku i e-mailem (PL/EN) o nowym zgłoszeniu, przyjęciu, odrzuceniu, zamknięciu naboru i rezygnacji uczestnika. Bez migracji (schemat V26) i bez nowych endpointów. Decyzje, w tym D-3: DECISIONS.md.

**Wyniki (macOS, Docker Postgres 17.6):** backend 108/108, uruchomiony w dwóch równoległych częściach (59 + 49) na świeżych bazach. `npm run typecheck` i `npm run build` zaliczone, słowniki PL/EN 533/533. E2E na zbudowanym Nuxt: nowe `notifications.spec.ts` PL i EN 2/2, regresja `applications.spec.ts` PL i EN 2/2. EN przeszedł dopiero w powtórce: za pierwszym razem przeciążony komputer nie zdążył pokazać panelu propozycji w 5 s. Próba w Chromium (PL 1100 px, EN 390 px) z Mailpit: treści, linki, brak prywatnych danych w anonimowym HTML i adresów w logach. Przy wyłączonym serwerze poczty zgłoszenia działały normalnie. Pozostałych plików E2E nie uruchamiano.

**Ograniczenia:**
- nieudany e-mail nie jest ponawiany;
- usunięcie konta przez uczestnika i jego blokada przez moderację nie powiadamiają organizatora (plan B1 ich nie obejmuje);
- po zalogowaniu z linku w e-mailu trzeba otworzyć zgłoszenia ponownie, bo logowanie nie wraca na poprzednią stronę.

**Punkt wznowienia:** etap B2, na polecenie autora. Zmiany B1 nie są zacommitowane. Scenariusze ręczne: ACCEPTANCE.md, „Odłożone odbiory”.

## 23 grudnia 2026 — etap B0 zaimplementowany, ręczny odbiór odłożony

Beta startuje po etapach B0–B8 z [PLAN-BETA.md](PLAN-BETA.md), a nie po całym 8A–8H (DECISIONS.md). **Etap B0** (z 8.0, 8A1 i 8B cz. 1) jest zaimplementowany i zweryfikowany technicznie, ale nieodebrany: autor odłożył ręczny odbiór do wspólnego odbioru przed B7. Bez nowych migracji (schemat pozostaje na V26).

- **8A1:** odmowa publikacji lub zgłoszenia pokazuje baner z przyciskiem wysyłki i licznikiem limitu, a po trzeciej wysyłce odliczanie. Polski temat e-maila: „{nazwa}: potwierdź adres e-mail”. Nowy `GET /api/v1/me/email-verification`.
- **Naprawiony błąd 8A1/8A2:** proxy Nuxta odrzucało endpointy potwierdzenia e-maila i telefonu (404), więc z przeglądarki nie dało się wysłać ani potwierdzić linku. Wykryły to dopiero nowe E2E.
- **8A2:** ukryte flagą wyłączoną domyślnie (API 404, brak sekcji, etykiety i akapitu w polityce). Dane i V24 zostają.
- **8B cz. 1:** wypełnione pola są publiczne i edytor o tym informuje. Przełącznik „tylko do porównań” ukryty flagą. Wcześniejsze wartości prywatne są oznaczone i publikowane dopiero po potwierdzeniu.

**Wyniki (macOS, Docker Postgres 17.6):** backend 100/100 na nowej bazie, `npm run typecheck` i `npm run build` zaliczone, słowniki PL/EN 527/527. E2E na zbudowanym Nuxt, świeże bazy `travel_buddy_b0_e2e_*_1223`: nowe `verification.spec.ts` 4/4 (z nazwą „Wspólna Droga”) i `preferences.spec.ts` 2/2, dotychczasowe testy 15/15. Sześć z nich przeszło dopiero w powtórce: auth EN, trips PL i EN przy przeciążonym komputerze; paginacja wyszukiwarki przez wyścig w samym teście (czyta adres zaraz po kliknięciu „Następna”, nie poprawiono); deletion-relations bez wymaganego `-Dprivacy.cleanup-interval=5s`; moderation na spakowanym JAR-ze, w którym symulator Turnstile celowo nie działa (przeszedł na `quarkus:dev`). Próba w Chromium PL (1100 px) i EN (390 px): baner, limit, oznaczone pole, konto bez telefonu; osobno z włączonymi flagami: pełny przepływ telefonu i 11 przełączników widoczności.

**Narzędzia odbioru B0 (zastąpione przez `odbior-beta.sh`, nigdy nieuruchomione):** `scripts/odbior-b0.sh` (całe środowisko jednym poleceniem), `scripts/seed-stageb0.mjs` (5 kont, 4 wyprawy), ściągacz `../odbior-narzedzia/testerB0` (port 3196, 42 kroki), baza `travel_buddy_b0_manual_1223`, backend 8100, frontend 3170. Tych narzędzi jeszcze nie uruchomiono, sprawdzono je statycznie. Zastępują odbiór 8.0/8A1 z 18 XII.

Zakres odłożonego odbioru: ACCEPTANCE.md, sekcja „Odłożone odbiory”. Do decyzji przy wspólnym odbiorze: wymóg potwierdzenia e-maila w profilu dev, temat e-maila moderacji.

## 18 grudnia 2026 — przygotowany odbiór 8.0 i 8A1

MVP (1–7B) odebrane (7B: 15 XII). Przygotowano ręczny odbiór DRAFT-ów **8.0** (nazwa produktu z konfiguracji, `NotificationService`, `shared.Vocabulary`, uzupełniona polityka) i **8A1** (potwierdzenie e-maila, „Na platformie od”, etykieta na profilu). Opis zakresu, ocena wymagań, plan testów T1–T4, symulacja S1–S4, środowisko i instrukcja: ACCEPTANCE.md, sekcja „Etapy 8.0 i 8A1”. Nowe narzędzia: seed `scripts/seed-stage8a1.mjs`, ściągacz `../odbior-narzedzia/tester8a1` (port 3198, 32 kroki). Środowisko: baza `travel_buddy_8a1_manual_1218`, backend 8099 z `-Dauth.email-verification.required=true` i `APP_NAME="Wspólna Droga"`, frontend 3169. **Niczego nie uruchomiono** (sprawdzono tylko składnię skryptów). Luki: brak E2E przepływu 8A1, przy odmowie jest tylko komunikat z linkiem do konta (bez banera z przyciskiem i licznikiem), temat e-maila źle odmienia nazwę. **Punkt wznowienia: autor czyta instrukcję i pisze „uruchom środowisko 8A1”, potem wykonuje odbiór w ściągaczu.**

## 13 grudnia 2026 — etap 7A odebrany, ponowny odbiór 7B przygotowany

**Etap 7B** powtórzony technicznie: typecheck i build OK, E2E 13/13 na świeżych bazach, T4 48/49 (jedyny FAIL to błąd próby). Do polityki dopisano akapit o limitach prób i Turnstile (`legal.security`). Znaleziony, **niepoprawiony** błąd: sitemap podaje adresy wypraw zakończone `/null` (kolumna `trips.slug` nie jest wypełniana); czeka na decyzję autora. Seed `scripts/seed-stage7b.mjs`, baza `travel_buddy_7b_manual_1213`, ściągacz `odbior-narzedzia/tester7b` (port 3197). Środowisko wyłączone. **15 XII: ręczny odbiór 7B 29/29**; notatka 03.6 wynikała z błędu ściągacza (zmiana tytułu wyprawy z uczestnikiem idzie do głosowania grupy), ściągacz poprawiony. Środowisko wyłączone. **15 XII: autor potwierdził odbiór etapu 7B.** Błąd sitemap `/null` poprawiony (slug liczony z tytułu). **Punkt wznowienia: etap 8 (dokończenie 8B i dalsze części wg PLAN-8), decyzja autora.**

## 12 grudnia 2026 — etap 6 odebrany, ponowny odbiór 7A przygotowany

**Etap 6 odebrany** (11 XII: ponowny odbiór poprawek 47/47, poprawka U12.2 wdrożona, autor zrezygnował z jej ponownego sprawdzenia). **Etap 7A** powtórzony technicznie po zmianach etapu 6: backend 94/94, E2E deletion PL/EN 1/1 + 1/1, deletion-relations 1/1, VERIFY-7A 0/10 + C aktywna, próba API 7A × etap 6 23/23. Środowisko ręcznego odbioru przygotowane i wyłączone: baza `travel_buddy_7a_manual_1211` z seedem (`scripts/seed-stage7a.mjs`), port 3167/8097, ściągacz `odbior-narzedzia/tester7a` (port 3198). **13 XII: przed odbiorem naprawiono luki 7A** (strona po usunięciu i błąd przy przycisku, raport zgłaszającego zachowuje cel, tłumaczenie „[removed]”, blokada usunięcia ostatniego ADMIN): backend 96/96, deletion PL/EN 1/1+1/1, deletion-relations 1/1 na świeżej bazie (wcześniejszy przebieg nie przeszedł, przyczyna nieustalona), próba API 26/26. **13 XII: ręczny odbiór 7A 31/31 OK; uwagę 03.5 (zgłoszenia bez celu mają znikać) wdrożono**: backend 96/96, deletion PL/EN 1/1+1/1, próba API 28/28. **13 XII: autor potwierdził odbiór etapu 7A** (bez decyzji o usunięciu starych osieroconych zgłoszeń, więc pozostają). **Punkt wznowienia: odbiór etapu 7B** ([ACCEPTANCE.md](ACCEPTANCE.md#ponowny-odbiór-po-poprawkach-etapu-6-1112-xii-2026)). Etap 7B czeka na odbiór po 7A. Bez commita.

## 8 grudnia 2026 — etap 8B część 1 (DRAFT przed zakończeniem odbioru MVP)

**DRAFT.** Preferencje profilu „Jak podróżuję” (11 opcjonalnych pól z PLAN-8 §7.2) z widocznością per pole: publiczne albo „tylko do porównań” (domyślnie). Nowy słownik 8 stylów podróży, `comfort` archiwalny (D5): zostaje na rekordach, które go mają, ale nie można go wybrać na nowo. Migracja V25 (addytywna: `traveler_profiles.preferences jsonb` i `public_preferences text[]` z wartościami domyślnymi). Odstępstwo od §7.3: jedna kolumna jsonb zamiast osobnych kolumn (DECISIONS.md). Polityka prywatności PL/EN ma akapit o preferencjach. Część 2 (pola wyprawy, przedział wieku, `TripEligibility`, filtry) nie jest rozpoczęta.

**Zawieszenie testów:** poprzedni pełny przebieg przekroczył 10 min bez raportu ProfilePreferencesTest. W tej sesji Docker Desktop i kontenery compose były zatrzymane; po ich ponownym uruchomieniu (`docker compose start`, ten sam wolumen) pojedynczy test i pełny zestaw zakończyły się normalnie. Poprzedniego zawieszenia nie udało się odtworzyć ani przypisać do kodu; możliwa przyczyna środowiskowa (baza zatrzymana lub uśpiona w trakcie przebiegu) jest niepotwierdzona. Osobno poprawiono błąd w teście `archivedComfortStyleIsKeptButNotSelectable`: bezpośrednia zmiana encji podbija `@Version`, więc kolejne zapisy muszą używać wersji 2–4.

**Wyniki:** backend 88/88 w 5:02 min (ProfilePreferencesTest 3, ProfileResourceTest 7), `npm run typecheck` i `npm run build` zaliczone, słowniki PL/EN 459/459. Playwright nie był uruchamiany (wymaga backendu w dev na bazie autora).

## 7 grudnia 2026 — etap 8A2 (DRAFT przed zakończeniem odbioru MVP)

**DRAFT.** Opcjonalne potwierdzenie telefonu (D1): kod SMS 6 cyfr, ważny 10 minut, 5 prób, limity 3 wysyłek na godzinę i 5 na dobę na konto oraz 3 na godzinę na numer. Numer przechowywany wyłącznie jako HMAC i dwie ostatnie cyfry, jeden numer na jedno konto. Etykieta „Potwierdzony telefon” na profilu. Telefon niczego nie blokuje. Lokalnie SMS trafia do Mailpit jako e-mail do `sms+<dwie cyfry>@sms.local`. W produkcji wysyłka jest wyłączona (`auth.phone.sms-sink=none`) do wyboru dostawcy w etapie 9. Migracja V24 (nowa tabela `phone_verifications`).

**Wyniki:** backend 85/85 (PhoneVerificationTest 4), `npm run typecheck` i `npm run build` zaliczone, słowniki PL/EN 386/386. Playwright nie był uruchamiany.

## 7 grudnia 2026 — etap 8A1 (DRAFT przed zakończeniem odbioru MVP)

**DRAFT**, tak jak 8.0. Zakres: potwierdzanie adresu e-mail linkiem z Mailpit, blokada publikacji i nowych zgłoszeń dla niepotwierdzonego adresu, „Na platformie od” i etykieta „Potwierdzony adres e-mail” na profilu publicznym, akapit polityki prywatności PL/EN.

**Wpływ na trwające odbiory MVP:**
- Migracja V23 jest addytywna: rozszerza CHECK `auth_tokens.purpose` i dodaje indeks. Wykona się na bazie każdej instancji, której backend zostanie uruchomiony z tego katalogu.
- Wymóg potwierdzenia (`auth.email-verification.required`) jest **wyłączony w profilu dev**, żeby konta testowe w odbiorach MVP dalej mogły publikować i zgłaszać się. Sekcja „Adres e-mail” na koncie i wysyłka linku działają także w dev. Profil produkcyjny ma wymóg włączony, a testy włączają go profilem `EmailVerificationProfile`.

**Wyniki:**
- Backend 81/81, w tym EmailVerificationTest (5) i EmailVerificationGuardTest (3). ProfileResourceTest ma rozszerzoną listę pól publicznych o `memberSince` i `verifications`.
- `npm run typecheck` i `npm run build` zaliczone. Słowniki PL/EN mają 365/365 zgodnych kluczy.
- SSR `/verify-email` i `/en/verify-email`: `no-store`, `no-referrer`, `noindex`.
- Playwright nie był uruchamiany, bo wymaga backendu w dev na bazie autora. Przepływ w przeglądarce do sprawdzenia ręcznie (README → „Potwierdzenie e-maila”).

## 7 grudnia 2026 — etap 8.0 (DRAFT przed zakończeniem odbioru MVP)

**DRAFT.** Etap 8.0 z [PLAN-8.md](PLAN-8.md) zaimplementowano na prośbę autora, zanim zakończył się ręczny odbiór MVP (etapy 6, 7A, 7B). Bramka z PLAN.md formalnie nadal obowiązuje. Po odbiorze MVP 8.0 należy przejrzeć i ewentualnie poprawić, zanim ruszy 8A1. Zmiany nie dotykają schematu bazy ani istniejących przepływów i nie powinny wpływać na trwające odbiory, poza treścią polityki prywatności.

Zakres:
- Nazwa produktu z konfiguracji: `app.name` / `APP_NAME` w backendzie, `runtimeConfig.public.appName` / `NUXT_PUBLIC_APP_NAME` we frontendzie, interpolacja `{appName}` w i18n.
- `NotificationService` dla zdarzeń etapu 8.
- `shared.Vocabulary` z walidacją kodów; profil używa jej dla języków i stylów.
- Polityka prywatności PL/EN uzupełniona o zaległość z 7B: zdjęcia, powiadomienia, propozycje zmian i dane zgłaszającego.

Wyniki:
- Backend 73/73, w tym nowe NotificationServiceTest i VocabularyTest oraz asercja tematu e-maila moderacji.
- `npm run typecheck` i `npm run build` zaliczone.
- SSR zbudowanego frontendu z `NUXT_PUBLIC_APP_NAME="Wspolna Droga"`: nagłówek, tytuły, opis meta i treść regulaminu PL/EN pokazują nową nazwę; brak „Travel Buddy” i niepodstawionego `{appName}`. Polityka zawiera nowe akapity.
- Playwright `legal.spec.ts` uruchomiony bez backendu padł na `/sitemap.xml` (500, brak API), więc **nie jest zaliczony**. Do powtórzenia przy działającym backendzie, razem z `trips.spec.ts`, którego asercję tytułu uzależniono od `NUXT_PUBLIC_APP_NAME`.

## 7 grudnia 2026 — przygotowanie odbioru 7B

**Etap 7B: instrukcja odbioru gotowa, nic nie uruchomiono.** Odbiór następuje po etapach 6 i 7A, a po ich poprawkach Codex ponownie przejrzy instrukcję 7B. Analiza statyczna: dokumenty nie opisują funkcji dodanych po 19 XI (zdjęcia, powiadomienia, propozycje i głosy, dane gościa w zgłoszeniu); strona „Pokaż uczestników” nie ma `noindex`; link polityki w rejestracji wyprowadza z formularza; tłumaczenia PL/EN mają 342/342 zgodne klucze. Wyniki z 19 XI wymagają powtórzenia (plan T1–T4). Planowane środowisko autora: http://localhost:3168, backend 8098, baza travel_buddy_7b_manual_1207 (jeszcze nieutworzona). Instrukcja: [Etap 7B w ACCEPTANCE.md](ACCEPTANCE.md#etap-7b--dokumenty-plen-cookies-i-seo-przygotowanie-7-xii-2026). Punkt wznowienia bez zmian: odbiór etapu 6 (6-B–6-G), potem 7A.

## 6 grudnia 2026 — przygotowanie odbioru 7A

**Etap 7A czeka na ręczny odbiór** (po etapie 6, którego instancja autora 3166 pozostała nietknięta). Środowisko: http://localhost:3167, baza travel_buddy_7a_manual_1206, backend 8097. Wyniki: backend 50/50 i 68/68, E2E usuwania PL/EN i A/B/C po 1/1, SQL 0 pozostałości, symulacja przeglądarkowa PL/EN 24/24. Regresja zgłoszeń EN padła z powodu limitu rejestracji (przyczyna środowiskowa), osobno przeszła. Instrukcja: [Etap 7A w ACCEPTANCE.md](ACCEPTANCE.md#etap-7a--usuwanie-konta-i-retencja-6-xii-2026). Punkt wznowienia: próby 7A-00–7A-05 albo uwagi autora. Etap 7B czeka.

## 5 grudnia 2026 — stan bieżący

**Autor jest na etapie ręcznego odbioru etapu 6** (moderacja i zgłaszanie nadużyć), próby [6-A–6-G](ACCEPTANCE.md#etap-6--moderacja-i-zgłaszanie-nadużyć). Środowisko (8 XII 2026): http://localhost:3166, backend 8096, nowa baza travel_buddy_6_manual_1208; stan końca 6-A przygotowany seedem i skryptem zdjęć, start od 6-B. **8 XII: odbiór przerwany po 6-C; wdrożono uwagi autora 2–9, 11, 12 (decyzje dla 1 i 10 w DECISIONS.md), backend 94/94, E2E moderacji, zgłoszeń PL/EN i profili zaliczone. Punkt wznowienia (korekta 11 XII): ponowny odbiór wyłącznie uwag 2–9, 11, 12 i decyzji 1 i 10 na tej samej bazie po nałożeniu V26, według ściągacza `odbior-narzedzia/tester6/index.html` (próby 6-B–6-H wykonano 8 XII, 73/73).** **11 XII: ponowny odbiór poprawek 47/47 OK; jedyna notatka (widoczność błędu w formularzu zgłoszenia, U12.2) wdrożona, typecheck/build i próba headless zaliczone. Pozostaje potwierdzenie tej poprawki i odbioru etapu 6 przez autora.** Etapy 1, 2A, 2B, 3, 4 i 5 są odebrane. Etapy 7A i 7B są zaimplementowane i czekają na odbiór po etapie 6. Tabela etapów poniżej pochodzi z przekazania z 30 XI i została zaktualizowana tylko w wierszach 5 i 6.

## 3 grudnia 2026 — odbiór moderacji

Autor odebrał etap 5 ze wszystkimi 23 poprawkami. Bieżące zadanie to [ręczny odbiór etapu 6, próby 6-A–6-G](ACCEPTANCE.md#etap-6--moderacja-i-zgłaszanie-nadużyć). Osobna instancja autora działa na http://localhost:3166 z bazą travel_buddy_6_manual_1203. Wyniki i rozbieżności po ukryciu wyprawy, blokadzie uczestnika i usunięciu celu są w rejestrze odbioru. Etap 7A czeka na decyzję autora.

## 3 grudnia 2026 — odbiór uwag 15–23

Zaimplementowano wspólny zapis profilu i kontaktów, role w „Moich wyprawach”, kompaktową grupę, głosowanie nad zwiększeniem limitu oraz dzwonek z historią zdarzeń. Punkt wznowienia autora obejmuje wyłącznie [próby 5N](ACCEPTANCE.md#uwagi-1523--3-grudnia-2026). Odbiór etapu 5 pozostaje otwarty. Etap 6 czeka na decyzję autora.

## 2 grudnia 2026 — ponowny odbiór poprawek 5

Autor zgłosił 14 uwag. Bieżące zasady obejmują prywatną grupę ze zgodami, głosowania i możliwość ponowienia wycofanego oczekującego zgłoszenia. Punkt wznowienia to [scenariusze 5R-A–5R-G](ACCEPTANCE.md#ponowny-odbiór-14-uwag-etapu-5--2-xii-2026). Etap 5 oczekuje na decyzję autora, etap 6 czeka.

## Archiwalne przekazanie — 30 listopada 2026

**Następne zadanie to ponowny ręczny odbiór etapu 5.** Autor zakończył odbiór etapów 1, 2A, 2B, 3 i 4, włącznie z 17 uwagami do etapu 4. Decyzja autora i wyniki poszczególnych poprawek są w [rejestrze odbioru](ACCEPTANCE.md#decyzja-autora-i-punkt-wznowienia).

| Etap | Implementacja lokalna | Odbiór autora |
| --- | --- | --- |
| 1 | Lista i szczegóły wypraw, SSR PL/EN, PostgreSQL | Zakończony |
| 2A | Konta lokalne, sesje i reset hasła | Zakończony |
| 2B | Google OIDC | Zakończony |
| 3 | Publiczny profil i prywatne dane kontaktowe | Zakończony. Sprawdzenie udostępniania kontaktów po akceptacji przeniesiono do etapu 5. |
| 4 | Szkice, publikacja, zarządzanie wyprawą i wyszukiwanie, poprawki 1–17 | Zakończony |
| 5 | Zgłoszenia, decyzje organizatora, miejsca, uczestnicy i dostęp do kontaktów | Zakończony 3 XII 2026 (23 poprawki) |
| 6 | Zgłoszenia nadużyć, moderacja i audyt | **W toku: ręczny odbiór autora (próby 6-A–6-G)** |
| 7A | Usuwanie kont i retencja | **Czeka na ręczny odbiór (instrukcja 7A-00–7A-05)** |
| 7B | Dokumenty PL/EN, cookies i SEO | Czeka na odbiór po 6 i 7A (instrukcja 7B-00–7B-06 z 7 XII, testy do powtórzenia) |

**Model, API i reguły po etapie 4.** V14 zachowuje minimum dwóch osób łącznie z organizatorem i granicę SMALLINT (32767). Nowe kwoty PLN są dodatnie z dokładnością do grosza. Historyczne zera pozostają do korekty zgodnej z blokadą warunków, V15 poprawia budżety demo. V16 zapisuje UUID awatara i uporządkowane UUID zdjęć wyprawy. PhotoStore przechowuje lokalnie przeskalowane JPEG bez EXIF, a odczyt pliku sprawdza widoczność zasobu. Szkic wymaga pola lub zdjęcia. V17 utrwala fakt zgłoszenia, V18 uzupełnia profil demonstracyjny. POST /api/v1/trips/{id}/unpublish przywraca OPEN do DRAFT przed pierwszym zgłoszeniem pod blokadą wyprawy, z kontrolą sesji, właściciela, CSRF i wersji. Ponowna publikacja wymaga pełnej walidacji. GET /api/v1/trips przyjmuje m.in. country=PL,SK (OR między krajami). GET /api/v1/trips/{id}/participants zasila pełne publiczne profile wprost na stronie wyprawy. Wspólny komponent pokazuje organizatora na początku z oznaczeniem roli.

**Ostatnie dowody.** 29 XI backend 39/39, osobny zestaw retencji i cyklu wyprawy 15/15, końcowe powtórzenie cyklu 3/3. Przeszły scenariusze Chromium PL/EN, filtry, skład grupy, pięć odczytów SSR, typecheck i build. 30 XI Chromium sprawdził uwagę 17 w PL przy 1100 px i EN przy 390 px oraz na adresie odbioru. Typecheck, build i git diff --check przeszły. Fizyczny telefon pozostaje osobną próbą. Wcześniejsze sprawdzenia etapów zebrano w archiwum poniżej.

**Git.** main i lokalny wskaźnik origin/main wskazują eaac244. Poprawki 1–16 są w HEAD. W indeksie są dodane docs/ODBIOR-4-UWAGA-17.md i frontend/app/components/PublicTravelerProfile.vue. Poza indeksem są zmiany w docs/ACCEPTANCE.md, docs/STATUS.md, frontend/app/components/ParticipantsList.vue i frontend/app/pages/profiles/[id].vue. Przy wznowieniu sprawdź git status --short --branch i zachowaj oba zestawy zmian.

### Zakres ponownego odbioru etapu 5

1. Przeczytaj AGENTS.md i docs/INSTRUKCJE-ODBIORU.md. Zachowaj bazę etapu 4 travel_buddy_manual_4_20261128 i jej zdjęcia. Przygotuj osobną lokalną bazę ręcznego odbioru etapu 5, wykonaj migracje i zapisz sprawdzony adres oraz nazwę bazy w ACCEPTANCE.md.
2. Przygotuj oddzielne sesje organizatora A, podróżników B i C oraz gościa. Przejdź od rejestracji i publikacji przez zgłoszenie, decyzje, wycofanie i zamknięcie. Sprawdź licznik miejsc, skład publicznej listy oraz odmowę cofnięcia publikacji od pierwszego zgłoszenia. Sprawdź ostatnie miejsce i blokadę warunków po pierwszej akceptacji.
3. Dokończ próbę kontaktów odłożoną z etapu 3. Po akceptacji B i C sprawdź dostęp A↔B i A↔C oraz odmowę B↔C. Przed decyzją, po odrzuceniu i po wycofaniu sprawdź odmowę. Po zamknięciu wyprawy zaakceptowana relacja zachowuje dostęp. Gość widzi wyłącznie publiczne dane. Codex sprawdza też prywatność HTML/SSR i API.
4. Wykorzystaj wcześniejsze wyniki etapu 5 (14 XI backend 44/44 i E2E PL/EN 2/2). Zapisz nowy wynik techniczny i luki, przekaż autorowi krótką ścieżkę UX PL/EN według wzoru odbioru i poczekaj na jego decyzję. Etapy 6–9 mają odrębny zakres.

Etapy 8A–8H rozwijają bezpieczeństwo, zaufanie, dopasowanie i organizację podróży. Wdrożenie oraz zamknięta beta należą do etapu 9.

| Etap | Zakres | Status |
| --- | --- | --- |
| 8A | Wiarygodność konta | 8A1 w B0, ręczny odbiór odłożony; 8A2 ukryte flagą na start |
| 8B | Profile, preferencje i filtry | Część 1 w B0 (pola publiczne), ręczny odbiór odłożony; części 2–3 po starcie bety |
| 8C | Rozmowy i blokowanie | Planowany |
| 8D | Potwierdzenie wspólnej podróży | Planowany |
| 8E | Centrum bezpieczeństwa | Planowany |
| 8F | Opinie i reputacja | Planowany |
| 8G | Porównywanie preferencji i kandydatów | Planowany |
| 8H | Przygotowania i kosztorys | Planowany |
| 9 | Wdrożenie i zamknięta beta | Etap B8 z PLAN-BETA, po odbiorze B0–B7 i decyzji autora |

## Archiwalne przekazanie do nowej sesji Codex — 2026-11-19

**Następne zadanie to pełny odbiór lokalnego MVP, począwszy od etapu 1.**
Implementacja etapów 1–7B jest zakończona. Odbieraj kolejno 1 → 2A → 2B → 3 → 4 → 5 → 6 → 7A → 7B.
Dla każdego etapu zapisz środowisko, polecenia, wynik i ewentualny brak dowodu.
Etap 9 świadomie odłożono do decyzji autora po odbiorze. Obowiązuje AGENTS.md.

**Git przy przekazaniu.** Lokalna gałąź `main`, HEAD `b8095f7` („Stage 7B of working application”),
zgodna z lokalną referencją `origin/main` w chwili odczytu. Na wejściu drzewo i indeks były czyste.
Jedyna niezatwierdzona zmiana tego przekazania to `docs/STATUS.md`. W nowej sesji zacznij od
`git status --short --branch`. Dalsze, datowane wpisy poniżej tego podsumowania mają charakter archiwalny.

### Funkcje i zapisane dowody odbiorów cząstkowych

Wszystkie etapy w tabeli są zaimplementowane lokalnie. Liczby dotyczą konkretnych wcześniejszych
przebiegów na ówczesnych wersjach kodu. Zestawy częściowo się pokrywają. W ramach przekazania
sprawdzono dokumentację, kod i stan Git; testów aplikacji ponownie nie uruchamiano.

| Etap | Co działa | Zapisany wynik i jego zakres |
| --- | --- | --- |
| 1 | PostgreSQL 17 w Compose, migracje Flyway, Quarkus REST i healthcheck, Nuxt SSR listy i szczegółów PL/EN, dane demo dla dev/test. | 2 testy API, SSR 4/4, health UP, zachowane UUID po restarcie PostgreSQL. Start od świeżego checkoutu nadal do sprawdzenia. |
| 2A | Rejestracja hasłem, logowanie i wylogowanie, sesje w PostgreSQL, CSRF i kontrola Origin, jednorazowy reset przez e-mail z unieważnieniem sesji. | AuthResourceTest 17/17 w regresji etapu 4; E2E PL/EN z resetem przez Mailpit. Brak osobnej próby aktywnej sesji po restarcie backendu. |
| 2B | Opcjonalne logowanie i rejestracja Google OIDC. Konto wiązane przez issuer i subject, bez automatycznego łączenia po e-mailu. | Kontrolowany OIDC 9/9 w etapie 4, następnie 10/10 w zestawie 7B obejmującym ponowne uwierzytelnienie. Rzeczywisty Google pozostaje do odbioru. |
| 3 | Edycja profilu, deklarowany wiek, języki i style, prywatne kontakty, publiczny profil z osobnym DTO. | ProfileResourceTest 6/6, E2E profili PL/EN i kontrola HTML/payloadu pod kątem kontaktów. |
| 4 | Szkic, publikacja, edycja, zamykanie, trasa i lokalizacje, filtry i paginacja, publiczne szczegóły SSR, kanoniczne slugi i 301. | Backend 39/39 z regresją wcześniejszych etapów; ówczesne E2E 6/6, SSR 4/4, proxy, typecheck i build. |
| 5 | Zgłoszenie z wiadomością, decyzja organizatora, wycofanie, miejsca i publiczni uczestnicy. Po akceptacji organizator i uczestnik widzą wzajemnie kontakty. | Backend 44/44, nowe E2E zgłoszeń PL/EN 2/2, typecheck i build. |
| 6 | Raporty profilu lub wyprawy także bez konta, challenge i limit zgłoszeń, panel ADMIN, decyzje z uzasadnieniem, audyt, ukrywanie i blokowanie, powiadomienia. | 16/16 w wybranych modułach i E2E moderacji 1/1; poczta potwierdzona przez MockMailbox, challenge przez lokalny adapter. |
| 7A | Usunięcie własnego konta po świeżym uwierzytelnieniu, natychmiastowa utrata sesji i miejsca, trwała kolejka fizycznego kasowania, minimalizacja moderacji i retencja. | Backend 55/55, E2E PL/EN 2/2. W osobnej próbie A/B/B2/C poprawiono zwalnianie miejsca; SQL po wykonaniu zadania dał 0 w 10 licznikach A/B i 1 aktywne C. |
| 7B | Regulamin i prywatność PL/EN, wersja regulaminu zapisywana przy rejestracji, ustawienia cookies, sitemap, robots, canonical i hreflang. | Backend 38/38 i E2E 6/6, typecheck i build. Sprawdzono anonimowy HTML z payloadem, API, cache kontaktów i wykluczenie ukrytej wyprawy. Mobilny Chromium 4/4 dla dokumentów, linków i cookies (320/390 px × PL/EN). |

### Decyzje, ograniczenia i otwarte sprawdzenia

- **Dane i widoczność.** Flyway zmienia schemat; Hibernate go waliduje. Zachowano starsze kolumny wypraw i aliasy DTO. Lista pokazuje otwarte widoczne wyprawy aktywnych autorów. Zamknięta wyprawa ma publiczne szczegóły 200 do końca retencji; szkic i ukryta wyprawa dają 404. Treść autora zachowuje swój język.
- **Usuwanie.** Obecność w kolejce i blokada rekordu zastępują osobne stany zadania z planu. Worker ponawia transakcję po błędzie, gdy aplikacja działa. Sprzątanie sesji i tokenów odbywa się co godzinę. Granica końca wyprawy używa Europe/Warsaw. Retencja zamkniętych wypraw oraz zakończonej moderacji wynosi 12 miesięcy według zasad 7A w [DECISIONS.md](DECISIONS.md). Test błędu symulował rollback; awaryjne zabicie procesu i odtworzenie backupu nie były częścią tej próby.
- **Luki produktu i eksploatacji.** Odnotowano brak linków do profili przy uczestnikach i zgłoszeniach. Uczestnik może się wycofać, organizator nie usuwa zaakceptowanego uczestnika. Brak trwałego ponawiania SMTP. Historycznie pierwsze żądanie po restarcie PostgreSQL raz zwróciło 500, kolejne zadziałało. Sprawdzić ponownie w etapie 1.
- **Ręczny odbiór.** Zacząć od uruchomienia w czystym checkoucie i sprawdzenia trwałości danych. Następnie sprawdzić tę samą sesję po restarcie backendu, wiadomości resetu i decyzji w Mailpit oraz główną ścieżkę A/B/C na fizycznym telefonie. Emulacja mobilna 7B obejmowała dokumenty i nawigację. Google (również świeże auth_time przy usuwaniu) i Cloudflare Siteverify wymagają osobnego odbioru z uprawnionym kontem i kluczami.
- **Przed publikacją.** Dokumenty są robocze, obecna wersja regulaminu to local-draft-2. Autor uzupełnia dane administratora, kontakt i dostawców oraz weryfikuje procedury i treść prawnie. Ustawienia pokazują niezbędne cookies; opcjonalne integracje, reklamy i analityka nie są aktywne. Produkcyjna retencja logów, alarm zaległych usunięć, backupy i ponowienie usunięć po restore należą do odłożonego etapu 9.

### Uruchomienie i weryfikacja

Na macOS potrzebne są Java 21, Node 24, npm i Docker Desktop. W nowym checkoucie utwórz
lokalny `.env` z `.env.example`, zachowując istniejący plik, jeśli jest. Wykonaj `npm ci`
w `frontend/`. Z katalogu projektu uruchom `docker compose up -d --wait`, następnie w osobnych
terminalach `./scripts/backend.sh quarkus:dev` i `cd frontend && npm run dev`.
UI działa na localhost:3000, API na localhost:8080, PostgreSQL na 127.0.0.1:5433.
Sprawdzenia startowe: `curl -f http://localhost:8080/q/health/ready` i `node scripts/check-ssr.mjs`.
Przy zatrzymywaniu używaj `docker compose stop`, zachowując wolumen.

Do testów backendu użyj osobnej istniejącej bazy testowej:
`./scripts/backend.sh test -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_stage4_test_20261114`.
Frontend: w `frontend/` wykonaj `npm run typecheck && npm run build`.
Gotowe polecenia do E2E ze zbudowanym Nuxtem są w sekcji **Lokalny odbiór etapu 7B**
w [README.md](../README.md) (porty 8084/3104, schemat stage7b_e2e, dedykowane konta).
Scenariusz usuwania i odczyt kontrolny SQL mają własną instrukcję 7A i schemat stage7a_trial.
Korzystaj z instrukcji właściwej dla danego scenariusza.

---

## Archiwalny stan — 2026-11-15

Praca wyłącznie lokalna. Poniższe podsumowanie zastępuje starsze wpisy
„w toku” i „następny krok”; historia wyników pozostaje poniżej.

**Ukończone implementacje i zapisane dowody:**

| Zakres | Ostatnie potwierdzenie |
| --- | --- |
| Etapy 1, 2A, 2B, 3: SSR PL/EN, konta, OIDC, profile i kontakty | Regresja w 39/39 backendu etapu 4; w tym 9 testów kontrolowanego OIDC i 6 profili. SSR 4/4 i E2E auth/profili zaliczone. |
| Etap 4: publikacja, wyszukiwanie, paginacja, slugi i podstawowe SEO | 2026-11-14: backend 39/39, pełne ówczesne E2E 6/6, SSR 4/4, proxy, typecheck i build. |
| Etap 5: zgłoszenia, decyzje, uczestnicy i kontakty po akceptacji | 2026-11-14: backend 44/44, nowe E2E PL/EN 2/2, typecheck i build. |
| Etap 6: raporty, ADMIN, audyt, ukrywanie i blokowanie | 2026-11-15: 16/16 testów dotkniętych modułów, E2E moderacji 1/1 (także anonimowy formularz EN), typecheck i build. |

Wyniki powyżej pochodzą z wcześniejszych przebiegów. Przy tej aktualizacji
dokumentacji nie uruchamiano testów aplikacji ponownie. Etap 6 nadal
zawiera zmiany staged i unstaged; zachowano je bez commita/pushu.

**Niezakończone i miejsce wznowienia:**

- Nie ma przerwanej implementacji etapów 4–6. Etap 7 nie został rozpoczęty.
- Ujawniona luka UX: brak klikalnych profili przy uczestnikach i zgłoszeniach.
  Ewentualną poprawkę zacząć od frontend/app/components/ParticipantsList.vue
  (person.userId) oraz ApplicationsPanel.vue (applicantId/organizerId).
  Profil istnieje pod /profiles/{userId}; publiczne szczegóły wyprawy są
  w frontend/app/pages/trip-detail/[id]/[[slug]].vue.
- Organizator nie może usunąć zaakceptowanego uczestnika; wycofuje się
  sam uczestnik. Panel ADMIN blokuje konto z raportu profilu, bez katalogu
  kont. Rozszerzenia tych zachowań wymagają osobnego ustalenia zakresu.
- Integracja rzeczywistego Turnstile istnieje, lecz testowano tylko lokalny
  symulator. Powiadomienia moderacji nie mają trwałego retry po awarii SMTP.

**Pozostałe ręczne sprawdzenia:**

- Prawdziwe Google OIDC, start ze świeżego checkoutu i utrzymanie aktywnej
  sesji po restarcie backendu — nadal brak zapisanego potwierdzenia.
- Odbiór UI PL/EN i na telefonie: publikacja, zgłoszenia A/B/C, kontakty,
  moderacja i blokada sesji; sprawdzenie wiadomości decyzji w Mailpit.
  Samych pytań o obsługę panelu nie traktujemy jako potwierdzonego odbioru.
- Rzeczywiste klucze Turnstile i Siteverify — brak testu z Cloudflare.

**Następne zadanie:** po ręcznym odbiorze etap 7. Przed nim warto uzgodnić
małą poprawkę linków do profili, aby zgłoszenie użytkownika nie wymagało
ręcznego składania URL. Nie dodawać samodzielnie usuwania uczestników.

Własne serwery testowe 8082/3100 zatrzymano po testach etapu 6; to zapis
historyczny, nie bieżący monitoring. Baza i wolumen zostały zachowane.

## Historia prac i wyników

Aktualizacja: 2026-11-14. Praca wyłącznie lokalna, bez wdrożenia.

## Ukończone

- Etap 1: Quarkus, PostgreSQL i Nuxt; publiczna lista i szczegóły wypraw
  z bazy, SSR oraz interfejs PL/EN.
- Etap 2A: lokalne konta, sesje, CSRF, limity prób i reset hasła przez
  lokalny Mailpit.
- Etap 2B: Google OIDC, tworzenie sesji aplikacji, kontrola konfliktów
  kont i akceptacji regulaminu. Integracja sprawdzona testowym dostawcą;
  prawdziwe logowanie Google pozostaje osobnym sprawdzeniem ręcznym.
- Etap 3: migracja V5 dla profili i kontaktów, API `/me`, edycja profilu
  i kontaktów oraz publiczny profil. Walidacja, wersjonowanie i konflikt
  409, wyliczane flagi kompletności, osobne DTO publiczne i prywatne.
  Formularze PL/EN, publiczny SSR z noindex, brak kontaktów i e-maila
  konta w publicznym DTO i HTML. Dokumentacja API w
  [openapi-profiles.yaml](openapi-profiles.yaml).

## Wykonane sprawdzenia

Wyniki z 2026-11-13 po implementacji etapu 3; podczas aktualizacji
niniejszego dokumentu nie uruchamiano ponownie testów aplikacji.

| Sprawdzenie | Wynik |
| --- | --- |
| `./scripts/backend.sh test` — PostgreSQL 17.6 | 35/35, bez błędów i pominięć |
| Testy profili w powyższym zestawie | 6/6, w tym walidacja, prywatność DTO, CSRF, status konta i równoległy zapis |
| Kontrolowany OIDC w powyższym zestawie | 9/9, bez prawdziwego konta Google |
| `npm run typecheck` | zaliczone |
| `npm run build` | zaliczone |
| `npm run test:e2e` na zbudowanym Nuxtcie | 3/3 |
| `node scripts/check-ssr.mjs` | 4/4: lista i szczegóły wypraw PL/EN |
| `node scripts/check-google-proxy.mjs` | zaliczone: redirect, query, Cookie, Set-Cookie, Origin, no-store |
| `git diff --check` | bez błędów |

E2E obejmują auth i reset z Mailpit w PL/EN oraz profil i kontakty:
zapis, odświeżenie, usunięcie kontaktów, walidację, zachowanie szkicu po
409, dwa konta, anonimowy profil, przełącznik języka oraz kontrolę
publicznego HTML z payloadem Nuxta i jawnej listy pól API.

W trakcie prac poprawiono błędy pobierania użytkownika do blokady
transakcyjnej oraz kolejności ustawienia pól przed zapisem kontaktów.
Końcowe testy przechodzą. Równoległe uruchomienie Maven test i backendu
w trybie dev powodowało konflikt klas hot reload; README opisuje
uruchamianie tych sprawdzeń kolejno.

## Pozostałe sprawdzenia i ograniczenia

- Właściciel powinien wykonać checklistę prawdziwego Google OIDC z
  [README](../README.md). Nie potwierdzono jej wykonania w tej sesji.
- Ręczna akceptacja etapu 3: przejść scenariusz dwóch kont z README,
  szczególnie konflikt w dwóch kartach i publiczny widok bez kontaktów.
  Scenariusze te mają automatyczne pokrycie E2E, ale nie oznacza to
  ręcznej akceptacji przez właściciela.
- Kontakty nie są weryfikowane ani udostępniane innym użytkownikom.
  Regulamin pozostaje lokalnym szkicem. Brak testów wdrożenia/publicznego HTTPS.
- E2E pozostawiają developerskie konta i wiadomości Mailpit. Przed kolejnym
  pełnym przebiegiem należy zrestartować backend z uwagi na limiter w pamięci.
- Po weryfikacji 2026-11-13 zatrzymano uruchomiony backend i frontend;
  PostgreSQL i Mailpit pozostawiono uruchomione. To zapis stanu z końca
  testów, nie bieżący monitoring procesów.
- Nie wykonano commita ani pushu; dane i wolumeny nie były kasowane.

## Następny krok

Ręczna akceptacja etapu 3 według README, następnie osobne zadanie dla
etapu 4 z [PLAN.md](PLAN.md): publikacja i wyszukiwanie wypraw.
Zakres kolejnego zadania należy ustalić przed implementacją; przyszłe
etapy planu nie zostały oznaczone jako wykonane.

## Rozpoczęcie etapu 4 — 2026-11-14

Etap 4 NIE jest ukończony. Dodano addytywne migracje V6 (pola cyklu życia,
trasy i indeksy) oraz V7 w dev/test (jawny właściciel znanych demonstracyjnych
UUID bez możliwości logowania). Zachowano wcześniejsze zmiany dokumentacji.

Wykonano próbę SQL V1 → seed V2 → V3 → V6 w izolowanym schemacie PostgreSQL
w transakcji zakończonej ROLLBACK: zaliczona, w tym asercje zachowania UUID,
opisów i dat. To nie jest pełny test Flyway ani osobna baza. V7 nie zostało
jeszcze sprawdzone. `git diff --check` zaliczone przed dodaniem V7 i dokumentacji.
Nie zmieniano schematu aplikacji ani danych i wolumenu developerskiego.

Pozostaje cały cykl życia API, formularze, filtry, publiczna widoczność,
wersjonowanie zapisów, SSR ze slugami oraz wymagane testy integracyjne i E2E.
Nie uruchomiono w tej sesji Maven test, typecheck, build ani testów SSR.
Obecne API nadal pokazuje dane demonstracyjne według zasad etapu 1;
nowe pola statusu nie są jeszcze przez nie interpretowane.

## Backend etapu 4 ukończony — 2026-11-14

Ta sekcja zastępuje wcześniejszą informację o niewykonanym backendzie.
Cały etap 4 nadal czeka na formularze, filtry i zmiany SSR.

Zaimplementowano POST /trips, GET /me/trips, GET /me/trips/{id},
PATCH /trips/{id}, POST /trips/{id}/publish oraz /close. Sesje i CSRF,
właściciel z sesji, jawne DTO, walidacja i niekompletne szkice, atomowe
trasy, wersjonowanie i 409, rzeczywisty profil/kontakt, limity publikacji.
Publiczna widoczność uwzględnia status wyprawy, moderacji i organizatora.
V8 umożliwia szkice, V9 publikuje seed wyłącznie dev/test.

### Weryfikacja

Polecenie:

    ./scripts/backend.sh test -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_stage4_test_20261114

**38/38 testów zaliczonych, 0 błędów, 0 pominięć, PostgreSQL 17.6.**
Obejmuje dotychczasowe 35 testów backendu i 3 nowe:
- pełny proces szkic → odczyt → edycja → publikacja → zamknięcie,
  cudzy dostęp, brak profilu/kontaktu, CSRF, 409, prywatność oraz
  widoczność CLOSED/HIDDEN/nieaktywnego organizatora;
- atomowe wycofanie błędnej trasy, granicę długości FLEXIBLE i
  odrzucanie pól właściciela/stanu/daty publikacji;
- Flyway od zera i ze schematu V2 na dwóch osobnych bazach,
  validate, zachowanie UUID, opisu i dat, właściciel demo bez loginu.

git diff --check: zaliczone. Nie uruchamiano frontendu, E2E ani SSR:
w tej sesji nie zmieniano formularzy ani stron.

Pierwsze nieudane próby i rozwiązania:
- ./scripts/backend.sh test: SocketException: Operation not permitted
  przy połączeniu z PostgreSQL. Powtórzono z dostępem do lokalnej sieci
  i jawnym URL osobnej bazy.
- Powyższe polecenie z URL: Schema validation: wrong column type
  [country_code], CHAR vs VARCHAR. Dodano jawne JdbcTypeCode CHAR.
- Kolejny przebieg: NoSuchFieldException: title w TripService.
  Usunięto refleksję niezgodną z przekształceniem pól Panache;
  przypisania są jawne. Końcowy pełny przebieg przeszedł.

### Pozostałe ograniczenia

Ręczny odbiór API na dwóch kontach opisano w README; nie wykonano go
ręcznie. Nie ma jeszcze formularzy wypraw, filtrów/paginacji ani nowych
slugów/SSR. Publiczny organizer demo jest null, ponieważ konto seed nie
ma profilu. Bazy testów migracji pozostają lokalnie do inspekcji.
Nie modyfikowano danych developerskich ani wolumenu. Bez commita/pushu.

## Interfejs autora etapu 4 — 2026-11-14

Ukończono „Moje wyprawy” i jeden formularz tworzenia/edycji w PL/EN:
- prywatna lista i edytor pobierają dane wyłącznie po stronie klienta;
  nawigacja zalogowanego użytkownika, statusy, pusta lista, wczytywanie,
  błędy i wygasła sesja;
- pełny zestaw pól API, kraje z lokalizowanymi nazwami, opcjonalne miasta,
  dodawanie/usuwanie/przestawianie trasy, daty EXACT/FLEXIBLE, liczba osób
  wraz z organizatorem, budżet PLN i style;
- POST dopiero przy zapisie, UUID w URL edytora, odświeżanie i dalszy PATCH;
  zapis niekompletnego szkicu, odrębna walidacja publikacji przy polach;
- publikacja zapisuje aktualny formularz i używa zwróconej wersji.
  Odmowa bez kontaktu zachowuje zapisany UUID i dane, bez duplikatu;
- 409 zachowuje wpisaną treść i pozwala jawnie wczytać nowszą wersję.
  Zamknięcie wymaga potwierdzenia; właściciel widzi aktualny status.
  Publiczne szczegóły dostały wyłącznie etykietę statusu, w tym CLOSED.
- proxy Nuxta dopuszcza nowe endpointy; sesja, Origin i CSRF używają
  dotychczasowego mechanizmu. Dodano kotwice sekcji profilu/kontaktów.

### Sprawdzenia wykonane w tej sesji

- npm run typecheck: zaliczone.
- npm run build: zaliczone.
- npx playwright test: **5/5**, na zbudowanym Nuxt, PostgreSQL i Mailpit.
  Dwa nowe scenariusze PL/EN obejmują zapis samego tytułu, ponowny odczyt
  po odświeżeniu/listę autora, trasę i jej kolejność, odmowę bez kontaktu
  i brak duplikatu, konflikt dwóch kart, publikację z aktualnymi zmianami,
  publiczne szczegóły na koncie B i zamknięcie. Sprawdzają też brak treści
  prywatnego szkicu w HTML edytora i kontaktu w publicznym HTML.
  Trzy dotychczasowe scenariusze kont/resetu/profili również przeszły.
- node scripts/check-ssr.mjs: 4/4 PL/EN.
- node scripts/check-google-proxy.mjs: zaliczone.
- git diff --check: zaliczone.

Pierwsza próba E2E wykryła brak endpointów autora w allowliście proxy
(404, zamiast listy obiekt błędu); dodano tylko wymagane metody/ścieżki.
Pierwsza regresja auth zatrzymała się na oczekiwaniu Google enabled=false,
gdy lokalne ustawienie wynosiło true. Ponowiono z
-Dauth.google.enabled=false, bez edycji .env. Dla pełnego zestawu E2E
proces backendu miał -Dauth.rate.register-ip=30, bo testy tworzą 8 kont.
Końcowy zestaw przeszedł w całości.

**38/38 testów backendu to wynik wcześniejszego zadania** — nie
uruchamiano ich ponownie i nie zmieniano implementacji backendu.
Użytkownik potwierdził ręczny odbiór API na dwóch kontach przed tą sesją.
Przy starcie dev Flyway zastosował V6–V9 do lokalnej bazy, zachowując dane.
Testowe konta i wyprawy pozostają lokalnie; wolumenu nie usuwano.

Pozostaje ręczny odbiór nowego UI w przeglądarce i na telefonie według
README. Filtry publiczne, paginacja, slugi i rozbudowa SEO/SSR są następnym
zadaniem. Nie dodawano etapu 5. Nie wykonano commita ani pushu.

Po testach zatrzymano uruchomione w tej sesji backend i Nuxt, aby nie
pozostawić tymczasowego limitu rejestracji. PostgreSQL i Mailpit pozostają
uruchomione. Standardowe polecenia README uruchomią aplikację ponownie.

## Wyszukiwanie etapu 4 — wznowienie 2026-11-14

Kod był nowszy niż poprzedni wpis. Potwierdzony log zakończonego przebiegu
przed wznowieniem: **39/39 backend**, PostgreSQL 17.6, bez pominięć.
TripSearchTest obejmuje PT z dwiema lokalizacjami, przecięcie budżetu
1500–2200 z 2200–2500, odpadnięcie przy 2200.01, granice/jednostronne
daty i budżety, łączenie stylu/kraju, brak duplikatów, kolejność UUID przy
równych published_at, strony i błędne parametry. Zapytania i count działają
w PostgreSQL, z jednym zestawem warunków. API zwraca items/total/page/size,
strony od 1, domyślnie 20, maks. 50. Klienci/testy zostały dostosowane.

Wznowienie: naprawiono import stałych profilu w SSR (Rollup nie rozwiązywał
ścieżki shared/profile.ts) oraz odczyt runtimeConfig podczas tworzenia
canonical (NUXT_E1001, HTTP 500). Stałe są w app/utils/profileCodes.ts;
konfiguracja pobierana w setup. Końcowe typecheck i build: zaliczone.

Lista PL/EN ma formularz, czyszczenie, paginację i stan pusty. Query URL
odtwarza wyniki w SSR i po Wstecz; zastosowanie filtrów usuwa page.
FLEXIBLE ma etykietę dopasowania okna. Filtrowane listy: noindex,follow.
Adresy /pl/wyprawy/{id}/{slug} i /en/trips/{id}/{slug}, stare adresy i
nieaktualny slug → 301 dopiero po kontroli widoczności. Szczegóły mają
title, description, canonical i Open Graph, język treści autora zachowany.
Canonical obu wariantów UI wskazuje język treści (EN albo PL dla innych).
CLOSED pozostaje publiczne. Sitemap pozostaje w etapie 7.

Wykonane po wznowieniu: E2E search.spec.ts i trips.spec.ts **3/3**:
paginacja, Wstecz, skopiowany SSR, 400, 301, canonical, draft 404 bez
Location, publikacja → wyszukanie → anonimowy odczyt → zamknięcie →
brak w wynikach i dostępne szczegóły, w PL/EN.
check-ssr.mjs **4/4**, check-google-proxy.mjs zaliczony.
Regresje auth.spec.ts i profiles.spec.ts **3/3** również przeszły teraz.
Nie wykonywano wdrożenia ani zmian wolumenu.

Końcowy pełny przebieg po poprawce SSR: **npx playwright test — 6/6**,
bez pominięć (auth PL/EN, profile, wyszukiwanie, wyprawy PL/EN).
Polecenia wykonane po wznowieniu:
- cd frontend && npm run typecheck
- cd frontend && npm run build
- cd frontend && npx playwright test
- node scripts/check-ssr.mjs
- node scripts/check-google-proxy.mjs
- git diff --check

Backend 39/39 pochodzi z zakończonego przebiegu bezpośrednio przed
przerwaniem tego samego zadania:
./scripts/backend.sh test -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_stage4_test_20261114
Po wznowieniu kod backendu nie zmienił się. Nie przedstawiamy tego wyniku
jako nowego uruchomienia. Testy HIDDEN i nieaktywnego organizatora są
w TripLifecycleTest (404 API); nowy E2E potwierdza 404 bez przekierowania
dla szkicu w obu formatach adresu. Wszystkie te stany używają tej samej
kontroli GET przed generowaniem redirectu.

## Audyt etapów 1–4 — 2026-11-14

„Potwierdzone” odnosi się do wymienionego dowodu, nie do publicznego
wdrożenia. Dawne wyniki nie są oznaczane jako testy wykonane teraz.

| Etap | Kryterium | Status | Dowód | Ewentualny następny krok |
| --- | --- | --- | --- | --- |
| 1 | Uruchomienie lokalne zgodnie z README, PostgreSQL i SSR PL/EN | potwierdzone | Aktualny backend dev, zbudowany Nuxt; check-ssr 4/4 teraz, E2E 6/6 | Brak |
| 1 | Świeży checkout | zaimplementowane, brak weryfikacji | Wrapper i lockfile są w repo; obecna sesja używa istniejącego środowiska | Osobny odbiór czystego checkoutu, bez naruszania obecnej pracy |
| 1 | Trwałość danych po restarcie bazy | potwierdzone | README, wynik 2026-11-06: oba UUID zachowane po restarcie | Nie ponawiano restartu teraz |
| 2A | Rejestracja, login/logout, CSRF, błędne tokeny | potwierdzone | AuthResourceTest 17/17 w przebiegu 39/39; auth.spec PL/EN teraz | Brak |
| 2A | Jednorazowy reset i unieważnienie wszystkich sesji | potwierdzone | resetInvalidatesAllSessionsAndCannotBeReused; concurrentResetHasExactlyOneWinner; E2E Mailpit teraz | Brak |
| 2A | Sesja działa po restarcie procesu | zaimplementowane, brak weryfikacji | Sesje przechowywane w PostgreSQL; brak osobnego zapisanego testu restartu z aktywną sesją | Ręczny test tej samej sesji przed/po restarcie |
| 2B | OIDC, powrót tej samej tożsamości | potwierdzone | GoogleOidcTest 9/9 w 39/39; newAccountAndExistingSubjectDespiteChangedEmail | Dowód dotyczy kontrolowanego dostawcy |
| 2B | Brak łączenia kont po e-mailu | potwierdzone | businessRejectionsAndNoLinking oraz differentSubjectsRacingForSameEmailNeverLink | Brak |
| 2B | Ręczne logowanie do rzeczywistego Google | zaimplementowane, brak weryfikacji | README nadal wskazuje niewykonany ręczny test; brak zapisanego odbioru autora | Właściciel wykonuje checklistę Google z README |
| 3 | Własny profil, kontakty, usuwanie kontaktów i konflikt | potwierdzone | ProfileResourceTest 6/6 w 39/39; profiles.spec teraz | Brak |
| 3 | Kontakty/e-mail niewidoczne w publicznym DTO i HTML | potwierdzone | contactsReplacementFlagsAndPublicWhitelist; profiles.spec kontroluje HTML i payload PL/EN; E2E wypraw teraz | Brak |
| 4 | Cykl życia, autoryzacja, wersja, publikacja z profilem/kontaktem | potwierdzone | TripLifecycleTest, wcześniejszy odbiór API przez autora, trips.spec PL/EN teraz | Ręczny przegląd użyteczności na telefonie |
| 4 | Łączone filtry, granice, brak duplikatów, paginacja w bazie | potwierdzone | TripSearchTest w 39/39, search.spec oraz trips.spec teraz | Brak |
| 4 | SSR query URL, Wstecz, lokalizowane slugi, 301/404, metadane | potwierdzone | search.spec, trips.spec PL/EN, check-ssr 4/4 teraz | Sitemap i pełne SEO w etapie 7 |

### Braki z etapów 1–3 wymagające decyzji autora

Nie znaleziono brakującej implementacji w objętych audytem kryteriach.
Brak potwierdzenia dotyczy: czystego checkoutu, zachowania aktywnej sesji
po restarcie backendu oraz prawdziwego Google. Nie zastępujemy tych
odbiorów testem kontrolowanego OIDC ani założeniem na podstawie kodu.

Etap 4 jest ukończony w zakresie lokalnej publikacji i wyszukiwania.
Następny zakres produktowy to etap 5; sitemap/końcowe SEO pozostają w 7.
Commit, push i wdrożenie pozostawiono autorowi.

Po końcowych testach zatrzymano uruchomione przez agenta serwery Nuxt
oraz backend (tymczasowo Google wyłączone, limit rejestracji 30).
PostgreSQL/Mailpit i lokalny wolumen pozostawiono. Konta E2E i dane
wypraw pozostają lokalnie; nie wykonywano automatycznego czyszczenia.

## Etap 5 — implementacja w toku (2026-11-14)

Dodano V10 applications, trwały first_accepted_at, serwis zgłoszeń,
publicznych uczestników i prywatnych kontaktów. Zapisy decyzji, zamknięcie
oraz edycja wyprawy używają blokady jej rekordu. UI PL/EN ma zgłoszenie,
panel autora, decyzje, wycofanie i prywatne odczyty kontaktów.
Dotychczasowa regresja backendu 39/39 oraz typecheck/build przeszły.
W toku: nowe testy PostgreSQL wyścigu/uprawnień i E2E procesu zgłoszenia.

Etap 5 — backend zweryfikowany: **44/44 testów**, PostgreSQL 17.6,
0 błędów i pominięć. ApplicationServiceTest (5 testów) potwierdza ostatnie
miejsce (dokładnie jeden sukces, drugi 409 TRIP_FULL), A/B/C i brak B→C,
wycofanie, HIDDEN/BLOCKED, zamknięcie z odrzuceniem PENDING, zachowanie
kontaktów ACCEPTED, trwałą blokadę warunków po wycofaniu, własność,
unikalność, CSRF i private,no-store. Cała wcześniejsza regresja przeszła.
Początkowa próba wykazała odczyt nieaktualnego stanu w teście serwisu;
prywatne odczyty otrzymały granicę transakcji i test przeszedł.
Następny krok: końcowy E2E na ostatnim buildzie, dokumentacja odbioru.

Etap 5 — UI i odbiór automatyczny ukończone:
- typecheck i build ostatniej wersji: zaliczone;
- applications.spec.ts: **2/2 PL/EN**, rzeczywisty PostgreSQL i zbudowany
  Nuxt; B wysyła wiadomość przez UI, A czyta i akceptuje, B pojawia się
  w publicznym SSR, A/B odczytują kontakty, C zostaje odrzucone;
  wycofanie usuwa prywatny widok kontaktu; publiczny HTML nie zawiera
  wiadomości, kontaktów ani adresu logowania;
- git diff --check: bez błędów.
Pełny backend w tej sesji: 44/44. Dotychczasowego pełnego E2E etapów 1–4
nie ponawiano; nowy proces E2E obejmuje publiczne szczegóły i panel autora.

Pierwszy E2E PL przeszedł, EN dostał 429 przy zakładaniu konta. Przyczyna:
port 8080 zajęty przez istniejący backend autora (nowy proces zgłosił
„Port 8080 seems to be in use”). Testy przeniesiono na 8082/3100 z
lokalnym limitem rejestracji 40; oba języki przeszły. Nie zmieniano .env
ani nie zatrzymywano istniejącego serwera autora.

Polecenia: Maven test z URL osobnej bazy jak wyżej; npm run typecheck;
npm run build; E2E_BASE_URL=http://localhost:3100 npx playwright test
tests/applications.spec.ts. Szczegóły uruchomienia i odbiór A/B/C w README.
Pozostaje ręczny odbiór interfejsu i układu mobilnego. Brak czatu,
powiadomień i nowych funkcji moderacji (zgodnie z zakresem).
Następne zadanie produktowe: etap 6. Bez commita, pushu ani wdrożenia.

Po testach zatrzymano własne serwery testowe 8082/3100 i dodatkowy Nuxt.
Automatyczna ocena początkowo wstrzymała kill z powodu niepotwierdzonego
PID; po odczytowym sprawdzeniu ścieżki i czasu startu zatrzymanie przeszło.
Procesy autora, PostgreSQL/Mailpit oraz wolumen pozostały bez usuwania danych.

## Etap 6 — moderacja, 2026-11-15 (w toku)

V11 dodaje reports i moderation_actions. Raport anonimowy/z sesji,
walidacja dokładnie jednego publicznego celu, lokalny jednorazowy challenge,
limit 5/h/IP, admin API, audyt, hide/unhide i block/unblock są zaimplementowane.
Blokada usuwa sesje; istniejące reguły odbierają widoczność i kontakty.
Powiadomienia po commit trafiają lokalnie do Mailpit (w testach MockMailbox).

Wykonano testy dotkniętych modułów: 16/16 (ModerationTest wraz z testami
relacji uczestników, TripResourceTest, ProfileResourceTest). Typecheck/build
przeszły po poprawieniu jawnego typu config i brakującego localePath.
W toku: ostatnie uzupełnienie szczegółów celu w panelu i E2E.

Etap 6 — ukończono implementację i lokalną weryfikację (2026-11-15).
Panel ADMIN filtruje OPEN/RESOLVED/DISMISSED, pokazuje bezpieczne szczegóły
celu i umożliwia decyzję z uzasadnieniem oraz hide/unhide/block/unblock.
Formularze PL/EN zachowują dane po błędzie. Link „Zgłoś” jest na wyprawie
i profilu. Raporty i panel są klientowe, no-store/noindex.

Końcowe sprawdzenia:
- ./scripts/backend.sh test -Dtest=ModerationTest,TripResourceTest,ProfileResourceTest
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_stage4_test_20261114
  — **16/16**, PostgreSQL, zero błędów i pominięć. W tym anonimowy
  i zalogowany reporter, błędny/brakujący cel, długość/kategoria/token,
  ponowne użycie tokenu, limit 5/h, odmowa USER, audyt, Mailpit mock,
  hide/unhide CLOSED, blokada/sesje/kontakty i prywatność odpowiedzi.
  ModerationTest dziedziczy też pięć scenariuszy relacji uczestników.
- cd frontend && npm run typecheck — zaliczone.
- cd frontend && npm run build — zaliczone.
- E2E_BASE_URL=http://localhost:3100 E2E_SETUP_ADMIN=1
  ./node_modules/.bin/playwright test tests/moderation.spec.ts
  — **1/1 rozbudowany scenariusz**, bez pominięcia: zgłoszenie A, ADMIN,
  uzasadnienie/ukrycie/rozstrzygnięcie, brak na anonimowej liście i 404
  szczegółów; anonimowy raport EN, odrzucony token i zachowanie tekstu,
  ponowienie zakończone sukcesem; panel EN.
- git diff --check — bez błędów.
Nie uruchamiano pełnego niezwiązanego zestawu testów. Dwa początkowe
błędy typecheck (inferencja typu config i localePath) zostały poprawione.

Prawdziwe Cloudflare Siteverify jest zaimplementowane, ale nie wykonano
testu z rzeczywistymi kluczami/siecią Cloudflare. Testy używają lokalnego
adaptera z jednorazowymi tokenami; nie przedstawiamy go jako ochrony
produkcyjnej. Ręczny odbiór UI/mobilny pozostaje dla autora.
Wysyłka decyzji: potwierdzona MockMailbox, dev kieruje ją do Mailpit;
brak trwałego retry przy awarii SMTP jest ograniczeniem.
Wolumenu nie usuwano. Dane syntetyczne E2E pozostają, tymczasową rolę
ADMIN odebrano również dwóm kontom z wcześniejszych przebiegów.
Następny etap: 7. Bez commita, pushu i wdrożenia.

Po weryfikacji zatrzymano własne serwery testowe 8082/3100. PostgreSQL,
Mailpit i istniejące procesy autora pozostały bez zmian. Wszystkie raporty,
uzasadnienia i audyt testów pozostają lokalnie; wolumenu nie usuwano.

## Etap 7 — rozpoczęty, 2026-11-18

Początkowy git status --short był pusty. Dodano fizyczne usuwanie konta
w transakcji, endpoint POST /api/v1/auth/delete-account oraz potwierdzenie
w panelu konta PL/EN. Zakres i decyzję dotyczącą raportów zapisano w DECISIONS.
README zawiera ręczną weryfikację na koncie syntetycznym.

Sprawdzenia: kompilacja Maven z pominięciem testów, frontend typecheck
oraz git diff --check zaliczone. AuthResourceTest: 18/18 zaliczone na
osobnej bazie travel_buddy_stage4_test_20261114. Pierwszą próbę blokował
sandbox; po eskalacji poprawiono Content-Type testu i obsługę schematu
w zapytaniach natywnych ({h-schema}). Nowy test sprawdza sesję, Origin,
fizyczne usunięcie użytkownika i odmowę ponownego logowania.

Etap 7 NIE jest ukończony. Następne zadanie: rozszerzyć test usuwania
na pełne zależności (wyprawy, uczestnicy, kontakty, raporty), następnie
retencja, dokumenty PL/EN, cookies, SEO i kontrola wycieków oraz pełny E2E
z usunięciem konta i przegląd mobilny. Nie wykonano builda ani E2E UI.
Bez commita, pushu i wdrożenia; nie usuwano wolumenów.

## Etap 7A — ukończony lokalnie, 2026-11-18

Zachowano istniejące niecommitowane zmiany, rozbudowując ich implementację.
DELETE /api/v1/me wymaga sesji, CSRF/Origin i świeżego potwierdzenia hasłem
lub tą samą tożsamością OIDC (issuer/subject/auth_time i ta sama sesja).
Potwierdzenie ważne 300 s. UI PL/EN opisuje wpływ na uczestników.
V12/V13: potwierdzenie w sesji i trwała kolejka z terminem ponowienia.
DELETION_PENDING + unieważnienie sesji + zadanie zapisują się atomowo.
Worker kasuje konto i zależności transakcyjnie, ponawia po błędzie/restartach.
Raporty/audyt zachowują zminimalizowany przebieg sprawy; szczegóły w DECISIONS.
Retencja ograniczona partiami, 12 miesięcy, wspólne zamykanie ręczne/automatyczne,
Europe/Warsaw, testowy zegar CDI. Dodano odświeżanie ACTIVE po blokadach.

Końcowe sprawdzenia:
- AuthResourceTest, AccountDeletionTest, GoogleOidcTest, TripResourceTest,
  ProfileResourceTest, ModerationTest: **55/55**, 0 błędów/pominięć;
  osobna baza travel_buddy_stage4_test_20261114, schemat stage7a_suite;
  destrukcyjna retencja odseparowana w privacy_test.
- Zakres: odmowy sesji/CSRF/braku potwierdzenia, wygasanie i powiązanie sesji,
  testowy OIDC/inny subject/brak auth_time, unieważnienie sesji/kontaktów,
  uczestnik vs organizator, zależności w bazie, minimalizacja moderacji,
  rollback i ponowienie, wyścig akceptacji/usunięcia, granice czasu.
- npm run typecheck i npm run build: zaliczone po ostatniej zmianie frontendu.
- Playwright tests/deletion.spec.ts: **2/2 PL/EN**, zbudowany Nuxt 3100,
  backend 8082 i osobny schemat stage7a_e2e. Rejestracja/profil/wyprawa
  przygotowane przez API; potwierdzenie hasła i usunięcie przez UI;
  sesja 401, profil/wyprawa 404. Odczyt SQL po workerze: 0 zadań i 0 pending users.
- git diff --check: zaliczone.

W trakcie poprawiono konflikt routingu /me (DELETE umieszczony w istniejącym
ProfileResource), whitelist proxy, izolację retencji od demo innych testów
oraz zawodny mock zegara zastąpiony alternatywą CDI. Początkowe błędne
przebiegi nie są zaliczone. Konta z nieudanych E2E pozostają syntetyczne
w izolowanym schemacie; nie wykonywano masowego czyszczenia bazy.

Ograniczenia: nie wykonano rzeczywistego Google — test OIDC jest lokalny;
Google bez świeżego auth_time zostanie bezpiecznie odrzucone. Kolejka
wznawia się z bazy; test symuluje błąd przed commit, nie zabija procesu OS.
Retencja działa podczas pracy aplikacji. Brak produkcyjnego alarmu 7 dni,
retencji konsoli/IDE i obsługi backupów/restore — konkretne punkty etapu 9
w DECISIONS. Niepowiązane wzmianki w cudzych tekstach wymagają ręcznej oceny.

Z etapu 6 pozostaje rzeczywisty test Cloudflare, ręczny odbiór mobilny i brak
trwałego retry SMTP; nie blokują kasowania. Nie poszerzano tego zakresu.
Pozostałe zadania etapu 7: dokumenty prawne PL/EN, preferencje cookies,
końcowy przegląd SEO/i18n/wycieków i odbiór mobilny. Tylko 7A ukończony.
Bez commita, pushu, wdrożenia i usuwania wolumenu.

Próba A/B/B2/C w widocznym Chromium, schemat stage7a_trial. Pierwszy
przebieg wykazał zajęte miejsce do czasu pracy workera. Żądanie usunięcia
wycofuje teraz aktywne zgłoszenia uczestnika w tej samej transakcji.
Powtórka deletion-relations.spec.ts przeszła, podobnie AccountDeletionTest.
SQL po workerze: 0 pozostałości A/B we wszystkich dziesięciu licznikach.
Polecenia powtórzenia oraz odczytu SQL w README. Utworzenie kont, profili
i publikacja były przygotowaniem przez API, akceptacja, kontakty i kasowanie przez UI.

## Etap 7 — ukończony i zweryfikowany lokalnie, 2026-11-19

Odbiór techniczny 7A opisano wyżej. W 7B dodano roboczy regulamin
local-draft-2, politykę prywatności i ustawienia cookies w PL/EN,
stopkę, linki przy rejestracji, metadane stron informacyjnych, sitemap
i robots. Wersja przy rejestracji odpowiada wersji walidowanej i zapisywanej
przez backend także przy rejestracji Google. Dodano tłumaczenia błędów
ponownego uwierzytelniania. Słowniki mają po 279 kluczy, z identycznym
zestawem ścieżek. Strona cookies nie wymaga decyzji. Czysty Chromium
po zmianie języka na tej stronie nie miał zapisanych cookies.

Weryfikacja 7B: backend 38/38 (AuthResourceTest, GoogleOidcTest,
TripResourceTest, ProfileResourceTest, TripLifecycleTest), npm run typecheck,
npm run build i git diff HEAD --check zaliczone. Końcowy wspólny przebieg
Playwright 6/6 bez pominięć na osobnym schemacie stage7b_e2e.
Sprawdzono dokumenty bez JS przy szerokości 375 px, SSR, canonical,
hreflang, opis, przekierowania, filtry i błędne daty/budżety w testowanym
zakresie wyszukiwarki. Szkic poza mapą, zamknięta wyprawa 200 z etykietą,
po ukryciu 404 i usunięcie z mapy. Próba A/B/C objęła rejestrację
i publikację przez API, wyszukanie przez B, zgłoszenie, akceptację, kontakty
i usunięcie. W anonimowym HTML razem z osadzonym payloadem oraz w publicznym
API i mapie sprawdzono brak znaczników prywatnych e-maili i wiadomości
z próby. Odpowiedź kontaktów miała no-store. Instrukcja odbioru w README.
W trakcie powtórek zadziałał limit raportów, a asercja komunikatu zapisu
wymagała odróżnienia go od równoległego komunikatu ładowania.

### Do uzupełnienia przez autora przed publikacją

- Nazwa i adres administratora oraz działający kontakt do spraw danych,
  skarg, moderacji i odwołań. Ustalić procedurę odpowiedzi i zweryfikować
  dokumenty prawnie dla rzeczywistego modelu usługi.
- Wskazać faktycznych dostawców hostingu, bazy, poczty i weryfikacji,
  ich role, lokalizacje, ewentualne transfery i zabezpieczenia.
- Potwierdzić produkcyjną retencję logów, backupów i procedurę po restore
  zgodnie z decyzjami 7A. Prawdziwe Google i Cloudflare nadal wymagają
  odbioru ze skonfigurowanymi usługami.

Autor może teraz ocenić czytelność formularzy i dokumentów na telefonie,
język PL/EN oraz nawigację ze stopki. Lokalnie dostępne na porcie 3104.

Odbiór mobilny 7B w Chromium z JavaScriptem i emulacją dotyku: 4/4
kombinacje szerokości 320 i 390 px oraz PL/EN przeszły. Z formularza
rejestracji otwarto regulamin w nowej karcie (wersja local-draft-2,
checkbox pozostał niezaznaczony) i politykę prywatności. Sprawdzono
wszystkie trzy linki stopki, treść dokumentów, informację o niezbędnych
cookies i przełączenie języka na stronie ustawień. Brak poziomego
przewijania, wyjątków JS i zapisanych cookies w tej anonimowej próbie.
Na zrzucie PL przy 320 px nagłówek i stopka zawijają się czytelnie.
Próba obejmowała emulację Chromium. Natywne Safari i fizyczny ekran
telefonu nie były przedmiotem tego sprawdzenia.

### Ręczny odbiór etapu 3 — uzupełnienie instrukcji

Autor wykonał 3-A–3-N. Dalsza [instrukcja od 3-O](ACCEPTANCE.md#odbior-uzytkownika-3o) obejmuje funkcje widoczne na ekranie. Weryfikacja bezpieczeństwa i prywatności pozostaje po stronie Codex. [Zasady przygotowania instrukcji](INSTRUKCJE-ODBIORU.md) obowiązują również przy kolejnych etapach. Autor następnie odebrał etap 3 bez uwag wymagających poprawek.
