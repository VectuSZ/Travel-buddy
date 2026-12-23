# Odbiór lokalnego MVP

## Decyzja autora i punkt wznowienia

30 listopada 2026 autor potwierdził zakończenie odbioru etapów **1, 2A, 2B, 3 i 4**. Odbiór etapu 4 obejmuje wszystkie 17 uwag. Tabela poprawek 1–16 poniżej opisuje rozwiązania i sprawdzenia każdej uwagi. Osobny wpis dla uwagi 17 dokumentuje końcowy wygląd listy uczestników. [Poprawki 1–16](#ponowny-odbiór-16-uwag--29-listopada-2026) · [Pełne profile i oznaczenie organizatora](#uwaga-17--pełne-profile-na-wyprawie-30-listopada-2026)

**Decyzja autora, 3 grudnia 2026. Etap 5 odebrany wraz ze wszystkimi 23 poprawkami.** Poprzednie wpisy zachowują wyniki poszczególnych prób. Punktem wznowienia jest [odbiór etapu 6](#etap-6--moderacja-i-zgłaszanie-nadużyć).

**23 grudnia 2026.** Ręczne odbiory etapów B są odłożone do jednego wspólnego odbioru przed B7. Lista: [Odłożone odbiory](#odłożone-odbiory).

**7 grudnia 2026.** Przygotowano z wyprzedzeniem [instrukcję odbioru 7B](#etap-7b--dokumenty-plen-cookies-i-seo-przygotowanie-7-xii-2026) (analiza statyczna, plan testów i symulacji, nic nie uruchomiono). Kolejność odbioru: 6 → 7A → 7B.

## Odłożone odbiory

Etapy zaimplementowane i zweryfikowane technicznie, ale jeszcze nieodebrane przez autora. Odbierasz je razem, jednym ściągaczem, najpóźniej przed B7 (DECISIONS.md, 23 XII 2026).

### Jak uruchomić wspólny odbiór (B0 i B1)

Uruchom Docker Desktop, potem w katalogu projektu:

```sh
./scripts/odbior-beta.sh
```

Po około minucie pojawi się „GOTOWE.”. Otwórz ściągacz: **http://localhost:3196** i kliknij „Wyskakujące okno”.

- 33 kroki: przygotowanie, 28 kroków jednej historii i 4 decyzje. Szacunkowo 60–75 minut (około 2 minuty na krok), można przerwać w dowolnym miejscu.
- Aplikacja: http://localhost:3170 (backend 8100). Mailpit: http://localhost:8025. Nazwa produktu w odbiorze: „Wspólna Droga”.
- Dwa okna: zwykłe Chrome (Nina, potem Pola i Emma) oraz incognito (Wiktor, przez cały odbiór).
- Ctrl+C zatrzymuje aplikację i ściągacz. Ponowny start tym samym poleceniem zachowuje dane, postęp i uwagi; zeruje tylko limity trzymane w pamięci. Kontenery PostgreSQL i Mailpit działają dalej.
- Przy przerwie nie usuwaj kontenera Mailpit: trzyma wiadomości tylko w pamięci.
- Uwagi: `../odbior-narzedzia/testerBeta/uwagi-beta.md`, postęp: `postep.json` obok. „Zacznij od nowa” odkłada je do kopii, ale nie cofa zmian w aplikacji.
- Baza `travel_buddy_beta_manual`, zdjęcia `backend/.travel-buddy-photos-beta`, logi `../odbior-narzedzia/testerBeta/logs`.

Hasło wszystkich kont: `OdbiorBeta-Haslo-Testowe!` (fikcyjne).

| Konto | E-mail | Stan początkowy |
| --- | --- | --- |
| Nina | `beta-nina@example.test` | Nie istnieje. Rejestruje ją autor w kroku B0.3 |
| Wiktor | `beta-wiktor@example.test` | Potwierdzony organizator: „Tatry na weekend”, „Bieszczady jesienią”, „Porto walking days” |
| Pola | `beta-pola@example.test` | Potwierdzona. Czekające zgłoszenia na Tatry i Bieszczady; wydatki i motywacje dawniej „tylko do porównań” |
| Emma | `beta-emma@example.test` | EN, niepotwierdzona. Szkic „Lake Como walk” |

Po ostatnim kroku napisz „przeczytaj uwagi”.

**Próba narzędzi (23 XII)** na osobnej, już usuniętej bazie, portach i Mailpit: pierwszy start, drugi start przed odbiorem i po nim (seed nie zmienił kont, wypraw ani zgłoszeń, postęp i uwagi bez zmian), start przy zajętym porcie (odmowa, działające środowisko bez szkody), Ctrl+C po starcie i w jego trakcie (porty wolne). W Chromium przeszły wszystkie kroki z klikaniem: linki, napisy i wyniki się zgadzają. Skrypt próby sam wywołał powrót do karty z banerem (B0.9 i B0.13). Domyślnych portów i budowania frontendu przez skrypt nie próbowano; sprawdzono tylko warunek, który o budowaniu decyduje.

### Czego nie ma w ściągaczu

Pokrywają to testy automatyczne:

| Pominięte | Test |
| --- | --- |
| Drugie użycie tego samego linku, wygaśnięcie linku | `EmailVerificationTest` |
| Limit wysyłek po odświeżeniu strony | `verification.spec.ts` |
| Wyczyszczenie pola preferencji, zmiana dawnej wartości bez zgody | `preferences.spec.ts`, `ProfilePreferencesTest` |
| Telefon ukryty flagą (API 404, brak sekcji) | `PhoneVerificationDisabledTest`, `preferences.spec.ts` |
| Wycofanie oczekującego zgłoszenia nie wysyła powiadomień, brak podwójnych powiadomień | `ApplicationNoticesTest` |
| Brak kontaktów i adresów w publicznym API | `ProfileResourceTest` |

Poza ściągaczem są też: pełne przejście po angielsku na komputerze i po polsku na telefonie (jest krótka próbka EN na 390 px) oraz awaria serwera poczty (sprawdzona technicznie przy B1).

### Dopisanie kolejnego etapu

Dopisz konta, wyprawy i zgłoszenia do list w `scripts/seed-beta.mjs` oraz około 10 kroków do tablicy `S` w `testerBeta/index.html`, w pasującym miejscu historii. Nie zmieniaj istniejących `id` kroków, adresów kont ani tytułów wypraw: po nich narzędzia rozpoznają postęp i dane autora. Wiktor ma już 3 publikacje dziennie (limit) i 3 z 5 otwartych wypraw.

### B0 — start bety (z 8.0, 8A1 i 8B cz. 1)

Do sprawdzenia ręcznie:
1. Nazwa produktu z konfiguracji jest wszędzie, w PL i EN.
2. Odmowa publikacji i zgłoszenia bez potwierdzonego e-maila: baner, wysyłka, link z Mailpit, powodzenie obu akcji.
3. Limit trzech wysyłek z odliczaniem; działa tylko najnowszy link i tylko raz.
4. Profil: „Na platformie od” i etykieta e-maila, bez adresu i bez telefonu.
5. „Jak podróżuję”: przed zapisem wiadomo, że pola są publiczne; wyczyszczone pole znika; dawne wartości prywatne wymagają zgody.
6. To samo po angielsku i na ekranie 390 px.

Kroki ściągacza: B0.1–B0.14 oraz decyzje D.1, D.2 i D.4. Punkt 3 (link działa tylko raz) i znikanie wyczyszczonego pola z punktu 5 pokrywają testy.

### B1 — powiadomienia o zgłoszeniach

Dwa konta w osobnych oknach (organizator i podróżnik) oraz Mailpit. Do sprawdzenia ręcznie:
1. Podróżnik wysyła zgłoszenie. Organizator widzi je w dzwonku i w e-mailu, a oba linki otwierają zgłoszenia tej wyprawy.
2. Organizator przyjmuje. Podróżnik dostaje wpis i e-mail; link prowadzi do „Moich zgłoszeń”, skąd widać kontakty grupy.
3. Organizator odrzuca inne zgłoszenie. Czy treść jest zrozumiała i uprzejma?
4. Organizator zamyka nabór z oczekującym zgłoszeniem. Czy jest jasne, że to nie ocena osoby?
5. Przyjęty uczestnik rezygnuje: organizator dostaje wpis i e-mail. Wycofanie oczekującego zgłoszenia nie wysyła niczego.
6. Konto z językiem angielskim dostaje angielski e-mail i link do angielskiej strony.
7. Link z e-maila otwarty bez logowania prosi o zalogowanie.

Kroki ściągacza: B1.1–B1.14 oraz decyzje D.3 i D.4. Pokrycie automatyczne: `ApplicationNoticesTest`, `notifications.spec.ts`.

### B2 — zmiana hasła i usuwanie wypraw

Jeszcze bez kroków w ściągaczu. Do sprawdzenia ręcznie:
1. Zmiana hasła w „Moim koncie”, gdy to samo konto jest otwarte w drugim oknie. Drugie okno po odświeżeniu prosi o logowanie; działa tylko nowe hasło.
2. Złe aktualne hasło i zbyt krótkie nowe. Czy komunikat mówi, co poprawić?
3. E-mail o zmianie hasła. Czy wiadomo, co zrobić, jeśli to nie ja?
4. Usunięcie szkicu: najpierw „Anuluj”, potem potwierdzenie. Czy okno jasno mówi, czego nie da się cofnąć?
5. Usunięcie otwartej wyprawy z oczekującym zgłoszeniem. Zgłaszający dostaje e-mail, a zgłoszenie znika z „Moich zgłoszeń”. Czy treść jest uprzejma i zrozumiała?
6. Wyprawa z przyjętym uczestnikiem: przycisk nieaktywny z wyjaśnieniem. Po rezygnacji uczestnika i odświeżeniu usunięcie działa.
7. Zgłoszenie nadużycia na wyprawę, którą organizator potem usuwa. Moderator widzi tytuł, opis i organizatora, a organizator nie dowiaduje się o zgłoszeniu.
8. Trzy publikacje jednego dnia i usunięcie jednej wyprawy: czwarta publikacja nadal jest odrzucona.

Pokrycie automatyczne: `TripDeletionTest`, `PasswordChangeTest`, `password.spec.ts`, `trip-deletion.spec.ts`.

## Etap 1 — 19 listopada 2026

**Etap 1 odebrany 24 listopada 2026.** Autor potwierdził poprawne działanie po pięciu poprawkach. Poniższe wpisy z 19 listopada dokumentują przebieg audytu.

### Wymagania i stan implementacji

Podstawą są PLAN §5, „Etap 1”, pierwszy wpis DECISIONS oraz bieżące przekazanie w STATUS. Kryterium końcowe obejmuje start w czystym katalogu, odczyt PostgreSQL przez API i SSR, oba języki oraz zachowanie danych po restarcie.

| Wymaganie i kryterium | Ocena | Dowód i odstępstwa |
| --- | --- | --- |
| Lokalny checkout z instrukcją, powtarzalne zależności i jawne źródło konfiguracji | Zaimplementowany | README prowadzi przez kopię .env.example, npm ci i trzy terminale. scripts/backend.sh eksportuje .env, wybiera JDK 21 i uruchamia dołączony mvnw. Lockfile pozwolił odtworzyć frontend. Początkowa sekcja „Ograniczenia” README opisuje historyczny produkt i mylnie sugeruje brak edycji i filtrów w obecnej wersji. |
| PostgreSQL 17 na loopback, nazwany wolumen, gotowość i brak drugiej bazy Dev Services | Zaimplementowany | compose.yaml przypina 17.6, port 5433 i pg_isready. application.properties wyłącza Dev Services. W próbie zmieniono port hosta na 25433. Pełny Compose uruchamia też Mailpit dodany po etapie 1. |
| Model, migracje, walidacja ORM i deterministyczne dane demonstracyjne | Zaimplementowany | V1 tworzy UUID, tytuł, kraj, opis, daty i język PL/EN, wymaga końca najwcześniej w dniu początku. V2 w db/demo wstawia dwie wyprawy. Późniejsze V7 i V9 wiążą je z organizatorem i publikują. Lokalizacja demo jest dodana w dev/test. Flyway migruje przy starcie, Hibernate ma strategię validate. |
| Publiczne GET listy i szczegółów, jawne DTO, 404 | Zaimplementowany | TripResourceTest potwierdza items, szczegóły i zestaw pól oraz 404 dla brakującego UUID. TripSearch ogranicza listę do otwartych, widocznych wypraw aktywnych autorów. Obecnie sortuje po publikacji i UUID malejąco. Lista jest stronicowana. Gość czyta bez konta. |
| Nuxt SSR z danymi z bazy, proxy, PL/EN i mobilna nawigacja | Zaimplementowany | PublicTripList.vue i strony szczegółów używają useFetch, frontend/server/api/v1/[...path].ts przekazuje GET do backendu. Treść autora zachowuje język. Dawny URL szczegółów prowadzi przez 301 do adresu ze slugiem. Cztery odpowiedzi SSR i atrybuty lang sprawdzone. Wygoda nawigacji na telefonie czeka na autora. |
| Lokalne serwery developerskie z hot reload, readiness i testy | Zaimplementowany | quarkus:dev zgłosił Live Coding, npm run dev uruchomił Vite. Readiness obejmuje pulę JDBC. Próbę zmiany źródła na żywo pozostawiono do ręcznego odbioru. |
| Zachowanie danych po restarcie PostgreSQL | Zaimplementowany | Po odzyskaniu połączenia pełna odpowiedź listy była identyczna bajt w bajt. Dostępność API zaraz po gotowości kontenera ma odrębny defekt opisany poniżej. |

Obecne konta i formularze wynikają z następnych etapów. Publiczny odczyt nadal nie wymaga roli ani danych kontaktowych. Na czystej bazie test listy zakłada dokładnie dwa rekordy. Na bazie z dodatkowymi wyprawami ten warunek nie jest miarodajny.

### Przebieg i wyniki

macOS 27.2.1 arm64, Temurin 21.0.13, Maven 3.9.11 z wrappera, Node v24.22.2, npm 11.19.1, Docker Engine 29.9.2, Compose v5.6.1, Quarkus 3.40.1, Nuxt 4.6.4. Wersje sprawdzono przez `./scripts/backend.sh -version`, `node -v`, `npm -v`, `docker compose version`, `docker info --format '{{.ServerVersion}}'` i logi startowe.

Polecenia odtwarzające izolację używaną w audycie (pierwszy blok wykonano jednorazowo z katalogu głównego projektu, po utworzeniu pustego katalogu tymczasowego). **Do ręcznego odbioru tej samej kopii przejdź od razu do drugiego bloku.**

```sh
git clone --no-hardlinks . /private/tmp/travel1.dus66e/repo
cd /private/tmp/travel1.dus66e/repo
cp .env.example .env
sed 's/5433:5432/25433:5432/' compose.yaml > compose.audit.yaml
echo 'QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://127.0.0.1:25433/travel_buddy' >> .env
npm ci --prefix frontend --offline
```

Użyto istniejących cache Maven i npm. Był to świeży checkout z nowym wolumenem, bez próby pobierania zależności na pustym komputerze. Osobny projekt Compose pozwolił zachować domyślną nazwę bazy we własnej instancji. Pominięto Mailpit, zbędny dla publicznego odczytu.

```sh
# Terminal 1
cd /private/tmp/travel1.dus66e/repo
docker compose -p travel1dus66e -f compose.audit.yaml up -d --wait postgres
./scripts/backend.sh test -Dtest=TripResourceTest -Dquarkus.http.test-port=28081
./scripts/backend.sh quarkus:dev -Dquarkus.http.port=28080 -Ddebug=false

# Terminal 2
cd /private/tmp/travel1.dus66e/repo/frontend
npm run typecheck && npm run build
NUXT_BACKEND_URL=http://127.0.0.1:28080 npm run dev

# Terminal 3
cd /private/tmp/travel1.dus66e/repo
curl -fsS http://127.0.0.1:28080/q/health/ready
node scripts/check-ssr.mjs
docker compose -p travel1dus66e -f compose.audit.yaml exec -T postgres psql -U travel_buddy_dev -d travel_buddy -c 'SELECT version,success FROM flyway_schema_history ORDER BY installed_rank'
```

- Instalacja z lockfile zakończona. Typecheck i build przeszły. Publiczne testy PostgreSQL przeszły 2/2, bez pominięć. Flyway zastosował V1–V13 w public i travel_buddy_test. Odczyt SQL z public potwierdził 13 sukcesów.
- Readiness backendu i Database connections health check dały UP. Porównano przez cmp odpowiedzi curl z /api/v1/trips na 3000 i 28080, były identyczne. Skrypt SSR znalazł „Weekend w Tatrach” poza head i script na liście i szczegółach w obu językach (4/4). Dodatkowy odczyt fetch bez automatycznych przekierowań wykazał 301 na obu dawnych adresach, końcowy HTML miał właściwy lang. Brakujący UUID przez Nuxt dał 404.
- Przy działającym Quarkusie wykonano polecenia stop i up z poniższego scenariusza 5. Dwa kolejne GET listy po gotowości kontenera dały 500, następny pomiar 200 z identycznym JSON jak przed restartem (`cmp ../before.json ../retry.json`). Readiness wrócił do UP bez restartu Quarkusa.
- Po zatrzymaniu backendu GET / i /en w Nuxt dały 502 i odpowiednio „Nie udało się pobrać danych.” oraz „Could not load data.” w HTML poza skryptami. Po audycie zatrzymano oba serwery oraz audytowy kontener. Wolumen, checkout i logi w /private/tmp/travel1.dus66e zachowano lokalnie.

### Defekt i decyzje do podjęcia

**E1-01.** Zdrowy PostgreSQL po restarcie nie gwarantuje powodzenia pierwszego odczytu przez działający backend. Log obu odpowiedzi 500 zawiera GenericJDBCException i „FATAL: terminating connection due to administrator command”. Prawdopodobna przyczyna to ponowne użycie połączeń z puli zerwanych podczas zatrzymania bazy. Propozycja do decyzji autora: sprawdzić walidację połączeń przed wydaniem z puli i powtórzyć pomiar pierwszych GET po restarcie. Osobna propozycja dokumentacyjna: oznaczyć historyczne ograniczenia w README. W fazie audytu nie wprowadzono poprawek.

### Scenariusze ręczne dla autora

Wszystkie próby wykonaj na kopii audytowej. Port 3000 musi być wolny. Przed startem kolejnych terminali sprawdź, że bieżący katalog odpowiada instrukcji. Dla szczegółów użyj UUID 11111111-1111-4111-8111-111111111111.

| Próba | Warunki początkowe | Kroki i dane | Oczekiwany rezultat |
| --- | --- | --- | --- |
| 1. Start i gotowość | Docker działa, kopia i wolumen audytu zachowane | Uruchom terminale 1–3 według drugiego bloku. | PostgreSQL healthy, Quarkus i Nuxt nasłuchują, readiness UP, historia Flyway bez nieudanych wpisów. Ponowny start nie duplikuje seedów. |
| 2. Gość, lista i szczegóły | Serwery działają, prywatne okno bez sesji | Otwórz http://localhost:3000, kliknij „Weekend w Tatrach”, wróć i wybierz „Discover Portugal”. W szczegółach przełącz PL/EN. | Dwie wyprawy, szczegóły odpowiedniej pozycji, dla Tatr daty 12–14 czerwca 2027. Etykiety zmieniają język, tytuły i opisy pozostają w języku autora. Brak wymogu logowania. |
| 3. SSR i nawigacja mobilna | Gość, szerokość 320 lub 390 px | Otwórz /en, przejdź do szczegółów, przełącz PL, wróć na listę. Wyświetl źródło strony. | Linki i przełącznik dostępne bez poziomego przewijania, poprawny język po nawigacji. Tytuł jest w treści HTML przed wykonaniem JS. |
| 4. Brakujący rekord i pusty wynik | Działające API i Nuxt | Otwórz /trips/99999999-9999-4999-8999-999999999999. Na liście wpisz w pole kraju JP i zastosuj. Następnie otwórz /?size=0. | Brakujące szczegóły dają HTTP 404. Dla JP na danych demo pojawia się pusta lista i komunikat. Dla size=0 API zwraca 400, a strona pokazuje błąd walidacji. Publiczny odczyt etapu 1 nie ma formularza zapisu. |
| 5. Trwałość i E1-01 | Działające serwery, katalog audytu, wykonany co najmniej jeden odczyt listy | Wykonaj blok restartu pod tabelą, zapisz kolejno statusy HTTP. | Dane i UUID przetrwają. Docelowo pierwszy GET po gotowości daje 200. W audycie dwa razy wystąpiło 500 przed odzyskaniem połączenia. |
| 6. Awaria backendu | Nuxt działa, lista wcześniej się wczytała | Zatrzymaj Quarkusa przez Ctrl+C w terminalu 1. Odśwież / i /en, następnie ponownie uruchom Quarkusa. | Lista pokazuje komunikat błędu w wybranym języku. Po powrocie backendu odświeżenie przywraca listę. |
| 7. Hot reload | Oba serwery dev działają w kopii | W kopii zmień na chwilę widoczny tekst w frontend/i18n/locales/pl.json. Na backendzie zmień tymczasowo tytuł w mapowaniu publicznej odpowiedzi i ponów GET. Cofnij obie własne edycje. | Zmieniony tekst widać bez ręcznego restartu procesu, po cofnięciu wraca poprzedni. Dane w PostgreSQL pozostają te same. |

```sh
cd /private/tmp/travel1.dus66e/repo
curl -fsS http://127.0.0.1:28080/api/v1/trips > ../manual-before.json
docker compose -p travel1dus66e -f compose.audit.yaml stop postgres
docker compose -p travel1dus66e -f compose.audit.yaml up -d --wait postgres
curl -sS -o ../manual-after.json -w '%{http_code}\n' http://127.0.0.1:28080/api/v1/trips
# Zapisz pierwszy kod. W przypadku 500 powtórz ostatni curl do pierwszego 200.
cmp ../manual-before.json ../manual-after.json
```

Po próbach zatrzymaj serwery przez Ctrl+C i wykonaj polecenie stop postgres z bloku restartu. Pozostawia ono wolumen do dalszego odbioru.

**Stan pierwszej próby z 19 listopada:** oczekiwanie na uwagi autora.

### Powtórka przed odbiorem autora — 19 listopada 2026

W izolowanej kopii wykonano ścieżkę gościa w lokalnym Chromium sterowanym przez Playwright (`node --input-type=module` z pakietem @playwright/test). Na każdej z szerokości 1280, 390 i 320 px sprawdzono dwie karty na liście, kliknięcia Weekend w Tatrach → EN → Travel Buddy → Discover Portugal → PL, tytuły szczegółów i zmianę lang. Po każdym kliknięciu szerokość dokumentu odpowiadała szerokości okna. Dla każdego rozmiaru przeszły też próby pustej listy JP, błędnego size=0 (400) i brakującego UUID (404).

Powtórzono stop/up z próby 5 na tym samym wolumenie. Pięć kolejnych odczytów GET po healthy dało **500, 500, 200, 200, 200**. Ostatnia lista była identyczna z zapisaną przed restartem (cmp). Ponowne `node scripts/check-ssr.mjs` przeszło 4/4. E1-01 jest powtarzalny. Pozostawiono działające audytowe UI na localhost:3000 i backend na 127.0.0.1:28080 do prób autora. Ręczna ocena autora i decyzja o poprawkach pozostają otwarte.

### Poprawki po uwagach autora — 19 listopada 2026

**Status:** autor zlecił poprawę E1-01 i pięciu elementów interfejsu. Zmiany są gotowe do ponownego odbioru etapu 1.

| Uwaga | Rozwiązanie | Wynik weryfikacji |
| --- | --- | --- |
| E1-01. Dwa błędy 500 po restarcie | Agroal sprawdza połączenie przy pobraniu z puli. | Trzy kolejne cykle stop/up. Pierwszy GET po healthy za każdym razem 200, bez prób ponawiania. Pełna lista zgodna z odpowiedzią sprzed restartu w każdym cyklu. |
| 1. Filtry przesłaniały wyprawy | Domyślnie zwinięty panel, licznik zastosowanych kryteriów, rozwijanie z zachowaniem wartości, zwinięcie po zastosowaniu lub wyczyszczeniu. Rozmiar strony i numer strony nie zwiększają licznika. | PL/EN, desktop/telefon: dwa kryteria, odtworzenie wartości, wyczyszczenie URL, zmiana strony, powrót w historii i SSR skopiowanego adresu. |
| 2. Kraje wymagały kodów ISO | Wspólny wybór kraju w filtrach i edytorze. Można wpisać fragment polskiej lub angielskiej nazwy, wybrać wynik dotykiem, myszą lub strzałkami i Enter. | Sprawdzone aliasy GB, filtr PT oraz tworzenie, zapis, ponowna edycja i publikacja trasy SK/PL. W URL i API pozostają kody ISO. |
| 3. Nieczytelne trasy | Karta pokazuje unikalne kraje i kontynenty, maksymalnie trzy wiersze. Szczegóły pokazują pełną trasę wraz z miastami. Reguły krajów transkontynentalnych opisano w DECISIONS. | Sprawdzone 249 kodów, nazwy PL/EN, karta SK/PL z jednym wystąpieniem Europy, a także trasa PL/GB/PL/EG z dwoma kontynentami. |
| 4. Słabo widoczny status | Etykieta przy tytule pokazuje stan otwarty, zamknięty lub pełny. Zielony wyróżnia otwartą wyprawę z miejscami. Backend oblicza dostępność wspólnie z walidacją zgłoszenia. | PL/EN: złożenie zgłoszenia na otwartą wyprawę, akceptacja ostatniej osoby, etykieta pełnej wyprawy, ukrycie formularza, zwolnienie miejsca po wycofaniu oraz zamknięcie przez autora. |
| 5. Przełącznik języków | Lista pobiera języki z konfiguracji i18n, oznacza aktualny język i zamyka się po wyborze, Escape lub kliknięciu poza nią. | PL→EN i EN→PL, ze sprawdzeniem bieżącego języka, zamknięcia menu i zachowania kraju oraz budżetu w URL. |

**Środowisko.** Weryfikację wykonano na zmienionych źródłach skopiowanych do istniejącego checkoutu audytowego. Publiczny serwer do odbioru działa na localhost:3000. Testy zapisujące dane korzystały z osobnego schematu e1_ui, backendu 28082 oraz zbudowanego frontendu 3105. Lokalny limit rejestracji zwiększono wyłącznie dla tego procesu. Przebiegi Chromium używały okien 1280×800 i 390×844 z emulacją urządzenia dotykowego. Fizyczny telefon pozostaje do oceny autora.

**Polecenia i dowody**

- W katalogu frontend przeszły `npm run typecheck` i `npm run build`.
- `./scripts/backend.sh test -Dtest=TripResourceTest,TripSearchTest,ModerationTest -Dquarkus.http.test-port=28081` — 11/11. Klasa ModerationTest dziedziczy pięć scenariuszy ApplicationServiceTest. Próba uruchomienia samej klasy bazowej obok testów API wykazała konflikt tworzenia instancji w CDI (pięć błędów inicjalizacji). Przypadki wykonano przez klasę potomną.
- `node scripts/check-ssr.mjs` — 4/4. W kopii audytowej użyto lokalnego acceptance.config.ts rozszerzającego konfigurację Playwright o projekty desktop i phone. `E2E_BASE_URL=http://localhost:3105 npx playwright test -c acceptance.config.ts search.spec.ts` — 6/6. Te same testy na developerskim porcie 3000 — 6/6.
- `E2E_BASE_URL=http://localhost:3105 npx playwright test -c acceptance.config.ts applications.spec.ts trips.spec.ts profiles.spec.ts` — 10/10 na finalnym buildzie. Łącznie 16/16 testów przeglądarkowych buildu.
- Podczas prób wykryto różnice w nazwach kontynentów z Intl między Node i Chromium oraz możliwość kliknięcia przycisku, zanim Nuxt podłączy obsługę zdarzeń. Kontynenty mają teraz jawne tłumaczenia, a przyciski filtrów i języka stają się aktywne po zamontowaniu komponentu.
- Do pomiaru E1-01 użyto bloku restartu z próby 5, z opcją `curl --retry 0`, bez kontroli readiness Quarkusa pomiędzy startem bazy a pierwszym GET. Baza i wolumen developerski autora pozostały poza próbą.

### Ponowny odbiór przez autora

Wykonaj próby na localhost:3000, najpierw w dużym oknie, potem w wąskim. Powtórz w EN. Próby 1–4 są dostępne dla gościa.

1. **Lista i filtry.** Wejdź na stronę główną. Powinny być od razu widoczne karty. Kliknij Filtry, wpisz „Polan”, wybierz Polskę, ustaw minimalny budżet 100 i zastosuj. Oczekuj zwinięcia panelu, „Filtry (2)”, parametru country=PL oraz wyprawy w Tatry. Otwórz panel ponownie, sprawdź wartości i użyj „Wyczyść filtry”. Obie wyprawy powinny wrócić.
2. **Aliasy.** Wpisz „Anglia” lub „England”, wybierz Wielką Brytanię i zastosuj. W URL powinno być country=GB. Pusty wynik na danych demonstracyjnych jest prawidłowy.
3. **Język.** Pozostaw aktywny filtr. Kliknij PL, sprawdź znacznik przy PL, zamknij Escape. Otwórz ponownie i kliknij tytuł strony. Za trzecim razem wybierz EN. Oczekuj zamkniętego menu, zachowanego filtra i angielskich etykiet. Na szczegółach zmiana języka powinna pozostawić tę samą wyprawę.
4. **Karta i szczegóły.** Wyczyść filtry. Na karcie Tatr porównaj „Polska · Europa” i „Poland · Europe”. Otwórz szczegóły. Sprawdź pełną nazwę kraju i zieloną etykietę otwartej wyprawy przy tytule.
5. **Edytor.** Jako organizator z gotowym profilem i kontaktem dodaj do nowej wyprawy Słowację i Polskę. Zapisz szkic, otwórz ponownie, a po uzupełnieniu wymaganych pól opublikuj. Oczekuj tych samych krajów w edytorze, obu nazw i jednej Europy na karcie. W szczegółach powinna pozostać kolejność lokalizacji.
6. **Ostatnie miejsce.** Dla powyższej wyprawy ustaw limit dwóch osób przed publikacją. Z drugiego gotowego konta wyślij zgłoszenie. Zaakceptuj jako organizator i odśwież szczegóły. Powinien pojawić się stan „Brak wolnych miejsc”. Po wycofaniu uczestnika wyprawa znów jest otwarta z miejscem. Po zamknięciu przez organizatora sprawdź szarą etykietę „Zamknięta” i brak formularza zgłoszenia.
7. **Opcjonalne własne potwierdzenie restartu.** W katalogu kopii audytowej wykonaj blok restartu z próby 5. Zapisz pierwszy kod bez odświeżania. Oczekiwany wynik to 200 i identyczne dane po cmp.

**Ostateczna decyzja autora po poprawkach:** etap 1 odebrany.

## Etap 2A — lokalne konta, 24 listopada 2026

**Ręczny odbiór: odebrany.** Autor potwierdził działanie po obu poprawkach formularza rejestracji. Badana rewizja cb7b265, początkowy git status --short pusty. Zakres wynika z PLAN „Etap 2”, podziału 2A/2B w DECISIONS i otwartej próby restartu w STATUS. Google pozostaje w 2B.

### Wymagania i wyniki

Każde wymaganie w poniższej tabeli oceniono jako **zaimplementowane**.

| Wymaganie | Implementacja i dowód |
|---|---|
| Rejestracja, walidacja, unikalność e-maila | AuthDtos, AuthService i migracja V3. Poprawny e-mail do 254 znaków, hasło i potwierdzenie po 12–1024 jednostki UTF-16. Zapis małymi literami, unikalny indeks lower(email). AuthResourceTest sprawdza 400, duplikat 409 oraz równoczesną rejestrację. |
| Akceptacja regulaminu i automatyczna sesja | Bieżąca wersja local-draft-2; wymagane zaznaczenie zgody. Backend zapisuje wersję i czas, tworzy konto ACTIVE/USER i zwraca 201 z cookie. E2E w PL/EN potwierdził przejście do własnego konta bez potwierdzania poczty. |
| Poprawne i błędne logowanie, logout | Login akceptuje inną wielkość liter e-maila. Złe hasło i nieznany użytkownik dają ten sam 401. Logout unieważnia bieżący token i usuwa cookie. Testy API i E2E. |
| Sesja po odświeżeniu, restarcie i wygaśnięciu | SessionService zapisuje sesję w PostgreSQL. Próba w Chromium z tym samym cookie po pełnym restarcie przeszła. Po 7 dniach token jest odrzucany, konto nieaktywne także traci dostęp. Test API wymusił datę wygaśnięcia w przeszłości. |
| Reset przez Mailpit i neutralna odpowiedź | Link wysyłany na adres aktywnego konta w języku rejestracji. Dla nieznanego adresu również 202, bez wiadomości. Dwa rzeczywiste przepływy przez lokalny SMTP. |
| Czas i jednorazowość resetu, unieważnienie sesji | Token ważny 30 minut. Testy odrzuciły wygasły i wykorzystany token; przy równoczesnym potwierdzeniu tylko jedna operacja wygrywa. Po zmianie hasła obie wcześniejsze sesje dały 401, stare hasło odrzucone. |
| Publiczne wyprawy oraz prywatny dostęp | Listy i szczegóły dostępne anonimowo (odbiór 1). Prywatny GET auth/session wymaga sesji, odpowiedź no-store zawiera własny e-mail. Próba gościa na /account przekierowała do /login; dane konta są pobierane po stronie klienta. Publiczny HTML sprawdzony pod kątem braku własnego e-maila. |
| Formularze PL/EN i błędy | AuthForm i tłumaczenia obsługują rejestrację, login, odzyskanie i reset. E2E przeszedł w obu językach. Przy różnym potwierdzeniu Chromium pokazał alert, zachował e-mail i pozwolił poprawić dane. HTML używa też natywnej walidacji wymaganych pól, długości i typu email; język natywnego komunikatu zależy od przeglądarki. |
| Ochrona hasła, sesji i CSRF | Password4j Argon2id: 19456 KiB, 2 iteracje, równoległość 1, losowa sól 16 bajtów. Sesje i tokeny resetu mają 32 losowe bajty; w bazie SHA-256. Cookie sesji HttpOnly, SameSite=Lax, Path=/; w lokalnym HTTP bez Secure, poza dev/test z Secure. Zapisy wymagają tokenu CSRF i zgodnego Origin. Brak sesji w localStorage. Testy API i kontraktu cookie. |
| Ograniczanie prób | Login 10/15 min na IP oraz na konto, rejestracja 5/h na IP, żądanie resetu 10/h na IP i 3/h na adres. Po przekroczeniu 429. Testy limitów i wygasania okna przeszły. Liczniki są lokalne dla procesu; za lokalnym proxy użytkownicy współdzielą IP. |

**Wyniki automatyczne.** W osobnym projekcie Compose tb2a1124 utworzono nowy wolumen PostgreSQL i osobny Mailpit. Testy API używały schematu travel_buddy_test, a przeglądarka profilu dev na tej samej izolowanej instancji. Zwykłe środowisko autora pozostało uruchomione.

- `./scripts/backend.sh test -Dtest=AuthResourceTest,RateLimiterTest -Dquarkus.http.test-port=28085` — **19/19**, 0 błędów i pominięć (18 metod API obejmuje także istniejące przypadki regresyjne, 1 test magazynu limitów).
- `npm ci --offline --prefix frontend`, w frontend `npm run typecheck && npm run build` — zakończone poprawnie. `E2E_BASE_URL=http://localhost:3106 npx playwright test tests/auth.spec.ts` — **2/2**, 0 niezaliczonych. Wyłącznie w tymczasowej kopii istniejącego testu podstawiono porty 3106 i 28025 zamiast zaszytych 3000 i 8025. Asercje zachowano.
- Dodatkowa próba w kopii: w frontend `node restart.mjs`, zatrzymanie Quarkusa przez Ctrl+C, potwierdzenie braku nasłuchu na 28084, ten sam start Quarkusa, `node restart.mjs --after`. Konto restart-probe@example.test dało **200 przed i 200 po restarcie**. Chromium odtworzył zapisane cookie, odświeżył /account i wyświetlił ten sam e-mail bez logowania. Po sprawdzeniu wykonano logout i usunięto tymczasowy plik sesji. **1/1 przebieg**, 0 niezaliczonych.
- Brak stwierdzonego defektu blokującego 2A. Czas ważności sprawdzono przez kontrolowaną zmianę daty w testowej bazie. Reset działa z lokalnym SMTP; rzeczywista dostawa internetowa jest poza zakresem. Po otwarciu linku UI usuwa fragment tokenu z adresu. Po odświeżeniu formularza trzeba ponownie otworzyć oryginalny link.

### Uruchomienie do ręcznego odbioru

Przygotowana kopia działa na **http://localhost:3106**, skrzynka na **http://localhost:28025**, SMTP 21025, API 28084, PostgreSQL 25434. Użyj osobnego profilu przeglądarki i jednego adresu hosta localhost przez cały test. Cookies dla localhost są współdzielone między portami.

Do wznowienia zatrzymanej kopii wykonaj poniższe polecenia w osobnych terminalach. W trakcie próby restartu zatrzymuj wyłącznie proces backendu audytowego. Jeśli prowadzi go asystent, pozostaw otwartą kartę konta i poproś o restart portu 28084.

```sh
# Terminal 1 — PostgreSQL i Mailpit
cd /private/tmp/tb2a.5iq9Cz/repo
docker compose -p tb2a1124 -f compose.audit.yaml up -d --wait

# Terminal 2 — backend
cd /private/tmp/tb2a.5iq9Cz/repo
./scripts/backend.sh quarkus:dev -Dquarkus.http.port=28084 -Dauth.frontend-url=http://localhost:3106 -Dquarkus.mailer.port=21025 -Ddebug=false

# Terminal 3 — zbudowany frontend
cd /private/tmp/tb2a.5iq9Cz/repo
HOST=127.0.0.1 PORT=3106 NUXT_BACKEND_URL=http://127.0.0.1:28084 node frontend/.output/server/index.mjs
```

Standardowe uruchomienie repozytorium po przygotowaniu .env według README: z katalogu głównego `docker compose up -d --wait`, osobno `./scripts/backend.sh quarkus:dev`, w frontend `npm ci && npm run dev`. Standardowe adresy to UI http://localhost:3000, Mailpit http://localhost:8025 i SMTP 127.0.0.1:1025.

### Checklista przeglądarkowa autora

Do prób użyj świeżego adresu, np. odbior-2411-a@example.test, hasła początkowego „Wyprawa listopad 123!” i nowego „Nowa wyprawa 456!”. Dla drugiego języka użyj innego adresu i odpowiednio /en/register, /en/login, /en/account oraz /en/forgot-password. Okna A i B muszą mieć oddzielne magazyny cookies (np. dwa profile).

| Próba i warunek początkowy | Dane i kroki | Oczekiwany rezultat |
|---|---|---|
| 1. Gość, pusty profil A | Otwórz listę, kliknij Tatry, potem wpisz /account. | Lista i szczegóły są publiczne; prywatne dane pozostają niedostępne, ekran konta prowadzi do logowania. |
| 2. Błędy formularza, A bez sesji | Na /register próbuj kolejno: pusty e-mail, „abc”, hasło „krótko”, różne długie hasła, brak zgody. Po każdym błędzie popraw pole. | Formularz pozostaje otwarty, wskazuje problem, dane można poprawić, konto nie powstaje. |
| 3. Rejestracja, nowy adres | Wpisz poprawne dane, otwórz regulamin, zaznacz zgodę i zarejestruj. Odśwież stronę. | Natychmiast pojawia się własne konto z właściwym e-mailem, sesja przeżywa odświeżenie. |
| 4. Duplikat, niezależne okno B | Zarejestruj ponownie ten sam adres zapisany wielkimi literami. | Komunikat o niedostępnym adresie, brak nowej sesji w B; konto A nadal działa. |
| 5. Restart, A zalogowane | Zachowaj kartę i cookies. Zatrzymaj backend audytu w terminalu 2, ponów jego polecenie, poczekaj na start i odśwież /account. | Adres konta wciąż widoczny, aplikacja nie wymaga hasła. |
| 6. Logout i login, A zalogowane | Wyloguj się, otwórz /account, spróbuj błędnego długiego hasła, potem poprawnego z e-mailem wielkimi literami. | Po logout prywatny widok niedostępny; błędne dane dają neutralny komunikat, poprawne logowanie przywraca konto. |
| 7. Reset, konta A i B zalogowane na ten sam adres | Z /forgot-password wyślij żądanie najpierw dla brak@example.test, potem dla swojego konta. Otwórz Mailpit, wybierz wiadomość do swojego adresu. Zachowaj oryginalny link. Otwórz go i dwukrotnie wpisz nowe hasło. | Oba żądania dają neutralne potwierdzenie. Wiadomość dla istniejącego konta ma język rejestracji. Fragment tokenu znika z paska. Formularz potwierdza zmianę. |
| 8. Unieważnienie, po próbie 7 | Odśwież /account w obu profilach. Ponownie użyj oryginalnego linku i spróbuj zatwierdzić reset. Na /login sprawdź stare i nowe hasło. | Obie wcześniejsze sesje odrzucone. Zużyty link i stare hasło odrzucone; nowe hasło działa. |
| 9. Wygasły reset, nowy nieużyty link | Poproś o kolejny e-mail, odczekaj ponad 30 min, otwórz jego link i zatwierdź nowe hasło. | Komunikat o nieważnym linku; dotychczasowe hasło działa. |
| 10. Limity, na końcu prób | W osobnym oknie wykonaj 11 prób błędnego logowania tym samym poprawnym adresem i długim błędnym hasłem w 15 min. | Po wyczerpaniu limitu pojawia się komunikat o zbyt wielu próbach, API daje 429. Wcześniejsze próby mogą skrócić drogę do limitu. |

**Uwagi autora:** obie poprawki opisano poniżej. **Decyzja:** etap 2A odebrany.

### Poprawki rejestracji po uwagach autora — 2A

1. Usunięto stałą podpowiedź o długości hasła na stronach rejestracji PL/EN. Przy próbie wysłania zbyt krótkiego hasła przeglądarka wskazuje pole i pokazuje zakres 12–1024 w języku formularza. Wymagane pola, minlength, maxlength i walidacja backendu pozostają aktywne.
2. Różne hasła zgłasza teraz natywna walidacja pola potwierdzenia (setCustomValidity). Poprawienie wartości usuwa błąd. Puste pole nadal podlega walidacji required.

**Weryfikacja:** w audytowej kopii frontend przeszły `npm run typecheck`, `npm run build` i `E2E_BASE_URL=http://localhost:3106 npx playwright test tests/auth.spec.ts` (Chromium, 2/2, PL i EN). W każdej wersji sprawdzono brak stałej podpowiedzi, fokus i treść komunikatu dla krótkiego hasła oraz dla niezgodnego potwierdzenia, brak żądań rejestracji w obu błędnych próbach, wyczyszczenie błędu po korekcie i udaną rejestrację. Przeszła także dalsza część scenariuszy z logowaniem i resetem przez Mailpit.

**Do odbioru:** otwórz /register lub /en/register na porcie 3106, podaj nowy e-mail i zaznacz zgodę. Spróbuj wysłać formularz kolejno z hasłami „krótko” w obu polach, „Wyprawa listopad 123!” i innym długim potwierdzeniem, a na końcu z identycznym poprawnym hasłem. Oczekiwane kolejno: komunikat przy haśle, komunikat przy potwierdzeniu, przejście do konta. Autor potwierdził wynik ponownego odbioru etapu 2A.

## Etap 2B — Google OIDC

**Odebrany przez autora 26 listopada 2026** po poprawkach Google OIDC, łączenia metod logowania i resetu hasła. Poniżej przebieg wcześniejszych prób. Etap 2A odebrany. Podstawa analizy: PLAN, etap 2; DECISIONS, etap 2B; otwarty test rzeczywistego Google w STATUS. Na wejściu HEAD cb7b265 i lokalne zmiany odbioru 2A w dokumentacji, formularzu, tłumaczeniach i teście auth. W tym odbiorze zmieniono tylko dokumentację.

### Wymagania i ocena

| Wymaganie | Ocena | Działanie i dowód |
|---|---|---|
| Przyciski Google podczas logowania i rejestracji | Zaimplementowane | AuthForm pobiera google/config po zamontowaniu. Chromium sprawdził cztery formularze w działającym UI 3000. |
| Rejestracja nowego użytkownika Google | Zaimplementowane | Kontrolowany callback utworzył konto ACTIVE/USER bez lokalnego hasła, wpis tożsamości i sesję. Nowa tożsamość wymaga zweryfikowanego, wolnego adresu. Sam tryb login nie tworzy konta. |
| Zgoda na regulamin | Zaimplementowane | W PL i EN przycisk rejestracji aktywuje się po zaznaczeniu zgody. GoogleResource sprawdza zgodę i aktualne local-draft-2. Wersja i czas pochodzą z próby zapisanej po stronie serwera. |
| Ponowne logowanie i identyfikacja | Zaimplementowane | GoogleAccounts wyszukuje parę issuer i subject. Ten sam subject powrócił do konta nawet po zmianie e-maila u dostawcy. Migracja V4 wymusza unikalność, a transakcja szereguje równoczesne tworzenie tożsamości. |
| Konflikt z kontem na hasło | Zaimplementowane | Nowa tożsamość przy zajętym adresie dostała GOOGLE_EMAIL_CONFLICT. Test potwierdził zachowanie hasła i brak dopisanej tożsamości. |
| Utworzenie i unieważnienie sesji | Zaimplementowane | Callback tworzy zwykłą sesję przez SessionService; odczyt konta zwrócił własny e-mail. Kolejne logowanie tworzy nowy token. Wspólną obsługę logout, odrzucenie wylogowanej i wygasłej sesji sprawdził AuthResourceTest. Wylogowanie dotyczy aplikacji; przeglądarka może nadal pamiętać konto Google. |
| Anulowanie | Zaimplementowane | Test lokalnego dostawcy sprawdza obsługę odmowy. Strona wyniku wyświetla komunikat anulowania; osobno sprawdzono jej treść PL/EN w Chromium. |
| Konta nieaktywne i zablokowane | Zaimplementowane | Istniejąca tożsamość w stanach BLOCKED i DELETION_PENDING dostała GOOGLE_ACCOUNT_BLOCKED. |
| Wyłączone OIDC | Zaimplementowane | Na 3106 integracja wyłączona. Oba E2E przeszły bez przycisku Google i z działającym logowaniem na hasło. |
| Komunikaty i język | Zaimplementowane | Strona google-result tłumaczy dozwolone kody, w tym konflikt, anulowanie i wymóg rejestracji; inne mapuje na ogólny błąd. Ograniczenie: błąd samego POST start w AuthForm ma komunikat ogólny, np. przy limicie prób. |

**Ochrona poświadczeń.** Quarkus realizuje Authorization Code z PKCE S256, state i nonce. Weryfikuje podpis przez JWKS, issuer, audience i ważność ID tokenu. Żądanie startu wymaga CSRF i zgodnego Origin. Powiązanie próby z cookie HttpOnly i state obowiązuje przez 10 minut. Restart procesu przerywa rozpoczętą próbę. Ograniczenie startu to 10 prób na 15 minut na IP. DiscardOidcTokens nie utrwala tokenów dostawcy; aplikacja używa własnego cookie sesji. Proxy przekazuje przekierowania i cookies, a odpowiedzi uwierzytelniania mają no-store. Główny .env jest ignorowany przez Git. Potwierdzono obecność ustawień bez wypisywania poświadczeń.

### Sprawdzenia

- Osobna instancja PostgreSQL projektu tb2a1124 na 25434, schemat travel_buddy_test. W kopii audytowej wykonano `./scripts/backend.sh test -Dtest=GoogleOidcTest,AuthResourceTest,RateLimiterTest -Dquarkus.http.test-port=28085`. **29/29**, zero błędów i pominięć: 10 OIDC z testowym OidcProvider, 18 API kont i sesji, 1 limiter. Testowy dostawca uruchamia lokalne discovery, JWKS i wymianę kodu. Objęto także ponowne uwierzytelnienie i równoległe callbacki.
- `node scripts/check-google-proxy.mjs` — zaliczony. Kontrolowany upstream potwierdził przekazanie query, Cookie, Set-Cookie, Origin, Location oraz no-store przez zbudowanego Nuxta.
- W frontend kopii audytowej `E2E_BASE_URL=http://localhost:3106 npx playwright test tests/auth.spec.ts` — **2/2**, PL i EN, przy wyłączonym OIDC, z lokalnym Mailpit. Kopia ma podstawienia portów 3106/28025 opisane przy 2A.
- Odczyt `GET /api/v1/auth/google/config` — na 3000 enabled=true, na 3106 enabled=false. Dodatkowy przebieg Chromium na 3000 sprawdził widoczność i stan przycisku na login/register w PL i EN oraz tekst anulowania na obu stronach wyniku. Nie wysyłano formularza do Google. **Rzeczywista autoryzacja przez Google: do wykonania przez autora.**

### Konfiguracja i start

**Do ręcznego odbioru użyj http://localhost:3000.** W głównym lokalnym .env włączono Google i ustawiono Client ID oraz Client secret. Redirect URI w pliku jest zgodny z poniższym adresem. Stan procesu potwierdza publiczny endpoint config. Ważność sekretu, konfiguracja klienta w konsoli Google i uprawnienie wybranego konta testowego wymagają rzeczywistego powrotu z Google. Na porcie 3106 działa wariant bez Google, z osobną bazą.

Jeśli właściciel musi uzupełnić lub odtworzyć konfigurację:

1. W swoim projekcie w Google Cloud Console otwórz Google Auth Platform → Branding. Uzupełnij nazwę aplikacji, adres wsparcia i kontakt. W Audience dla zewnętrznych użytkowników pozostaw Testing i dodaj uprawnione adresy testowe. W Data Access sprawdź zakresy openid, email i profile. [Konfiguracja ekranu zgody Google](https://developers.google.com/workspace/guides/configure-oauth-consent)
2. W Clients wybierz klienta typu Web application lub utwórz taki klient. Do Authorized redirect URIs wpisz dokładnie `http://localhost:3000/api/v1/auth/google/callback`. [Instrukcja klienta webowego Google](https://developers.google.com/identity/protocols/oauth2/web-server)
3. W głównym lokalnym .env ustaw `GOOGLE_OIDC_ENABLED=true`, `GOOGLE_OIDC_CLIENT_ID`, `GOOGLE_OIDC_CLIENT_SECRET` z tego samego klienta oraz `GOOGLE_OIDC_REDIRECT_URI=http://localhost:3000/api/v1/auth/google/callback`. Zachowaj istniejące ustawienia bazy. Poświadczenia uzupełnij lokalnie.
4. Po zmianie konfiguracji zatrzymaj główny Quarkus przez Ctrl+C w jego terminalu i z katalogu głównego uruchom `./scripts/backend.sh quarkus:dev`. Przy starcie od zera najpierw `docker compose up -d --wait`, a w osobnym terminalu w frontend/ `npm run dev`. Sprawdź `curl -fsS http://localhost:3000/api/v1/auth/google/config` i odśwież formularz.

### Checklista rzeczywistego Google

Użyj osobnego profilu przeglądarki dla portu 3000. Przygotuj uprawnione konto Google A z wolnym adresem w tej bazie oraz drugie konto Google B, którego adres posłuży do kontrolowanego konfliktu. Konto A po rejestracji pozostanie w lokalnej bazie.

| Warunki początkowe | Kroki | Oczekiwany rezultat |
|---|---|---|
| Gość, nowe A | Na /register i /en/register sprawdź przycisk przed i po zaznaczeniu regulaminu. Na wybranej stronie kliknij przycisk po zgodzie, wybierz A u Google i zaakceptuj. | Etykieta w języku strony; start rejestracji dopiero po zgodzie. Powrót do /account lub /en/account z adresem A. |
| A zalogowane | Odśwież konto, otwórz je w drugiej karcie tego profilu, po czym wyloguj w pierwszej i odśwież drugą. | Przed logout oba widoki mają ten sam e-mail. Po logout prywatny ekran wymaga logowania. |
| A zarejestrowane, sesja aplikacji zakończona | Na /en/login wybierz Continue with Google i to samo A. Powtórz w PL po wylogowaniu. | Powrót do tego samego konta w języku formularza, bez ponownej rejestracji. |
| Gość, ekran Google umożliwia odmowę | Rozpocznij logowanie, anuluj na ekranie dostawcy. Powtórz w drugim języku, w razie potrzeby użyj świeżego profilu i konta bez wcześniejszej zgody. | Po powrocie z odmową komunikat „Logowanie anulowane.” lub „Sign-in cancelled.”, brak sesji. Samo zamknięcie karty nie wysyła callbacku. |
| B ma konto lokalne założone hasłem, bez powiązania Google | Wyloguj B. Na ekranie login wybierz Google B; sprawdź też próbę przez register ze zgodą. Następnie zaloguj się dotychczasowym hasłem. | Komunikat o zajętym adresie, brak sesji Google w aplikacji; lokalne hasło nadal działa. |
| Kopia 3106, Google wyłączone | Otwórz /login i /register oraz warianty /en. | Widoczne formularze lokalne, przycisk Google ukryty. |

**Ostateczna decyzja autora 2B:** odebrany po poprawkach.

### Ponowny odbiór na nowym Macu — 25 listopada 2026

Bieżący checkout to b4aef87. Etapy 1 i 2A odebrane przez autora, 2B oczekuje na próbę rzeczywistego Google. Wpisy o procesach na portach 3106/28084 oraz o aktywnym kliencie Google powyżej dotyczą poprzedniego komputera. Tutaj używamy localhost:3000, backendu 8080, PostgreSQL 5433 i Mailpit 8025 (SMTP 1025). Utworzono lokalny ignorowany plik .env z przykładu. Dane klienta Google trzeba przenieść osobno.

**Konfiguracja właściciela.** W istniejącym projekcie Google Auth Platform → Clients wybierz dotychczasowego klienta Web application. W Authorized redirect URIs zapisz dokładnie `http://localhost:3000/api/v1/auth/google/callback`. Dla External w trybie Testing dodaj uprawnione adresy A i B w Audience → Test users. W lokalnym .env ustaw GOOGLE_OIDC_CLIENT_ID i GOOGLE_OIDC_CLIENT_SECRET z bezpiecznie zachowanej konfiguracji klienta. Jeśli stary sekret jest zamaskowany i nie masz kopii, w szczegółach tego klienta dodaj nowy sekret i zapisz go lokalnie. Pozostaw dotychczasowy sekret używany przez inne instalacje. Ustaw GOOGLE_OIDC_ENABLED=true, uruchom ponownie backend i sprawdź na porcie 3000, że GET /api/v1/auth/google/config daje enabled=true.

**Próby na tej instalacji** (osobny profil przeglądarki, localhost w całym przebiegu):

1. Przy wyłączonym Google otwórz /login i /register w PL i EN. Sprawdź brak przycisku Google i dostępność formularza hasła. Utwórz konto lokalne B przez /register, używając adresu drugiej kontrolowanej tożsamości Google. Wyloguj się.
2. Po włączeniu integracji spróbuj logowania nowym A na /login. Oczekuj wskazania rejestracji. Na /register sprawdź blokadę przycisku przed zgodą. Zaakceptuj regulamin, wybierz A u Google i sprawdź adres na /account.
3. Odśwież konto i zrestartuj backend. Sprawdź utrzymanie sesji. Wyloguj się i odśwież drugą kartę konta. Dostęp powinien ponownie wymagać logowania. Zaloguj A przez /en/login, sprawdź powrót na /en/account z tym samym adresem.
4. Wyloguj się. W PL i EN odmów zgody na ekranie Google, jeżeli oferuje odmowę. Sprawdź komunikat anulowania oraz brak dostępu do konta. Zamknięcie karty pomija callback.
5. Spróbuj zalogować i zarejestrować B przez Google. Sprawdź komunikat o konflikcie oraz możliwość dalszego logowania hasłem. Powtórz w drugim języku.
6. Jeżeli dysponujesz uprawnionym moderatorem i przeznaczonym do tej próby kontem Google, zablokuj to konto w panelu moderacji. Sprawdź utratę dostępu oraz komunikat nieaktywnego konta przy ponownym logowaniu Google w PL i EN. Odblokuj konto po próbie. Scenariusz automatyczny inactiveAccountCannotSignIn obejmuje odmowę nowej sesji.

**Wyniki z tego komputera.** Java 21.0.13.1, Maven Wrapper 3.9.11, Node 24.22.3, npm 11.19.1, Docker Engine 29.9.3 i Compose 5.7.1. Początkowe listy kontenerów i wolumenów były puste. Obie usługi healthy. Na bazie travel_buddy sprawdzono 13 udanych migracji i dwie wyprawy demo, readiness JDBC UP oraz Mailpit HTTP 200. Tryb dev używa lokalnego symulatora Turnstile, sesji w PostgreSQL z cookie session na HTTP i SMTP 127.0.0.1:1025. Sprzątanie prób Google działa co minutę, sesji i danych prywatności co godzinę. W repozytorium brak osobnej konfiguracji uruchomieniowej IntelliJ.

Na osobnej bazie travel_buddy_acceptance_2b uruchomiono:

```sh
./scripts/backend.sh test -Dtest=GoogleOidcTest,AuthResourceTest,RateLimiterTest -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_acceptance_2b
```

Wynik 29/29, w tym 10 Google, 18 kont i sesji, 1 limitera. Zero błędów i pominięć. npm ci, build Nuxta oraz node scripts/check-google-proxy.mjs przeszły. Playwright tests/auth.spec.ts wykonano w obu językach na tej samej osobnej bazie, z pomocniczym backendem na 28084 i zbudowanym Nuxtem na 3000. Pierwsza próba 0/2 przekroczyła pięciosekundowy czas asercji przejścia na konto (PL) i komunikatu resetu (EN). Powtórzenie po zakończeniu startu usług, bez zmiany testu, dało 2/2 w 19 sekund. Przyczyna pierwszych opóźnień nieustalona. Próba z rzeczywistymi poświadczeniami Google pozostaje otwarta.

Na docelowym Nuxt dev na localhost:3000 odczyt google/config zwrócił enabled=false. Skrypt node scripts/check-ssr.mjs potwierdził listy i szczegóły w PL i EN (4/4).

**26 listopada 2026.** Po lokalnym uzupełnieniu danych klienta i restarcie Quarkusa endpoint konfiguracji przez Nuxt potwierdził aktywne OIDC. W Chromium sprawdzono przycisk Google na login/register w PL i EN oraz blokadę rejestracji przed zgodą. Start przez frontend wygenerował przekierowanie do accounts.google.com z redirect_uri równym http://localhost:3000/api/v1/auth/google/callback. Próbę zatrzymano przed ekranem dostawcy. Rzeczywisty callback, sesja i decyzja autora pozostają do ręcznego odbioru.

### Poprawki po ręcznym odbiorze 2B — 26 listopada 2026

Obie uwagi autora mają wysoki priorytet. Poniższa checklista zastępuje wcześniejsze próby wymagające wyboru osobnej rejestracji Google i zgody przed przekierowaniem.

1. **Wspólne wejście i zgoda po callbacku.** Na obu formularzach przycisk Google rozpoczyna ten sam proces. Nowa, zweryfikowana tożsamość z wolnym adresem dostaje osobny ekran zgody PL/EN z linkami do dokumentów. Rezygnacja zużywa próbę i prowadzi do logowania. Akceptacja zapisuje zgodę i tworzy konto, tożsamość i sesję. Powracająca aktywna tożsamość przechodzi do konta. Zajęty adres daje komunikat z drogą do logowania hasłem. Konto zablokowane nie otrzymuje sesji.
2. **Wybór konta po wylogowaniu.** Zwykła autoryzacja wysyła `prompt=select_account` bez login_hint. W ścieżce usuwania konta aplikacja nadal wymaga świeżego uwierzytelnienia tej samej tożsamości i zgodności sesji.

**Ręczny odbiór prawdziwego Google — oczekuje na autora.** Użyj tego samego profilu przeglądarki i localhost:3000 przez całą próbę. Przygotuj uprawnione konta Google A i B, w tym jedno z wolnym adresem. Dla konfliktu użyj osobnego adresu Google, który rejestrujesz lokalnie hasłem.

| Próba | Kroki i oczekiwany rezultat |
|---|---|
| Rezygnacja | Na /login kliknij Google i wybierz nową tożsamość. Sprawdź oba linki prawne i nieaktywny przycisk przed zgodą. Zrezygnuj. Otwiera się logowanie, /account pozostaje niedostępne. Kolejna próba tą samą tożsamością ponownie wyświetla regulamin. |
| Akceptacja | Wróć przez /en/register bez wypełniania pól lokalnych. Wybierz tę samą tożsamość. Sprawdź język i oba linki, zaznacz zgodę i potwierdź. Oczekuj /en/account z właściwym adresem bez drugiego przejścia przez Google. |
| A → B → A | Wyloguj A. Na /login kliknij Google, sprawdź selektor i zaloguj B. Jeśli to nowe konto, zaakceptuj regulamin. Sprawdź adres B i wyloguj. Wróć przez /register do A. Oczekuj wyboru konta oraz bezpośredniego przejścia na konto A. |
| Konflikt, blokada i odmowa dostawcy | Dla lokalnego adresu z hasłem sprawdź konflikt i link do logowania, a następnie dotychczasowe hasło. Dla zablokowanej testowej tożsamości sprawdź komunikat i brak sesji. Jeśli Google oferuje anulowanie, odmów i wróć linkiem do logowania. Zamknięcie karty nie wywołuje callbacku. |

**Testy automatyczne z 26 listopada.** Użyto osobnej bazy travel_buddy_acceptance_2b. Zestaw GoogleOidcTest, AuthResourceTest i AccountDeletionTest przeszedł 40/40 (11 + 18 + 11). Po rozdzieleniu parametrów żądania autoryzacji ponownie wykonano GoogleOidcTest, wynik 11/11. Pokrycie obejmuje pojedyncze zużycie decyzji, CSRF, ponowny callback istniejącej tożsamości, konflikt i wyścig adresów, blokadę oraz zabezpieczenia ponownego uwierzytelnienia. Pierwszy przebieg sześciu scenariuszy z nowym klientem testowym odrzucił podwójne cookie CSRF. Poprawiono składanie żądania w teście.

**Przeglądarka z lokalnym dostawcą.** W jednym kontekście Chromium sprawdzono rezygnację A na polskim ekranie, ponowną próbę i akceptację A, logout z odmową dostępu do sesji, wybór i akceptację B przez /en/register oraz powrót do A przez /en/login bez kolejnej zgody. Oba formularze zgody miały linki do odpowiednich wersji dokumentów. W pierwszej próbie dopasowanie adresu uwzględniało wielką literę mimo normalizacji przez aplikację. Po korekcie asercji pełny przebieg ze świeżymi tożsamościami przeszedł. Typecheck, build i check-google-proxy przeszły. Regresja Playwright tests/auth.spec.ts z wyłączonym Google i Mailpit przeszła 2/2 po ponowieniu bez zmiany testów. Przy pierwszym wykonaniu obie pięciosekundowe asercje (PL przejście do konta, EN status resetu) przekroczyły limit czasu.

**Konfiguracja prawdziwego Google.** Na docelowym localhost:3000 potwierdzono enabled=true oraz wygenerowanie żądania do Google z prompt=select_account, właściwym redirect URI i bez login_hint ani max_age w zwykłym logowaniu. Zatrzymano próbę przed interakcją z dostawcą. Widok rzeczywistego selektora Google, końcowy callback oraz decyzja odbiorowa należą do autora.

## Pełny ponowny odbiór Google OIDC po uwadze 3

**Decyzja autora po wykonaniu poprawek — odebrany.** Ta instrukcja zastępuje wcześniejsze checklisty 2B. Uwaga 3 dotyczyła konfliktu e-maila bez możliwości potwierdzenia istniejącego konta oraz braku tej operacji w ustawieniach.

### Przygotowanie i kolejność

Na prośbę autora 26 listopada przygotowano oddzielną bazę ręcznego odbioru `travel_buddy_manual_2b_20261126`. Stan początkowy po 13 migracjach to 0 tożsamości Google, 1 użytkownik demonstracyjny i 2 wyprawy. Backend działa na standardowym porcie 8080. Przy każdym restarcie podczas odbioru (również w 2B-15) użyj z katalogu projektu:

```sh
./scripts/backend.sh quarkus:dev -Ddebug=false -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_manual_2b_20261126
```

Po odbiorze zatrzymaj ten backend. Zwykłe `./scripts/backend.sh quarkus:dev` ponownie wybierze dotychczasową bazę `travel_buddy` z konfiguracji lokalnej.

Używaj http://localhost:3000 w jednym profilu przeglądarki. Callback klienta Web application w istniejącym projekcie Google to dokładnie `http://localhost:3000/api/v1/auth/google/callback`. W trybie External/Testing dodaj używane adresy do Test users. Endpoint /api/v1/auth/google/config ma zwracać enabled=true. Używaj kont przeznaczonych do prób. Udane powiązanie pozostaje w bazie.

- **A i B** — dwie tożsamości Google z wolnymi adresami, przeznaczone do utworzenia kont przez Google.
- **C** — adres trzeciej tożsamości Google. Jeszcze przed użyciem Google zarejestruj ten adres przez /register z hasłem Travel Buddy. Zapisz w profilu rozpoznawalny pseudonim i kontakt. W /my-trips utwórz szkic z rozpoznawalnym tytułem. Zanotuj adres edycji szkicu. Jeśli masz testowe zgłoszenie, zapisz jego status i stan w /my-applications. Wyloguj C.
- **D** — odrębne konto lokalne z hasłem i wolna tożsamość Google do połączenia w ustawieniach. Jej zweryfikowany e-mail może być inny niż podstawowy adres D. **M** — uprawniony moderator do próby blokady, w osobnym profilu przeglądarki. Test blokady wykonaj na końcu.
- Przed 06 zarejestruj C lokalnie przez /register, używając adresu Google C i własnego hasła testowego. Uzupełnij profil i prywatny kontakt, utwórz szkic w /my-trips. Jeśli sprawdzasz historię, zgłoś się na dostępną wyprawę innego organizatora i zanotuj stan w /my-applications. W tej samej przeglądarce otwórz /api/v1/me i zanotuj userId oraz adres edycji szkicu, następnie wyloguj. Przed 11 utwórz D przez lokalną rejestrację i zaloguj się hasłem D.
- Dla każdego ID zanotuj PL/EN, wynik i zaobserwowaną różnicę. Do raportu nie kopiuj haseł, tokenów, wartości cookies ani pełnych URL callbacku. Jeśli ponawiasz odbiór wcześniej połączonego konta, dla prób pierwszego połączenia przygotuj nowe konto testowe.

| ID | Warunek i konta | Kroki | Oczekiwany rezultat | Jak sprawdzić |
|---|---|---|---|---|
| 2B-01 | Gość, nowe A | Na /login wybierz Google, następnie A. Otwórz regulamin i politykę prywatności. Bez zaznaczania zgody wybierz powrót. | Dokumenty PL, potwierdzenie nieaktywne, powrót do logowania bez utworzenia konta. | /account wymaga logowania. Ponowny wybór A w 02 ponownie pokazuje zgodę. |
| 2B-02 | Gość, A po 01 | Ponów przez /login, zaznacz zgodę, zaakceptuj jeden raz. | Konto A i sesja powstają po zgodzie, bez drugiego logowania Google. | Na /account odczytaj adres A, w metodach Google połączone i hasło niedostępne. |
| 2B-03 | Zalogowane A | Odśwież konto, otwórz je w drugiej karcie. Wyloguj w pierwszej i odśwież drugą. | Odświeżenie zachowuje aktywną sesję, wylogowanie kończy dostęp w obu kartach. | Druga karta przekierowuje na logowanie. |
| 2B-04 | Ten sam profil po 03, nowe B | Na /en/register pozostaw puste pola i odznaczoną zgodę lokalną. Kliknij Continue with Google. W selektorze wybierz B, sprawdź oba linki EN, zaznacz zgodę i potwierdź. | Wybór innego konta i pierwsza rejestracja B z ekranu rejestracji. | /en/account pokazuje adres B i angielskie etykiety. |
| 2B-05 | B zalogowane, A istnieje | Wyloguj B. Na /en/login wybierz Google A. | Selektor jest dostępny, A nie powtarza zgody. | Bezpośredni powrót na /en/account z adresem A. Wyloguj A. |
| 2B-06 | Gość, lokalne C | Na /login wybierz Google C. Sprawdź propozycję „Połącz konto z Google”, wybrany adres, kliknij akcję, wpisz błędne hasło Travel Buddy. | Komunikat walidacji i możliwość ponowienia. | Pozostajesz na ekranie łączenia. Otwórz /account w innej karcie — brak sesji. |
| 2B-07 | C po błędzie | Wybierz powrót do logowania. Wejdź hasłem C. | Próba anulowana, stara metoda nadal działa. | W metodach Google niepołączone. Wyloguj C. |
| 2B-08 | Gość, C niepołączone | Zacznij ponownie przez /en/login. Na ekranie łączenia wybierz odzyskiwanie hasła. Podaj adres C, otwórz mail w localhost:8025 i ustaw nowe hasło. | Standardowy reset i konieczność nowego startu Google. | Powrót na /en/google-link bez nowego OIDC pokazuje komunikat nieważnej próby. |
| 2B-09 | C z nowym hasłem | Wybierz Google C przez /en/login, kliknij Link account with Google, podaj aktualne hasło i potwierdź. | Powiązanie z istniejącym kontem, automatyczna sesja, brak rejestracji i zgody od nowa. | Na /en/account widzisz adres C i obie dostępne metody. Powrót na ekran łączenia nie daje kolejnego potwierdzenia. |
| 2B-10 | C po 09 | Porównaj pseudonim, kontakt, listę /my-trips i zapisany adres edycji. Otwórz /my-applications, jeśli przygotowano zgłoszenie. Wyloguj, zaloguj hasłem, wyloguj i zaloguj Google C. | Obie metody prowadzą do istniejących danych i tych samych uprawnień. | Porównaj userId w /api/v1/me z wartością sprzed 06, szkic pod wcześniejszym adresem, pola profilu i status zgłoszenia po obu logowaniach. Wyloguj. |
| 2B-11 | Lokalne D, A już używane | Zaloguj D hasłem. W /account wybierz połączenie, u Google wskaż A. | Odmowa zmiany właściciela A. | Wróć do /account. D nadal Google niepołączone, sesja D pozostaje aktywna. |
| 2B-12 | D w ustawieniach, wolne Google D | Ponów z ustawień, wybierz wolną tożsamość D, sprawdź wyświetlony adres. Wpisz błędne, następnie poprawne hasło lokalne D. | Świeże potwierdzenie wymagane mimo aktywnej sesji. Obie metody dostępne po sukcesie. | Odśwież /account i sprawdź podstawowy adres D. Po wylogowaniu wybierz Google D i porównaj adres oraz profil. |
| 2B-13 | Gość, A lub B | Na /login lub /en/login rozpocznij Google i wybierz odmowę, jeśli dostawca ją oferuje. | Po callbacku komunikat anulowania i droga do logowania w języku startu. | Sprawdź komunikat i brak dostępu do /account. Gdy Google nie oferuje odmowy, zapisz „niedostępne u dostawcy”. Zamknięcie karty nie wysyła callbacku. |
| 2B-14 | C aktywne, M ma dostęp do moderacji C | Zaloguj C. Z drugiego profilu otwórz /profiles/{userId} dla C, zgłoś jego profil testowy. Jako M otwórz /moderation, wybierz to zgłoszenie, podaj uzasadnienie i zablokuj C. Odśwież kartę C i spróbuj obu metod ponownie. Po sprawdzeniu odblokuj C. | Blokada odbiera dostęp i uniemożliwia utworzenie nowej sesji. | Google pokazuje komunikat o nieaktywnym koncie. /account pozostaje niedostępne. Po odblokowaniu C znowu może się zalogować. |
| 2B-15 | Ostatnia próba, konto lokalne C lub D | Ustaw GOOGLE_OIDC_ENABLED=false w lokalnym .env i zrestartuj backend. Sprawdź /login, /register i wersje /en. Zaloguj C hasłem i odwiedź ustawienia. Przywróć wcześniejszą wartość i zrestartuj backend. | Formularze hasła działają, przyciski startu Google ukryte, zapisane powiązania zachowane. | Porównaj /api/v1/auth/google/config przed i po przywróceniu; sprawdź obie metody C po ponownym włączeniu. |

### Dodatkowe próby graniczne

Wykonuj poniższe próby na **C przed 09 lub D przed 12**, zanim powiązanie zostanie zapisane.

| ID | Warunek i konta | Kroki | Oczekiwany rezultat | Jak sprawdzić |
|---|---|---|---|---|
| 2B-16 | C niepołączone | Rozpocznij łączenie, odczekaj ponad 10 minut od rozpoczęcia autoryzacji, wyślij aktualne hasło. | Stan wygasł. | Brak nowej sesji; po logowaniu hasłem sprawdź Google niepołączone. |
| 2B-17 | Lokalne D zalogowane | Rozpocznij z ustawień. Przed wysłaniem hasła wyloguj D w drugiej karcie; wróć do pierwszej i potwierdź. | Utrata sesji inicjującej blokuje zapis. | Zaloguj ponownie D hasłem i sprawdź metody. |
| 2B-18 | C niepołączone, dwie karty | Rozpocznij próbę C, otwórz formularz hasła. W drugiej karcie rozpocznij kolejną próbę C. Wyślij formularz ze starej karty. | Stare potwierdzenie nie pasuje do nowej próby. | Brak nowej sesji. W razie potrzeby zacznij 09 od nowa. |
| 2B-19 | Gość, kilka wcześniejszych prób | Jeśli pojawi się limit, zanotuj operację i czas, poczekaj 15 minut i rozpocznij od nowa. | Start ma limit 10 na IP w oknie 15 minut. Potwierdzenia hasłem mają osobne limity po 10 na IP i konto. | Po upływie okna ponów z poprawnymi danymi. Nie usuwaj danych w celu wyzerowania próby. |
| 2B-20 | C przed 09, działający Mailpit | Po konflikcie przejdź do odzyskiwania hasła, podaj adres C, otwórz wiadomość w localhost:8025 i ustaw nowe hasło. Wróć na /google-link. Następnie rozpocznij od nowa przez Google C i potwierdź nowym hasłem (zalicza 09). | Stary proces nie umożliwia potwierdzenia. Nowa próba przyjmuje aktualne hasło. | Stara strona informuje o nieważnej próbie. Po nowym potwierdzeniu /account pokazuje obie metody, a nowe hasło działa w 10. |

### Weryfikacja automatyczna uwagi 3

- Na osobnej bazie travel_buddy_acceptance_2b i w izolowanym katalogu kompilacji uruchomiono zestaw GoogleOidcTest, AuthResourceTest i AccountDeletionTest. Wynik **43/43** (14 + 18 + 11), bez pominięć. Sprawdzono m.in. jedno powiązanie i obie metody logowania, zachowanie UUID, profilu, kontaktu, szkicu wyprawy i historii wycofanego zgłoszenia, błędne hasło, CSRF, anulowanie, wygaśnięcie, ponowienie potwierdzenia, blokadę i próbę zajęcia cudzej tożsamości. Wygaśnięcie odtworzono przez uruchomienie sprzątania ze znacznikiem czasu po końcu ważności próby.
- Wcześniejsze przebiegi rozszerzonego testu wymagały korekty przygotowania i sprzątania danych: użyto encji ORM ze schematu testowego i jawnej kolejności usuwania własnych rekordów. Jedno uruchomienie ze współdzielonym katalogiem kompilacji przerwało się podczas wyszukiwania testów. Powyższy wynik pochodzi z ponownego pełnego przebiegu aktualnych źródeł.
- Chromium z lokalnym dostawcą podpisującym tokeny: PL — konflikt, anulowanie, ponowienie, błędne i poprawne hasło oraz ponowne logowanie Google; EN — start z ustawień, błędne i poprawne hasło, obie metody widoczne, wylogowanie i ponowne logowanie Google. Obie ścieżki przeszły.
- Przy wyłączonym OIDC Playwright tests/auth.spec.ts przeszedł **2/2** z Mailpit. Pierwszy przebieg dał 1/2 — polska próba przekroczyła limit 5 sekund przy komunikacie resetu. Powtórzono bez zmiany asercji. Typecheck, build, test proxy i git diff --check zakończyły się powodzeniem.
- Środowisko autora przywrócone na localhost:3000 z enabled=true. Rzeczywiste połączenie kontrolowanych przez autora kont Google oraz jego decyzja odbiorowa pozostają do wykonania.

### Uwaga 4 — walidacja nowego hasła podczas resetu (2A/2B)

Formularze resetu i rejestracji korzystają z tej samej walidacji pól. Usunięto stałą podpowiedź PL/EN. Puste pole obsługuje natywne required, a komunikaty o długości (12–1024) i niezgodności haseł są przypisane do odpowiednich pól i znikają po poprawieniu wartości. Backend nadal sprawdza oba limity i zgodność haseł.

**Weryfikacja.** Typecheck i build Nuxta przeszły. W izolacji na porcie 3106 i bazie travel_buddy_acceptance_2b wykonano `E2E_BASE_URL=http://localhost:3106 ./node_modules/.bin/playwright test tests/auth.spec.ts` z katalogu frontend. Wynik 2/2 w Chromium, PL i EN. W obu językach otwarto rzeczywisty link z Mailpit. Sprawdzono pusty formularz, 5 znaków, 1025 znaków, różne poprawnej długości hasła i poprawną zgodną parę. Atrybut maxlength ogranicza wpisywanie do 1024 znaków, więc wartość 1025 ustawiono programowo ze zdarzeniem input. Przy błędach nie wysłano żądania potwierdzenia resetu. Poprawna para pozwoliła zakończyć reset i zalogować się nowym hasłem.

**Próba autora.** W scenariuszu 2B-20 otwórz link z Mailpit, wyślij pusty formularz, wpisz krótkie hasło, następnie dwa różne hasła długości co najmniej 12 znaków. Sprawdź fokus i komunikat przy odpowiednim polu. Wyrównaj wartości i wyślij ponownie. Oczekuj potwierdzenia resetu. Kontynuuj łączenie konta nowym hasłem zgodnie z 2B-09. Autor następnie potwierdził poprawne działanie i zakończył odbiór 2B.

## Etap 3 — profil i prywatne kontakty, 26 listopada 2026

**Odebrany przez autora bez uwag wymagających poprawek.** Autor sprawdził własny profil, prywatne kontakty i publiczny widok profilu. Ręczna weryfikacja udostępnienia kontaktów innemu użytkownikowi po akceptacji zgłoszenia należy do etapu 5. Poniżej zachowano przebieg odbioru. Podstawą oceny są etap 3 PLAN, decyzje etapów 3 i 5, migracja V5, ProfileResource, ProfileService, ProfileDtos, ApplicationService.contacts, ProfileEditor.vue, strony account i profiles/[id] oraz oba słowniki i18n. Oceny opisują implementację. Wyniki uruchomień podano osobno.

| Wymagania | Ocena | Zachowanie |
| --- | --- | --- |
| Nowe konto, zapis bez kontaktów, kompletność | zaimplementowane | /api/v1/me zwraca profile=null i puste kontakty. profileComplete oznacza zapisany profil, hasContact przynajmniej jeden kontakt, readyToParticipate wymaga obu. UI pokazuje najpierw brak profilu, następnie brak kontaktu lub gotowość. |
| Nazwa, wiek, języki, style, walidacja wymaganych pól | zaimplementowane | Wymagane są wszystkie cztery. Nazwa po usunięciu skrajnych białych znaków 2–60 jednostek UTF-16, wiek całkowity 18–120. Od 1 do 10 z 22 języków i od 1 do 4 stylów (backpacking, comfort, trekking, city_break). API odrzuca obce kody, usuwa powtórzenia w kolejności wejścia i przyjmuje najwyżej 32 elementy wejściowe na listę. |
| Opis, edycja, odświeżenie, konflikt wersji | zaimplementowane | Bio opcjonalne do 1000 jednostek UTF-16 po przycięciu. Pusty tekst lub null usuwa opis. Nazwa i bio nie przyjmują znaków < ani >. PATCH sprawdza wersję, pominięte pola zachowują wartość. Data wieku to dzień UTC pierwszego zapisu lub zmiany wieku. |
| Każdy rodzaj kontaktu, walidacja, dodanie, edycja, usunięcie | zaimplementowane | Wszystkie opcjonalne. E-mail do 254 i walidacja adresu. Instagram 1–30 liter ASCII, cyfr, kropek lub podkreśleń po usunięciu jednego początkowego @. WhatsApp wymaga + i 2–15 cyfr, pierwsza 1–9. API przycina wartości. PUT zastępuje zestaw, brak pola, null lub same odstępy usuwają wartość. Sprawdzany jest format. |
| Oddzielny e-mail logowania, własna edycja i odczyt | zaimplementowane | Właściciel widzi login, własne kontakty i stan profilu. Właściciela wyznacza aktywna sesja. Kontakt nie jest kopiowany z loginu. Zapis wymaga CSRF i dozwolonego Origin. |
| Profil publiczny, API, SSR i konta nieaktywne | zaimplementowane | Gość i inne konto widzą tę samą nazwę, wiek, opis, języki i style. Publiczne DTO zawiera dodatkowo userId. Publiczny HTML ma noindex. Prywatny edytor pobiera dane po stronie klienta. Brak profilu, BLOCKED i DELETION_PENDING dają publiczne 404. |
| Dostęp do kontaktów na wyprawie | zaimplementowane | Osobny odczyt konkretnej widocznej opublikowanej wyprawy tylko między aktywnym organizatorem i aktywnym zaakceptowanym uczestnikiem, w obu kierunkach. Zamknięcie zachowuje dostęp, wycofanie go odbiera. Inny uczestnik i administrator bez relacji nie mają wyjątku. |
| Formularze, komunikaty, PL/EN | częściowo zaimplementowane | Etykiety, słowniki, błędy i statusy mają tłumaczenia. Błąd serwerowy pola może być wyświetlony dwukrotnie (pole i alert). Natywne komunikaty zależą od języka przeglądarki. Opis prywatności w obu językach zapowiada udostępnianie kontaktów w przyszłości mimo działającego etapu 5. |
| Obsługa telefonu | częściowo zaimplementowane | Formularz ma etykiety, zawijane opcje i textarea o szerokości kontenera. Czytelność, fokus, klawiatura i wygoda obsługi wymagają próby na telefonie. |

### Wyniki automatyczne z 26 listopada

Testy korzystały z nowej lokalnej bazy PostgreSQL 17.6 `travel_buddy_acceptance_3_1126`. Backend skompilowano z kopii ówczesnego drzewa roboczego. Playwright korzystał z osobnego schematu `profile_ui`, frontendu na 3107 i backendu na 8087.

| Zestaw | Wynik | Zakres potwierdzony wykonaniem |
| --- | --- | --- |
| ProfileResourceTest | 6/6 | Pusty profil, zapis częściowy, granice wieku i długości, niedozwolone pola, normalizacja, data wieku, flagi przed i po podaniu kontaktów, zastąpienie i usunięcie kontaktów, publiczna lista pól, CSRF, nieaktywne konta, konflikt wersji i wyścig pierwszego zapisu. |
| GoogleOidcTest | 14/14 | Kontrolowany dostawca OIDC, nowe konto Google, ponowne logowanie, zachowanie UUID, profilu i kontaktu podczas łączenia kont. Pełna edycja profilu konta wyłącznie Google oraz rzeczywiste przełączanie metod w przeglądarce pozostają w 3-R i 3-R2. |
| ApplicationServiceTest | 0/5 wprost, 5/5 odziedziczonych metod przez ModerationTest | Pierwszy przebieg zakończył się pięcioma błędami inicjalizacji CDI (niejednoznaczny wybór klasy testowej). Te same metody uruchomiono przez klasę potomną. Potwierdziły m.in. wzajemny dostęp po akceptacji, odmowę między uczestnikami, cofnięcie dostępu, zachowanie dostępu po zamknięciu oraz prywatny kontrakt HTTP. |
| Playwright tests/profiles.spec.ts | 1/1, Chromium, świeży build Nuxta | Dwa konta lokalne, walidacja, trwałość po odświeżeniu, szkic po 409, odrzucenie cudzych pól, reset kontaktów, publiczne DTO, brak testowych sekretów w publicznym HTML PL/EN i źródle /account. Czas końcowego przebiegu 16,3 s. |

Pierwsze dwie próby Chromium zatrzymały się na oczekiwaniu na /account podczas rejestracji. Po rozgrzaniu serwera ten sam test przeszedł, a po osobnym buildzie z aktualnych wtedy źródeł przeszedł ponownie. Wynik dodatkowej próby mobilnego Chromium nie zachował się po wznowieniu sesji. Próba 3-Q pozostaje otwarta. Wyniki powyżej pochodzą z wykonanych przebiegów z 26 listopada.

### Wykonane przez autora — 3-A do 3-N

Poniższa tabela zachowuje przebieg wcześniejszych prób. **Dalszy odbiór zaczyna się w sekcji [Od 3-O — odbiór użytkownika](#odbior-uzytkownika-3o).**

| ID | Stan i konta | Dane i czynności | Oczekiwany rezultat |
| --- | --- | --- | --- |
| 3-A | Nowe A | Otwórz /account i /api/v1/me. Zanotuj userId, wejdź na /profiles/{userId}. | Pola puste, brak linku publicznego, trzy flagi false, publiczny adres 404. Login wyłącznie w prywatnym koncie. |
| 3-A2 | A bez profilu | Zapisz sam Instagram @solo. Odczytaj flagi, wyczyść kontakt i zapisz kontakty. | Kolejno false/true/false i false/false/false (profil/kontakt/gotowość). |
| 3-B | A puste | Wpisz „  Mira  ”, 29, wybierz pl, en i trekking. Pozostaw opis i kontakty puste, zapisz profil. | Mira, wersja 1, data wieku z dzisiaj UTC, link publiczny, true/false/false. |
| 3-C | A zapisane | Odśwież, wyloguj się i zaloguj hasłem. Wróć do konta. | Ten sam UUID i wszystkie zapisane wartości. |
| 3-D | A | Zmień nazwę na Mira2, wiek na 30, pl na de, trekking na comfort, dopisz dwuwierszowe bio. Zapisz, odśwież i otwórz link publiczny. Potem usuń sam opis. | Każda zmiana trwała, podziały wierszy widoczne. Usunięty opis ma null. Zmiana samego opisu zachowuje datę wieku. |
| 3-E | A, poprawne pozostałe pola | Osobno usuń nazwę, wiek, wszystkie języki i wszystkie style. Za każdym razem zapisz i przywróć poprawną wartość. Wybierz 10, potem 11 języków. | Braki blokują zapis, 10 przechodzi, 11 daje błąd języków. Po odświeżeniu ostatni poprawny zapis. |
| 3-F | A | Zapisuj kolejno 17, 18, 120, 121 i 18.5, pozostałe pola poprawne. | Tylko 18 i 120 przechodzą. Po ostatniej próbie odświeżenie pokazuje 120. |
| 3-G | A | Nazwa kolejno 1, 2, 60 i 61 liter a, bio 1000 i 1001 liter b. Wklej także „<Mira>” do nazwy, potem do opisu przy poprawnej nazwie. | 2 i 60 oraz 1000 przechodzą. maxlength ogranicza wklejanie, sprawdź faktyczną długość. API odrzuca nadmiar, nawiasy i za krótką nazwę. Przywróć Mira2. |
| 3-H | A bez kontaktów | Wpisz tylko kontakt@example.test, zapisz kontakty i odśwież. Zastąp go samym @mira_3, następnie samym +48123456789. | Za każdym razem jeden kontakt, login bez zmian, gotowość true, nazwa Instagram bez @. |
| 3-I | A | Osobno próbuj adresu bez @, Instagramu @@mira, adresu URL i 31 liter, WhatsApp 48123, +01, +1 i numeru ze spacją. Spróbuj też @a, 30 liter, +12 i +123456789012345. | Pierwsza grupa odrzucona lub ograniczona przez pole. Poprawne granice przechodzą. Przy błędzie serwera szkic pozostaje, po odświeżeniu wraca ostatni zapis. |
| 3-J | A | Wypełnij wszystkie trzy jak w H, zapisz. Zmień telefon, zapisz. Usuń Instagram i zapisz. | Nowy telefon i ten sam e-mail zachowane, Instagram pusty. |
| 3-K | A | Wyczyść pozostałe kontakty, zapisz, odśwież. Potem ponownie zapisz wszystkie trzy do prób prywatności. | Po usunięciu true/false/false, profil publiczny dostępny. Po dodaniu true/true/true. |
| 3-L | A, dwie karty konta z tą samą wersją | W pierwszej zapisz bio „Pierwsza”, w drugiej szkic „Druga”. Zapisz w drugiej, potem kliknij przeładowanie przy błędzie. | 409 PROFILE_VERSION_CONFLICT, szkic widoczny do kliknięcia. Potem „Pierwsza” i możliwość ponownej edycji. |
| 3-L2 | A, ponownie otwarte dwie karty | W pierwszej zmień Instagram, w drugiej zmień tylko telefon i zapisz kontakty. Odśwież pierwszą. | Ostatni PUT wygrywa dla całego zestawu, także starsza wartość Instagramu. Brak kontroli wersji kontaktów. |
| 3-M | B, adres publiczny A | Wejdź na profil A, potem /account i /api/v1/me. Edytuj własny profil B i ponownie obejrzyj A. | B widzi publiczne pola A, edytor oraz prywatna odpowiedź dotyczą B, dane A pozostają takie same. |
| 3-N | G | Otwórz adres A w PL i z prefiksem /en, potem /api/v1/me. | Oba profile dostępne bez logowania. Prywatny endpoint 401. |

<a id="odbior-uzytkownika-3o"></a>

### Od 3-O — odbiór użytkownika

Kontynuuj na swoim dotychczasowym koncie testowym A. Masz już zapisany profil, kontakty oraz sprawdzony widok innego użytkownika i gościa. Do dalszej części wystarczy zwykła przeglądarka. Zacznij na [stronie konta](http://localhost:3000/account). Jeśli pojawi się ekran logowania, zaloguj się dotychczasową metodą.

#### 3-O. Chcę wiedzieć, komu podaję swój kontakt

1. Na stronie konta znajdź nagłówki **Profil publiczny** i **Dane kontaktowe**. Przeczytaj krótkie opisy pod nimi. Wyobraź sobie, że chcesz zostawić numer dla przyszłego współtowarzysza. Czy z tego ekranu umiesz powiedzieć, gdzie go wpisać i kto go zobaczy?
2. W części **Dane kontaktowe** odszukaj zapisany wcześniej WhatsApp i Instagram. Sprawdź, czy potrafisz rozpoznać numer z prefiksem kraju i nazwę użytkownika Instagrama. Ilekroć chcesz zmienić tylko kontakt, służy do tego przycisk **Zapisz kontakty**.
3. Jeśli masz już testową wyprawę i zaakceptowane zgłoszenie z udziałem dwóch Twoich kont, możesz od razu zobaczyć kontakt w użyciu. Zaloguj się jako zaakceptowany uczestnik, otwórz [Moje zgłoszenia](http://localhost:3000/my-applications), znajdź odpowiednią wyprawę i kliknij **Pokaż kontakt**. Porównaj wyświetlone dane z kontaktami zapisanymi przez organizatora. Kliknij **Ukryj kontakt**. Bez gotowej wyprawy przejdź od razu do 3-P. Pełny przebieg zgłoszenia należy do odbioru etapu 5.

**Oczekiwany efekt:** potrafisz wskazać pola publiczne i miejsce na prywatny kontakt. Z opisu powinno wynikać, że kontakt służy organizatorowi i zaakceptowanej osobie na wspólnej wyprawie. W szczegółach zgłoszenia aplikacja pokazuje zapisane dane jako tekst do odczytania lub skopiowania. Jeśli np. słowo „docelowo” pozostawia wątpliwość, zapisz ją jako uwagę do 3-O.

#### 3-P. Chcę korzystać z tego samego profilu po angielsku

1. Wróć na stronę konta A. Zapamiętaj zapisany Instagram. W górnym menu kliknij **PL**, potem **EN**.
2. Znajdź **Contact details**. W polu **Instagram username** wpisz na próbę `@@mira` i kliknij **Save contacts**. Przeczytaj komunikat. Oceń, czy po angielsku rozumiesz, które pole poprawić.
3. Przywróć wcześniej zapisany Instagram i kliknij **Save contacts**. Oczekuj **Saved.** Kliknij **View public profile**. Sprawdź, czy widzisz swój pseudonim i opis oraz angielskie nazwy języków i stylów.
4. Kliknij **EN**, potem **PL**. Pseudonim i własny opis powinny pozostać takie same, a etykiety wrócić do polskiego.

#### 3-Q. Chcę wygodnie poprawić opis na małym ekranie

1. Jeśli masz już dostęp do lokalnej aplikacji na telefonie, użyj go. W przeciwnym razie otwórz stronę konta A na Macu i zwęź okno, przeciągając jego prawą krawędź w lewo. W uwagach podaj „telefon” lub „wąskie okno na Macu”.
2. Przewiń formularz do **Bio**. Dopisz w nowym wierszu „Lubię krótkie wyprawy”. Kliknij **Zapisz profil**. Sprawdź, czy widzisz potwierdzenie i czy po odświeżeniu zdanie pozostało w polu.
3. Przewiń do ostatniego pola kontaktowego i dotknij go lub kliknij. Sprawdź, czy możesz przeczytać cały numer, dotrzeć do **Zapisz kontakty** i wrócić do góry strony. Na telefonie sprawdź to także po otwarciu klawiatury.

**Oczekiwany efekt:** pola i przyciski mieszczą się na ekranie, etykiety da się odczytać, a oba przyciski zapisu łatwo odróżnić. Jeśli coś znika lub wymaga przewijania w bok, podaj nazwę pola i urządzenie.

#### 3-R. Chcę wrócić do swojego profilu inną metodą logowania

1. Użyj testowego konta z hasłem i połączonym Google z odbioru 2B. Otwórz stronę konta, zapamiętaj pseudonim i jeden kontakt. Jeśli konto ma dopiero zostać połączone, w **Metody logowania** wybierz **Połącz konto z Google** i wskaż swoje testowe konto Google. Jeśli Google jest lokalnie niedostępne, zapisz „3-R pominięty – brak Google”.
2. Kliknij **Wyloguj**, przejdź do logowania i wybierz **Kontynuuj z Google**. Wybierz dokładnie to samo konto Google. Na stronie konta odszukaj zapamiętany pseudonim i kontakt.
3. Dopisz w bio słowo „Weekend”, kliknij **Zapisz profil** i poczekaj na potwierdzenie. Wyloguj się. Tym razem wpisz e-mail logowania i hasło tego konta. Otwórz profil.

**Oczekiwany efekt:** po obu sposobach wejścia rozpoznajesz ten sam profil i kontakt. Po wejściu hasłem widzisz również słowo „Weekend”.

**3-R2 — jeśli masz osobne testowe konto wyłącznie Google.** Wejdź przez Google tym drugim kontem. Jeśli to jego pierwsza wizyta, zaakceptuj regulamin. Na stronie konta oczekuj pustego formularza przy pierwszej wizycie albo wcześniej zapisanych danych przy kolejnej. Uzupełnij brakujące pola profilu (np. Mira Google, 29, polski, trekking), kliknij **Zapisz profil**, a w kontaktach zapisz Instagram `mira_google_3`. Wyloguj się i ponownie wybierz to samo Google. Oczekuj własnego pseudonimu i zapisanego Instagramu. Bez osobnego konta Google odnotuj pominięcie tej próby.

**Tu kończy się odbiór autora.** Przekaż uwagi, np. „3-Q, wąskie okno, po wpisaniu bio nie widzę przycisku zapisu”. Jeśli wszystkie wykonane próby odpowiadają oczekiwaniom, możesz potwierdzić odbiór i wymienić pominięte próby.

### Weryfikacja techniczna po stronie Codex

Zakres obejmuje publiczne API i HTML, uprawnienia do kontaktów, nieaktywne konta, ochronę zapisu i walidację żądań. Wyniki wykonanych sprawdzeń zawiera sekcja „Wyniki automatyczne z 26 listopada”. Zmiana instrukcji nie stanowi nowego przebiegu testów. Dotychczasowe techniczne scenariusze 3-S–3-W są wyłączone z listy czynności autora.

## Etap 4 — publikacja i wyszukiwanie wypraw

**Oczekuje na ręczny odbiór autora.** Podstawa oceny: PLAN, etap 4, decyzje o migracji, cyklu życia, edytorze i wyszukiwaniu oraz poprawki prezentacji z odbioru etapu 1. Poniższe oceny dotyczą aktualnego kodu. Wyniki wykonanych prób technicznych zapisano osobno.

| Wymaganie | Ocena | Ustalenie |
| --- | --- | --- |
| Szkic, pola, zapis i ponowne otwarcie | Zaimplementowane | Samo otwarcie edytora nie tworzy wpisu. Pierwszy zapis nadaje identyfikator. Szkic może być pusty, lecz podane wartości podlegają walidacji. Reguły poszczególnych pól poniżej. |
| Kraje, miasta i kolejność | Zaimplementowane | Do 50 przystanków, każdy z krajem wybranym ze słownika; miasto opcjonalne. Można powtarzać kraje, usuwać i przesuwać wiersze. Słownik PL/EN obsługuje nazwy, kody i aliasy oraz klawiaturę. |
| Terminy, budżet i liczba uczestników | Zaimplementowane | Daty włącznie, dodatkowa długość dla elastycznego okna, PLN na osobę, cel łącznie z organizatorem. Brak reguły zabraniającej dat przeszłych. |
| Publikacja, kompletność konta i edycja otwartej wyprawy | Zaimplementowane | Wymagane kompletne ogłoszenie, zapisany profil i dowolny kontakt. Odmowa z powodu konta zachowuje szkic. Domyślne limity to 3 publikacje na dzień UTC i 5 otwartych wypraw. Po pierwszej akceptacji dodatkowe ograniczenia krajów, dat, budżetu i liczby osób należą do etapu 5. |
| Konflikt wersji i zamknięcie | Zaimplementowane | Starszy zapis daje 409, formularz zachowuje wpisy do jawnego wczytania. Potwierdzenie zamknięcia dotyczy zapisanej wersji, pomija niezapisane zmiany. Brak ponownego otwarcia. |
| Moje wyprawy, działania, trwałość, właściciel | Zaimplementowane | Jedna lista własnych wpisów z etykietą stanu. Szkic ma edycję, otwarta dodatkowo szczegóły i zamknięcie, zamknięta podgląd i szczegóły. Odczyt po odświeżeniu pochodzi z bazy. |
| Lista publiczna, widoczność i prywatność | Zaimplementowane | Na liście tylko OPEN/VISIBLE z aktywnym organizatorem. Szczegóły także dla CLOSED. Publiczny DTO zawiera publiczny profil organizatora, prywatne pola kontaktów i login są wyłączone. Prywatny edytor ładuje się w przeglądarce. |
| Filtry pojedyncze i łączone, granice | Zaimplementowane | Kraj wystarczy na jednym przystanku, styl na liście stylów. Wszystkie aktywne warunki muszą być spełnione. Daty i kwoty dopasowuje przecięcie przedziałów łącznie z końcami. Dla elastycznych dat przeszukiwane jest całe okno. |
| Wiele lokalizacji, brak duplikatów, kolejność i strony | Zaimplementowane | Wyszukiwanie kraju przez EXISTS daje jeden wpis na wyprawę. Od najnowszej publikacji; przy remisie malejący UUID. Strony od 1, domyślnie po 20, API dopuszcza 1–50. |
| Panel, adres wyników i czyszczenie | Zaimplementowane | Panel startuje zwinięty, po zastosowaniu zwija się i pokazuje liczbę aktywnych pól bez rozmiaru strony. Parametry i strona są w adresie. Ponowne zastosowanie wraca na pierwszą stronę. |
| Kraje i kontynenty | Częściowo zaimplementowane na szczegółach | Karta grupuje kraje i kontynenty w kolejności pierwszego wystąpienia. Szczegóły pokazują kraje i miasta po kolei, bez kontynentów. |
| Kompletność szczegółów, dostępne miejsca i status | Częściowo zaimplementowane | Widoczne tytuł, plan, trasa, daty, informacja o elastyczności, budżet, stan i liczba zajętych miejsc względem celu. Brak osobnej liczby wolnych miejsc, „Kogo szukam”, stylów, nazwy języka treści i liczby dni elastycznego wyjazdu. Pełna otwarta wyprawa ma specjalną etykietę. |
| Przejście ze szczegółów do publicznego profilu organizatora | Niezaimplementowane w interfejsie szczegółów | API podaje publiczny profil, jeśli istnieje. Lista uczestników wypisuje nazwy bez linków i wyróżnienia roli organizatora. Profil podróżnika jako osobna strona działa od etapu 3. |
| Adresy, przekierowania, SSR i SEO | Zaimplementowane | Publiczne szczegóły z tytułem w adresie; stary adres przekierowuje po sprawdzeniu widoczności. SSR, title, description, canonical i Open Graph. Listy z filtrami mają noindex,follow. |

### Sprawdzenia techniczne — 28 listopada 2026

Uruchomiono aktualne źródła w kopii tymczasowej, na lokalnym PostgreSQL 17.6. Nowa baza `travel_buddy_acceptance4_1128` służyła backendowi testowemu i osobnemu schematowi `ui4` dla testów przeglądarkowych. Nuxt działał na 3197, Quarkus na 8097. Test migracji dodatkowo utworzył i zachował dwie własne bazy.

| Sprawdzenie | Wynik | Co potwierdzono |
| --- | --- | --- |
| Maven, TripResourceTest, TripSearchTest, TripLifecycleTest, TripMigrationTest | 6/6 (2 + 1 + 2 + 1), zero pominięć | Widoczność i własność, cykl życia, konflikt wersji, odmowy publikacji, zakresy i kolejność wyników bez duplikatów, niepoprawne filtry, migracja od zera i z V2 z zachowaniem demonstracyjnej wyprawy. |
| Nuxt | typecheck i build poprawne | Sprawdzenie typów i kompilacja bieżących źródeł. |
| Playwright, search.spec.ts i trips.spec.ts | Pierwszy przebieg 4/5, powtórka 5/5 w 53,4 s | Pierwsza rejestracja PL przekroczyła 5 s oczekiwania na formularz profilu. Przy powtórzeniu obu zestawów bez zmian asercji przeszły PL i EN, szkice, publikacja, konflikt, filtry, aliasy kraju, menu języka, adresy, zamknięcie i dostęp do zamkniętej strony. |
| SSR | 4/4 | Skrypt check-ssr z podmienionym w kopii portem potwierdził widoczny tekst stron listy i szczegółów PL/EN po usunięciu skryptów. Test wyszukiwarki osobno sprawdził metadane i przekierowania. |
| Dodatkowa próba edycji OPEN i prywatności | Poprawna | Po zmianie tytułu dawny adres dał 301 do nowego. W anonimowych odpowiedziach listy i szczegółów, zarówno HTML jak i JSON, był nowy tytuł, a nie było żadnej z czterech zapisanych wartości kontrolnych (login, e-mail kontaktowy, Instagram, WhatsApp). |
| Chromium, wąski ekran | 4/4 (320 i 390 px × PL i EN) | Sprawdzono widoczność nazw trasy, otwarcie i zwinięcie panelu, przejście do szczegółów i szerokość dokumentu. Wygoda edytora i klawiatury na fizycznym telefonie pozostaje do oceny użytkownika. |

Odtworzone poprawki UI etapu 1 obejmują kraje, kontynenty, aliasy, filtry i język. Historyczny test pierwszego odczytu po restarcie PostgreSQL jest w wynikach etapu 1 z 19 listopada. W tym odbiorze nie powtarzano restartu wspólnego serwera bazy. Oceny limitów tekstu, 50 przystanków i limitów publikacji wynikają z kodu; zestaw E2E nie wyczerpuje wszystkich kombinacji tych granic.

### Pokrycie czynności autora przez E2E

**29 listopada 2026 — rozszerzone E2E przeszły 2/2.** Uruchomiono osobno dwa warianty `frontend/tests/trips.spec.ts` w Chromium: PL na nowej bazie PostgreSQL 17.6 `tb4_pl_1129` (26,9 s) oraz EN na nowej `tb4_en_1129` (27,4 s). Każdy przebieg dostał własny backend, frontend i migracje, rejestrował własne konta i wykonywał operacje przez formularze. Ręczna instancja autora korzysta z odrębnej bazy.

| Kroki | Czynności sprawdzane w Chromium | Inne dowody i ograniczenia |
| --- | --- | --- |
| 4-00–4-01 | Dwie rejestracje przez formularz w osobnych sesjach, profil organizatora, zapis pustego szkicu, próba niekompletnej publikacji, ponowne otwarcie szkicu z tytułem. | Konto uczestnika pozostaje osobne od organizatora. |
| 4-02–4-03 | Dodanie krajów i miasta, zmiana kolejności, usunięcie przystanku, wybór języka i stylu, zapis dokładnego terminu jednodniowego, przejście na termin elastyczny, odrzucenie odwróconych dat, za długiego wyjazdu, 51 osób i odwróconego budżetu. | Próba UI obejmuje reprezentatywne błędy. Limity długości wszystkich tekstów i 50 przystanków oceniono w kodzie. |
| 4-04–4-05 | Konflikt dwóch kart, zachowany szkic, jawne wczytanie, odmowa publikacji bez kontaktu, uzupełnienie kontaktu na koncie, publikacja, zmiana tytułu i wejście starym adresem. Drugie konto próbuje wejść do cudzego edytora. | Odmowa publikacji bez profilu oraz odmowa zapisu cudzej wyprawy mają również asercje backendowe. |
| 4-06–4-08 | Otwarcie szczegółów znalezionych przez drugiego użytkownika, trasa wielokrajowa, jednoczesny filtr kraju, budżetu i stylu; warianty PL i EN. | Stronicowanie, język, adres filtrów i szerokości 320/390 px mają osobne wyniki z 28 listopada. Czytelność na fizycznym telefonie pozostaje oceną UX. |
| 4-09 | Anulowanie zamknięcia z wpisaną zmianą planu, potwierdzenie zamknięcia, zniknięcie z wyników i zachowanie ostatniego zapisanego planu pod publicznym linkiem. | Wyprawa bez zgłoszeń. Pełna ścieżka uczestnika należy do odbioru etapu 5. |

W pierwszych rozszerzonych próbach z 28 listopada test PL zatrzymał się po 5 s oczekiwania na ekran po rejestracji. W EN przy wejściu do cudzego edytora aplikacja wyświetliła dwa alerty: o braku własnej wyprawy oraz ogólny błąd panelu zgłoszeń. Selektor oczekujący pojedynczego alertu był niejednoznaczny. W teście wydłużono oczekiwanie po rejestracji do 20 s i wskazano konkretny komunikat odmowy. Dodatkowy komunikat w tym widoku pozostaje uwagą UX.

### Przekazanie odbioru — 29 listopada 2026

Sprawdzenia Codex zakończone. **Otwarta jest decyzja autora po przejściu ścieżki UX etapu 4.** Brak zgłoszonych przez autora poprawek funkcjonalnych. Do chwili przekazania autor nie wskazał ostatniego wykonanego kroku. Przy pierwszym wejściu zacząć od 4-00 poniżej; przy kontynuacji zachować własne konta, szkic i bazę tego odbioru. Po otrzymaniu uwag zapisać numer próby, oczekiwanie autora i wynik ponownego sprawdzenia. Pełny przebieg zgłoszenia i udostępniania kontaktów jest zarezerwowany dla etapu 5.

### Uwaga 17 — pełne profile na wyprawie, 30 listopada 2026

**Wdrożona, sprawdzona technicznie i odebrana przez autora w ramach etapu 4.** Po rozwinięciu listy każda osoba ma pełną kartę publicznego profilu i odsyłacz do osobnej strony. Oba widoki korzystają z PublicTravelerProfile. Kolejne publiczne pola z etapów 8A–8H można dodać w jednym komponencie. Organizator ma pierwszą kartę z oznaczeniem roli. [Instrukcja odbioru wyłącznie uwagi 17](ODBIOR-4-UWAGA-17.md)

**Próba Chromium.** Lokalny Nuxt, Quarkus i PostgreSQL. Wyprawa „Trzy profile UX17” zawiera organizatorkę ze zdjęciem, dwie aktywne osoby zaakceptowane, jedno zgłoszenie oczekujące i jedno zaakceptowane z konta zablokowanego. Wszystkie pięć fikcyjnych kont ma prywatny e-mail kontaktowy. Gość zobaczył dokładnie trzy karty, ułożone pionowo, z organizatorką na początku. Porównano pseudonim, cztery akapity danych oraz typografię nagłówków z osobnymi stronami profili. Potwierdzono dekodowanie zdjęcia, działanie linków, rozwijania i zwijania oraz brak poziomego przewijania. W anonimowym HTML z payloadem SSR sprawdzono brak kontaktów, wiadomości zgłoszeniowych i obu wykluczonych osób.

**Wyniki.** PL przy 1100 px i EN przy 390 px przeszły na świeżej bazie testowej `travel_buddy_ux17_repeat_1130`. Pierwszy skrypt zatrzymał się na błędnym otwarciu drugiej karty Playwright. Po poprawce przeszedł w obu językach. Kontrola adresu ręcznego ujawniła możliwość kliknięcia przed zakończeniem hydratacji w trybie developerskim. Przycisk staje się dostępny po zamontowaniu komponentu. Powtórzenie na adresie ręcznym przeszło w obu wariantach. Końcowe npm run typecheck, npm run build i git diff --check zakończyły się poprawnie. Na zachowanej bazie `travel_buddy_manual_4_20261128` do tej próby dodano osobne dane demonstracyjne. Ocena wygody na fizycznym telefonie pozostaje po stronie autora.

### Ponowny odbiór 16 uwag — 29 listopada 2026

**Odbiór zakończony.** Autor odebrał poprawki 1–16 oraz późniejsze doprecyzowanie uwagi 14 (uwaga 17). [Instrukcja ograniczona do zgłoszonych uwag](ODBIOR-4-POPRAWKI.md)

| Uwaga | Status implementacji | Weryfikacja techniczna Codex |
| --- | --- | --- |
| 1. Zdjęcia | Wdrożona | Chromium zapisał JPEG, PNG i WebP, usunął i zastąpił awatar, przestawił oraz usunął zdjęcie galerii. API sprawdziło szkic z samym zdjęciem, izolację właściciela, ukrytą wyprawę, format, limit 5 MiB, maksymalnie pięć pozycji i odpięcie zdjęcia. |
| 2. Pusty szkic | Wdrożona | Brak danych zwraca INVALID_EMPTY_DRAFT. Samo zdjęcie lub liczba uczestników 51 wystarcza do utworzenia szkicu bez tytułu. E2E sprawdził odmowę pustego formularza w PL/EN. |
| 3. Daty | Wdrożona | E2E odwrócił daty, sprawdził błąd pola i poprawił termin. |
| 4. Pola liczbowe | Wdrożona | API sprawdziło minima i ułamki, E2E poprawił długość elastycznego wyjazdu. |
| 5. Liczba osób | Wdrożona | Zapis 51 i odmowa dla 32768. PostgreSQL zachował SMALLINT. |
| 6. Budżet | Wdrożona | Testy API objęły zero, wartości ujemne, nadmiar miejsc po przecinku i przepełnienie. Chromium poprawił odwrócony przedział. Przed migracją 2 z 2 budżetów bazy ręcznej zawierały zero. V15 obejmuje wyłącznie wskazane przykłady demonstracyjne. |
| 7. Cofnięcie publikacji | Wdrożona | Testy serwisu rozstrzygnęły wyścig ze zgłoszeniem i sprawdziły odmowę po odrzuceniu. E2E cofnął publikację i opublikował wyprawę z zachowanym zdjęciem i UUID. Końcowy E2E sprawdził obecność UUID w sitemap przed cofnięciem i jego brak w sitemap oraz na publicznej liście po cofnięciu. |
| 8. Powiadomienia | Wdrożona | W obu językach test przeglądarkowy zapisał szkic i poprawił oznaczone pola po błędzie na dole formularza. |
| 9. Kółko myszy | Wdrożona | Chromium ustawił fokus na liczbie osób, przewinął kółkiem, sprawdził zachowanie wartości i dalszą edycję. Końcowy E2E sprawdził także zmianę scrollY i zachowanie fokusu. Pola używają wspólnego NumericInput. |
| 10. Potwierdzenie publikacji | Wdrożona | E2E otworzył i anulował modal, następnie potwierdził publikację. |
| 11. Braki w koncie | Wdrożona | API odróżniło brak obu danych od braku kontaktu. E2E skorzystał z powiadomienia, zapisał kontakt i wrócił do tego samego szkicu. |
| 12. Trasa | Wdrożona | Chromium porównał dokładny tekst trasy z krajem bez miasta i z Zakopanem, łącznie z kolejnością. |
| 13. Termin | Wdrożona | Chromium sprawdził zlokalizowany zakres w szczegółach PL/EN. Wariant elastyczny zachowuje osobne oznaczenie. |
| 14. Uczestnicy | Wdrożona | E2E rozwinął listę z oznaczeniem organizatora. Testy serwisu sprawdziły zaakceptowanych, wycofanie i brak kontaktów w publicznej odpowiedzi. |
| 15. Panel filtrów | Wdrożona | Test przeglądarkowy otworzył panel, zastosował filtry i ponownie go rozwinął. Strzałka i aria-expanded korzystają z tej samej wartości. |
| 16. Wiele krajów | Wdrożona | PostgreSQL zwrócił prawidłową sumę i rozmiar strony z powtarzającymi się przystankami. E2E sprawdził pojedynczy kraj, kombinację PL/PT, drugą stronę, kopię SSR, odświeżenie, zmianę języka oraz usuwanie wyboru. |

**Środowisko i wyniki.** macOS, Java 21, PostgreSQL 17.6, Node 24 i Chromium. Migracje V14–V18 wykonano na zachowanej bazie ręcznej. GET pod http://127.0.0.1:3104 z country=PL,PT i size=1 zwrócił total=2 i jeden rekord. Ręczny odbiór ma osobne konta i dane. Testy API korzystały z `tb_fix4_api_0657`. Zestaw ModerationTest, TripResourceTest, TripSearchTest, AuthResourceTest, ProfileResourceTest i TripLifecycleTest zakończył się wynikiem 39/39. Przez ModerationTest wykonano także dziedziczone testy zgłoszeń.

Chromium przeszedł cykl PL na `tb_fix4_pl_0717` i EN przy 390 px na `tb_fix4_en_0713` (po 1/1), a niezależny scenariusz filtrów na `tb_fix4_filters_0715` (1/1). Anonimowy odczyt HTML pod adresem ręcznym sprawdzono po usunięciu skryptów i nagłówka dokumentu. Wszystkie pięć odpowiedzi zawierało oczekiwaną treść, w tym druga strona filtra PL/PT oraz obie wersje szczegółów.

Dodatkowy zestaw AccountDeletionTest i TripLifecycleTest przeszedł 15/15. Dekoder przetworzył JPEG o szerokości 2000 px do 1600 px, odrzucił metadane z testowym znacznikiem GPS i zachował obraz powiązany z rekordem podczas sprzątania. Po odpięciu, skasowaniu konta i po retencji wyprawy zadanie usunęło osierocone pliki. Zegar pliku w teście przesunięto poza godzinny okres ochronny.

W osobnej próbie Chromium na `tb_fix4_roster_0720` (1/1) organizator i zaakceptowany uczestnik zajęli dwie pierwsze pozycje, odrzucony kandydat pozostał poza listą. Zwinięcie listy oraz wyłączony przycisk cofania publikacji sprawdzono w UI. Techniczna próba nie zmienia statusu ręcznego odbioru etapu 5.

Test migracji w izolowanej transakcji na PostgreSQL zachował wcześniejszy przedział 0–500 w fikcyjnym rekordzie spoza demo, dopuścił edycję tytułu i zmianę minimum na 125, a następnie odmówił przywrócenia zera. Transakcję zakończono ROLLBACK. Końcowe `npm run typecheck`, `npm run build` i `git diff --check` zakończyły się poprawnie.

Po doprecyzowaniu obsługi niezmienionego zera w starszych ogłoszeniach ponownie wykonano TripLifecycleTest (3/3) oraz pełny scenariusz Chromium PL na końcowych buildach i bazie `tb_fix4_final_0723` (1/1).

**Wcześniejsze nieudane próby.** Bezpośrednie uruchomienie klasy bazowej ApplicationServiceTest dało 5 błędów wyboru beana CDI. Wariant dziedziczący przeszedł. Pierwszy E2E PL przekroczył czas po próbie publikacji. Poprawiono zamykanie dialogu przed wysyłką. Kolejne próby ujawniły nieaktualny selektor komunikatu z przyciskiem zamknięcia i niejednoznaczne wskazanie karty podczas nawigacji (PL i EN). W jednej próbie skrypt zakończył się przed startem Chromium, w kolejnej polski frontend wyświetlił błąd pobierania listy. Pełne powtórzenie na świeżej bazie i osobnych portach przeszło. Pierwsza próba SSR przez Node zakończyła się timeoutem nagłówków, ponowne odczyty przez HTTP przeszły. Wyniki z 28–29 XI sprzed poprawek pozostają powyżej jako historia.

**Zakres dowodów.** Próby mobilne Codex wykonano w Chromium z wąskim ekranem. Osobnej próby na fizycznym telefonie nie udokumentowano. Ręczne sprawdzanie zgłoszeń i wymiany kontaktów czeka na etap 5.

### Instrukcja dla autora — etap 4

#### 4-00. Zaczynam z nowymi kontami

Ten odbiór działa pod **http://127.0.0.1:3104**. Zaczynasz od nowej lokalnej bazy `travel_buddy_manual_4_20261128` z dwiema przykładowymi publicznymi wyprawami. Wszystkie kolejne kroki wykonaj pod tym samym adresem.

1. **Organizator A — zwykłe okno Chrome.** Otwórz [rejestrację](http://127.0.0.1:3104/register). Wpisz `etap4-organizator@example.test`, wybierz lokalne hasło testowe (co najmniej 12 znaków), powtórz je i zaznacz akceptację regulaminu. Wyślij formularz. Po rejestracji zobaczysz stronę konta z tym adresem e-mail. Zapisz login i hasło w swojej prywatnej notatce na czas tego odbioru.
2. W części **Profil publiczny** wpisz „Mira Etap 4”, wiek 30, wybierz polski i trekking. Kliknij **Zapisz profil**. W części **Dane kontaktowe** wpisz e-mail kontaktowy `mira-kontakt4@example.test` i kliknij **Zapisz kontakty**. Odśwież stronę i sprawdź, czy widzisz nazwę i kontakt.
3. **Drugi użytkownik B — osobna przeglądarka, np. Safari.** Otwórz [rejestrację](http://127.0.0.1:3104/register) i wykonaj krok 1 z adresem `etap4-podroznik@example.test` i własnym hasłem testowym. Zapisz je w notatce. Zostaw profil i kontakty B puste. Przydadzą się w 4-05. Pozostaw tę przeglądarkę otwartą.
4. **Gość — okno incognito Chrome.** Otwórz [publiczną listę](http://127.0.0.1:3104/pl/wyprawy). Oczekuj opcji logowania i dwóch wypraw demonstracyjnych. Pozostaw to okno bez logowania.
5. Wróć do zwykłego okna A i otwórz [Moje wyprawy](http://127.0.0.1:3104/my-trips). Oczekuj „Nie masz jeszcze wypraw”. Zacznij 4-01. Przy wznowieniu po przerwie otwórz [logowanie](http://127.0.0.1:3104/login) w odpowiednim oknie i użyj danych zapisanych w tej próbie.

#### Twój odbiór UX — jedna podróż od szkicu do zamknięcia

Po 4-00 możesz wykonać poniższą ścieżkę w swoim tempie. Szczegółowa lista pod spodem służy do odtworzenia konkretnego przypadku, gdy zechcesz mu się przyjrzeć.

1. **4-01–4-03, tworzę plan.** Jako A wybierz **Moje wyprawy → Utwórz wyprawę**. Nazwij ją „Tatry z Mirą”, kliknij **Zapisz szkic**, wróć do listy i otwórz **Edytuj wyprawę**. Wpisz plan „Spacery po Tatrach” i „Szukam osób lubiących spokojne tempo”. Dodaj Polskę z miastem Zakopane oraz Słowację bez miasta, zmień ich kolejność. Wybierz polski, trekking, termin elastyczny 10–14 czerwca 2027, długość 3 dni, 4 osoby i budżet 100–500 PLN. Zapisz szkic. Czy pola pojawiały się w kolejności, w której naturalnie planujesz wyjazd? Czy było jasne, że 4 osoby obejmują Ciebie?
2. **4-04–4-05, publikuję.** Kliknij **Opublikuj**, otwórz **Publiczne szczegóły** i skopiuj adres. Wróć do **Moje wyprawy → Edytuj wyprawę**, zmień tytuł na „Tatry z Mirą – wspólne szlaki” i kliknij **Zapisz zmiany**. Po czym poznajesz różnicę między zapisanym szkicem a ogłoszeniem widocznym dla innych?
3. **4-06–4-08, szukam jako podróżnik.** W oknie gościa wejdź na [listę wypraw](http://127.0.0.1:3104/pl/wyprawy). Kliknij **Filtry**, wybierz Słowację, wpisz budżet minimum 500 i zastosuj. Otwórz swoją wyprawę. Czy rozumiesz, dlaczego wynik pasuje? Czy szczegóły wystarczają do decyzji o wyjeździe? Jeśli chcesz, obejrzyj tę samą stronę po angielsku lub zwęź okno i zanotuj, co trudniej znaleźć.
4. **4-09, kończę zapisy.** Jako A kliknij **Zamknij wyprawę**, przeczytaj komunikat, anuluj, a następnie zamknij swoją wyprawę testową. Otwórz zapisany adres jako gość. Czy przed potwierdzeniem było jasne, co stanie się z ogłoszeniem i linkiem?

**Tu możesz zakończyć.** Przy uwadze wystarczy np. „4-03, przy wyborze elastycznego terminu nie rozumiem różnicy między końcem okna a długością wyjazdu”. Możesz też wskazać rozwiązanie, które Ci odpowiada i warto zachować.

<details>
<summary>Szczegółowe kroki i przypadki graniczne 4-01–4-09 (do wykorzystania w razie potrzeby)</summary>

#### 4-01. Zostawiam pomysł na później

1. Kliknij **Utwórz wyprawę**, wróć do „Moje wyprawy” bez zapisu. Oczekuj dotychczasowej listy. Otwórz ponownie edytor i kliknij **Zapisz szkic** bez wypełniania pól.
2. Na liście odszukaj **Szkic bez tytułu** ze statusem **Szkic**. Kliknij **Edytuj wyprawę**, wpisz tytuł „Tatry z Mirą – próba 4”, zapisz i odśwież. Zapamiętaj adres edytora. Oczekuj jednego szkicu z nową nazwą.
3. Kliknij **Opublikuj** z samym tytułem. Sprawdź, czy formularz wskazuje brakujące pola. Wróć do listy i otwórz szkic. Nadal powinien być prywatny i zachować tytuł.

#### 4-02. Układam trasę i sprawdzam tekst ogłoszenia

1. Wpisz w **Plan podróży** „Dwa spacery po obu stronach Tatr”, w **Kogo szukam** „Osoby lubiące spokojne tempo”. Wybierz **Język treści** polski i styl trekkingowy. Do każdego z trzech pól tekstowych kolejno dopisz znak <, kliknij **Zapisz szkic**, odczytaj błąd i usuń znak. Wróć do poprawnych wartości.
2. Kliknij **Dodaj lokalizację**. Spróbuj zapisać pusty przystanek – powinien pojawić się błąd. W polu kraju wpisz „Pols” i kliknij **Polska** na liście. Wpisz miasto „Zakopane”. Dodaj „Polska — Kraków” i „Słowacja” z pustym miastem. W każdym wierszu zatwierdź kraj kliknięciem sugestii. Dowolny tekst bez wyboru kraju nie wystarcza.
3. Przy Słowacji kliknij **W górę**. Dodaj czwarty przystanek, usuń go przez **Usuń lokalizację**, zapisz i odśwież. Oczekuj trasy Polska — Zakopane, Słowacja, Polska — Kraków. Pierwszy wiersz nie może iść wyżej, ostatni niżej. Powtarzający się kraj i puste miasto są poprawne.
4. **Granice pól.** Przy zapisie szkicu tekst z samych spacji ma zachować się jak pusty. Pola przy wklejaniu ograniczają tytuł do 120, plan do 10 000, „Kogo szukam” do 2000 i miasto do 120 znaków. Możesz przygotować dłuższy tekst przez kopiowanie w edytorze tekstowym, wkleić go i sprawdzić, czy nadmiar został obcięty. W mieście sprawdź też „<Kraków>” i przywróć „Kraków”. Jeden znak zwykłego tekstu jest dopuszczalny. Maksymalnie 50 przystanków, potem **Dodaj lokalizację** jest nieaktywne. Do dalszych prób pozostaw trzy przystanki i początkowe teksty.

#### 4-03. Ustalam daty, koszty i wielkość grupy

1. Wybierz **Dokładny**, ustaw obie daty na 10 czerwca 2027. Zapisz szkic – jeden dzień jest poprawny. Zmień koniec na 9 czerwca, zapisz – oczekuj błędu. Ustaw koniec na 14 czerwca.
2. Wybierz **Elastyczny — okno dat**. Dla 10–14 czerwca wpisuj w **Długość wyjazdu (dni)** kolejno 0, 1, 5 i 6. Po każdej zmianie kliknij **Zapisz szkic**. 1 i 5 przechodzą, 0 i 6 wymagają poprawy. Ułamek jest błędny. Zostaw 3. Pole długości jest obowiązkowe przy publikacji elastycznego terminu, znika przy dokładnym. Serwerowy limit to 32 767 dni, także w szerokim oknie.
3. W **Docelowa liczba osób** wypróbuj kolejno 1, 2, 50, 51 i 2,5. Po każdej próbie zapisz szkic. Poprawne skrajne wartości to 2 i 50. Zostaw 4, wliczając siebie.
4. W obu polach budżetu wpisz 0 i zapisz. Potem ustaw od 500 do 100, spróbuj zapisać. Oczekuj błędu kolejności. Spróbuj ujemnej kwoty, trzech miejsc po przecinku i 100 000 000. Maksimum to 99 999 999,99, można podać tę samą wartość w obu polach. Wpisuj bez odstępów, zgodnie z separatorem obsługiwanym przez przeglądarkę. Na końcu zapisz **100–500 PLN na osobę**.
5. Mając cały szkic, usuwaj po jednym: tytuł, plan, „Kogo szukam”, język, wszystkie style, rodzaj terminu, początek, koniec, długość elastyczną, liczbę osób i każdą z kwot. Za każdym razem kliknij **Opublikuj** i przywróć pole przed następną próbą. Oczekuj wskazania braku i statusu szkicu. Brak całej trasy był sygnalizowany w 4-01. Zakończ przyciskiem **Zapisz szkic**.

#### 4-04. Rozpoznaję własny szkic i rozstrzygam równoczesną edycję

1. W oknie B wejdź do „Moje wyprawy”. Szkicu A nie powinno tu być. Otwórz w B zapisany adres edytora A. Oczekuj komunikatu o braku wyprawy i braku możliwości zmiany jej pól. W oknie gościa otwórz [listę publiczną](http://127.0.0.1:3104/pl/wyprawy) – szkicu tam nie ma.
2. W A otwórz ten sam szkic w dwóch kartach. W pierwszej zapisz plan „Wersja poranna”. W drugiej wpisz „Wersja wieczorna” i kliknij **Zapisz szkic**. Oczekuj informacji o nowszej wersji i zachowanego tekstu „Wersja wieczorna”.
3. W drugiej karcie kliknij **Wczytaj aktualną wersję**. Powinien wrócić plan „Wersja poranna”. Wpisz ponownie początkowy plan z 4-02 i zapisz. Zamknij pierwszą kartę.

#### 4-05. Publikuję i aktualizuję ogłoszenie

1. Z kompletnym profilem i kontaktem A kliknij **Opublikuj**. W „Moje wyprawy” oczekuj jednej **Otwartej** wyprawy, akcji **Edytuj wyprawę**, **Publiczne szczegóły** i **Zamknij wyprawę**. Kliknij szczegóły i skopiuj adres na później.
2. Wróć do edycji. Usuń „Kogo szukam”, kliknij **Zapisz zmiany**. Otwarta wyprawa wymaga kompletu. Przywróć tekst, zmień tytuł na „Tatry z Mirą – wspólne szlaki” i kliknij **Zapisz zmiany**. Otwórz wcześniejszy publiczny adres w oknie gościa. Oczekuj nowego tytułu i odpowiadającej mu końcówki adresu.
3. **Wariant z kontem testowym bez profilu lub kontaktu.** W przeglądarce B, na pustym koncie przygotowanym w 4-00, utwórz jego własny kompletny szkic według 4-02 i 4-03. Kliknij **Opublikuj**. Bez profilu oczekuj prośby o uzupełnienie profilu. Skorzystaj z linku do konta, zapisz profil, wróć do tego samego szkicu. Bez kontaktu oczekuj prośby o prywatny kontakt. Dodaj kontakt na koncie i wróć przez „Moje wyprawy”. Szkic powinien być jeden i gotowy do publikacji. Pozostaw wyprawę B jako szkic i wróć do okna A. Limit publikacji jest powodem do odnotowania komunikatu, bez zamykania istniejących wypraw autora.

#### 4-06. Czy jako gość wiem, dokąd jadę i ile jest miejsc?

1. W oknie gościa otwórz listę i kliknij nowy tytuł A. Sprawdź tytuł, **Otwarta**, kolejność trzech miejsc, obie daty, informację o elastyczności, budżet na osobę i plan. W uczestnikach oczekuj **1 / 4** dla wyprawy bez zgłoszeń (trzy miejsca wolne).
2. Porównaj kartę listy ze szczegółami. Na karcie powinno być **Polska, Słowacja · Europa**, na szczegółach ponownie Polska przy Krakowie. Spróbuj dowiedzieć się, kogo szuka autor, ile dni potrwa wyjazd i jak obejrzeć jego profil. Obecny ekran pomija te informacje lub przejście do profilu. Zapisz, czego jako podróżnik potrzebujesz. Wariant historycznej wyprawy demonstracyjnej może nie mieć profilu organizatora.

#### 4-07. Szukam wyprawy po kraju, terminie, cenie i stylu

1. W oknie gościa otwórz /pl/wyprawy, kliknij **Filtry**, zwiń i otwórz ponownie. Wybierz Polskę z podpowiedzi i kliknij **Zastosuj filtry**. Panel się zwija. Wyprawa A powinna wystąpić raz mimo dwóch polskich przystanków. Powtórz ze Słowacją, potem z Portugalią – tylko w ostatniej próbie wyprawa A ma zniknąć.
2. Po każdej kolejnej próbie klikaj **Filtry → Wyczyść filtry**. Sprawdź pojedynczo: termin od 14 czerwca 2027 (jest) i od 15 czerwca (brak); budżet minimum 500 (jest) i 500,01 (brak); maksimum 100 (jest) i 99,99 (brak); styl trekkingowy (jest) i inny niezaznaczony styl (brak). W próbie dat ustaw też sam termin do 10 czerwca (jest), następnie do 9 czerwca (brak). „Brak” dotyczy tytułu A, inne wyniki zależą od lokalnych danych.
3. Po wyczyszczeniu ustaw jednocześnie Słowację, 14–16 czerwca, budżet 500–600 i trekking. Zastosuj. Oczekuj tytułu A i licznika sześciu użytych pól na przycisku. Skopiuj adres do nowej karty, odśwież i rozwiń panel. Oczekuj tych samych wyników i ustawień. Zmień tylko styl na inny – A znika. Spróbuj odwróconego budżetu lub dat, zastosuj, następnie popraw lub wyczyść filtry. Oczekuj błędu i możliwości powrotu do wyników.
4. Wyczyść filtry. Przy co najmniej dwóch otwartych wyprawach ustaw **Wyników na stronie → 1**, zastosuj. Pierwsza strona powinna pokazać najnowszą publikację. Kliknij **Następna**, potem **Poprzednia**. Tytuły powinny się zmienić i wrócić. Na drugiej stronie zastosuj nowy filtr – numer powinien wrócić do 1. Wyczyść filtry i sprawdź powrót do domyślnych 20 wyników na stronę.

#### 4-08. Używam listy po angielsku i na małym ekranie

1. Na polskiej liście wybierz kraj, wpisując „Anglia”. Kliknij sugestię **Wielka Brytania**, zastosuj. Kliknij **PL → EN**. Otwórz **Filters** i sprawdź **United Kingdom**. Wyszukaj także „England” i zatwierdź sugestię strzałką w dół oraz Enter. Wyczyść filtry. Otwórz wyprawę A. Etykiety i nazwy krajów mają być angielskie, własny tytuł i plan mają pozostać po polsku.
2. Na telefonie z dostępem do lokalnej aplikacji lub w zwężonym oknie Maca otwórz listę. Rozwiń filtry, wybierz kraj, przewiń do zastosowania, otwórz wynik i przejrzyj trasę. Na koncie A otwórz też edytor i przejdź do ostatniego pola budżetu. Sprawdź, czy przyciski, menu języka, komunikaty i selektor kraju mieszczą się na ekranie i pozostają dostępne. Zapisz urządzenie lub „wąskie okno”. Wróć do PL przed kolejną próbą.

#### 4-09. Kończę zapisy, zachowując publiczny link

1. W A otwórz edytor testowej wyprawy, zapamiętaj zapisany plan, dopisz do niego „niezapisane”. Kliknij **Zamknij wyprawę**, najpierw anuluj. Wyprawa ma pozostać otwarta, wpis nadal w formularzu.
2. Kliknij ponownie i potwierdź **wyłącznie dla tej testowej wyprawy**. Odśwież „Moje wyprawy”. Oczekuj **Zamknięta**, **Zobacz wyprawę** i **Publiczne szczegóły**. W podglądzie pola są zablokowane, plan zawiera ostatnią zapisaną wersję. Brak operacji ponownego otwarcia.
3. W oknie gościa odśwież listę bez filtrów, a potem otwórz skopiowany wcześniej adres szczegółów. Wyprawa znika z listy, pod adresem pozostają tytuł i oznaczenie **Zamknięta**.

**Tutaj zatrzymaj odbiór.** Podaj ID próby, wykonaną czynność, widoczny wynik i oczekiwanie albo potwierdź odbiór bez uwag. Zgłoszenia i udostępnianie kontaktów sprawdzimy po osobnej decyzji o rozpoczęciu etapu 5.

</details>

## Etap 5 — zgłoszenia, uczestnicy i prywatne kontakty (30 XI 2026)

**Oczekuje na ręczny odbiór autora.** Zakres obejmuje obecne MVP oraz poprawki 1–17 etapu 4. Dwukierunkowy dostęp do kontaktu po akceptacji jest częścią tej próby. Komunikator i osobne potwierdzanie wyjazdu mają własne etapy 8C–8D.

### Analiza wymagań i ekranów

- Publiczna strona otwartej wyprawy z wolnym miejscem pokazuje zalogowanej osobie bez wcześniejszego zgłoszenia formularz pod „Moje zgłoszenia”. Rzeczywisty przycisk to **„Wyślij zgłoszenie”** (EN „Apply”). Gość otrzymuje odsyłacz do logowania. Zgoda na publiczny udział i ujawnienie kontaktów odblokowuje przycisk w UI. Osobne pole zgody nie jest zapisywane w zgłoszeniu.
- Wymagany jest zapisany profil (pseudonim, wiek, co najmniej jeden język i styl) oraz przynajmniej jeden prywatny kanał: e-mail kontaktowy, Instagram lub WhatsApp. E-mail logowania ma odrębną funkcję. Serwer usuwa skrajne białe znaki, wymaga 1–2000 jednostek UTF-16 i odrzuca znaki ostrego nawiasu. Formularz ma ograniczenie długości i wymaga tekstu. Jedno zgłoszenie na parę konto–wyprawa, także po odrzuceniu lub wycofaniu. Limit 20 nowych zgłoszeń dziennie na konto według UTC.
- Kandydat odczytuje własne wpisy od najnowszego. Organizator odczytuje zgłoszenia konkretnej wyprawy od najstarszego. W obu panelach widać treść i status. W PENDING organizator może zaakceptować (z potwierdzeniem) lub odrzucić, kandydat może wycofać. W ACCEPTED obie strony mogą odsłonić kontakt, kandydat może zrezygnować. REJECTED i WITHDRAWN kończą zgłoszenie. Inna otwarta sesja odczytuje nowy stan po odświeżeniu.
- **Dwie uwagi UX do decyzji autora.** Właściciel na publicznej stronie otwartej własnej wyprawy z miejscami widzi formularz i dostaje odmowę dopiero po próbie wysłania. W edytorze wiersz zgłoszenia pokazuje nazwę kandydata, wiadomość i link do wyprawy. Brakuje linku do profilu oczekującego kandydata. Po akceptacji link do profilu jest dostępny na publicznej liście.
- ApplicationService i TripService serializują decyzje przez blokadę rekordu wyprawy. Jedno miejsce zajmuje organizator, dalsze miejsca zajmują ACCEPTED. Pełna wyprawa pozostaje otwarta. Wycofanie przywraca miejsce. Pierwsze skuteczne zgłoszenie trwale blokuje cofnięcie publikacji. Pierwsza akceptacja trwale blokuje zmianę krajów, terminu i budżetu oraz zmniejszanie limitu. Zamknięcie odrzuca oczekujących w tej samej transakcji, zachowuje zaakceptowanych.
- Publiczna lista i pełne karty korzystają z PublicProfile. Aplikacja pokazuje organizatora jako pierwszego, dalej aktywnych zaakceptowanych, ze zdjęciem lub inicjałami. Prywatne wiadomości i kontakty pobiera osobny panel ClientOnly. Odczyt kontaktu sprawdza za każdym razem konkretną wyprawę, jej widoczność, aktywność kont i aktualną relację. Przy ukrytej wyprawie lub zablokowanym koncie pary odczyt jest odrzucany. Już przeczytane dane mogą pozostać na ekranie drugiej osoby do odświeżenia.

### Weryfikacja techniczna — 30 XI 2026

| Próba | Wynik bieżącej sesji |
| --- | --- |
| Maven, Java 21, PostgreSQL 17.6, baza `travel_buddy_stage5_backend_1130` | Pełny przebieg: 73 testy, 67 zaliczonych, 6 błędów tworzenia instancji ApplicationServiceTest. CDI rozpoznaje zarówno klasę bazową, jak i dziedziczącą ModerationTest. Błąd wystąpił przed wejściem do metod testowych. ModerationTest zaliczył 9/9, w tym odziedziczone scenariusze. Osobne powtórzenie `-Dtest=ApplicationServiceTest -Dquarkus.arc.exclude-types=pl.travelbuddy.ModerationTest` zaliczyło 6/6. Pełny zestaw w domyślnej konfiguracji pozostaje czerwony. |
| Reguły transakcyjne i prywatność (5-03–5-08) | W osobnym przebiegu przeszły m.in. rywalizacja o ostatnie miejsce i wyścig cofnięcia publikacji ze zgłoszeniem, odrzucenie/wycofanie, blokada warunków, zamknięcie z oczekującymi, odmowa cudzej decyzji, dane publicznych uczestników i kontrakt prywatnej odpowiedzi HTTP. ModerationTest potwierdził odmowę odczytu po ukryciu wyprawy i zablokowaniu organizatora. |
| Frontend | `npm run typecheck` i `npm run build` zakończone poprawnie, Node 24.22.3. |
| Istniejący Chromium `tests/applications.spec.ts` (5-03–5-05 i 5-08) | PL 1/1 i EN 1/1 na oddzielnych bazach `travel_buddy_stage5_pl_1130` i `travel_buddy_stage5_en_1130`. Konta i wyprawy przygotowuje przez API. Przez UI sprawdza wysłanie wiadomości, obie decyzje, obustronne ujawnienie kontaktu, pełną wyprawę, skład, zwijanie, blokadę cofnięcia publikacji i wycofanie. Sprawdza też brak wiadomości, kontaktu i e-maila konta w HTML szczegółów. |
| Istniejący Chromium `tests/profiles.spec.ts` (5-04–5-05) | 0/1 na świeżej bazie `travel_buddy_stage5_profile_resume_1`. Kontrole anonimowego HTML profilu w PL i EN przeszły. Asercja w wierszu 68 oczekuje sześciu pól publicznego DTO, a po etapie 4 odpowiedź ma dodatkowe publiczne pole `photo`. To jedyna różnica zbioru kluczy. Późniejsze kroki tego testu nie zostały wykonane. |
| Rozszerzona próba X (5-00–5-07, 5-09) | Chromium, cztery niezależne konta założone formularzem i gość. A utworzył i opublikował wyprawę w edytorze. UI potwierdził odmowę własnego zgłoszenia, brak kontaktu B, odmowę tekstu ze znakami ostrego nawiasu, obie akceptacje, rezygnację B i automatyczne odrzucenie D po zamknięciu. Zmiana kraju, daty, budżetu i obniżenie limitu zostały zatrzymane, zwiększenie limitu do 5 zapisane. EN 390 × 844: trzy karty, pierwsza z etykietą „Trip organizer”, kontakt A dla C, szerokość dokumentu 390 px. Anonimowy HTML wolny od badanych adresów i wiadomości. |
| Bezpośrednie odczyty kontaktów na X (5-02–5-07) | Przy każdym punkcie kontrolnym odpytano wszystkie uporządkowane pary różnych kont A–D oraz gościa o każde z czterech kont. Przed zgłoszeniami i w PENDING: wszystkie zalogowane pary 403. Po akceptacji B i C: 200 wyłącznie A↔B i A↔C. Po rezygnacji B oraz po zamknięciu z odrzuceniem D: 200 wyłącznie A↔C. Dozwolone odpowiedzi miały właściwy adres kontaktowy oraz `Cache-Control: private, no-store`. Gość za każdym razem otrzymał 401. |
| Rozszerzona próba Y (5-01, 5-03, 5-06–5-08) | Osobna baza `travel_buddy_stage5_ui_y_1130`. Przez UI: rejestracja, publikacja, cofnięcie i ponowna publikacja, wysłanie tekstu długości 2000, odmowa drugiej akceptacji, rezygnacja zaakceptowanego, wycofanie oczekującego, odrzucenie i zamknięcie. Przez API: odmowa dla samych spacji i 2001 znaków, pełnej i zamkniętej wyprawy oraz ponawiania po odrzuceniu i obu rodzajach wycofania. |
| Zachowany wynik wcześniejszy | 14 XI backend 44/44, E2E PL/EN 2/2. 30 XI w odbiorze uwagi 17 sprawdzono karty ze zdjęciem i profilami w PL 1100 px i EN 390 px, również w anonimowym SSR. |

**Przebiegi wymagające powtórzenia.** Pierwsza dodatkowa próba X na `travel_buddy_stage5_ui_1130` przekroczyła 5 s oczekiwania na zmianę statusu B. Przyczyny pierwszego opóźnienia nie ustalono. Na kolejnej bazie (`travel_buddy_stage5_ui_repeat_1130`) obie akceptacje zwróciły 200. Skrypt zakończył się na błędnym oczekiwaniu napisu „Organizer” zamiast „Trip organizer”. Po korekcie asercji pełna ścieżka i macierz kontaktów przeszły na `travel_buddy_stage5_ui_final_1130`.

**Ocena zgodności i granice sprawdzeń.** Przebiegi potwierdzają główne reguły PLAN.md dla miejsc, decyzji i udostępniania kontaktów. Pełne karty używają publicznego DTO z polami userId, displayName, age, bio, languages, travelStyles i photo. Codex sprawdził prywatność odpowiedzi uczestników i HTML z tymi kartami. Limit 20/dzień i kontrolę aktywności zablokowanego adresata sprawdzono w kodzie; test moderacji wykonał blokadę organizatora. Ocena czytelności komunikatów, wygody formularzy oraz korzystania na fizycznym telefonie pozostaje otwarta. Adres odbioru działa lokalnie na Macu.

Baza ręczna ma migracje V1–V18 z danymi demonstracyjnymi. Sprawdzono `/register` (HTTP 200) oraz listę demonstracyjnych wypraw przez proxy Nuxta. Po zatrzymaniu instancji możesz wznowić odbiór na tej samej bazie. Z katalogu głównego, przy działającym PostgreSQL i Mailpit, w dwóch terminalach:

```sh
./scripts/backend.sh quarkus:dev -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_manual_5_1130 -Dquarkus.http.port=28555 -Dauth.frontend-url=http://localhost:3155 -Dauth.google.enabled=false -Ddebug=false
```

```sh
HOST=127.0.0.1 PORT=3155 NUXT_BACKEND_URL=http://127.0.0.1:28555 NUXT_PUBLIC_SITE_URL=http://localhost:3155 node frontend/.output/server/index.mjs
```

### Ręczny odbiór — konta, kolejność i oczekiwane skutki

Korzystaj z lokalnego adresu **http://localhost:3155** i bazy **travel_buddy_manual_5_1130**. Otwórz osobne profile przeglądarki A, B, C i D oraz okno gościa G. Dwie karty tego samego profilu współdzielą sesję. Przy wznowieniu zaloguj się ponownie danymi danej roli i wróć do tych samych wypraw przez „Moje wyprawy” lub „Moje zgłoszenia”. Nie rejestruj tych samych kont ponownie.

#### 5-00 · Zakładam konto

1. W każdej sesji A–D otwórz `/register`. Użyj kolejno `odbior5-a@example.test`, `odbior5-b@example.test`, `odbior5-c@example.test`, `odbior5-d@example.test` i fikcyjnego hasła `Podroze lokalne 2027!`.
2. Powtórz hasło, zaakceptuj regulamin i zarejestruj się.
3. **B pozostawia profil i kontakt puste do próby 5-02.** A, C i D w „Konto” używają osobno „Zapisz profil” i „Zapisz kontakty”. Pseudonimy dla ról A–D: „Ada Góry”, „Bartek Las”, „Celina Szlak”, „Darek Miasto”. Wiek 30, język polski, trekking, opis „Lubię szlaki” z imieniem danej osoby. A dodaje własny przykładowy obraz JPEG, C zostawia inicjały. E-maile kontaktowe to kolejno `kontakt5-a@example.test` do `kontakt5-d@example.test`.
4. Zostaw G bez logowania. Efekt: każda sesja widzi własne konto.

#### 5-01 · Przygotowuję dwie niezależne wyprawy

1. A → „Moje wyprawy” → „Utwórz wyprawę”. Tytuł X „Tatry – kontakty”, opis „Spacer doliną”, szukam „Towarzystwa na szlak”, „Dodaj lokalizację” → wybierz Polskę, miasto Zakopane. Język treści polski, styl trekking, dokładne daty 10–12 lipca 2027, budżet 100–500 PLN, limit 4.
2. Kliknij „Opublikuj” i „Opublikuj wyprawę”. Powtórz dla Y „Beskidy – ostatnie miejsce” z limitem 2. Zachowaj oba publiczne adresy.
3. Na Y w „Moje wyprawy” kliknij „Cofnij publikację” i potwierdź. G po odświeżeniu Y nie zobaczy szkicu.
4. A otwiera edytor Y i publikuje ponownie. Obie wyprawy mają tylko organizatora.

#### 5-02 · Rozpoznaję kto może się zgłosić

1. G otwiera X i rozwija „Pokaż uczestników”. Oczekuj 1/4, profilu A ze zdjęciem i wezwania do zalogowania w sekcji zgłoszeń.
2. W publicznym widoku X jako A wpisz „To moja wyprawa”, zaznacz „Rozumiem zasady udostępniania.” i wybierz „Wyślij zgłoszenie”. Obecny rezultat to „To Twoja wyprawa.”, nadal 1/4.
3. B otwiera X, wysyła „Chętnie dołączę” ze zgodą.
4. Po „Uzupełnij profil i kontakt.” skorzystaj z linku do konta i zapisz profil z 5-00. Powtórz próbę przed dodaniem kontaktu, oczekuj tej samej odmowy.
5. Zapisz też kontakt B i wróć do X.

#### 5-03 · Wysyłam wiadomość

1. Na X jako B sprawdź pusty tekst, brak zaznaczenia zgody, następnie same spacje i tekst „<hej>” ze zgodą. Oczekuj zatrzymania wysyłki lub komunikatu walidacji. Pole przyjmuje do 2000 znaków.
2. Wpisz „Mogę zabrać mapę – Bartek”, zaznacz zgodę i wyślij.
3. C analogicznie wysyła „Wezmę termos – Celina”.
4. Po odświeżeniu szczegółów oraz w „Moje zgłoszenia” każdy widzi swoją wiadomość i „Oczekujące”. Formularz znika. G nadal widzi tylko A. D otwiera X bez zgłaszania. Żadna z tych ról nie ma przycisku kontaktu z innymi osobami na X.
5. U A → edytor X → „Zgłoszenia do wyprawy” sprawdź oba pseudonimy, wiadomości i dostępność profilu przed decyzją. W „Moje wyprawy” A po odświeżeniu ma nieaktywną opcję cofnięcia publikacji.

#### 5-04 · Widzę kontakt dopiero po decyzji

1. W edytorze X A klika „Akceptuj” przy B, najpierw anuluje (nadal oczekujące), następnie potwierdza. „Pokaż kontakt” przy B odsłania adres kontaktowy B, „Ukryj kontakt” zamyka panel.
2. B odświeża X i odsłania adres A. C nadal oczekuje bez kontaktu.
3. G widzi 2/4, A pierwsza z oznaczeniem organizatora i B poniżej.
4. A akceptuje C. Po odświeżeniu G widzi 3/4, A, B i C w osobnych pełnych kartach.
5. Porównaj zdjęcie lub inicjały, wiek, opis, języki i styl z osobną stroną każdej osoby. Zwiń listę. D widzi taki sam publiczny skład.

#### 5-05 · Rozumiem granice ujawnienia

1. X, A organizuje, B i C mają status „Zaakceptowane”, D i G poza grupą.
2. U A otwórz kolejno kontakt B i C i porównaj z dwoma różnymi adresami z 5-00.
3. B oraz C w „Moje zgłoszenia” otwierają „Pokaż kontakt” — w obu oknach pojawia się wyłącznie `kontakt5-a@example.test`.
4. B otwiera z listy profil C, C profil B, D i G profil A. Sprawdź, czy karty wyglądają jak publiczne i czy widać, komu ujawniono dane. Prywatne adresy i wiadomości nie powinny pojawić się na żadnej z kart. Bezpośrednie próby odczytu API należą do Codex.

#### 5-06 · Zmieniam ustalenia i rezygnuję

1. A edytuje otwartą X po akceptacji.
2. Spróbuj pojedynczo zmienić datę końca, kraj (wybierz inny z listy), maksymalny budżet i limit z 4 na 3. Po każdej zmianie kliknij „Zapisz zmiany”, sprawdź odmowę i odśwież edytor, żeby przywrócić zapisane wartości.
3. Podnieś limit z 4 do 5 i zapisz — oczekuj sukcesu.
4. B w „Moje zgłoszenia” odsłania kontakt A i klika „Wycofaj zgłoszenie”. Oczekuj „Wycofane”, zniknięcia kontaktu i przycisku wycofania.
5. Odśwież X jako A i G: 2/5, tylko A i C. B nie może wysłać drugiego zgłoszenia, A nie może ponownie odsłonić kontaktu B. Kontakt A↔C nadal działa. Cofnięcie publikacji pozostaje zablokowane.

#### 5-07 · Zamykam nabór

1. Teraz D zgłasza się na X z tekstem „Dołączę później”.
2. A w „Moje wyprawy” wybiera X → „Zamknij wyprawę” → potwierdza.
3. Po odświeżeniu D w „Moje zgłoszenia” widzi „Odrzucone” bez kontaktu i dalszych działań. B nadal widzi „Wycofane”, C „Zaakceptowane”.
4. A i C ponownie odsłaniają wzajemny kontakt. G widzi zamkniętą wyprawę z A i C, bez formularza.

#### 5-08 · Rozstrzygam o ostatnim miejscu

1. Na świeżo opublikowanej Y, wciąż 1/2, B i C wysyłają po jednej wiadomości („Jadę w Beskidy B/C”).
2. A akceptuje B. Przy wciąż oczekującej C próbuje „Akceptuj”: oczekuj „Brak wolnych miejsc”, status C bez zmian.
3. D otwiera Y, widzi pełną wyprawę bez formularza.
4. B rezygnuje. Po odświeżeniu jest 1/2, kontakt A↔B wygasł. Kraje, daty i budżet wciąż są zablokowane mimo braku zaakceptowanych.
5. D zgłasza się na Y i klika „Wycofaj zgłoszenie” jeszcze przed decyzją.
6. A odrzuca C przez „Odrzuć”. C i D odświeżają „Moje zgłoszenia”: odpowiednio „Odrzucone” i „Wycofane”, bez ponownego zgłoszenia i kontaktu.
7. Na Y znów jest 1/2, a „Cofnij publikację” pozostaje nieaktywne. A zamyka Y. Wyścigi dwóch operacji sprawdza test transakcyjny Codex.

#### 5-09 · Czytam wynik po angielsku na małym ekranie

1. W sesji C przełącz PL → EN i otwórz „My applications”. Na X sprawdź „Accepted”, „Show contact” i adres A.
2. W szczegółach wybierz „Show participants”, potem „Hide participants”.
3. W narzędziach przeglądarki na Macu ustaw szerokość 390 px i sprawdź czy można przeczytać pełne karty, rozpoznać organizatora, otworzyć profil i wrócić bez przewijania na boki.
4. Na Y sprawdź „Rejected”.
5. Wróć do PL; język interfejsu powinien się zmienić, a wpisane wiadomości i stan udziału pozostać takie same.

**Miejsce zatrzymania.** Zgłoś ID próby, rolę, czynność, rezultat i oczekiwaną zmianę albo potwierdź odbiór. Próby równoległe, nagłówki odpowiedzi, ukrywanie wypraw i blokady kont pozostają po stronie Codex. Etap 6 czeka na decyzję autora.

## Ponowny odbiór 14 uwag etapu 5 — 2 XII 2026

**Oczekuje na decyzję autora.** Instrukcja poniżej zastępuje wcześniejsze oczekiwania dotyczące rozwijania kart, kontaktów między uczestnikami, blokady edycji i ponownego zgłoszenia. Zachowano bazę odbioru `travel_buddy_manual_5_1130`. Nowy adres tej instancji to **http://localhost:3165**. Wróć do tego adresu w każdym profilu Chrome. Osobne karty jednego profilu współdzielą konto.

### Zakres poprawek i dowody techniczne

| Uwaga | Zmiana | Sprawdzenie |
| --- | --- | --- |
| 1 | Osobna publiczna strona z pełnymi kartami, oznaczeniem organizatora i powrotem | Chromium PL/EN przechodzi z wyprawy do trzech kart. Anonimowy HTML nie zawiera testowych adresów. |
| 2 | Formularz czeka na rozpoznanie sesji i właściciela | Na własnej otwartej wyprawie z miejscami formularz jest ukryty. Próba serwisowa własnego zgłoszenia nadal kończy się odmową. |
| 3 | Istniejąca pozycja nawigacji prowadzi do wszystkich prób. Szczegóły wyprawy pokazują formularz lub skrót wyniku | PL/EN: wysłanie, odświeżenie, przejście do własnych zgłoszeń. Przy wycofaniu oczekującej prośby skrót poprzedniej próby może towarzyszyć nowemu formularzowi. |
| 4 | Prywatna strona zgłoszeń per wyprawa. Oczekujące i historia są rozdzielone; edytor służy do edycji | Przejście z „Moje wyprawy”, odczyt wiadomości, przyjęcie i odmowa. Test serwisu sprawdza uprawnienia właściciela. |
| 5 | Nagłówek oczekującego zgłoszenia zawiera pseudonim oraz tytuł; po rozstrzygnięciu karta pokazuje osobę i aktualny stan | Chromium odszukuje konkretną osobę przed decyzją i sprawdza wynik po decyzji. Ocenę brzmienia pozostawiono autorowi. |
| 6 | Publikacja, zamknięcie, cofnięcie publikacji, akceptacja i wycofanie używają dialogu aplikacji | Przeszukanie kodu aplikacji pod kątem confirm/alert/prompt. Chromium otwiera dialog publikacji i akceptacji. Escape anuluje wycofanie. Moderacja i usunięcie konta mają własne formularze. |
| 7 | Chroniona lista grupy pokazuje prywatny kontakt przy profilu | Testy odczytu po stronie serwera, test przeglądarkowy grupy i osobno publicznego HTML. Decyzja dla 8C/8D zapisana w DECISIONS.md. |
| 8 | Członkowie nowej grupy, którzy wyrazili zgodę, widzą wzajemne kontakty. Dotychczasowy uczestnik może rozszerzyć zgodę na prywatnej stronie | Backend sprawdza brak kontaktu przed zgodą obu osób, dostęp po zgodzie i odmowę po wycofaniu. Chromium odczytuje kontakt C jako B, sprawdza brak adresu w SSR i odmowę gościa. |
| 9 | Rewizja, wersja bazowa i głosy; atomowe przyjęcie, odmowa, anulowanie, reset głosów, unieważnienie po zmianie składu. Limit stosowany bez głosowania | PostgreSQL: także równoczesne głosy, zbyt mały limit i wstrzymanie nowej akceptacji. Chromium: nowy tytuł staje się publiczny po drugiej zgodzie; odmowa, anulowanie i rezygnacja podczas głosowania. Test API sprawdza prywatność zdjęcia podczas głosowania, rewizję przy pełnej pierwotnej galerii, równoczesną zmianę limitu oraz zastosowanie trasy, terminu, budżetu i zdjęcia po zgodzie. Ocenę czytelności porównania wykonaj w 5R-E. |
| 10 | Wycofanie ma potwierdzenie; po akceptacji ostrzega o opuszczeniu grupy | Chromium anuluje klawiszem Escape i potwierdza w kolejnej próbie. Późniejszy odczyt prywatnej grupy zwraca 403. |
| 11 | Wiadomość jest widoczna przy rozpatrywaniu PENDING. Historia zachowuje status i rekord wiadomości podlegający retencji | Warunek widoku sprawdzony w kodzie; ponowienie tworzy odrębny rekord na backendzie. |
| 12 | Pełna wyprawa blokuje przyjęcie. Odmowa ze starszej karty uruchamia FormNotice i odświeżenie listy oraz licznika | Chromium w dwóch kartach organizatora: komunikat po odmowie i zablokowany przycisk. Test transakcyjny dwóch prób na ostatnie miejsce. |
| 13 | Stan pełnej wyprawy pozostaje pod tytułem, obok odsyłacza do uczestników jest licznik | Kontrola obu komponentów. W 5R-C porównaj 3/3 i etykietę pod tytułem. |
| 14 | Nowa próba tylko po wycofaniu PENDING. Historia, nowa wiadomość i limit dzienny uwzględniają oddzielne wpisy | PostgreSQL i Chromium: ponowienie po wycofaniu oczekującego, odmowa po odrzuceniu i rezygnacji zaakceptowanej osoby. |

**Środowisko.** macOS, Java 21, Quarkus, PostgreSQL 17.6, Nuxt i Chromium. Pełny Maven po dodaniu próby galerii zaliczył 64/64 (wcześniejszy przebieg 63/63). Po wydzieleniu wspólnego przygotowania danych klas testowych scenariusze bazowe wykonują się raz. Pierwszy przebieg ujawnił błąd rozwiązywania nazwy tabeli w triggerze na niestandardowym schemacie i niespójny konstruktor odpowiedzi sesji. V21 wiąże funkcję ze schematem migracji; kontrakt sesji nadal zwraca e-mail. Pierwszy typecheck wykazał zbyt głębokie wnioskowanie typów dla dynamicznego URL, usunięte przez jawne typy odpowiedzi.

**Chromium.** Pierwsza ścieżka zgłoszeń PL i EN przeszła na bazach `travel_buddy_stage5_fixes_pl_1202` i `travel_buddy_stage5_fixes_en_1202`. Rozszerzony przebieg PL 1/1 i EN 1/1 używał osobnych baz `travel_buddy_stage5_final_pl_1202` i `travel_buddy_stage5_final_en_1202`. Każdy wariant rejestrował cztery konta przez formularze, publikował wyprawę z edytora i otwierał osobną sesję gościa. Wariant EN używał szerokości 390 px. Fizyczny telefon i subiektywna ocena UX pozostają próbami autora.

**Regresje i dostępność środowiska.** Typecheck i build frontendu przeszły. Po wydzieleniu listy uczestników i zastąpieniu natywnych potwierdzeń scenariusze cyklu wyprawy w Chromium przeszły w PL i EN (po 1/1). Pierwsza próba usunięcia kont przekroczyła 45 s. Druga doszła do usuwania zależnych zgłoszeń i przekroczyła czas oczekiwania na zadanie retencyjne. Na nowej bazie z testowym interwałem workera 5 s cały scenariusz usunięcia uczestnika i organizatora przeszedł (1/1). Po wznowieniu środowiska potwierdzono HTTP 200 na `/register` i `/api/v1/trips` pod adresem odbioru.

**Końcowa próba galerii.** Na osobnych bazach `travel_buddy_stage5_gallery_pl_1202` i `travel_buddy_stage5_gallery_en_1202` Chromium zaliczył po 1/1. Uczestnicy zobaczyli zdekodowane zdjęcie propozycji przed głosowaniem, a gość dostał 401 pod jego prywatnym adresem. Po ostatnim restarcie sprawdzono ponownie rejestrację i API wypraw (HTTP 200). Pierwsza kompilacja dodatkowego testu JUnit wymagała doprecyzowania typu liczbowego asercji. Końcowy zestaw 64/64 obejmuje tę próbę.

### Kolejność prób autora

1. **5R-A · Przygotowanie (1–5, 13).** Zachowaj bieżący profil Chrome dla A. Kliknij ikonę profilu Chrome obok paska adresu i dodaj osobne profile dla B, C i D. Każdy może działać bez konta Google. Otwórz jedno okno incognito dla gościa. Po zalogowaniu B odśwież „Konto” w oknie A i sprawdź, czy nadal widzisz pseudonim A. Zaloguj się istniejącymi kontami z 5-00 (`odbior5-a@example.test` do `odbior5-d@example.test`, hasło z 5-00). Jeżeli konta jeszcze nie powstały, utwórz je przez „Rejestracja” i zastosuj dane z 5-00, tym razem zapisując profil i osobny e-mail kontaktowy każdej osoby. A w „Moje wyprawy” tworzy **„Sudety 5R”** i **„Beskidy 5R”**. W obu wpisz „Spacer doliną”, „Szukam towarzystwa”, PL, Polska/Karpacz, trekking, dokładny termin 10–12 VII 2027, budżet 100–300 PLN. Limity odpowiednio 3 i 2. Opublikuj i zachowaj adresy. A na własnej stronie ma widzieć 1/3 i brak formularza także podczas odświeżania. G wybiera „Pokaż uczestników”, ogląda osobną stronę z A jako pierwszą oznaczoną osobą, otwiera profil i wraca przez „Publiczne szczegóły”. Sprawdź również EN i szerokość 390 px.
2. **5R-B · Nowa próba (3, 10, 11, 14).** B na „Sudety 5R” wpisuje „Mam mapę”, czyta zgodę grupową, zaznacza ją i wysyła. Szczegóły pokazują skrót i odsyłacz. Z nawigacji przejdź do „Moje zgłoszenia”, kliknij „Wycofaj zgłoszenie”, naciśnij Escape. Wpis nadal oczekuje. Powtórz i potwierdź w modalu. Wróć do wyprawy i wyślij nową wiadomość „Mam nową mapę”. W historii są dwie próby z różnymi statusami. B wysyła również wiadomość na „Beskidy 5R”. A ma odrzucić ją w dalszej próbie. Na „Sudety 5R” zgłaszają się również C i D.
3. **5R-C · Rozpatrywanie i ostatnie miejsce (4–7, 11–13).** A wybiera „Moje wyprawy” → „Zgłoszenia do wyprawy” przy Sudetach. W edytorze nie ma panelu decyzji. Na dedykowanej stronie porównaj nagłówek oczekującej prośby B, treść nowej wiadomości, profil kandydata i licznik. Kliknij „Akceptuj”, anuluj i sprawdź status. Potem przyjmij B. Otwórz tę stronę w drugiej karcie A i pozostaw ją bez odświeżania. W pierwszej przyjmij C. Oczekuj 3/3 i wyłączonej akceptacji D. W starszej karcie spróbuj przyjąć D. Powinien pojawić się komunikat o braku miejsc, a licznik i dostępne akcje powinny się odświeżyć. Na publicznej wyprawie etykieta pełnej grupy jest tylko pod tytułem. Odrzuć B na Beskidach. B po powrocie do Beskidów nie może wysłać drugiej prośby. Po decyzji wiadomość znika z podsumowania.
4. **5R-D · Kontakty i starsza zgoda (1, 7, 8).** A otwiera „Prywatna lista uczestników” z panelu. B i C otwierają tę listę z własnych zgłoszeń. Każdy powinien widzieć kontakty A, B i C bezpośrednio przy właściwych kartach. D i G po otwarciu tego samego adresu powinni dostać odmowę. Na osobnej publicznej stronie porównaj karty bez kontaktów. Jeżeli w zachowanych danych pierwotnego odbioru są dwie osoby przyjęte wcześniej na tę samą wyprawę, powtórz tam próbę. Każda wyraża własną zgodę na swojej prywatnej liście. Dopóki obie jej nie wyrażą, kontakt między nimi pozostaje niedostępny. Brak takiej historycznej pary oznacz jako pominięty warunek; nie zmieniaj danych w bazie.
5. **5R-E · Głosowanie i limit (9).** A edytuje Sudety. Spróbuj zmniejszyć limit do 2 przy zajętych 3 miejscach, następnie zwiększ do 4. Pierwszy zapis ma się zatrzymać, drugi zmienia licznik od razu. Zmień tytuł na „Sudety – nowa trasa”, datę końca na 13 VII, Karpacz na Szklarską Porębę, opis, budżet i dodaj zdjęcie. Zapisz propozycję. G nadal widzi stare dane. B i C w „Moje zgłoszenia” porównują wartości. B akceptuje, G nadal widzi stare dane. A próbuje przyjąć D i otrzymuje odmowę podczas głosowania. C odrzuca. Po odświeżeniu nie ma propozycji, publiczna treść pozostaje stara. Powtórz z nowym tytułem i decyzjami pozytywnymi obu osób. Dopiero po drugiej zgodzie G widzi zmianę.
6. **5R-F · Anulowanie, nowa rewizja i rezygnacja (6, 8–10, 14).** A proponuje nowy budżet, B głosuje za. A zmienia proponowany budżet i zapisuje następną wersję. Sama zgoda C nie wystarcza. A klika „Anuluj” przy propozycji. Publiczny budżet pozostaje bez zmian. A składa kolejną propozycję. B rozpoczyna wycofanie zaakceptowanego udziału, czyta ostrzeżenie o utracie dostępu, najpierw anuluje, następnie potwierdza. C odświeża stronę i sprawdza zakończenie głosowania. B po ponownym wejściu na prywatny adres dostaje odmowę i nie może ponownie zgłosić się na Sudety. Na publicznej liście znika karta B. A składa propozycję przy pozostającym C, po czym zamyka wyprawę z potwierdzeniem. Propozycja znika, stara treść obowiązuje, C zachowuje dostęp do grupy.
7. **5R-G · Obsługa klawiaturą (6, 10).** A tworzy dodatkowy szkic z tytułem „Próba modalu”. Wybierz „Opublikuj”, użyj Tab i Escape. Fokus powinien wrócić na przycisk otwierający, a szkic ma pozostać szkicem. Na Beskidach sprawdź anulowanie zamknięcia w PL i EN. Przy cofnięciu publikacji użyj świeżej opublikowanej wyprawy bez historii zgłoszeń. Anulowanie ma pozostawić ją otwartą. Potwierdzenie przenosi ją do szkiców.

Po zakończeniu zgłoś ID, rolę, czynność, rezultat i oczekiwanie albo potwierdź odbiór. Etap 6 pozostaje osobnym zadaniem.

## Uwagi 15–23 — 3 grudnia 2026

**Start.** Kontynuuj w zachowanej bazie ręcznego odbioru `travel_buddy_manual_5_1130`, na dotychczasowych kontach z 5R-A. W tej sesji publiczny frontend odpowiadał pod http://localhost:3000. Przed próbą rozpoznaj swoje dotychczasowe wyprawy. Użyj osobnych profili przeglądarki dla organizatora A i podróżników B, C, D oraz osobnego okna gościa. Jeżeli brakuje któregoś konta, utwórz je przez rejestrację z danymi z 5-00. Konto z e-mailem logowania i osobnym kontaktem ułatwia ocenę prywatności.

1. **5N-A · Zapisuję profil i kontakt (16).** B na „Moje konto” zmienia bio i kontakt. Wpisz niepoprawny WhatsApp, kliknij „Zapisz”. Sprawdź komunikat i zachowanie obu wpisanych wartości. W drugiej karcie sprawdź, że oba poprzednie pola nadal obowiązują. Popraw numer, zapisz, odśwież. Powtórz z pustymi kontaktami, po czym przywróć osobny kontakt do prób grupy. W dwóch kartach otwórz ten sam profil. Zapisz w pierwszej, a następnie spróbuj zapisać zmienione dane w drugiej. Oczekuj komunikatu o konflikcie i zachowania formularza.
2. **5N-B · Znajduję wyprawę w swojej roli (17).** A tworzy nową otwartą wyprawę „Sudety 5N” z limitem 3, używając pól z 5R-A. B, C i D zgłaszają się przed pierwszą decyzją. A widzi oznaczenie „Organizator”, edycję i zarządzanie zgłoszeniami. A przyjmuje B i C, pozostawia D w oczekujących. B i C znajdują kartę z rolą „Uczestnik”, szczegółami, grupą i rezygnacją. D widzi oczekujący wpis w „Moich zgłoszeniach”.
3. **5N-C · Oglądam skład i kontaktuję się z grupą (15, 18).** Gość ze szczegółów wybiera „Pokaż uczestników”. Obejrzyj pełne profile, wyróżnienie A na początku i brak dodatkowego odsyłacza do tego samego profilu. A, B i C otwierają prywatną listę z „Moich wypraw”. Każda karta powinna zawierać zdjęcie lub inicjały, nazwę oraz dozwolone kontakty pod nazwą. Skopiuj adres do sesji D i gościa, oczekuj odmowy. Jeżeli masz starszą grupę bez zgód, sprawdź kontakty między uczestnikami przed i po udzieleniu zgody przez obie osoby.
4. **5N-D · Odrzucam większą grupę (19–23).** A proponuje limit 4 i nowy tytuł. W dzwonku B i C otwierają nowe zdarzenie. Sprawdź datę, nazwę wyprawy, przejście do jej karty, wyróżnioną sekcję i porównanie 3 → 4. B akceptuje. Po odświeżeniu B ma status oczekiwania, C ma przyciski głosowania, A widzi decyzję B. Publicznie nadal obowiązuje poprzedni tytuł i 3/3, a przyjęcie D jest niedostępne. C odrzuca. Po odświeżeniu sprawdź ten sam limit i tytuł, brak formularza zgłoszenia i zdarzenie odrzucenia. D i gość nie otrzymują zdarzeń grupy.
5. **5N-E · Zatwierdzam nowe warunki (19–23).** A ponawia propozycję. B i C znów mogą głosować. Po dwóch zgodach sprawdź nowy tytuł, 3/4, miejsce dla D w panelu i powiadomienie o zatwierdzeniu. A przyjmuje D, który od tej chwili widzi wyprawę w „Moich wyprawach”. D rezygnuje z tej karty i potwierdza. Wyprawa znika z jego aktywnych, a wpis pozostaje w historii. A zmniejsza limit do 3 bez głosowania. Próba zejścia poniżej zajętości ma zatrzymać zapis.
6. **5N-F · Rozpoznaję rewizję i zakończenie głosowania (20–22).** A proponuje zmianę opisu, B akceptuje, A zmienia propozycję. Sprawdź, czy B może zagłosować ponownie. A anuluje. Przy następnej propozycji C rezygnuje z udziału, a B sprawdza zdarzenie unieważnienia. W dzwonku B oznacza jeden wpis, potem wszystkie jako przeczytane. Sprawdź licznik po odświeżeniu i niezależną listę A. W EN przy szerokości 390 px otwórz dzwonek i kartę wyprawy. Oceń czytelność decyzji i możliwość korzystania z telefonu.

**Sprawdzenia techniczne.** Maven 66/66 na PostgreSQL, w tym atomowy zapis i rollback po konflikcie, role, aktualny limit, odmowa przed decyzją, odrzucenie, jednomyślność, ponowienie głosu, cudze powiadomienie, odczyt jednego i wszystkich oraz utrata dostępu do grupy. W pierwszej próbie środowisko wykonawcze zablokowało połączenie z PostgreSQL. Pierwszy pełny przebieg miał 63/64 ze względu na wcześniejszą asercję natychmiastowego zwiększenia limitu. Po jej aktualizacji i dodaniu przypadków regresyjnych pełny zestaw przeszedł.

Typecheck i produkcyjny build Nuxt przeszły. Playwright poprawnie wykrył oba scenariusze językowe i próbę profilu. SSR 4/4 po powtórzeniu (pierwszy odczyt zwrócił 502). Chromium PL 1100 px i EN 390 px sprawdził publiczne karty na działającej instancji, odmowę anonimowego API oraz interakcję z dzwonkiem, odnośnikiem i głosowaniem na odpowiedziach testowych w przeglądarce. W obu wariantach sprawdzono również kompaktową kartę grupy oraz wspólny formularz z jednym przyciskiem, zachowaniem obu wartości po konflikcie i potwierdzeniem zapisu. Prywatne interakcje tej próby nie zapisywały danych w bazie. Pełny scenariusz E2E z zapisem i rejestracją wymaga osobnych działających instancji testowych PL/EN. Na instancji ręcznego odbioru nie wykonano takiego przebiegu.

Zgłoś ID próby, rolę, czynność, rezultat i oczekiwanie albo potwierdź odbiór etapu 5. Etap 6 czeka na decyzję autora.

## Etap 6 — moderacja i zgłaszanie nadużyć

**3 grudnia 2026. Etap 6 oczekuje na ręczny odbiór autora; od 5 grudnia 2026 autor jest w trakcie tego odbioru (próby 6-A–6-G).** Etap 5 wraz z uwagami 1–23 jest odebrany. Ten wpis dotyczy moderacji administracyjnej. Pełny odbiór kasowania i retencji należy do 7A, a blokowanie między podróżnikami i moderacja rozmów do 8C.

### Ocena wymagań i dostęp poszczególnych ról

| Wymaganie | Ocena | Zachowanie i podstawa oceny |
| --- | --- | --- |
| Zgłoszenie wyprawy i profilu | Zaimplementowane | „Zgłoś” na publicznych szczegółach lub profilu. API wymaga dokładnie jednego celu, wewnętrznej ścieżki pasującej do UUID i dostępnego zasobu. Odrzuca szkic, ukrytą wyprawę, wyprawę nieaktywnego autora, brak profilu i nieaktywny cel. OPEN i CLOSED mogą być zgłaszane. Kod, Maven i E2E. |
| Gość i użytkownik z sesją | Zaimplementowane | Gość podaje nazwę 1–120 znaków i poprawny e-mail do 254 znaków. To zgłoszenie bez konta, z danymi do odpowiedzi. Przy aktywnej sesji formularz pomija te pola, a serwer ustala zgłaszającego z sesji. Maven i E2E. |
| Kategorie, opis, potwierdzenie, błędy | Zaimplementowane | SPAM, HARASSMENT, FRAUD, UNSAFE, OTHER. Opis po przycięciu 1–4000 znaków, oświadczenie dobrej wiary i weryfikacja. Serwer odrzuca m.in. tekst zawierający znaki ostrokątne. Po błędzie opis pozostaje w formularzu, weryfikację trzeba powtórzyć. Po sukcesie formularz ustępuje komunikatowi przyjęcia. UI nie podaje numeru sprawy. |
| Wielokrotne zgłoszenie celu | Zaimplementowane | Każdy poprawny raport tworzy osobny zapis i może mieć odrębną decyzję. Ponowne użycie tokenu odpada. Brak scalania według zgłaszającego i celu. Maven. |
| Antyspam i Turnstile | Zaimplementowane | Limit 5 prób/h/IP, także po zalogowaniu i przy błędnej treści. Lokalne wydanie tokenu ma osobny limit 20/h/IP. Token jednorazowy ważny 5 minut. W dev/test działa jawny symulator. Adapter rzeczywisty wymaga secret/site key, sprawdza Siteverify, hostname i action=report. Brak sprawdzenia zewnętrznego Cloudflare. Kod, Maven i lokalny E2E. |
| Prywatność zgłaszającego | Zaimplementowane | Publiczne DTO i HTML nie publikują raportu. Moderator otrzymuje treść zgłoszenia i dane celu; DTO panelu pomija identyfikator zgłaszającego, jego e-mail, nazwę anonimową i prywatne kanały kontaktu. Opis jest tekstem użytkownika, formularz prosi o pominięcie cudzych kontaktów. Brak publicznego śledzenia raportu. Maven, E2E i kontrola DTO. |
| Dostęp ADMIN i szczegóły | Zaimplementowane | Aktywna sesja i ADMIN sprawdzane na serwerze. Gość otrzymuje 401, USER 403; sam adres strony może wyświetlić nagłówek i odmowę. Karty sortowane od najstarszej, filtry OPEN/RESOLVED/DISMISSED. Karta pokazuje kategorię, opis, bieżącą nazwę i treść celu, stan widoczności/konta oraz zapisany powód decyzji. Treść celu jest odczytywana na bieżąco. |
| Decyzja o celu i decyzja o raporcie | Zaimplementowane | Ukrycie/przywrócenie lub blokada/odblokowanie oraz „Rozstrzygnij”/„Oddal” to osobne zapisy. Każdy wymaga powodu 1–4000 znaków po przycięciu. Rozstrzygnięcie blokuje wiersz raportu; ponowna próba kończy się 409 REPORT_STATE. Przyciski działań na celu pozostają także przy zamkniętym raporcie. Powtórzenie tej samej akcji na celu może dopisać kolejny audyt i mail. |
| Audyt w bazie | Zaimplementowane | W transakcji powstaje wpis z moderatorem, czasem, akcją, celem i powodem. Powiązanie z raportem zapisuje się przy RESOLVED/DISMISSED. Akcja na celu ma osobny wpis bez ID raportu. Usunięcie danych może zminimalizować starszy wpis. Maven i kod. |
| Historia działań w panelu | Niezaimplementowane | Filtry i końcowy powód umożliwiają przegląd zakończonych raportów. Brakuje osi działań z autorem i czasem oraz endpointu odczytu moderation_actions. |
| Raport po usunięciu celu | Częściowo zaimplementowane | Nullable FK pozwalają wyświetlić i zakończyć zachowany raport. Test fizycznie usunął fikcyjne konto i rozstrzygnął sprawę. Przy minimalizacji ścieżka i treść przyjmują [removed]. Po usunięciu samej wyprawy przez FK może pozostać stary URL. Panel nie ma stanu „cel usunięty”, renderuje odsyłacz i dobiera przyciski konta, gdy brakuje ID wyprawy, także gdy oba ID są puste. Rozstrzygnięcie nadal działa, działanie na brakującym celu nie ma prawidłowego adresata. |
| Widoczność OPEN i CLOSED | Zaimplementowane | Ukrycie usuwa publiczny dostęp do szczegółów, uczestników, galerii i wpisu w sitemap. Lista i filtry pokazują tylko widoczne OPEN; CLOSED nie występuje w wynikach już przed ukryciem. Po przywróceniu CLOSED pozostaje zamknięta i dostępna przez link. Aktywny organizator zachowuje własną kartę, edytor oraz dostęp właściciela do plików galerii. |
| Grupa, kontakty i zgłoszenia przy ukryciu | Zaimplementowane | Wyprawa znika z „Moich wypraw” uczestnika. Prywatna lista i kontakty są niedostępne również dla organizatora. Rekordy zgłoszeń i zgody pozostają; kandydat nadal widzi historię, a nowe zgłoszenie/przyjęcie wymaga widocznej otwartej wyprawy. Po przywróceniu wraca poprzednia grupa. Widok zarządzania organizatora potrzebuje publicznego licznika i przy ukryciu może pokazać komunikat o braku wyprawy. |
| Propozycje i dzwonek przy ukryciu | Częściowo zaimplementowane | Uczestnik traci dostęp do propozycji. Wpis pozostaje, obie akcje widoczności zwiększają wersję wyprawy. Po przywróceniu nadal widać starą rewizję, której głosowanie, w tym anulowanie przez zwykły endpoint decyzji, podlega konfliktowi wersji. Aktywna propozycja blokuje przyjęcie nowej osoby. Dzwonek nadal zwraca wcześniej uprawnionemu odbiorcy tytuł i odnośnik do karty, której nie ma w „Moich wyprawach”. |
| Blokada organizatora | Zaimplementowane | ADMIN blokuje konto z powodem, sesje są usuwane, nowe logowanie hasłem i powiązanym Google wymaga ACTIVE. Profil, jego zdjęcie, publiczne wyprawy organizatora, karty grup jego uczestników i prywatne kontakty tracą dostęp. Blokada nie kasuje wypraw ani zgłoszeń. Trigger kończy istniejące propozycje tego organizatora. Odblokowanie przywraca widoczność uprzednio widocznych danych, dostęp konta wymaga nowego logowania. Google sprawdzany lokalnymi testami OIDC. |
| Blokada uczestnika | Częściowo zaimplementowane | Profil, awatar i osoba znikają z list publicznej i prywatnej; dostęp do jego kontaktów wygasa. Pozostali aktywni członkowie nadal mają dostęp zgodnie ze zgodami. Sesje zablokowanego tracą też dostęp do jego zgłoszeń i dzwonka. ACCEPTED pozostaje w bazie i w liczniku miejsc. Dotychczasowa propozycja zostaje unieważniona; nowa obejmuje również zablokowanego głosującego, więc za jego blokady nie osiągnie jednomyślności. Po odblokowaniu profil, członkostwo i wcześniejsze kontakty wracają, dawne sesje pozostają nieważne. |
| Ochrona ADMIN | Częściowo zaimplementowane | Próba blokady własnego konta kończy się 409 SELF_MODERATION. W typowej konfiguracji z jednym ADMIN zabezpiecza to ostatnie konto w panelu. Brakuje oddzielnej, transakcyjnej reguły pilnującej liczby aktywnych administratorów przy działaniach różnych moderatorów. Projekt dokumentuje zakaz samomoderacji. |
| Komunikaty, poczta, PL/EN i urządzenia mobilne | Częściowo zaimplementowane | Formularz i panel mają tłumaczenia, komunikaty inline role=status/alert i blokadę wysyłki podczas zapisu. Panel podejmuje decyzję od razu; wspólny modal i snackbar nie są użyte na tym ekranie. Po zatwierdzeniu transakcji e-mail trafia do właściciela celu lub zgłaszającego, zależnie od akcji. Brak kolejki ponowień SMTP. Język maila gościa to PL także po formularzu EN, a akcja w treści maila ma techniczną nazwę. Dzwonek obsługuje zdarzenia propozycji. |

**Do decyzji autora.** Czy ukrycie powinno kończyć propozycję, czy pozwalać wznowić ją po przywróceniu? Czy dzwonek i historia zgłoszeń powinny ukrywać tytuł i link do czasowo niedostępnego celu? Czy blokada uczestnika powinna rezerwować jego miejsce, kto ma głosować w czasie blokady i jaki ma być skutek odblokowania? Czy system ma chronić ostatniego aktywnego ADMIN także przy blokadzie przez innego administratora? Czy moderator potrzebuje historii w panelu, jednoznacznego oznaczenia usuniętego celu i potwierdzenia działań na koncie? Zapisane przypadki pozostają do decyzji i osobnego zlecenia.

### Środowisko, próby techniczne i wyniki

3 XII 2026, macOS, Java 21, Quarkus, PostgreSQL 17.6, Nuxt i Chromium. Nowe bazy na istniejącym lokalnym PostgreSQL; dotychczasowe środowisko i wolumeny zachowane. Odbiór autora: **http://localhost:3166**, backend 28660, baza **travel_buddy_6_manual_1203** z migracjami i demo. Konto ADMIN założono przez formularz, nadano rolę pojedynczemu UUID i potwierdzono widoczność filtra w panelu. SSR na tej instancji 4/4 (PL/EN). Pusta kolejka jest prawidłowym punktem startowym.

- **6-A–6-G, backend.** Cały Maven na osobnej bazie travel_buddy_6_backend_1203. Istniejące testy obejmują m.in. walidacje i limit raportów, ADMIN, zapis audytu, MockMailbox, sesje, lokalne OIDC, zdjęcia, uprawnienia grup, głosowania i powiadomienia. Dodatkowe próby ModerationGroupTest obejmują ukrycie/przywrócenie, blokadę B, role, widoczność grupy, licznik, nowe głosowanie oraz zminimalizowany raport. Pierwsza próba dodatkowego testu użyła odczytu z kontekstu persystencji po poprzednim żądaniu; po rozdzieleniu odczytów na transakcje test przeszedł. Przy przywróceniu zaobserwowano wersję bazową propozycji 3, aktualną wersję wyprawy 5 i odmowę głosu.
- **6-B–6-D, E2E moderacji 1/1.** Osobna baza travel_buddy_6_e2e_1203. Chromium wykonał zgłoszenie z konta, ukrycie CLOSED, rozstrzygnięcie, odczyt filtrowanej listy, sitemap i publiczne 404. Dla gościa w EN wymusił odmowę tokenu, zachował opis i ponowił zgłoszenie profilu. Otworzył panel EN przy 390 px. Test przygotował konta, wyprawę i jej publikację przez API. Tymczasową rolę ADMIN E2E odebrał na końcu.
- **6-A, 6-D–6-F, regresja grupy.** Osobne rzeczywiste scenariusze Chromium PL (1100 px) i EN (390 px) zaczynają od rejestracji czterech kont przez formularze, edycji profilu i kontaktów, utworzenia i publikacji wyprawy przez UI. Pokrycie obejmuje zarządzanie zgłoszeniami, modal z anulowaniem, komunikaty, widok obu ról, prywatne kontakty, dzwonek, zdjęcie prywatnej propozycji, decyzje i utratę dostępu po rezygnacji. Pierwsze przebiegi złapały HTTP 200 przy odczycie grupy przed zakończeniem POST wycofania: test czekał na napis „Wycofane” obecny już przy poprzednim zgłoszeniu. Po oczekiwaniu na odpowiedź konkretnego zapisu oba powtórzenia przeszły (PL 1/1, EN 1/1) na nowych bazach travel_buddy_6_group_pl_1203b i travel_buddy_6_group_en_1203b.
- **Frontend.** Typecheck i build przeszły. Ocena ergonomii, czytelności maili, wygody na fizycznym telefonie i subiektywna ocena skutków moderacji należą do prób autora. Prawdziwy dostawca Google, zewnętrzny Turnstile i awaria SMTP pozostają poza wykonanymi próbami. Przypadek osieroconego celu sprawdzono w serwisie i kodzie panelu; nie wykonano całego cyklu usuwania przez UI w ramach etapu 6.

### Ręczny odbiór autora

**Środowisko odbioru etapu 6 — przygotowane 8 XII 2026 (zastępuje korektę z 6 XII).** Stan z 6 XII nie odpowiadał bazie: w `travel_buddy` (migracja V21) nie było kont `odbior6-*`, a baza `travel_buddy_6_manual_1203` nie istniała. Odbiór działa teraz na nowej bazie **travel_buddy_6_manual_1208** (migracje V1–V25 i dane demo). Bazy `travel_buddy` nie ruszano.

- Frontend (zbudowany Nuxt): **http://localhost:3166** (EN: /en). Backend: 8096 (quarkus:dev). Mailpit: http://localhost:8025. Zdjęcia: `backend/.travel-buddy-photos-6`. Google wyłączony, limit rejestracji 40/h, Turnstile przez lokalny symulator, weryfikacja e-maila w dev wyłączona.
- Konta (wspólne fikcyjne hasło podane autorowi poza repozytorium): **M** odbior6-admin@example.test (ADMIN, profil „Moderator6”), **A** odbior6-a (Ada6, ze zdjęciem), **B** odbior6-b (Bartek6, ze zdjęciem), **C** odbior6-c (Celina6). Kontakty: `odbior6-x-kontakt@example.test`.
- Wyprawy A: **Sudety 6 OPEN** http://localhost:3166/trips/44bdb452-57ea-4ab6-8fe5-43af92abea8e (2/3, jedno zdjęcie, B przyjęty, C oczekuje, propozycja „Sudety po zmianie” bez głosu B) i **Beskidy 6 CLOSED** http://localhost:3166/trips/9d87e2ef-f4c5-43f6-9e89-76542dbab193 (bez zdjęcia: zamkniętej wyprawy nie można edytować). Lista uczestników: http://localhost:3166/participants/44bdb452-57ea-4ab6-8fe5-43af92abea8e, prywatna grupa: http://localhost:3166/group/44bdb452-57ea-4ab6-8fe5-43af92abea8e.
- Profile publiczne: A http://localhost:3166/profiles/6f9d2a2e-13db-4d4c-89ec-0113d93c187c, B http://localhost:3166/profiles/f00fc8d9-1c8a-4ba9-9ff2-0860a4a99001, M http://localhost:3166/profiles/7dcbdb03-a28d-40b3-8e13-47eccf8bf209 (do 6-H).
- Przygotowanie: `scripts/seed-stage6.mjs proposal` (`SEED_BASE_URL=http://localhost:3166 SEED_DB=travel_buddy_6_manual_1208`) zadziałał bez zmian; rolę ADMIN nadał UPDATE dla jednego UUID. Zdjęcia profili A/B, profil M i zdjęcie Sudetów dodano jednorazowym skryptem przez API (poza repozytorium). Zdjęcie Sudetów weszło przez propozycję zatwierdzoną przez B, potem odtworzono propozycję „Sudety po zmianie”. W historii głosów jest więc jedno wcześniejsze zatwierdzenie B.
- Sprawdzenie stanu: SQL (4 konta, 1 ADMIN, Sudety OPEN/VISIBLE, Beskidy CLOSED/VISIBLE, B ACCEPTED, C PENDING, 0 raportów, 0 akcji moderacji), `check-ssr.mjs` na 3166: 4/4, publiczne API wypraw i profili 200.
- **Start od 6-B.** Kroki 6-A są wykonane. Limit 5 zgłoszeń/h/IP jest wspólny dla wszystkich okien. 6-B, 6-B.4 i 6-H to łącznie ok. 7 zgłoszeń. Przy 429 restart backendu zeruje liczniki; dane zostają.

**Skrót przygotowania stanu (opcjonalny, 6 XII 2026).** Skrypt `scripts/seed-stage6.mjs` odtwarza przez API stan wyjściowy 6-A na działającej instancji: `SEED_PASSWORD='<własne hasło ≥12 znaków>' SEED_DB=<baza odbioru> node scripts/seed-stage6.mjs <accounts|trips|group|proposal>`. Poziomy są skumulowane (konta; + dwie wyprawy; + zgłoszenia B i C i przyjęcie B; + propozycja tytułu). Skrypt używa tylko kont odbior6-*@example.test, niczego nie kasuje i ponownie wykorzystuje istniejące konta i wyprawy. Nie tworzy zgłoszeń nadużyć (6-B). Pierwsze użycie: 8 XII 2026, opis wyżej. Przy użyciu skryptu pomiń odpowiadające kroki 6-A i zacznij od 6-B.

**6-A · Zaczynam od niezależnych kont i dwóch wypraw.** Początek: nowa baza odbioru pod adresem powyżej. Użyj osobnych profili Chrome dla M (ADMIN), A, B i C oraz okna incognito G. Karty w tym samym profilu dzielą sesję. Wszystkie kroki dotyczą fikcyjnych danych.

1. M loguje się jako odbior6-admin@example.test. Dane przygotowanego konta zapisano lokalnie poza repozytorium. Otwórz „Moderacja” i filtr otwartych raportów. Po przerwie wróć przez „Zaloguj się” w odpowiednim profilu przeglądarki.
2. A, B i C wybierają „Rejestracja”. Użyj adresów odbior6-a@example.test, odbior6-b@example.test i odbior6-c@example.test, własnego hasła testowego spełniającego wymagania i akceptacji regulaminu. Na „Moje konto” wpisz odpowiednio pseudonimy Ada6, Bartek6 i Celina6, wiek 30, PL, trekking, opis „Lubię góry” i osobne kontakty ada6-kontakt@example.test itd. A i B dodają zdjęcie testowe. Kliknij wspólne „Zapisz”. Z każdego konta zachowaj adres własnego profilu publicznego. Sprawdź, czy C i G po wejściu na /moderation widzą odmowę dostępu do raportów.
3. A przez „Moje wyprawy” → „Utwórz wyprawę” publikuje „Sudety 6 OPEN” i „Beskidy 6 CLOSED”. W obu: plan „Spacer doliną”, poszukiwani „Towarzysze marszu”, Polska/Karpacz, polski, trekking, termin dokładny 10–12 VII 2027, budżet 100–300 PLN, limit 3, po jednym zdjęciu. Zachowaj publiczne linki. A zamyka Beskidy przez „Zamknij wyprawę” i potwierdza w modalu. Sudety pozostają otwarte.
4. B i C zgłaszają się na Sudety z wiadomościami „Mam mapę” i „Znam szlak”, zaznaczają zgodę grupową. A przyjmuje wyłącznie B. Oczekuj 2/3, B w „Moich wyprawach”, C w „Moich zgłoszeniach”. B zapisuje adres prywatnej grupy, G publicznej listy. A proponuje nowy tytuł „Sudety po zmianie”. B sprawdza dzwonek i pozostawia propozycję bez głosu.

**Przygotowanie innego lokalnego ADMIN, gdy jest potrzebne.** W nowym profilu Chrome zarejestruj oddzielne fikcyjne konto na instancji 3166. W tej samej sesji otwórz /api/v1/me i odczytaj userId. W katalogu projektu otwórz psql poniższym poleceniem. W SQL podstaw dokładne UUID i e-mail tej rejestracji. Spodziewany wynik to jeden wiersz z rolą ADMIN i UPDATE 1. Odśwież nawigację. Publiczna rejestracja nadaje USER.

```sh
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d travel_buddy_6_manual_1203'
```

```sql
UPDATE users SET role='ADMIN'
 WHERE id='TU-UUID-NOWEGO-KONTA' AND email='TU-EMAIL-NOWEGO-KONTA'
 RETURNING id, role;
\q
```

**6-B · Zgłaszam problem z wyprawą i z profilem.** Początek: obie wyprawy mają publiczny link, A i B mają profile. Potrzebni B, G i M. Limit 5 prób w godzinie jest współdzielony przez lokalny proxy. Cztery raporty poniżej plus jeden powtórzony cel mieszczą się w limicie. Nieudana próba wysłana na serwer również zużywa limit; w razie 429 kontynuuj po odnowieniu okna.

1. B na Sudetach wybiera „Zgłoś”. Sprawdź listę pięciu kategorii. Wybierz spam, wpisz „6B Sudety – powtarzająca się reklama”. Najpierw pomiń dobrą wiarę: po lokalnej weryfikacji przeglądarka powinna poprosić o uzupełnienie pola. Zaznacz oświadczenie i kliknij „Wyślij zgłoszenie”. Sprawdź potwierdzenie i brak prośby o podanie danych B.
2. G w EN otwiera zapisany publiczny profil B, wybiera „Report”, podaje Guest6, guest6@example.test, kategorię OTHER i „6B B – profile review”. Sprawdź błędny format e-maila, popraw go, zaznacz dobrą wiarę, „Verify locally”, „Submit report”. Ocena UX: czy jest jasne, po co serwis prosi gościa o kontakt i co oznacza przyjęcie zgłoszenia?
3. B zgłasza z publicznego linku Beskidy z opisem „6B Beskidy – opis trasy”; G zgłasza profil A z opisem „6B A – profil organizatora”. Jeżeli pozostała próba, wyślij drugi raport Sudetów z opisem „6B duplikat”. M powinien dostać osobne karty. Używaj zapisanych raportów do dalszych akcji, także z filtra zakończonych.
4. Warunek szczególny, w osobnym oknie limitu: G otwiera formularz dla widocznych Sudetów. Zanim go wyśle, M ukrywa Sudety w 6-D. G wysyła poprawnie wypełniony formularz. Oczekuj błędu niedostępnego celu i zachowania opisu. Po przywróceniu ponów weryfikację i wyślij. Brak lub nadmiar celów, nieprawidłowy URL, limit, ponowne użycie tokenu i prywatność DTO sprawdza Codex.

**6-C · Rozpatruję sprawę bez ujawniania zgłaszającego.** Początek: raporty z 6-B, M i B. M otwiera kartę Sudetów, rozwija „Cel zgłoszenia” (sekcja danych celu), porównuje tytuł i treść z wyprawą. Upewnij się, że brak prywatnego e-maila B i danych Guest6. Kliknij „Rozstrzygnij” bez powodu: pozostaje otwarta, komunikat wymaga uzasadnienia. W dwóch kartach M otwórz ten sam raport. W pierwszej wpisz „Sprawdzono reklamę – decyzja 6C”, rozstrzygnij. W drugiej spróbuj rozstrzygnąć ponownie. Oczekuj odmowy i pojedynczej decyzji. W filtrze rozstrzygniętych odczytaj powód. Na duplikacie lub raporcie Beskidów wybierz „Oddal” z powodem „Brak podstaw 6C”, potem filtr oddalonych. Sama decyzja o raporcie pozostawia cel widoczny. W Mailpit na http://localhost:8025 szukaj wyłącznie maili własnych fikcyjnych kont z powodem 6C.

**6-D · Ukrywam i przywracam OPEN i CLOSED.** Początek: Sudety 2/3 z B, C oczekuje, otwarta propozycja; Beskidy są CLOSED. Potrzebni M, A, B, C i G.

1. M na karcie raportu Sudetów wpisuje „Ukrycie testowe 6D” i klika „Ukryj wyprawę”. Sprawdź komunikat i wiadomość A w Mailpit. G odświeża wyniki z filtrem Polska i zapisane linki do wyprawy, składu i zdjęcia. Sudety mają zniknąć, publiczne odczyty mają być niedostępne. Odświeżaj stronę; pobrany wcześniej obraz może być w pamięci przeglądarki.
2. A widzi własną kartę. B po odświeżeniu „Moich wypraw” nie widzi Sudetów. B i A otwierają zachowany prywatny adres grupy: brak listy i kontaktów. C nadal widzi oczekujące zgłoszenie. B sprawdza wcześniej otrzymaną pozycję dzwonka i dokąd prowadzi. Zgłoś, jeśli komunikat sugeruje możliwość głosowania mimo braku dostępnej karty.
3. M wpisuje „Przywrócenie 6D” i wybiera „Przywróć wyprawę”. Sprawdź publiczną galerię, 2/3, powrót B oraz kontaktów, zachowanie C. B otwiera wcześniejszą propozycję i próbuje zagłosować. Znany problem: widoczna rewizja jest już nieaktualna. Zapisz rezultat. Do następnej próby A w edytorze zapisuje **inną** propozycję „Nowy wariant po 6D”.
4. M powtarza ukrycie i przywrócenie na raporcie Beskidów. G korzysta z zachowanego adresu. Oczekuj niedostępności podczas ukrycia, a po przywróceniu stanu zamkniętego bez formularza zgłoszenia. Beskidy nie pojawiają się w wyszukiwaniu otwartych wypraw. Sprawdzenie wpisu sitemap po ukryciu wykonał E2E.

**6-E · Blokuję zaakceptowanego uczestnika.** Początek: Sudety widoczne, B zaakceptowany i zalogowany, C oczekuje. M na raporcie profilu B wpisuje „Test blokady uczestnika 6E” i klika „Zablokuj konto”. B odświeża konto, „Moje zgłoszenia”, dzwonek i prywatną grupę; stara sesja traci dostęp, ponowne logowanie hasłem nie udaje się. G otwiera profil i zdjęcie B. A sprawdza publiczny skład i grupę: B oraz jego kontakt znikają, licznik nadal wynosi 2/3. Poprzednia propozycja znika. A zapisuje kolejną z tytułem „Próba podczas blokady B” i sprawdza stan głosów. B nadal figuruje w wymaganym gronie, mimo braku możliwości logowania. M wybiera „Odblokuj konto” z uzasadnieniem. Sesja B wymaga nowego logowania. Następnie B odzyskuje członkostwo, profil, kontakty, historię zgłoszenia i dzwonek; zmiana statusu kończy także propozycję utworzoną podczas blokady. Sprawdź wiadomości skierowane do fikcyjnego B.

**6-F · Blokuję organizatora.** Początek: A i B znów aktywni, A ma OPEN i CLOSED, C oczekuje. A tworzy propozycję „Próba organizatora 6F”. M blokuje A z powodem „Sprawdzenie organizatora 6F”. W oknie A odśwież konto i spróbuj zalogować się ponownie. G sprawdza oba adresy wypraw i profil A. B odświeża „Moje wyprawy”, grupę, dzwonek i zachowaną kartę propozycji. Wyprawy A nie są publiczne, grupa i kontakty są niedostępne, aktywna propozycja zostaje unieważniona. M odblokowuje A z uzasadnieniem. A loguje się od nowa, widzi swoje dane; G znów widzi OPEN i publiczny link do CLOSED, B wraca do grupy, C zachowuje stan zgłoszenia. Rzeczywiste logowanie Google wymaga odrębnej instancji z OIDC i powiązanego testowego konta; na instancji 3166 Google jest wyłączone.

**6-G · Odczytuję decyzję w EN i na małym ekranie.** Początek: M ma zakończony raport z 6-C. Ustaw EN oraz szerokość 390 px. Otwórz /en/moderation, przełącz każdy filtr, rozwiń szczegóły i porównaj odnośnik do celu z przyciskami akcji. Sprawdź długi powód, obsługę klawiaturą, widoczność komunikatu po pustym uzasadnieniu i czy skutek jednego kliknięcia jest jasny. Dla kontrastu w aplikacji A może otworzyć i anulować modal zamknięcia OPEN bez zapisywania decyzji. W istniejącym panelu moderacji komunikaty są inline i nie ma modalu potwierdzenia. Jeżeli w przyszłości pojawi się raport usuniętego celu, sprawdź czytelność pustego nagłówka i sens odnośnika. Przypadek techniczny przygotowano na fikcyjnym celu w teście; ręczna próba nie wymaga usuwania kont ani wypraw.

**6-H · Sprawdzam dostęp do panelu i blokadę własnego konta (uzupełnienie 5 XII 2026).** Początek: konta M (ADMIN), B (zwykły użytkownik) i okno gościa G na instancji 3166. Próba nie wymaga nowych danych.

1. G otwiera /moderation (oraz /en/moderation). Oczekuj braku listy zgłoszeń i komunikatu o konieczności logowania. Dane raportów nie mogą się pojawić.
2. B otwiera /moderation. Oczekuj odmowy dostępu bez listy zgłoszeń. Sam nagłówek strony może być widoczny. Zgłoś, jeśli B widzi treść jakiegokolwiek raportu albo przyciski decyzji.
3. M otwiera raport, którego celem jest profil M (zgłoś go w innym oknie jako G), wpisuje powód „Próba blokady własnej 6H” i klika „Zablokuj konto”. Oczekuj komunikatu o odmowie (serwer: 409 SELF_MODERATION), a sesja M i jego rola nie zmieniają się. Odśwież panel i potwierdź, że M nadal ma dostęp.
4. Ocena reguły: przy jednym koncie ADMIN to zabezpieczenie chroni ostatniego administratora. Nie istnieje oddzielna kontrola liczby aktywnych administratorów przy blokadzie przez innego ADMIN. Zapisz, czy chcesz taką regułę (patrz „Do decyzji autora”).

**Miejsce zatrzymania.** Podaj ID próby, rolę, czynność, rezultat i oczekiwanie albo potwierdź odbiór etapu 6. Etap 7A czeka na decyzję autora.

### Uwagi autora 1–12 z odbioru etapu 6 — 8 XII 2026

**Przebieg odbioru przerwano po 6-D.0** (próby 6-B i 6-C wykonane, baza travel_buddy_6_manual_1208). Autor zgłosił 12 uwag. Wdrożono 2–9, 11 i 12. Dla 1 (zgłaszanie z kontekstu) i 10 (zamrożenie wyprawy zablokowanego organizatora) zapisano decyzje w [DECISIONS.md](DECISIONS.md#8-grudnia-2026--uwagi-112-z-odbioru-etapu-6), bez wdrożenia.

| Uwaga | Stan | Co się zmieniło |
| --- | --- | --- |
| 1 Zgłoszenie osoby bez profilu pod ręką | Decyzja | Wariant „z kontekstu”, wdrożenie osobno |
| 2 Widoczny błąd uzasadnienia | Wdrożone | Pole w oknie potwierdzenia z czerwoną ramką, `aria-invalid` i komunikatem obok pola |
| 3 Filtr „Ukryte” | Wdrożone | Filtr bieżącego stanu celu, oddzielony od statusu zgłoszenia |
| 4 Przyciski zależne od stanu | Wdrożone | Wyszarzone z podpowiedzią; backend 409 `TARGET_STATE` bez audytu |
| 5 Komunikaty wyniku | Wdrożone | Zielony komunikat z faktycznym skutkiem, czerwony dla błędu, przyklejony u góry |
| 6 Zakładki Wyprawy/Użytkownicy | Wdrożone | Zakładka i filtry w URL, zachowane po odświeżeniu |
| 7 Kto zgłosił | Wdrożone | Konto z linkiem, gość z imieniem i e-mailem albo „Anonimowy — brak danych”; tylko API admina |
| 8 Filtry kont | Wdrożone | Wszystkie/Aktywni/Zablokowani, łączone ze statusem zgłoszenia |
| 9 Blokada uczestnika | Wdrożone | Udział kończy się statusem REMOVED: miejsce wolne, bez głosu i kontaktów, propozycja unieważniona; bez przywrócenia po odblokowaniu |
| 10 Blokada organizatora | Decyzja | Zamrożenie i zamknięcie po terminie, wdrożenie osobno |
| 11 Potwierdzenie działań | Wdrożone | Wspólny `ConfirmDialog` z celem, skutkami i uzasadnieniem |
| 12 Zgłoszenie moderatora | Wdrożone | Etykieta „Moderator serwisu”, brak „Zgłoś”, backend 403 `REPORT_TARGET_FORBIDDEN` |

**Sprawdzenia (8 XII 2026).**
- Backend, pełny zestaw: **94/94**, w nim nowy `ModerationRemarksTest` 6/6 (stany celu, zgłoszenie admina, zgłaszający i filtry z `no-store`, blokada uczestnika, dwa wyścigi na PostgreSQL). Wyścigi powtórzone 5 razy bez błędu. Pierwszy przebieg wykrył deadlock blokady z głosowaniem; poprawiono kolejność blokad (opis w DECISIONS.md).
- Zaktualizowano testy, które opisywały stare zachowanie: `ModerationGroupTest` (miejsce zwolnione, brak przywrócenia), `ModerationTest` (admin widzi e-mail gościa), `ProfileResourceTest` i `profiles.spec.ts` (lista pól publicznego profilu; `profiles.spec.ts` nie uwzględniał już wcześniej pól z 8A i 8B).
- `npm run typecheck` i `npm run build` bez błędów. Słowniki PL/EN 509/509.
- E2E na zbudowanym Nuxt (backend 8102, frontend 3172, stare bazy E2E z 7B, V26 nałożona na istniejące dane): `moderation.spec.ts` 1/1 (okno, pusty powód, przyciski, komunikat, URL filtrów, zgłaszający, profil moderatora), `applications.spec.ts` PL 1/1 i EN 1/1, `profiles.spec.ts` 1/1. Pierwszy przebieg EN na tej samej bazie co PL **nie przeszedł**, bo test rejestruje stałe adresy już utworzone przez PL (wymóg świeżej bazy z README). Na innej bazie przeszedł.
- Nie sprawdzono ręcznie: ergonomii okna i komunikatów na fizycznym telefonie, czytelności maili.

**Ponowny odbiór (korekta 11 XII 2026).** Przebieg z 8 XII objął 6-B–6-H (73/73 kroków OK, zapis w ściągaczu poza repozytorium), więc ponowny odbiór dotyczy tylko uwag 2–9, 11, 12 i decyzji 1 i 10. Nowa baza nie jest potrzebna: odbiór działa dalej na **travel_buddy_6_manual_1208**, bo kroki opierają się na zgłoszeniach i stanie wypraw z pierwszego przebiegu. V26 zmienia tylko ograniczenia CHECK w `applications` i nakłada się przy starcie backendu z nowym kodem; frontend 3166 trzeba przebudować. Ściągacz: `../odbior-narzedzia/tester6/index.html` (serwer `node server.mjs`, http://localhost:3199), kroki P-0–KONIEC, uwagi zapisywane do `uwagi-6-poprawki.md` obok. Zgłoszenia w krokach U12.2 i U9.10 liczą się do limitu 5/h/IP.

**Wynik ponownego odbioru (11 XII 2026).** Ściągacz: 47/47 kroków OK, 0 problemów. Decyzje do uwag 1 i 10 zaakceptowane. Jedna notatka przy U12.2: błąd odrzuconego zgłoszenia był zwykłym napisem nad formularzem i łatwo go przeoczyć po kliknięciu „Wyślij”. Poprawka w `ReportForm.vue`: błąd formularza zgłoszenia ma ten sam czerwony, przyklejony komunikat co panel moderacji (✕, przycisk zamknięcia, `role="alert"`). Po błędzie strona przewija się do komunikatu i ustawia na nim fokus, a opis zostaje w polu. Zamiast okna modalnego wybrano komunikat, żeby był spójny z uwagą 5 i nie zasłaniał formularza do poprawy. Sprawdzenia: `npm run typecheck` i `npm run build` bez błędów. Próba w headless Chromium na instancji 3166 (PL i EN, scenariusz U12.2): komunikat widoczny w oknie, ma fokus, opis zachowany, przycisk × go zamyka. Testów E2E nie uruchamiano ponownie (wymagają świeżej bazy). Pozostaje szybkie potwierdzenie autora: http://localhost:3166/report?user=7dcbdb03-a28d-40b3-8e13-47eccf8bf209.

---

## Etap 7A — usuwanie konta i retencja (6 XII 2026)

### Ponowny odbiór po poprawkach etapu 6 (11–12 XII 2026)

**Etap 7A oczekuje na ręczny odbiór autora według nowego ściągacza.** Etap 6 autor odebrał 11 XII (poprawka U12.2 bez ponownego sprawdzenia, na życzenie autora). Od wyników z 6 XII zmieniły się: blokada konta kończy udział statusem REMOVED (V26), panel moderacji pokazuje zgłaszającego i filtruje po stanie celu, ekran konta ma nowe sekcje ze szkiców 8A1/8A2/8B (potwierdzenie e-maila, telefon, „Jak podróżuję”), a zgłoszenie na wyprawę wymaga potwierdzonego e-maila poza trybem dev. Dlatego powtórzono testy 7A i dodano próbę punktów styku z etapem 6.

**Analiza statyczna.** `AccountDeletion` od 6 XII bez zmian. `request()` zmienia status konta (trigger V21) i kończy ACCEPTED/PENDING jako WITHDRAWN (trigger V20: propozycja w toku traci ważność, organizator dostaje powiadomienie). Zgłoszenia REMOVED zostają do fizycznego kasowania, które usuwa wszystkie zgłoszenia osoby. Nowe tabele 8A2 (`phone_verifications`) i 8A1 (tokeny w `auth_tokens`) mają `ON DELETE CASCADE`. Zminimalizowany raport w panelu: nagłówek „Cel usunięty”, opis „[removed]”, „Zgłaszający: Anonimowy — brak danych”, widoczny tylko przy stanie celu „Wszystkie”.

**Wyniki (macOS, Docker Postgres 17.6, nowe bazy `travel_buddy_7a_*_1211`):**
- Backend, pełny zestaw na `travel_buddy_7a_backend_1211`: **94/94**, BUILD SUCCESS (3:37 min), w tym AccountDeletionTest 6/6.
- `npm run typecheck` i `npm run build`: bez błędów (11 XII, po poprawce U12.2; od tego czasu kod frontendu bez zmian).
- E2E `deletion.spec.ts` na `travel_buddy_7a_e2e_del_1211` (backend 8103, worker 5 s, frontend 3173): PL **1/1**, EN **1/1**.
- Próba API 7A × etap 6 na tej samej instancji, osobne konta: **23/23**. Zakres: usunięcie uczestnika w trakcie głosowania (propozycja znika, organizator dostaje „invalidated”, publiczny tytuł bez zmian); minimalizacja dwóch raportów (zgłaszający NONE, opis „[removed]”, brak celu i e-maila B w odpowiedzi admina, brak raportu przy `target=VISIBLE`); blokada → REMOVED → odblokowanie → nowe PENDING → usunięcie (obie pozycje i audyt zminimalizowane); usunięcie organizatorki (wyprawy 404 od razu, po workerze 0 wierszy, C aktywna, `deletion_jobs` puste). W logu backendu 0 linii ERROR.
- E2E `deletion-relations.spec.ts` (A/B/C, PL) na świeżej `travel_buddy_7a_e2e_rel_1211`: **1/1**. `VERIFY-7A.sql` (kopia ze `search_path` public, bo plik ma na stałe `stage7a_trial`): 0 we wszystkich 10 licznikach, `active_c_should_be_one` = 1.
- Nie uruchamiano ponownie: `applications.spec.ts` (PL/EN przeszły 8 XII po poprawkach etapu 6), `moderation.spec.ts`. Nadal niesprawdzone: prawdziwy Google, fizyczny telefon, zabicie procesu w trakcie kasowania, pliki zdjęć po usunięciu, retencja ręcznie, skan logów pod kątem danych osobowych.

**Środowisko ręcznego odbioru (przygotowane 12 XII, wyłączone).** Baza **travel_buddy_7a_manual_1211** (V1–V26, dane demo i seed). Adres **http://localhost:3167** (EN: /en), backend 8097 z workerem co 5 s, Mailpit http://localhost:8025, zdjęcia `backend/.travel-buddy-photos-7a-1211`, Google wyłączony, limit rejestracji 40/h. Seed: `SEED_PASSWORD='…' SEED_DB=travel_buddy_7a_manual_1211 SEED_BASE_URL=http://localhost:3167 node scripts/seed-stage7a.mjs` (wynik: 5 kont `odbior7a-*@example.test`, M z rolą ADMIN, Tatry OPEN limit 2 z przyjętym B i propozycją „Tatry po zmianie”, Pieniny OPEN limit 4, „7A English trip” konta E, 2 otwarte raporty: B → Pieniny i C → profil B). Odczyt w Chromium potwierdził widoki kroków 01.x. Hasło testowe jest tylko w ściągaczu poza repozytorium. Start (z katalogu projektu):

```sh
docker compose up -d postgres mailpit
./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8097 -Dauth.frontend-url=http://localhost:3167 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dprivacy.cleanup-interval=5s -Dphotos.directory=$PWD/backend/.travel-buddy-photos-7a-1211 -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_7a_manual_1211
# drugi terminal, z katalogu projektu
(cd frontend && PORT=3167 NUXT_BACKEND_URL=http://127.0.0.1:8097 NUXT_PUBLIC_SITE_URL=http://localhost:3167 node .output/server/index.mjs)
# trzeci terminal, z katalogu projektu; ściągacz http://localhost:3198
(cd ../odbior-narzedzia/tester7a && node server.mjs)
```

**Instrukcja dla autora: ściągacz** `odbior-narzedzia/tester7a/index.html` (31 kroków, uwagi do `uwagi-7a.md`). Konta i role: M (Moderator7A, ADMIN), A (Anna7A, organizatorka), B (Bartek7A, uczestnik), B2 (to samo konto B w Safari jako naprawdę osobna sesja), C (Celina7A), E (Bart7A, interfejs EN), G (incognito). Kolejność: P-0–P-G przygotowanie; 7A-01 stan wyjściowy (pełna wyprawa, grupa, propozycja, raporty); 7A-02 błędne hasło; 7A-03 usunięcie B (druga sesja, 404 profilu, wolne miejsce, propozycja traci ważność, raporty zminimalizowane, C zajmuje miejsce); 7A-04 usunięcie A (wyprawy i zgłoszenie C znikają); 7A-05 EN przy 390 px na koncie E; ocena UX i decyzja o ostatnim ADMIN. Usuwanie jest nieodwracalne: powtórzenie wymaga nowej bazy i ponownego seeda.

**Luki z 12 XII i ich poprawki (13 XII 2026, przed ręcznym odbiorem, na prośbę autora):**
1. *Brak komunikatu po usunięciu, ogólny błąd hasła daleko od przycisku.* Po udanym usunięciu użytkownik trafia na nową stronę `/account-deleted` („Konto zostało usunięte” / „Your account has been deleted”). Błąd pokazuje się w czerwonej ramce tuż nad przyciskiem „Usuń konto”, z fokusem i konkretną przyczyną: złe hasło, limit prób, wygasłe potwierdzenie, inna tożsamość Google, ostatni moderator.
2. *Usunięcie zgłaszającego kasowało także cel raportu.* Jeśli osoba tylko zgłosiła cel, z raportu znikają jej dane, opis i uzasadnienie decyzji, a powiązanie z istniejącym celem zostaje. Audyt tego raportu traci tekst uzasadnienia, ale zachowuje cel. Raporty o samej osobie lub jej wyprawach są nadal minimalizowane w całości. Dodatkowo nierozpatrzony raport nie dostaje już sztucznego uzasadnienia „[removed]”.
3. *„[removed]” w interfejsie.* Panel pokazuje „Treść usunięta wraz z kontem” / „Content removed with the account” w miejscu opisu i uzasadnienia.
4. *Ostatni ADMIN mógł usunąć konto.* `DELETE /api/v1/me` zwraca 409 `LAST_ADMIN`, gdy nie ma innego aktywnego konta ADMIN. Wiersze administratorów są blokowane w kolejności id, więc dwa równoczesne usunięcia nie przejdą obu kontroli.
5. `docs/VERIFY-7A.sql` przyjmuje `-v schema=…`, domyślnie `public` (README zaktualizowane).
6. Bez zmian, tylko odnotowane: napis „Zobacz cel zgłoszenia” jest zarówno rozwijaną treścią, jak i linkiem do celu (etap 6, odebrany).

**Sprawdzenia po poprawkach (13 XII 2026, nowe bazy `travel_buddy_7a_*_1213`):**
- Backend, pełny zestaw: **96/96**, BUILD SUCCESS (2:57 min). Dwa nowe testy w `AccountDeletionTest` (8/8): raport zgłaszającego zachowuje żywy cel; ostatni ADMIN dostaje 409 `LAST_ADMIN`, a po nadaniu roli drugiej osobie usunięcie przechodzi.
- `npm run typecheck`, `npm run build`: bez błędów. Słowniki PL/EN: 519/519.
- E2E `deletion.spec.ts` (rozszerzony o komunikat złego hasła z fokusem i stronę po usunięciu): PL **1/1**, EN **1/1**. `deletion-relations.spec.ts` (oczekuje teraz `/account-deleted`): pierwszy przebieg na świeżej `travel_buddy_7a_e2e_rel_1213` **nie przeszedł**. Raport nadpisała powtórka na tej samej bazie, która przeszła; w logu backendu nie było błędów, przyczyna nieustalona. Przebieg na kolejnej świeżej bazie `travel_buddy_7a_e2e_rel2_1213` przeszedł (**1/1**). `VERIFY-7A.sql` na tej bazie: 0 w 10 licznikach, C aktywna.
- Próba API 7A × etap 6: **26/26** (w tym raport B zachowuje cel Pieniny i widnieje przy `target=VISIBLE`, ostatni ADMIN → 409, M nadal aktywny).
- Chromium: karta raportu po usunięciu zgłaszającego pokazuje cel, „Treść usunięta wraz z kontem” i „Anonimowy — brak danych”. Komunikat dla jedynego moderatora jest widoczny z fokusem także przy 390 px.
- Ściągacz 7A zaktualizowany (kroki 02.2, 03.1, 03.5, 04.2, 05.2, 05.3; decyzję o ostatnim ADMIN zastąpił krok 06.1). Baza odbioru `travel_buddy_7a_manual_1211` z seedem pozostaje aktualna (bez nowych migracji).

**Ręczny odbiór autora (13 XII 2026).** Ściągacz 7A: **31/31 kroków OK**, 0 problemów, na bazie `travel_buddy_7a_manual_1211`. Jedna uwaga przy 03.5: zgłoszenia, które po usunięciu konta zostają z opisem „Cel usunięty”, powinny po prostu znikać, bo nie da się z nimi nic zrobić.

**Poprawka uwagi 03.5 (13 XII 2026).**
- Usunięcie konta kasuje zgłoszenia dotyczące tej osoby i jej wypraw w każdym statusie. Wpisy audytu zostają zminimalizowane, z `report_id = NULL`, do 12-miesięcznej retencji.
- Retencja przy usuwaniu zamkniętej wyprawy kasuje też zgłoszenia tej wyprawy.
- Zgłoszenia rozstrzygnięte przez usuwanego moderatora zachowują cel. Znika tylko powiązanie z moderatorem i tekst uzasadnienia; wcześniej były minimalizowane w całości.
- Zgłoszenia zrobione przez usuwaną osobę zachowują cel, jak po poprawce z 13 XII.
- Zaktualizowano tekst retencji w polityce prywatności PL/EN.
- Starsze bazy mają już osierocone zgłoszenia, np. 2 w `travel_buddy_7a_manual_1211`. Nie usuwano ich: wymaga to zgody autora i decyzji o ewentualnej migracji.

**Sprawdzenia poprawki (13 XII 2026):**
- Pełny zestaw backendu na `travel_buddy_7a_backend_1213b`: 95/96. `GoogleOidcTest.declineConsumesPendingIdentityWithoutAccountOrSession` nie przeszedł (400 zamiast 204): Mac usnął w trakcie testu (2242 s; `pmset`: wybudzenie 09:48), więc 10-minutowa próba OIDC wygasła. Powtórka `GoogleOidcTest`, `AccountDeletionTest`, `ModerationGroupTest`: **24/24**. Pełny zestaw z `caffeinate` na świeżej `travel_buddy_7a_backend_1213c`: **96/96**, BUILD SUCCESS (2:39 min).
- Testy zmienione pod nową regułę: `ModerationGroupTest.reportAboutErasedAccountIsDeleted` (wcześniej `removedTargetCanStillBeReviewed`), `AccountDeletionTest` (raport o usuniętej osobie znika, audyt zostaje do retencji; retencja wyprawy kasuje jej zgłoszenia).
- `npm run typecheck`, `npm run build`: bez błędów. Słowniki PL/EN: 519/519.
- Na świeżej `travel_buddy_7a_e2e_del_1213b`: E2E `deletion.spec.ts` PL **1/1**, EN **1/1**. Próba API **28/28**: raport o B usunięty, raport B o Pieninach zachowuje cel, po usunięciu A brak raportów i osieroconych wpisów, ostatni ADMIN → 409. W logu backendu 0 ERROR. `deletion-relations.spec.ts` nie był ponownie uruchamiany (nie dotyczy raportów).

**Miejsce zatrzymania.** Zgłoś uwagi do kroków ściągacza 7A albo potwierdź odbiór etapu 7A. Decyzja o przejściu do 7B należy do autora.

### Pierwszy odbiór (6 XII 2026, historyczny)

**Stan z 6 XII: etap 7A oczekiwał na ręczny odbiór autora.** Odbiór następuje po etapie 6, który autor ma w toku na instancji 3166 (jej bazy i procesów nie ruszano). Zakres: usunięcie własnego konta po ponownym potwierdzeniu hasła, natychmiastowa utrata sesji, publicznych danych, kontaktów i miejsca, trwałe fizyczne kasowanie przez kolejkę oraz retencja. Dokumenty prawne i cookies należą do 7B.

### Ocena wymagań

| Wymaganie | Ocena | Podstawa |
| --- | --- | --- |
| Usunięcie konta wymaga sesji, CSRF/Origin i świeżego potwierdzenia (hasło lub ta sama tożsamość Google, 300 s, tylko ta sesja) | Zaimplementowane | `AccountDeletion`, AccountDeletionTest, E2E: błędne hasło daje alert, sesja trwa |
| Natychmiastowa utrata wszystkich sesji, profilu, wypraw i kontaktów | Zaimplementowane | Symulacja UI: sesje B i B2 → 401, profil 404, kontakt B dla A → 404 |
| Zwolnienie miejsca po usunięciu uczestnika | Zaimplementowane | Symulacja UI: C zgłasza się na zwolnione miejsce |
| Usunięcie organizatora usuwa wyprawę i zgłoszenia do niej | Zaimplementowane | Symulacja UI i SQL (0 pozostałości); zgłoszenie C znika po workerze |
| Trwała kolejka, ponowienie po błędzie, worker | Zaimplementowane | AccountDeletionTest (rollback i ponowienie); SQL: 0 zadań. Brak testu zabicia procesu |
| Minimalizacja raportów i audytu, retencja 12 mies. | Zaimplementowane | Tylko test automatyczny z kontrolowanym zegarem. Nie do sprawdzenia ręcznie |
| Zdjęcia po usunięciu konta | Częściowo | Wiersze znikają od razu, pliki sprząta godzinny przegląd osieroconych (starszych niż 1 h). Nie testowano |
| Google (świeże auth_time) | Niesprawdzone | Tylko testowy OIDC; wymaga prawdziwego konta |
| Komunikat o wyniku usunięcia | Luka UX | Po sukcesie użytkownik trafia na stronę główną/listę bez żadnego komunikatu. Błędne hasło daje ogólne „Nie udało się pobrać danych.” |

**Role.** Zalogowany użytkownik usuwa tylko własne konto. Organizator traci wyprawę i zgłoszenia, uczestnik traci tylko swój udział, gość widzi wyłącznie 404.

### Wyniki testów (6 XII 2026, macOS, Docker Postgres 17.6)

Każdy przebieg na osobnej, świeżej bazie travel_buddy_7a_*_1206 (backend: backend, full, e2e_del_pl, e2e_del_en, e2e_rel, e2e_reg, e2e_reg2, sim). Backend E2E z workerem co 5 s.

- Backend wybrane moduły (Auth, AccountDeletion, GoogleOidc, TripResource, ProfileResource, Moderation): **50/50**. Pełny zestaw: **68/68**.
- `npm run typecheck` i `npm run build`: bez błędów.
- E2E deletion.spec PL **1/1**, EN **1/1**. deletion-relations (A/B/C, tylko PL) **1/1**; SQL `VERIFY-7A.sql` na tej bazie: 0 w 10 licznikach, 1 aktywne C.
- E2E applications.spec (regresja zgłoszeń i grupy): PL przeszedł, EN **nie przeszedł** w tym samym przebiegu (limit czasu 3 min). Przyczyna: limit rejestracji 5/h na IP — baza miała dokładnie 5 kont, EN nie mógł się zarejestrować (środowisko, nie aplikacja). EN osobno na świeżej bazie **1/1**.
- Symulacja w Chromium (PL, potem EN; 4 osobne konteksty + druga sesja B), 24/24 kontroli: rejestracja i profil przez formularz, zgłoszenie B i akceptacja przez UI, kontakty w „Prywatna lista uczestników”, błędne hasło, usunięcie B przy 390 px, 401 w obu sesjach B, 404 profilu, zwolnione miejsce i zgłoszenie C, usunięcie A, znikanie wyprawy i zgłoszenia C.

**Tylko technicznie (API/SQL):** publikacja wyprawy, kontakty zapisane przez API, sprawdzenia 401/404, SQL. **Niesprawdzone:** prawdziwy Google, fizyczny telefon, zabicie procesu w trakcie kasowania, backup/restore, pliki zdjęć po usunięciu, retencja ręcznie.

**Sprawdzenia techniczne po stronie Codex.** Odmowy bez sesji/CSRF/potwierdzenia i wygasanie 300 s pokrywa AccountDeletionTest. Anonimowy HTML, payload SSR, publiczne API i sitemap bez prywatnych e-maili i wiadomości pokrywa deletion-relations. Ukończony wyścig akceptacji z usuwaniem: test w AccountDeletionTest. Luka: logi backendu nie były skanowane pod kątem danych osobowych.

### Środowisko ręcznego odbioru

- Adres: **http://localhost:3167** (PL: /, EN: /en). Backend 8097, Mailpit http://localhost:8025.
- Baza: **travel_buddy_7a_manual_1206** (nowa, świeże migracje; poza danymi demo pusta). Zdjęcia: backend/.travel-buddy-photos-7a.
- Worker usuwania uruchomiony co 5 s (domyślnie 1 h), żeby skutki były widoczne od razu. Rejestracja: limit podniesiony do 40/h. Google wyłączony.
- Jeśli procesów nie ma, uruchom w katalogu projektu: `docker compose up -d postgres mailpit`, backend: `./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8097 -Dauth.frontend-url=http://localhost:3167 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dprivacy.cleanup-interval=5s -Dphotos.directory=$PWD/backend/.travel-buddy-photos-7a -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_7a_manual_1206`, frontend: `cd frontend && PORT=3167 NUXT_BACKEND_URL=http://127.0.0.1:8097 NUXT_PUBLIC_SITE_URL=http://localhost:3167 node .output/server/index.mjs`.

### Instrukcja dla autora

Usuwanie jest nieodwracalne, więc używaj wyłącznie kont z tej instrukcji. Użyj osobnych profili Chrome dla A (organizator), B (uczestnik), C (druga osoba w kolejce) oraz okna incognito G (gość). Dla B potrzebne jest jeszcze drugie okno tego samego profilu przeglądarki, w którym B jest zalogowany jako druga sesja (B2, nowe okno zwykłe, nie incognito). Hasła: min. 12 znaków, np. „Fikcyjne haslo odbioru 7A!”.

**7A-00 · Zakładam konta i wyprawę z dwoma miejscami.** Początek: http://localhost:3167/register.
1. W każdym profilu (A, B, C) zarejestruj konto odbior7a-a@example.test, odbior7a-b@example.test, odbior7a-c@example.test; zaznacz regulamin i zatwierdź.
2. Na ekranie profilu każdego konta wpisz pseudonim (Anna, Bartek, Celina), wiek, język Polski, styl Trekking, w „E-mail kontaktowy” wpisz kontakt-a/b/c@example.test i kliknij „Zapisz”.
3. A: „Moje wyprawy” → „Utwórz wyprawę”. Wpisz tytuł „Odbiór 7A Tatry”, opis, dokładne daty, kraj Polska, styl, **liczbę osób 2 (łącznie z organizatorem)**. Kliknij „Opublikuj”, potem „Opublikuj wyprawę”.
4. Oczekiwany wynik: wyprawa „Odbiór 7A Tatry” widoczna dla G na liście wypraw.

**7A-01 · Zbieram grupę.** Początek: wyprawa z 7A-00.
1. B otwiera wyprawę (G lista → tytuł), wpisuje wiadomość, zaznacza zgodę, klika „Wyślij zgłoszenie”. Oczekuj statusu „Oczekujące”.
2. A: „Moje wyprawy” → zgłoszenia wyprawy, przy B „Akceptuj”, w oknie „Akceptuj”. Oczekuj „Zaakceptowane”.
3. A i B otwierają „Prywatna lista uczestników”. Każdy widzi kontakt drugiej strony.
4. C otwiera wyprawę: oczekuj braku formularza zgłoszenia (grupa pełna).
5. B zaloguj w drugim oknie (B2) tym samym kontem. Zostaw otwarte.

**7A-02 · Rozmyślam się albo wpisuję złe hasło.** Początek: B na „Moje konto”, na dole sekcja „Usuń konto”.
1. Przeczytaj ostrzeżenie. Przycisk „Usuń konto” jest nieaktywny, dopóki nie zaznaczysz „Potwierdzam trwałe usunięcie danych”.
2. Wpisz błędne hasło, zaznacz potwierdzenie, kliknij „Usuń konto”. Oczekuj komunikatu o błędzie, konto i sesja trwają (odśwież: nadal zalogowany).
3. Oceń: czy komunikat mówi, że hasło jest złe, i czy widzisz go bez przewijania? (Wiemy, że tekst jest ogólny, a pojawia się u góry strony — zapisz, jak bardzo przeszkadza.)

**7A-03 · Usuwam konto uczestnika.** Początek: B po 7A-02, B2 otwarte.
1. B wpisuje poprawne hasło, zaznacza potwierdzenie, klika „Usuń konto”.
2. Oczekiwany wynik: przejście poza „Moje konto”. Zapisz, czy rozumiesz, że konto zostało usunięte.
3. B2: odśwież stronę lub otwórz „Moje wyprawy” — oczekuj wylogowania. Próba logowania B hasłem kończy się odmową.
4. G: profil Bartka (z listy uczestników wyprawy lub adres zapamiętany przed krokiem 1) → strona nie istnieje (404).
5. A: „Prywatna lista uczestników” nie zawiera B, miejsce jest wolne.
6. C: odśwież wyprawę, wyślij zgłoszenie. Oczekuj „Oczekujące”.

**7A-04 · Usuwam konto organizatora.** Początek: A zalogowana, C ze zgłoszeniem.
1. Zapisz adres wyprawy. A: „Moje konto” → hasło, zgoda, „Usuń konto”.
2. G otwiera zapamiętany adres wyprawy: strona nie istnieje. Wyprawy nie ma też na liście.
3. C: „Moje zgłoszenia” — po odświeżeniu (do ok. 10 s) zgłoszenia do wyprawy A nie ma. C pozostaje zalogowana.

**7A-05 · EN i telefon.** Powtórz 7A-02 oraz 7A-03 na nowym koncie w EN (/en/register, zwężone okno ok. 390 px; pseudonim „Bart”, wyprawa dowolna). Oczekuj tych samych skutków, czytelnych etykiet i braku poziomego przewijania. Próby zależne od urządzenia: fizyczny telefon i Google (niedostępne bez konfiguracji) pozostają niesprawdzone.

**Twoja ocena UX.** (1) Czy sekcja „Usuń konto” jest łatwa do znalezienia na długiej stronie konta? (2) Czy ostrzeżenie wyjaśnia, co stanie się z uczestnikami? (3) Czy po usunięciu potrzebujesz komunikatu potwierdzającego? (4) Czy komunikat o błędnym haśle jest czytelny i we właściwym miejscu? (5) Co byś zmienił?

**Uwagi autora:** podaj ID próby, rolę, czynność, zaobserwowany wynik i oczekiwanie.

**Miejsce zatrzymania.** Zgłoś uwagi do prób 7A-00–7A-05 albo potwierdź odbiór etapu 7A. Decyzja o przejściu do 7B należy do autora.

### Luki do decyzji autora
1. Brak komunikatu po udanym usunięciu konta.
2. Błędne hasło pokazuje „Nie udało się pobrać danych.” u góry długiej strony, daleko od przycisku.
3. Pliki zdjęć znikają dopiero po godzinnym przeglądzie osieroconych.
4. Obsługa Google, zabicia procesu i backup/restore pozostają poza lokalnym odbiorem.

## Etap 7B — dokumenty PL/EN, cookies i SEO (przygotowanie 7 XII 2026)

**Etap 7B czeka na ręczny odbiór autora.** Najpierw trzeba odebrać etapy 6 i 7A. Instrukcję przygotowano z wyprzedzeniem: po poprawkach 6 i 7A Codex przejrzy ją jeszcze raz i oznaczy zmienione próby. **Na tym etapie niczego nie uruchomiono**: nie było testów, bazy, backendu ani symulacji. Poniżej opisano tylko analizę kodu i plan. Ostatnie rzeczywiste wyniki 7B pochodzą z 19 XI 2026 (backend 38/38, E2E 6/6, mobilny Chromium 4/4; szczegóły w STATUS.md). Od tamtej pory doszły poprawki etapów 4 i 5 (zdjęcia, propozycje i głosowania, dzwonek, zgody grupowe na kontakty) oraz migracje V16–V22, dlatego tamte wyniki trzeba powtórzyć.

Zakres: regulamin i polityka prywatności PL/EN, wersja regulaminu zapisywana przy rejestracji (hasło i Google), strona cookies i mechanizm zgody na przyszłe integracje, stopka, sitemap, robots, canonical, hreflang, `noindex` oraz statusy HTTP publicznych stron. Usuwanie konta i retencja należą do 7A, Google i Cloudflare wymagają osobnego odbioru z kluczami, a dane administratora i dostawców uzupełnia się przed etapem 9.

### Ocena wymagań (analiza statyczna, 7 XII 2026)

| Wymaganie (PLAN 4.1, 4.5, etap 7) | Ocena | Podstawa i uwagi |
| --- | --- | --- |
| Regulamin i polityka PL/EN z miejscami na dane administratora | Zaimplementowane | `pages/terms.vue`, `pages/privacy.vue`, klucze `legal.*`. Placeholdery `[nazwa i adres]`, `[adres kontaktowy]`, `[do uzupełnienia]` są jawne. Teksty mówią o testach lokalnych i Mailpit, więc przed publikacją trzeba je zastąpić. |
| Dokumenty zgodne z faktycznym przetwarzaniem | **Częściowo** | Teksty powstały 19 XI i nie opisują funkcji dodanych później: zdjęć profilu i galerii wypraw (pliki na dysku, sprzątanie osieroconych co godzinę), powiadomień i historii w dzwonku, propozycji zmian i głosów, nazwy i e-maila gościa w zgłoszeniu nadużycia, limitów opartych na IP oraz Cloudflare Turnstile jako dostawcy po włączeniu. PLAN wymienia rozbieżność dokumentów z kodem jako ryzyko etapu 7. |
| Wersja regulaminu zapisywana przy rejestracji | Zaimplementowane | Backend `AuthDtos.TERMS_VERSION="local-draft-2"` z walidacją `@Pattern`; testy AuthResourceTest i GoogleOidcTest. Wersja jest wpisana na sztywno w 4 miejscach (AuthDtos, AuthForm, google-terms, terms.vue). Zmiana treści dokumentu wymaga zmiany wszystkich czterech. |
| Linki do dokumentów przy rejestracji | Zaimplementowane, z uwagą UX | Regulamin otwiera się w nowej karcie, a „Polityka prywatności” w tej samej karcie, więc użytkownik opuszcza wypełniany formularz. Do oceny w 7B-00. |
| Stopka z dokumentami na wszystkich stronach | Zaimplementowane | `app.vue` |
| Cookies: tylko niezbędne, bez pozornej zgody, gotowość do przyszłych integracji | Zaimplementowane | `useOptionalCookies` ma pustą listę integracji, więc przyciski zgody są ukryte i ciasteczko `optional-cookies-v1` nie powstaje. Opis ciasteczek (`session`, `csrf-token`, `google-flow`, stan OIDC, `q_session`) zgadza się z nazwami w profilu dev. Nazwy produkcyjne (`__Host-session`, `__Host-csrf`) różnią się od opisu, co trzeba poprawić przed etapem 9. Kod nie używa localStorage ani sessionStorage. Strona nazywa się „Ustawienia cookies”, choć nie ma na niej ustawień (pytanie UX w 7B-04). |
| Sitemap tylko z publicznych kanonicznych adresów | Zaimplementowane | `server/routes/sitemap.xml.ts` + `GET /api/v1/sitemap-trips`. Filtr: OPEN/CLOSED, `moderationStatus=VISIBLE`, autor `ACTIVE`, więc odpadają szkic, ukryta wyprawa, zablokowany autor i konto w trakcie usuwania. Adres wyprawy zależy od języka treści. Brak profili i list z filtrami. `no-store`. Brak testu backendu dla endpointu; E2E pokrywa szkic (trips.spec), ukrycie (moderation.spec) i usunięcie (deletion-relations), ale nie zablokowanego autora. |
| `lastmod` od zmiany treści | Częściowo | `updated_at` zmienia się także przy ukryciu/odkryciu przez moderację i przy zamknięciu. Drobna niezgodność z PLAN 4.1.4. |
| robots.txt nie blokuje stron z `noindex` | Zaimplementowane | `Allow: /` + adres sitemap. `/api/` nie jest wykluczone (drobne). |
| Canonical i hreflang list i stron informacyjnych | Zaimplementowane | `usePublicHead`; strona główna `/` i `/en` mają canonical na `/pl/wyprawy` i `/en/trips`. |
| Jedna indeksowana wersja ogłoszenia według języka treści, bez hreflang | Zaimplementowane | `trip-detail/[id]/[[slug]].vue`: canonical według `contentLanguage`, `lang` na tytule i opisie, OG, description. search.spec sprawdza canonical i `lang`. |
| Filtry `noindex,follow` | Zaimplementowane | Każdy parametr zapytania, także `?page=2`, daje `noindex,follow`. To, czy kolejne strony listy mają być indeksowane, wymaga decyzji autora. |
| Profile `noindex` | **Częściowo** | `profiles/[id]` ma `noindex`, ale publiczna strona „Pokaż uczestników” (`participants/[id].vue`), dostępna z linku na wyprawie, pokazuje pełne profile uczestników bez `noindex`. Bez `noindex` są też `google-link` i `google-terms`; to strony procesu logowania, ryzyko niewielkie. |
| Szkic/ukryta 404, zamknięta 200 z etykietą, stary slug 301 | Zaimplementowane | Kod szczegółów oraz search.spec, trips.spec i moderation.spec. Komunikat potwierdzenia zamknięcia mówi „Zniknie z publicznej listy”, a szczegóły zostają dostępne z etykietą „Zamknięta”. |
| Tłumaczenia PL/EN | Zaimplementowane | 7 XII sprawdzono statycznie skryptem node na plikach JSON: 342/342 kluczy, identyczny zestaw ścieżek (19 XI: 279). Niesprawdzone: teksty wpisane na sztywno w komponentach. |
| Brak reklam i analityki | Zaimplementowane | Kod nie ładuje zewnętrznych skryptów (do potwierdzenia przy uruchomieniu, T4). |

**Role.** Gość czyta dokumenty, cookies, listę i publiczne wyprawy. Zalogowany użytkownik dodatkowo akceptuje wersję regulaminu przy rejestracji (hasło lub Google). Organizator decyduje o stanie wyprawy, od którego zależy jej obecność w sitemapie i na liście. ADMIN ukrywa wyprawę albo blokuje autora, co usuwa ją z sitemap; w odbiorze 7B sprawdza to tylko Codex.

### Plan sprawdzeń technicznych (nie uruchomiono)

Każdy niezależny przebieg uruchamia się na nowej bazie z migracjami i danymi demo (`createdb` w kontenerze postgres, profil dev/test ładuje `db/demo`) oraz na świeżym procesie backendu, bo limity rejestracji i raportów są w pamięci. Porty Codex: backend **8102**, frontend **3172**. Nie wolno używać baz odbiorów autora (`travel_buddy`, `travel_buddy_7a_manual_1206`, `travel_buddy_7b_manual_1207`) ani portów 3166–3168.

- **T1. Backend, pełny zestaw** na bazie `travel_buddy_7b_test_1207`: `./scripts/backend.sh test -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_7b_test_1207`. Wynik zapisać w liczbach; 6 XII było 68/68.
- **T2. Frontend:** `cd frontend && npm run typecheck && npm run build`.
- **T3. E2E na zbudowanym Nuxt.** Dla każdej pozycji osobna baza `travel_buddy_7b_e2e_<nazwa>_1207` i restart backendu. Backend: `./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8102 -Dauth.frontend-url=http://localhost:3172 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dprivacy.cleanup-interval=5s -Dphotos.directory=$PWD/backend/.travel-buddy-photos-7b-e2e -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/<baza>`. Frontend: `PORT=3172 NUXT_BACKEND_URL=http://127.0.0.1:8102 NUXT_PUBLIC_SITE_URL=http://localhost:3172 node .output/server/index.mjs`. Testy z katalogu frontend: `E2E_BASE_URL=http://localhost:3172 ./node_modules/.bin/playwright test <plik> --grep "<tytuł>"`.
  - 7B bezpośrednio: `legal.spec.ts`; `search.spec.ts` osobno „pagination” oraz „country aliases … PL” i „… EN”; `trips.spec.ts` osobno PL i EN (sitemap po publikacji i cofnięciu); `moderation.spec.ts` z `E2E_SETUP_ADMIN=1 E2E_POSTGRES_DB=<baza>` **bez** `E2E_STAGE7B`, bo ta flaga wskazuje starą bazę stage4_test; `profiles.spec.ts` (`noindex` profilu).
  - Regresja zależności: `deletion-relations.spec.ts` PL i EN (sitemap i HTML po usunięciu), `deletion.spec.ts` PL i EN, `applications.spec.ts` PL i EN, `auth.spec.ts` PL i EN (Mailpit, wersja regulaminu przy rejestracji).
- **T4. Próby, których nie pokrywają testy** (curl/Playwright na bazie `travel_buddy_7b_sim_1207`):
  1. SSR bez JS: `/`, `/en`, `/pl/wyprawy`, `/pl/wyprawy?page=2`, `/terms`, `/en/privacy`, `/cookies`: status, `<html lang>`, title, description, canonical, hreflang, robots.
  2. Szczegóły wyprawy PL i EN w obu wersjach interfejsu: canonical według języka treści, brak hreflang, `lang`; zamknięta 200 z etykietą; szkic i ukryta 404; stary slug 301.
  3. Sitemap: poprawny XML (`xmllint --noout`), brak szkicu, ukrytej wyprawy, wyprawy **zablokowanego autora** (luka w testach) i konta w trakcie usuwania; `lastmod` po edycji treści; nagłówek `no-store`.
  4. Cookies: czysty kontekst przechodzi po wszystkich publicznych stronach i zmienia język, a słoik ciasteczek ma pozostać pusty. Po zalogowaniu mają być tylko `session` i `csrf-token`. Bez zapytań do domen zewnętrznych i bez wpisów w localStorage.
  5. Skan `noindex` wszystkich tras; potwierdzić lukę `participants/[id]`.
  6. Wycieki: anonimowy HTML z payloadem `__NUXT__`, publiczne API, sitemap i strona uczestników mają być wolne od e-maili logowania, kontaktów i wiadomości zgłoszeń. Powtórzyć po zmianach etapu 5 (zgody grupowe, powiadomienia).
  7. Teksty na sztywno: grep szablonów pod kątem polskich i angielskich napisów poza `t()`.
  8. Logi backendu z przebiegów T3: brak e-maili, kontaktów, haseł i tokenów (luka z 7A).

### Poprawki i wyniki sprawdzeń (7 XII 2026, macOS, Docker Postgres 17.6)

**Poprawki po analizie (za zgodą autora):** `noindex` na stronach `participants/[id]`, `google-link` i `google-terms`; link „Polityka prywatności” w rejestracji otwiera nową kartę; nowy komunikat zamykania wyprawy (PL/EN), który mówi, że szczegóły zostają publiczne z oznaczeniem „Zamknięta”; nowy test backendu `SitemapTest` (szkic, ukryta wyprawa, zablokowany autor, konto w trakcie usuwania); `moderation.spec.ts` bez flagi `E2E_STAGE7B` wskazującej starą bazę (baza tylko przez `E2E_POSTGRES_DB`); `legal.spec.ts` sprawdza `noindex` strony uczestników i nowe karty linków dokumentów; `trips.spec.ts` czeka na zapisany stan po zamknięciu (ukryty dialog zawiera teraz słowo „Zamknięta” i asercja przechodziła przed zapisem); `%dev.quarkus.mailer.own-host-name=localhost` (patrz niżej).

**Wyniki (każdy przebieg na nowej bazie `travel_buddy_7b_*_1207`, świeży backend 8102, zbudowany Nuxt 3172):**
- T1 backend pełny zestaw: **69/69** (68 + SitemapTest).
- T2 `npm run typecheck` i `npm run build`: bez błędów.
- T3 E2E, końcowy wynik: legal 1/1, search pagination 1/1, search PL 1/1, search EN 1/1, trips PL 1/1 i EN 1/1 (po poprawce testu; pierwsze przebiegi **nie przeszły** z powodu opisanego wyścigu), moderation 1/1 (pierwsze dwa przebiegi **nie przeszły**), profiles 1/1, deletion-relations PL 1/1, deletion PL 1/1 i EN 1/1, applications PL 1/1 i EN 1/1, auth PL 1/1 i EN 1/1 (wcześniej auth PL nie przeszedł 2 z 3 razy, EN 1 z 2).
- Przyczyna niestabilności moderation i auth: na tym komputerze `InetAddress.getLocalHost()` trwa 5017 ms (nazwy hosta nie ma w `/etc/hosts`). Klient SMTP Quarkusa przy pierwszym e-mailu w procesie czekał ok. 5 s, a testy czekają 5 s na komunikat. Ustawienie nazwy hosta dla SMTP w profilu dev usunęło opóźnienie: po zmianie moderation, auth PL i auth EN przeszły za pierwszym razem. Globalnej konfiguracji komputera nie zmieniano. Jeden wcześniejszy przebieg auth EN zakończył się przerwaniem transakcji podczas hashowania Argon2 (ARJUNA012117); przyczyny nie ustalono, kolejne przebiegi przeszły.
- T4.7 (statycznie): brak napisów UI poza tłumaczeniami, poza drobiazgami: etykieta „Zamknij/Dismiss” w `FormNotice` wybierana warunkiem i `statusMessage: 'Trip unavailable'` w przekierowaniu `trips/[id]`.
- **Nie uruchomiono:** T4.1–T4.6 i T4.8 ani symulacji 7B-00–7B-06 (skrypt przygotowany, wstrzymane na prośbę autora).
- **Środowisko:** w Dockerze nie ma baz `travel_buddy_7a_manual_1206`, `travel_buddy_6_manual_1203` ani `travel_buddy_stage4_test_20261114`, które wymienia dokumentacja 6/7A. Przed odbiorem 6 i 7A trzeba ustalić, gdzie są te dane, albo utworzyć nowe bazy odbioru.

### Plan symulacji użytkownika (nie uruchomiono)

Chromium z osobnymi kontekstami: **A** (organizator) i **G** (gość, czysty kontekst). Najpierw PL, potem EN, część kroków przy 390 px. Ścieżka odpowiada próbom 7B-00–7B-06:
1. A rejestruje się przez formularz: otwiera regulamin (nowa karta) i politykę z formularza, sprawdza wersję przy checkboxie, próbuje wysłać bez zaznaczenia i dostaje odmowę, po zaznaczeniu konto powstaje.
2. A publikuje przez ekran organizatora trzy wyprawy (PL, EN, do zamknięcia), zapisuje szkic, zamyka jedną wyprawę i zmienia tytuł drugiej.
3. G czyta dokumenty ze stopki, przełącza PL/EN, otwiera wyprawy i stary adres, ogląda cookies i sitemap.
4. 390 px: brak poziomego przewijania, czytelność stopki i menu języka.

Pokrycie przez E2E: legal.spec obejmuje dokumenty bez JS przy 375 px, canonical, hreflang i link do polityki przy rejestracji. Nie obejmuje: rejestracji bez zaznaczonej zgody, wyjścia z formularza przez link polityki, zamkniętej wyprawy oglądanej przez gościa, przełączania języka na szczegółach wyprawy, strony uczestników i pustego słoika cookies. Te elementy pokryje symulacja.

### Środowisko ręcznego odbioru (polecenia dla autora, nie uruchomiono)

- Adres: **http://localhost:3168** (PL: /, EN: /en). Backend **8098**, Mailpit http://localhost:8025.
- Baza: **travel_buddy_7b_manual_1207** (nowa, świeże migracje i dwie wyprawy demo). Zdjęcia: `backend/.travel-buddy-photos-7b`.
- Rejestracja z limitem 40/h, bez Google. Instancje 3166 (etap 6) i 3167 (7A) mogą działać równolegle, bo mają inne porty i bazy.

Kolejność w katalogu projektu:

```sh
docker compose up -d postgres mailpit
docker compose exec -T postgres sh -c 'createdb -U "$POSTGRES_USER" travel_buddy_7b_manual_1207'
./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8098 -Dauth.frontend-url=http://localhost:3168 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dphotos.directory=$PWD/backend/.travel-buddy-photos-7b -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_7b_manual_1207
```

`scripts/backend.sh` czyta `POSTGRES_DB` z `.env`, dlatego adres bazy trzeba podać jawnie. Bez `-Dauth.frontend-url` backend odrzuci zapisy z frontendu (Origin). W drugim terminalu:

```sh
cd frontend
npm run build
PORT=3168 NUXT_BACKEND_URL=http://127.0.0.1:8098 NUXT_PUBLIC_SITE_URL=http://localhost:3168 node .output/server/index.mjs
```

`npm run build` nadpisuje `frontend/.output`, którego używają też instancje 3166 i 3167. Przy niezmienionym kodzie to nieszkodliwe, ale po poprawkach zbuduj frontend przed restartem wszystkich instancji. Sprawdzenie: http://127.0.0.1:8098/q/health/ready pokazuje `UP`, a http://localhost:3168/pl/wyprawy pokazuje dwie wyprawy demo.

### Instrukcja dla autora

Użyj osobnego profilu Chrome dla **A** (organizator) i okna incognito dla **G** (gość). Przed 7B-04 otwórz nowe okno incognito, żeby nie było w nim żadnych ciasteczek. Dane fikcyjne: odbior7b-a@example.test, hasło „Fikcyjne haslo odbioru 7B!”. Powrót do sesji: A loguje się na /login tym samym e-mailem i hasłem. Zapisuj adresy wypraw w notatce; będą potrzebne w 7B-03.

**7B-00 · Zanim założę konto, chcę wiedzieć, na co się zgadzam.** Początek: A, http://localhost:3168/register.
1. Wpisz e-mail i oba hasła. Nie zaznaczaj „Akceptuję”. Kliknij „Rejestracja”. Oczekuj, że przeglądarka wskaże niezaznaczone pole i konto nie powstanie.
2. Kliknij link „Lokalny regulamin roboczy” obok checkboxa. Oczekuj nowej karty z regulaminem i oznaczeniem „local-draft-2” na dole. Zamknij kartę: formularz ma nadal zawierać wpisane dane.
3. Kliknij „Polityka prywatności” pod checkboxem. **Uwaga:** link otwiera się w tej samej karcie. Wróć przyciskiem Wstecz i sprawdź, czy dane formularza zostały. Zapisz, jak to oceniasz.
4. Zaznacz „Akceptuję”, kliknij „Rejestracja”. Oczekuj przejścia na stronę „Moje konto” (zalogowany).
5. Oceń: czy przed rejestracją rozumiesz, jaka wersja regulaminu jest akceptowana i gdzie jest polityka?

**7B-01 · Publikuję wyprawy w dwóch językach i zamykam jedną.** Początek: A zalogowany.
1. „Moje wyprawy” → „Utwórz wyprawę”. Tytuł „Odbiór 7B Bieszczady”, „Język treści” polski, opis po polsku, dokładne daty w przyszłości, kraj Polska, budżet 500–900, styl, „Docelowa liczba osób” 3. Kliknij „Opublikuj”, w oknie „Opublikuj wyprawę”. Zapisz adres z „Publiczne szczegóły”.
2. Tak samo utwórz „Odbiór 7B Lisbon walk” z „Język treści” angielski, opisem po angielsku i krajem Portugalia. Zapisz adres.
3. Utwórz „Odbiór 7B Mazury” (polski), opublikuj i zapisz adres. W „Moje wyprawy” kliknij przy niej „Zamknij wyprawę” i potwierdź w oknie. Oczekuj statusu „Zamknięta”.
4. Utwórz „Odbiór 7B szkic”: wpisz tylko tytuł i kliknij „Zapisz szkic”. Oczekuj statusu „Szkic”.
5. Oceń: czy komunikat przy zamykaniu („Zniknie z publicznej listy…”) jasno mówi, że szczegóły wyprawy pozostaną dostępne pod adresem z etykietą „Zamknięta”?

**7B-02 · Jako gość czytam zasady serwisu.** Początek: G, http://localhost:3168.
1. Na dole strony kliknij kolejno trzy linki stopki: regulamin, „Polityka prywatności”, „Ustawienia cookies”.
2. Przeczytaj teksty. Oczekuj jawnych miejsc do uzupełnienia w nawiasach kwadratowych (administrator, kontakt, dostawcy).
3. Porównaj z tym, co robi aplikacja. Wiemy, że dokumenty nie wspominają o zdjęciach, powiadomieniach w dzwonku, propozycjach zmian i głosowaniu ani o tym, że gość zgłaszający nadużycie podaje nazwę i e-mail. Zapisz, czego jeszcze brakuje albo co jest niezrozumiałe.
4. Oceń długość i ton: czy to czytelne dla zwykłego użytkownika?

**7B-03 · Zmieniam język i otwieram wyprawy z zapisanych adresów.** Początek: G, regulamin z 7B-02.
1. Kliknij przycisk języka w nagłówku („PL ▾”) i wybierz „EN”. Oczekuj angielskiego regulaminu pod /en/terms. Wróć do PL.
2. Otwórz „Wyprawy” i adres „Odbiór 7B Bieszczady”. Zmień język na EN. Oczekuj angielskiego interfejsu, przy czym tytuł i opis zostają po polsku (treść autora nie jest tłumaczona).
3. Otwórz adres „Odbiór 7B Lisbon walk” w PL i EN, z takim samym oczekiwaniem.
4. Otwórz adres „Odbiór 7B Mazury”. Oczekuj szczegółów z etykietą „Zamknięta”. Na liście „Wyprawy” Mazur i szkicu ma nie być.
5. Przełącz okno na A i zmień tytuł Bieszczad na „Odbiór 7B Bieszczady jesień” („Edytuj wyprawę” → „Zapisz zmiany”). W G otwórz stary zapisany adres. Oczekuj przejścia na adres z nowym tytułem.
6. Na Bieszczadach kliknij „Pokaż uczestników”. Oczekuj listy z A jako organizatorem.

**7B-04 · Sprawdzam, czy serwis o coś mnie pyta w sprawie cookies.** Początek: nowe okno incognito G, http://localhost:3168.
1. Przejdź przez stronę główną, wyprawę i dokumenty. Oczekuj braku banera i braku pytań o zgodę.
2. Otwórz „Ustawienia cookies” w PL i EN. Oczekuj informacji o mechanizmach niezbędnych, bez przycisków wyboru.
3. Oceń: czy nazwa „Ustawienia cookies” jest myląca, skoro nie ma tam ustawień? Czy wolisz „Pliki cookies”?

**7B-05 · Telefon i EN.** Początek: G, okno zwężone do ok. 390 px (DevTools → tryb urządzenia), /en.
1. Otwórz trzy dokumenty ze stopki, listę wypraw i „Odbiór 7B Lisbon walk”. Oczekuj braku poziomego przewijania i czytelnej, zawiniętej stopki.
2. Wejdź na /en/register i sprawdź, czy checkbox, link do regulaminu i link do polityki dają się łatwo trafić palcem.
3. Opcjonalnie, zależnie od urządzenia: fizyczny telefon w tej samej sieci wymaga innego adresu niż localhost i zmiany `auth.frontend-url`. Pomiń i zaznacz „niesprawdzone”, jeśli nie chcesz tego konfigurować.

**7B-06 · Rejestracja w EN.** Początek: nowe incognito, /en/register. Zarejestruj odbior7b-en@example.test i powtórz kroki 1–4 z 7B-00 po angielsku. Oczekuj angielskich etykiet i tej samej wersji „local-draft-2”.

**Twoja ocena UX.** (1) Czy łatwo znaleźć dokumenty? (2) Czy rozumiesz, kto widzi Twoje dane i kiedy? (3) Czy link do polityki w formularzu powinien otwierać nową kartę? (4) Czy strona cookies jest potrzebna w obecnej formie? (5) Czy zamknięta wyprawa pod publicznym adresem jest dla Ciebie zrozumiała? (6) Co byś zmienił?

**Uwagi autora:** podaj ID próby, rolę, czynność, zaobserwowany wynik i oczekiwanie.

**Miejsce zatrzymania.** Zgłoś uwagi do prób 7B-00–7B-06 albo potwierdź odbiór etapu 7B. Wcześniej Codex uruchamia za zgodą autora plan T1–T4 i symulację. Decyzja o przejściu do etapu 8 należy do autora.

### Luki i pytania do decyzji autora (7 XII 2026)

1. Dokumenty nie opisują zdjęć, powiadomień, propozycji i głosów, danych gościa w zgłoszeniu, limitów IP ani Turnstile. Uzupełnienie treści oznacza nową wersję regulaminu (np. `local-draft-3`) w 4 miejscach kodu.
2. Strona „Pokaż uczestników” pokazuje profile bez `noindex`, wbrew zasadzie „profile noindex”.
3. Link „Polityka prywatności” w formularzu rejestracji wyprowadza z formularza (regulamin otwiera nową kartę).
4. Czy kolejne strony listy (`?page=2`) mają być indeksowane? Teraz mają `noindex,follow`.
5. `lastmod` w sitemap zmienia się także przy moderacji i zamknięciu, nie tylko przy zmianie treści.
6. Komunikat zamykania wyprawy mówi „Zniknie z publicznej listy”, a szczegóły zostają publiczne z etykietą.
7. Nazwa „Ustawienia cookies” przy braku ustawień.
8. Tekst cookies opisuje nazwy z profilu dev; w produkcji są `__Host-session` i `__Host-csrf` (do etapu 9).
9. Brak testu backendu endpointu `sitemap-trips`, w szczególności wykluczenia zablokowanego autora.
10. Poza lokalnym odbiorem: prawdziwy Google (akceptacja wersji przy pierwszym logowaniu), Cloudflare, fizyczny telefon i Safari, weryfikacja prawna.

### Ponowny odbiór etapu 7B (13 XII 2026, po odbiorze 6 i 7A)

**Zmiana przed odbiorem.** Do polityki prywatności dopisano akapit `legal.security` (PL/EN, wyświetlany po „Dane zgłaszającego”). Opisuje liczniki limitów prób (rejestracja, logowanie, reset, potwierdzenia, kody, zgłoszenia; per IP, konto lub numer; tylko w pamięci, od 15 min do doby) oraz przekazanie danych Cloudflare Turnstile przy zgłoszeniu nadużycia; lokalnie działa symulator. To zamyka ostatnią część luki 1 z 7 XII. Zdjęcia, powiadomienia, propozycje i głosy oraz dane zgłaszającego są w polityce od 8A/8B. Regulamin bez zmian, więc wersja pozostaje `local-draft-2`. Słowniki 520/520.

**Status luk z 7 XII.**
- Zamknięte: 1 (polityka), 2 (noindex na /participants), 3 (polityka w nowej karcie), 6 (komunikat zamykania), 9 (SitemapTest).
- Otwarte do decyzji: 4 (`?page=2` noindex,follow), 5 (`lastmod` przy moderacji), 7 (nazwa „Ustawienia cookies”), 8 (nazwy cookies produkcyjnych, etap 9), 10 (poza lokalnym odbiorem).

**Wyniki sprawdzeń (uruchomione 13 XII, macOS, Docker Postgres).**
- Frontend: `npm run typecheck` i `npm run build` przechodzą (exit 0).
- E2E, każdy przebieg na świeżej bazie `travel_buddy_7b_e2e_<nazwa>_1213b` (legal: `_1213`) i świeżym backendzie 8102, frontend 3172: legal 1/1, search: paginacja 1/1, PL 1/1, EN 1/1; trips PL 1/1, EN 1/1; moderation (`E2E_SETUP_ADMIN=1`) 1/1; profiles 1/1; auth PL 1/1, EN 1/1; applications PL 1/1, EN 1/1; deletion-relations 1/1. Razem 13/13, 0 linii ERROR w logach backendu.
- Pierwsza próba tego zestawu padła na 6 przebiegach z `ERR_CONNECTION_REFUSED`. Skrypt uruchomieniowy zabijał wszystkie procesy z połączeniem do 8102, w tym frontend. Po poprawce skryptu (tylko proces nasłuchujący) wszystkie przeszły; legal nie był powtarzany.
- Logi backendu z 13 przebiegów nie zawierają adresów e-mail, haseł ani tokenów.
- Maven nie był uruchamiany ponownie dla 7B: od pełnego przebiegu 96/96 z 12–13 XII backend się nie zmienił, a zmiana 7B dotyczy tylko tekstów frontendu.
- T4 na instancji symulacyjnej (`travel_buddy_7b_sim_1213`, seed 7B): 48/49.
  - SSR, `lang`, canonical i hreflang dla list i dokumentów PL/EN; `?page=2` daje noindex,follow.
  - Kanoniczny adres wyprawy wg języka treści; zamknięta wyprawa 200 z etykietą; szkic i ukryta 404; stary slug 301.
  - Sitemap: no-store, bez szkicu, ukrytej i profili; robots.txt.
  - Gość: 0 cookies, pusty storage, 0 zapytań do domen zewnętrznych. Po zalogowaniu tylko `session` i `csrf-token`.
  - noindex na 9 stronach prywatnych i technicznych; brak wycieków e-maili, kontaktów i wiadomości w 10 anonimowych odpowiedziach.
  - Jedyny FAIL to błąd samej próby: znak `?` z deklaracji `<?xml`. Ręczne sprawdzenie potwierdziło brak filtrów i profili w sitemap.

**Znaleziony błąd (nie poprawiono, do decyzji autora).** `GET /api/v1/sitemap-trips` zwraca kolumnę `trips.slug`, którą żaden kod nie wypełnia (NULL we wszystkich wyprawach). Dlatego sitemap zawiera adresy `/pl/wyprawy/<id>/null` i `/en/trips/<id>/null`. Działają, bo przekierowują 301 na kanoniczny adres, ale sitemap powinna wskazywać adresy kanoniczne. SitemapTest tego nie wykrywa, bo sam ustawia `slug`. Najprostsza poprawka: liczyć slug przez `TripSearch.slug(title)`, tak jak `TripView`.

**Seed.** `scripts/seed-stage7b.mjs` zakłada przez API:
- konta: M `odbior7b-admin` (ADMIN), A `odbior7b-a` (Agata7B), B `odbior7b-b` (Borys7B);
- wyprawy A: Bieszczady (PL, OPEN, B przyjęty), Lisbon walk (EN, OPEN), Mazury (CLOSED), szkic;
- wyprawę B „Odbiór 7B ukryta”, ukrytą przez M. Limit `trips.publish-per-day=3` nie pozwala A opublikować czwartej wyprawy tego samego dnia.

Seed jest idempotentny. Przy okazji w seedach 7A i 7B poprawiono przyjmowanie odpowiedzi 204 z logowania (ponowne uruchomienie na istniejących kontach kończyło się błędem). Nowe konta z prób 7B-00 i 7B-06 autor zakłada ręcznie.

**Środowisko ręcznego odbioru (przygotowane, wyłączone).**
- Baza `travel_buddy_7b_manual_1213` z seedem, hasło fikcyjnych kont `Odbior7B-Haslo-Testowe!`.
- Backend 8098: `./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8098 -Dauth.frontend-url=http://localhost:3168 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dphotos.directory=backend/.travel-buddy-photos-7b -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_7b_manual_1213`
- Frontend 3168 (build): `PORT=3168 NUXT_BACKEND_URL=http://127.0.0.1:8098 NUXT_PUBLIC_SITE_URL=http://localhost:3168 node .output/server/index.mjs`
- Ściągacz: `odbior-narzedzia/tester7b` (`node server.mjs`, http://localhost:3197, uwagi do `uwagi-7b.md`), 29 kroków. Scenariusze 7B-00–7B-06 dostosowano do seeda: A sprawdza gotowe wyprawy, zamykanie tylko z „Anuluj”, polityka otwiera się w nowej karcie, doszedł krok sitemap ze znanym błędem.

**Ręczny odbiór autora (15 XII 2026): 29/29 kroków OK, jedna notatka.**
- **03.6:** po zmianie tytułu Bieszczad stary adres nadal kończył się na `odbior-7b-bieszczady`.
- **Przyczyna:** błąd ściągacza, nie aplikacji. Bieszczady mają przyjętego uczestnika (Borys7B), więc zmiana tytułu w 03.5 nie zapisała się od razu, tylko utworzyła propozycję dla grupy (reguła etapu 6; w bazie `trip_proposals.outcome = invalidated`). Tytuł i adres pozostały bez zmian, co jest poprawnym zachowaniem.
- **Poprawka:** w ściągaczu (`tester7b`, klucz `odbior7b-v2`) kroki 03.5 i 03.6 używają teraz wyprawy „Odbiór 7B Lisbon walk” bez uczestników (nowy tytuł „Odbiór 7B Lisbon autumn walk”). Przekierowanie ze starego slugu potwierdzają T4 (301 na aktualny slug) i trips.spec PL/EN.
- Kroku nie sprawdzano ponownie ręcznie.
- **Błąd sitemap `/null` (krok 04.4):** poprawiony 15 XII na prośbę autora (wyniki poniżej).

**Etap 7B odebrany przez autora (15 XII 2026).**

**Poprawka sitemap (15 XII 2026).** `TripResource.sitemap()` pobiera tytuł wyprawy i wylicza slug przez `TripSearch.slug(title)`, tak jak `TripView`. Kolumna `trips.slug` (V6) nie jest już czytana; nadal nikt jej nie wypełnia. `SitemapTest` nie ustawia już `slug` w danych testowych. Sprawdza, że każdy wpis ma slug różny od `null`, a slug wyprawy „Sitemap CLOSED Łódź” to `sitemap-closed-lodz`.
Wyniki (15 XII): SitemapTest 1/1 (baza `travel_buddy_7b_sitemapfix_1215`), pełny backend 96/96 (`travel_buddy_7b_full_1215`), legal.spec 1/1 (`travel_buddy_7b_e2e_sitemap_1215`). `/sitemap.xml` podaje `/pl/wyprawy/…/weekend-w-tatrach` i `/en/trips/…/discover-portugal`, oba odpowiadają 200 bez przekierowania.

## Etapy 8.0 i 8A1 — nazwa produktu, potwierdzenie e-maila (przygotowanie 18 XII 2026)

> **Zastąpione 23 XII 2026 przez [Etap B0](#etap-b0--start-bety-przygotowanie-23-xii-2026).** Opis poniżej jest historyczny: podaje dawny komunikat odmowy, dawny temat e-maila i ściągacz `tester8a1`. Tego odbioru nie wykonuj.

**Etapy 8.0 i 8A1 czekają na ręczny odbiór autora.** Oba powstały 7 XII 2026 jako DRAFT przed końcem odbioru MVP. MVP (1–7B) jest już odebrane, więc bramka z `PLAN.md` nie blokuje odbioru. **18 XII niczego nie uruchomiono**: nie było testów, bazy, backendu, frontendu, seeda ani symulacji. Sprawdzono tylko składnię nowych skryptów (`node --check`: seed, serwer ściągacza; JS strony ściągacza przez `new Function`). Docker był wyłączony. Ostatnie rzeczywiste wyniki pochodzą z 7–8 XII (STATUS.md): 8.0 backend 73/73, 8A1 backend 81/81, 8B cz. 1 backend 88/88, oraz 15 XII pełny backend 96/96. Playwright dla 8A1 nie był nigdy uruchamiany.

Odbiór 8A2 (telefon) i 8B cz. 1 (preferencje) jest osobny. Ich migracje V24 i V25 wykonają się jednak na bazie tego odbioru, bo backend działa z bieżącego kodu.

### Co zaimplementowano

**8.0 — przygotowanie (bez migracji)**
- Nazwa produktu z konfiguracji: backend `app.name` (`APP_NAME`, domyślnie „Travel Buddy”), frontend `runtimeConfig.public.appName` (`NUXT_PUBLIC_APP_NAME`), w tłumaczeniach `{appName}`. Nazwa jest w nagłówku, tytułach stron, regulaminie, stronach logowania i Google oraz w tematach e-maili (moderacja, potwierdzenie adresu, SMS z 8A2). W kodzie i słownikach nie ma już wpisanego na stałe „Travel Buddy”, poza wartością domyślną i adresem nadawcy `no-reply@travel-buddy.test` (adres zmieni się w etapie 9).
- `NotificationService.notify(...)`: zapis powiadomienia dzwonka w transakcji wywołującego, pominięcie nieaktywnego odbiorcy, powtórka jako no-op. **Na razie nie ma wywołań w kodzie produkcyjnym**; pierwsze użycie przyjdzie w 8C/8D. Dla użytkownika niewidoczne.
- `shared.Vocabulary`: wspólna walidacja kodów (pojedynczy kod, lista bez powtórzeń z limitem, skala 1–5). Używają jej języki i style profilu oraz preferencje z 8B cz. 1. Dla użytkownika niewidoczne, poza tym, że błędne kody dają 400.
- Polityka prywatności PL/EN uzupełniona o zaległość z 7B: zdjęcia, powiadomienia, propozycje zmian i głosy, dane zgłaszającego nadużycie (klucze `legal.photos`, `legal.notifications`, `legal.proposals`, `legal.reporter`).
- Przeniesione do 8B i 8C: `<CodeSelect>` / `<CodeChips>` oraz tablica linków dzwonka.

**8A1 — potwierdzenie e-maila i data dołączenia (migracja V23)**
- V23: `auth_tokens.purpose` przyjmuje też `EMAIL_VERIFY`, indeks na niezużyte tokeny użytkownika.
- `POST /api/v1/me/email-verification` (zalogowany): wysyła link, odpowiada 202. Przy przekroczeniu limitu 3 na godzinę na konto odpowiada 429, gdy adres jest już potwierdzony 409, a gdy poczta nie działa 503. Nowy link unieważnia poprzednie. Link jest ważny 24 h, token siedzi we fragmencie adresu (`/verify-email#token=…`), a w bazie zapisujemy tylko skrót SHA-256.
- `POST /api/v1/auth/email-verification/confirm` (publiczny, limit 10 na IP): 204 albo 400 `TOKEN_INVALID` (błędny, wygasły, zużyty, unieważniony, zablokowane konto). Potwierdzenie blokuje użytkownika i token, więc dwa równoczesne użycia kończą się jednym sukcesem.
- Blokada `EmailVerification.require`: 403 `EMAIL_NOT_VERIFIED` przy **publikacji** (`TripService.transition`) i **nowym zgłoszeniu** (`ApplicationService`). Istniejące wyprawy i zgłoszenia zostają bez zmian. Wiadomości dojdą w 8C.
- Przełącznik `auth.email-verification.required`: włączony w produkcji, **wyłączony w profilu dev i test** (testy włączają go profilem `EmailVerificationProfile`). Odbiór musi uruchomić backend z `-Dauth.email-verification.required=true`.
- Konta Google mają adres potwierdzony od rejestracji (`GoogleAccounts`).
- `GET /me`: `emailVerified`, `emailVerificationRequired`. Profil publiczny (`/profiles/{id}`, strona uczestników): `memberSince` (rok i miesiąc, strefa Europe/Warsaw) i `verifications: ["EMAIL", "PHONE"]`, bez adresu.
- UI PL/EN: sekcja „Adres e-mail” na koncie (`EmailVerificationNotice`) z przyciskiem „Wyślij link potwierdzający” i komunikatami (wysłano, limit, błąd poczty). Strona `/verify-email` (`noindex`) usuwa token z paska adresu. Komunikaty odmowy w edytorze wyprawy i w formularzu zgłoszenia mają link „Przejdź do ustawień konta”. Na profilu są „Na platformie od: <miesiąc rok>” i „✓ Potwierdzony adres e-mail” z wyjaśnieniem.
- E-mail PL/EN według `ui_locale`, z nazwą produktu w temacie.
- Polityka PL/EN: akapit `legal.verification`.

### Ocena wymagań (analiza statyczna, 18 XII 2026)

| Wymaganie (PLAN-8 §5, §6.1) | Ocena | Podstawa i uwagi |
| --- | --- | --- |
| Nazwa produktu z konfiguracji (front, tytuły, e-mail) | Zaimplementowane | `useAppName`, `app.vue`, `usePublicHead`, `application.properties` `app.name`. Test e-maila moderacji i SSR z inną nazwą (7 XII). Odmiana: temat „Potwierdź adres e-mail w {nazwa}” z nazwą w mianowniku („w Wspólna Droga”) brzmi źle; do decyzji. |
| `NotificationService` z testem duplikatu i nieaktywnego odbiorcy | Zaimplementowane | `NotificationServiceTest` (2). Nieużywany w kodzie produkcyjnym. |
| Wzorzec słowników (kody, listy, skala) | Częściowo (zgodnie z planem) | `shared.Vocabulary` + `VocabularyTest` (2). Komponent UI przeniesiony do 8B/8C. |
| Polityka uzupełniona o zaległość 7B | Zaimplementowane | `legal.photos/notifications/proposals/reporter` PL i EN. Zmiany regulaminu w `local-draft-3` (8C). |
| Tabela `account_verifications` | **Odstępstwo** | Brak tabeli; etykiety liczone z `users.email_verified_at` (DECISIONS.md, 7 XII). Telefon (8A2) ma osobną tabelę `phone_verifications`. |
| Link 24 h, nowy unieważnia stary, limit 3/h | Zaimplementowane | `EmailVerification.request`, `ProfileResource` (`RateLimiter`). Limit jest w pamięci procesu (restart go zeruje) i liczy także próbę na potwierdzonym koncie (409). |
| Jednorazowe zużycie, wyścig, reset ≠ weryfikacja | Zaimplementowane | `confirm` z blokadą; `EmailVerificationTest` (wyścig, zły cel tokenu, wygaśnięcie zegarem). |
| Blokada publikacji i zgłoszenia | Zaimplementowane | `TripService:139`, `ApplicationService:30`, `EmailVerificationGuardTest`. Sprawdzenie adresu poprzedza sprawdzenie profilu i kontaktu. |
| Blokada wiadomości | Nie dotyczy | Rozmowy powstaną w 8C. |
| Metody `Verifications.requireForPublish/Apply/Message` | **Odstępstwo** | Jedna metoda `EmailVerification.require` (opisane w PLAN-8 1.2, §6.2 uwaga). |
| Baner przy próbie publikacji/zgłoszenia z przyciskiem i licznikiem limitu | **Częściowo** | Przy próbie pojawia się komunikat z linkiem do konta; przycisk wysyłki jest tylko na koncie. Licznika nie ma, jest tylko komunikat po przekroczeniu limitu. |
| Strona `/verify-email` `noindex` | Zaimplementowane | `pages/verify-email.vue`; SSR `no-store`, `no-referrer`, `noindex` sprawdzone 7 XII. |
| Profil: „Na platformie od”, etykieta z wyjaśnieniem, bez adresu | Zaimplementowane | `ProfileDtos.publicDto`, `PublicTravelerProfile.vue`; `profiles.spec.ts` sprawdza listę pól DTO. Wyjaśnienie jest widoczne jako tekst i jako `title`. |
| Konta Google potwierdzone | Zaimplementowane | `GoogleAccounts`, test `alreadyVerifiedGoogleStyleAccountNeedsNoLink`. |
| E-mail PL/EN wg `ui_locale` | Zaimplementowane | `EmailVerification.request`; test sprawdza tylko temat PL. |
| Retencja tokenów | Zaimplementowane | Istniejące `AuthCleanup`. |
| E2E PL/EN: odmowa → Mailpit → kliknięcie → publikacja i zgłoszenie | **Brak** | W `frontend/tests` nie ma testu przepływu 8A1. Lukę pokryje symulacja (S1), a test jest do dopisania (decyzja autora). |
| Wymóg w dev | Do decyzji | Wyłączony od 7 XII, żeby nie blokować odbiorów MVP. Po odbiorze MVP można go włączyć w dev; wtedy lokalne konta w bazie `travel_buddy` stracą możliwość publikacji do czasu potwierdzenia (README opisuje Mailpit). |

**Role.** Gość widzi profil z datą i etykietą. Zalogowany niepotwierdzony widzi sekcję „Adres e-mail” i odmowy przy publikacji oraz zgłoszeniu. Zalogowany potwierdzony publikuje i zgłasza się jak dotąd. ADMIN nie ma w tym etapie nowych uprawnień.

### Plan sprawdzeń technicznych (nie uruchomiono)

Porty Codex/Claude: backend **8103**, frontend **3173**. Każdy niezależny przebieg na nowej bazie `travel_buddy_8a1_<nazwa>_1218` (`createdb` w kontenerze postgres) i świeżym procesie backendu (limity są w pamięci). Nie wolno używać baz `travel_buddy`, `travel_buddy_7b_manual_1213` ani bazy odbioru autora `travel_buddy_8a1_manual_1218`.

- **T1. Backend, pełny zestaw** na `travel_buddy_8a1_test_1218`: `./scripts/backend.sh test -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_8a1_test_1218`. Oczekiwane minimum: 96 testów (15 XII 96/96), w tym EmailVerificationTest 5, EmailVerificationGuardTest 3, NotificationServiceTest 2, VocabularyTest 2.
- **T2. Frontend:** `cd frontend && npm run typecheck && npm run build`, zgodność kluczy PL/EN (skrypt node).
- **T3. E2E na zbudowanym Nuxt**, backend `./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8103 -Dauth.frontend-url=http://localhost:3173 -Dauth.google.enabled=false -Ddebug=false -Dauth.rate.register-ip=40 -Dphotos.directory=$PWD/backend/.travel-buddy-photos-8a1-e2e -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/<baza>`, frontend `PORT=3173 NUXT_BACKEND_URL=http://127.0.0.1:8103 NUXT_PUBLIC_SITE_URL=http://localhost:3173 node .output/server/index.mjs`, testy `E2E_BASE_URL=http://localhost:3173 ./node_modules/.bin/playwright test <plik>`.
  - Regresja z wymogiem **wyłączonym** (jak dziś w dev): `legal.spec.ts` (niezaliczony 7 XII z powodu braku backendu), `trips.spec.ts` PL i EN (tytuł z `NUXT_PUBLIC_APP_NAME`), `profiles.spec.ts`, `auth.spec.ts` PL i EN, `applications.spec.ts` PL i EN.
  - Z inną nazwą: `trips.spec.ts` PL z `APP_NAME="Wspólna Droga"` dla backendu i `NUXT_PUBLIC_APP_NAME="Wspólna Droga"` dla frontendu i testu.
  - Z wymogiem **włączonym** (`-Dauth.email-verification.required=true`): `trips.spec.ts` i `applications.spec.ts` przewidywalnie nie przejdą, bo publikują nowymi kontami. Uruchomić raz, żeby potwierdzić, że odmowa jest jedyną przyczyną błędu.
- **T4. Próby poza testami** (curl na `travel_buddy_8a1_sim_1218`, backend z wymogiem włączonym):
  1. `POST /me/email-verification` bez sesji (401), bez CSRF (403), 4× (202, 202, 202, 429), po potwierdzeniu (409).
  2. `confirm` z tokenem złym, zużytym, unieważnionym i z tokenem resetu hasła: 400; po potwierdzeniu `GET /me` → `emailVerified: true`.
  3. Publiczne DTO i HTML/SSR `/profiles/{id}` i `/participants/{trip}` bez adresu logowania; `memberSince` w formacie `YYYY-MM`.
  4. SSR `/verify-email` i `/en/verify-email`: `noindex`, `no-referrer`; token nie trafia do logów backendu ani do nagłówka Referer.
  5. Grep tras i słowników: brak „Travel Buddy” i niepodstawionego `{appName}` przy `NUXT_PUBLIC_APP_NAME="Wspólna Droga"` (powtórka z 7 XII po zmianach 8A2/8B).
  6. Logi backendu z T3/T4: brak tokenów, adresów i haseł.
  7. Konto zablokowane przez ADMIN z niezużytym linkiem: `confirm` → 400.

### Plan symulacji użytkownika (nie uruchomiono)

Chromium z osobnymi kontekstami: N (nowe konto przez formularz), U (niepotwierdzona z profilem), G (gość), E (EN). Backend z wymogiem włączonym i nazwą „Wspólna Droga”. Mailpit przez API.
- **S1.** N rejestruje się przez formularz i uzupełnia profil i kontakt. Tworzy szkic przez ekran organizatora, próbuje opublikować i dostaje odmowę. Otwiera link „Przejdź do ustawień konta”, wysyła link, pobiera go z Mailpit, otwiera `/verify-email`, publikuje.
- **S2.** U próbuje zgłosić się do wyprawy N (odmowa) → potwierdza → zgłasza się → N akceptuje → G na stronie uczestników widzi etykietę U i nie widzi adresu.
- **S3.** Cztery wysyłki (limit), stary, nowy i ponowny link.
- **S4.** E w EN: temat i treść e-maila, `/en/verify-email`, etykiety EN. Przy 390 px: konto, `/verify-email`, profil.

Pokrycie przez E2E: brak dla przepływu 8A1 (S1–S4 w całości). `profiles.spec.ts` pokrywa tylko listę pól publicznego DTO, a `trips.spec.ts` tytuł z nazwą produktu.

### Środowisko ręcznego odbioru (polecenia dla autora, nie uruchomiono)

- Adres: **http://localhost:3169** (PL: /, EN: /en). Backend **8099**. Mailpit http://localhost:8025. Ściągacz http://localhost:3198.
- Baza: **travel_buddy_8a1_manual_1218** (nowa; migracje V1–V25 i dane demo). Zdjęcia: `backend/.travel-buddy-photos-8a1`.
- Nazwa produktu w odbiorze: **„Wspólna Droga”**, żeby każde pozostałe „Travel Buddy” było widoczne (test 8.0).
- Wymóg potwierdzenia **włączony**, Google wyłączone, rejestracja 40/h.
- Hasło kont z seeda: `Odbior8A1-Haslo-Testowe!` (fikcyjne, takie samo jest w ściągaczu).

Kolejność w katalogu projektu (najpierw uruchom Docker Desktop):

```sh
docker compose up -d postgres mailpit
docker compose exec -T postgres sh -c 'createdb -U "$POSTGRES_USER" travel_buddy_8a1_manual_1218'
APP_NAME="Wspólna Droga" ./scripts/backend.sh quarkus:dev -Dquarkus.http.port=8099 \
  -Dauth.frontend-url=http://localhost:3169 -Dauth.google.enabled=false -Ddebug=false \
  -Dauth.rate.register-ip=40 -Dauth.email-verification.required=true \
  -Dphotos.directory=$PWD/backend/.travel-buddy-photos-8a1 \
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/travel_buddy_8a1_manual_1218
# drugi terminal
cd frontend && npm run build
PORT=3169 NUXT_BACKEND_URL=http://127.0.0.1:8099 NUXT_PUBLIC_SITE_URL=http://localhost:3169 \
  NUXT_PUBLIC_APP_NAME="Wspólna Droga" node .output/server/index.mjs
# trzeci terminal, gdy http://localhost:3169 odpowiada
SEED_PASSWORD='Odbior8A1-Haslo-Testowe!' SEED_BASE_URL=http://localhost:3169 SEED_MAILPIT_URL=http://localhost:8025 \
  SEED_IDS_FILE=../odbior-narzedzia/tester8a1/ids.json node scripts/seed-stage8a1.mjs
cd ../odbior-narzedzia/tester8a1 && node server.mjs
```

`APP_NAME` przekazujemy jako zmienną środowiska, bo `scripts/backend.sh` wczytuje `.env`, w którym go nie ma. Quarkus mapuje `APP_NAME` na `app.name`. Sprawdzenie: http://localhost:3169 ma w nagłówku „Wspólna Droga”, a seed kończy się „Gotowe.” i zapisuje `ids.json`. Seed przerywa pracę z komunikatem, jeśli backend działa bez wymogu potwierdzenia. Seed jest idempotentny; tylko konto V dostaje od niego link (wyczerpuje 1 z 3 wysyłek V na godzinę).

**Stan po seedzie:** V `odbior8a1-v@example.test` (Wiktor8A, potwierdzony): „Odbiór 8A1 Tatry” (PL, OPEN) i „Odbiór 8A1 Porto walk” (EN, OPEN). U `odbior8a1-u@…` (Ula8A, niepotwierdzona): szkic „Odbiór 8A1 Beskidy (szkic Uli)”. W `odbior8a1-w@…` (Wera8A, niepotwierdzona). E `odbior8a1-en@…` (Emma8A, EN, niepotwierdzona): szkic „Odbiór 8A1 Lake walk draft”. Każde konto ma profil i kontakt.

### Instrukcja dla autora

Kroki klikasz w ściągaczu (http://localhost:3198, przycisk „Wyskakujące okno”). Uwagi zapisują się do `../odbior-narzedzia/tester8a1/uwagi-8a1.md`. Okna: profil Chrome **U** (Ula8A i Mailpit w drugiej karcie), profil lub incognito **W** (Wera8A i Mailpit), incognito **N**, **G** i **E**. Link z Mailpit otwieraj w oknie tej samej osoby. Potwierdzenie nie wymaga sesji, ale kartę konta trzeba potem odświeżyć.

| ID | Cel użytkownika | Początek | Kroki (skrót; pełne napisy w ściągaczu) | Oczekiwany wynik |
| --- | --- | --- | --- | --- |
| 8.0-1 (80.1) | Widzę nazwę produktu | G, strona główna | Nagłówek i tytuł karty na stronie głównej, liście, regulaminie i logowaniu, PL i EN | Wszędzie „Wspólna Droga”, nigdzie „Travel Buddy” ani `{appName}` |
| 8.0-2 (80.2–80.3) | Wiem, co aplikacja zapisuje | G, `/privacy`, `/en/privacy` | Znajdź akapity: zdjęcia, powiadomienia, propozycje, dane zgłaszającego, potwierdzenie e-maila | Pięć akapitów w obu językach; ocena treści |
| 8A1-01 | Po rejestracji wiem, że trzeba potwierdzić adres | N, `/register` | Rejestracja → „Moje konto” → sekcja „Adres e-mail” | Tekst o braku potwierdzenia i przycisk „Wyślij link potwierdzający”; e-mail nie przychodzi sam (decyzja 01.2) |
| 8A1-02 | Rozumiem, dlaczego nie mogę opublikować ani się zgłosić | U | „Edytuj wyprawę” przy szkicu → „Opublikuj” → „Opublikuj wyprawę”; Tatry → wiadomość, „Rozumiem zasady udostępniania.”, „Wyślij zgłoszenie” | „Przed publikacją potwierdź adres e-mail.” / „Przed wysłaniem zgłoszenia potwierdź adres e-mail.” z linkiem „Przejdź do ustawień konta” |
| 8A1-03 | Potwierdzam adres i odblokowuję konto | U + Mailpit | „Wyślij link potwierdzający” → Mailpit → link → konto → publikacja → zgłoszenie | „Wysłaliśmy link…”, temat „Potwierdź adres e-mail w Wspólna Droga”, „Adres e-mail został potwierdzony.”, „✓ Adres e-mail jest potwierdzony.”, wyprawa opublikowana, „Zgłoszenie zostało wysłane” |
| 8A1-04 | Oceniam wiarygodność innej osoby | G | Profil Uli, Wiktora (z etykietą) i Wery (bez) | „Na platformie od: grudzień 2026”, „✓ Potwierdzony adres e-mail” z wyjaśnieniem; brak adresu |
| 8A1-05 | Zamawiam link kilka razy | W + Mailpit | 3× wysyłka, 4. wysyłka, najstarszy link, najnowszy, ten sam ponownie, konto | 3× „Wysłaliśmy link…”, potem „Limit wysyłek: 3 na godzinę…”, stary link nieważny, najnowszy działa, ponowny nieważny, konto potwierdzone |
| 8A1-06 | Potwierdzam adres po angielsku | E (EN) | „Publish” (odmowa) → „Send confirmation link” → Mailpit → link → „Publish”; G: profil EN | Komunikaty EN, temat „Confirm your Wspólna Droga email address”, `/en/verify-email`, „Member since: December 2026”, „✓ Email address confirmed” |
| 8A1-07 | Korzystam z telefonu | G/U, 390 px | `/verify-email#token=abc`, profil Uli, konto | Czytelne komunikaty, brak poziomego przewijania, przycisk łatwy do trafienia |

**Uwagi autora:** w ściągaczu przy każdym kroku (✘ Problem wymaga opisu). Brak warunku wstępnego zaznacz notatką „pominięto: …”.

**Krótka ścieżka oceny UX:** (1) Czy rozumiesz, dlaczego trzeba potwierdzić adres? (2) Czy łatwo znaleźć, gdzie wysłać link? (3) Czy komunikaty po kliknięciu linku są jasne? (4) Czy nazwa w temacie e-maila brzmi naturalnie? (5) Co byś zmienił?

**Próby zależne od konfiguracji, poza odbiorem autora:** konto Google (wymaga kluczy; pokrywa test `alreadyVerifiedGoogleStyleAccountNeedsNoLink`), wygaśnięcie linku po 24 h (test z zegarem), wyścig dwóch potwierdzeń (test), zablokowane konto (T4.7), strona uczestników z etykietą (S2).

### Pytania do decyzji autora

1. Czy pierwszy link ma przychodzić automatycznie po rejestracji (dziś tylko przyciskiem na koncie)?
2. Czy dodać przycisk wysyłki bezpośrednio w komunikacie odmowy (PLAN-8 §6.1 przewiduje baner z przyciskiem i licznikiem)?
3. Temat e-maila „Potwierdź adres e-mail w {nazwa}”: zmienić na formę bez odmiany, np. „{nazwa}: potwierdź adres e-mail”?
4. Czy po odbiorze włączyć wymóg potwierdzenia także w profilu dev?
5. Czy dopisać brakujący test E2E przepływu 8A1 (PL/EN)?

**Miejsce zatrzymania.** Autor przechodzi kroki w ściągaczu i zgłasza uwagi albo potwierdza odbiór 8.0 i 8A1. Środowisko uruchamia Claude dopiero na polecenie „uruchom środowisko 8A1”. Decyzja o przejściu do odbioru 8A2 albo do implementacji 8B cz. 2 należy do autora.

## Etap B0 — start bety (przygotowanie 23 XII 2026)

**Etap B0: zaimplementowany, ręczny odbiór odłożony** do wspólnego odbioru przed B7 ([Odłożone odbiory](#odłożone-odbiory)). Obejmuje 8.0, 8A1 z uzupełnieniami, 8B cz. 1 z publicznymi polami i ukryty telefon (8A2). Zakres zmian: STATUS.md, wpis z 23 XII.

**Narzędzia i instrukcja z tej sekcji są zastąpione** wspólnym odbiorem: `scripts/odbior-beta.sh`, `scripts/seed-beta.mjs`, `testerBeta` ([Odłożone odbiory](#odłożone-odbiory)). Pliki B0 zostają tylko jako historia; nie uruchamiaj ich.

**Skryptu startowego, seeda i ściągacza B0 nigdy nie uruchomiono.** Sprawdzono składnię (`bash -n`, `node --check`, `new Function`), zgodność wywołań seeda z API i proxy przez czytanie kodu oraz cytowane w ściągaczu napisy ze słownikami PL/EN.

### Ocena wymagań

| Wymaganie | Ocena | Podstawa |
| --- | --- | --- |
| Baner przy `EMAIL_NOT_VERIFIED` z przyciskiem i licznikiem | Zaimplementowane | `EmailVerificationBanner`, `GET /me/email-verification`, `verification.spec.ts` |
| Temat e-maila bez odmiany nazwy | Zaimplementowane | `EmailVerification.subject`, `EmailVerificationTest`, E2E z nazwą „Wspólna Droga” |
| E2E PL/EN: odmowa → Mailpit → publikacja i zgłoszenie | Zaimplementowane | `verification.spec.ts` |
| Telefon ukryty flagą, domyślnie wyłączony | Zaimplementowane | `Features`, `PhoneVerificationDisabledTest`, `preferences.spec.ts` |
| Preferencje publiczne, informacja przed zapisem | Zaimplementowane | `ProfilePreferences.vue`, `preferences.spec.ts` |
| Dawne wartości prywatne bez automatycznej publikacji | Zaimplementowane | `ProfilePreferencesTest`, `preferences.spec.ts` |

Flaga „tylko do porównań” działa tylko w interfejsie; API nadal przyjmuje pole prywatne. Limit wysyłek jest w pamięci, więc restart backendu go zeruje.

### Sprawdzenia techniczne

**Uruchomione 23 XII** (porty i bazy osobne od odbioru): backend 100/100, typecheck i build, nowe E2E 6/6, dotychczasowe 15/15, z tego 6 dopiero w powtórce (przyczyny w STATUS.md). Główna ścieżka przeszła też w Chromium skryptem, PL 1100 px i EN 390 px.

**Nie uruchomiono:** `scripts/odbior-b0.sh`, `scripts/seed-stageb0.mjs`, ściągacz `testerB0`. Plan próby przed odbiorem, jeśli autor o nią poprosi: start na innej bazie i portach, drugi start (seed nie może niczego zmienić), Ctrl+C (porty 8100, 3170 i 3196 wolne, kontenery działają), kroki ściągacza w Chromium.

### Środowisko B0 (zastąpione)

Uruchom Docker Desktop, potem w katalogu projektu:

```sh
./scripts/odbior-b0.sh
```

Skrypt uruchamia PostgreSQL i Mailpit, tworzy bazę `travel_buddy_b0_manual_1223` (gdy jej nie ma), buduje frontend, startuje backend 8100 i frontend 3170, zakłada konta i wyprawy oraz uruchamia ściągacz 3196. Kończy komunikatem „GOTOWE.”. Przy błędzie podaje przyczynę i plik logu z `../odbior-narzedzia/testerB0/logs`.

- Ściągacz: **http://localhost:3196**. Aplikacja: http://localhost:3170. Mailpit: http://localhost:8025.
- Ctrl+C zatrzymuje backend, frontend i ściągacz. Baza i kontenery zostają.
- Ponowny start zachowuje postęp: `SKIP_BUILD=1 ./scripts/odbior-b0.sh`. Zeruje tylko limity trzymane w pamięci.
- Nazwa produktu w odbiorze to „Wspólna Droga”, żeby każde pozostałe „Travel Buddy” było widoczne. Wymóg potwierdzenia e-maila jest włączony, Google wyłączone, obie flagi funkcji wyłączone.
- Hasło wszystkich kont: `OdbiorB0-Haslo-Testowe!` (fikcyjne).

| Konto | E-mail | Stan początkowy |
| --- | --- | --- |
| V WiktorB0 | `odbiorb0-v@example.test` | Potwierdzony. Otwarte wyprawy „Odbiór B0 Tatry” i „Odbiór B0 Porto walk” |
| U UlaB0 | `odbiorb0-u@example.test` | Niepotwierdzona, bez preferencji. Szkic „Odbiór B0 Beskidy (szkic Uli)” |
| W WeraB0 | `odbiorb0-w@example.test` | Niepotwierdzona, do prób limitu |
| P PolaB0 | `odbiorb0-p@example.test` | Tempo i doświadczenie publiczne; wydatki i motywacje dawniej „tylko do porównań” |
| E EmmaB0 | `odbiorb0-en@example.test` | EN, niepotwierdzona. Szkic „Odbiór B0 Lake walk draft”; wielkość grupy dawniej „tylko do porównań” |
| N | `odbiorb0-nowy@example.test` | Rejestruje autor w kroku 01.1 |

### Instrukcja dla autora B0 (zastąpiona)

Klikasz według ściągacza (42 kroki, przycisk „Wyskakujące okno”). Uwagi zapisują się do `../odbior-narzedzia/testerB0/uwagi-b0.md`. Okna: osobne profile Chrome **U**, **W** i **P** (W i P mogą być kolejno w jednym), incognito **N**, potem **G**, oraz osobne okno **E**. Link z Mailpit otwieraj w oknie tej samej osoby.

| ID | Cel użytkownika | Początek | Kroki (skrót; pełne napisy w ściągaczu) | Oczekiwany wynik |
| --- | --- | --- | --- | --- |
| 80.1–80.2 | Widzę nazwę produktu i wiem, co aplikacja zapisuje | G | Strona główna, regulamin, logowanie, polityka, PL i EN | Wszędzie „Wspólna Droga”; polityka opisuje publiczne preferencje i nie wspomina o potwierdzeniu telefonu |
| 01.1–01.3 | Po rejestracji wiem, co z adresem | N, `/register` | Rejestracja → „Moje konto” → „Adres e-mail” | Brak potwierdzenia, przycisk, „3 z 3”; nic o potwierdzaniu telefonu |
| 02.1–02.8 | Mimo odmowy szybko publikuję i zgłaszam się | U | Zgłoszenie i publikacja → baner → „Wyślij link potwierdzający” → Mailpit → powrót → ponowienie | Baner z licznikiem, temat „Wspólna Droga: potwierdź adres e-mail”, baner sam zmienia się na potwierdzony, obie akcje się udają |
| 03.1–03.6 | Zamawiam link kilka razy | W | 3 wysyłki, odświeżenie, najstarszy link, najnowszy dwa razy | Przycisk zablokowany z odliczaniem, działa tylko najnowszy link i tylko raz |
| 04.1–04.2 | Oceniam wiarygodność osoby | G | Profil Uli i Poli | Data dołączenia u obu, etykieta tylko u Uli, bez adresu i telefonu |
| 05.1–05.5 | Pokazuję, jak podróżuję | U + G | Wstęp → trzy pola → „Zapisz” → profil → wyczyszczenie | Przed zapisem wiadomo, że pola są publiczne; na profilu są tylko wypełnione |
| 06.1–06.6 | Decyduję o dawnych prywatnych odpowiedziach | P + G | Zmiana bez zgody → zgoda → usunięcie i nowa odpowiedź | Nic nie staje się publiczne bez „Pokaż ją na moim profilu publicznym” |
| 07.1–07.5 | To samo po angielsku i na telefonie | E, G, 390 px | Baner, link, publikacja, preferencje, profil, błędny link | Teksty EN, bez poziomego przewijania |
| D-1, D-2, UX | Decyzje i ocena | — | Wymóg w dev, temat e-maila moderacji, pięć pytań o UX | Odpowiedzi autora |

**Uwagi autora:** w ściągaczu przy każdym kroku; „✘ Problem” wymaga opisu. Gdy brakuje warunku wstępnego, wpisz „pominięto: …”.

**Miejsce zatrzymania.** Po ostatnim kroku kliknij „Zapisz uwagi do pliku” i napisz „przeczytaj uwagi” albo potwierdź odbiór. Etap B1 nie czeka na ten odbiór.
