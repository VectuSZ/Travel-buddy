# Decyzje — etap 1

- Java 21; Quarkus 3.40.1, Maven Wrapper 3.3.4 / Maven 3.9.11. Systemowy Maven wybierał Javę 27, dlatego skrypt jawnie wybiera 21.
- PostgreSQL 17.6, natywna architektura obrazu, loopback 5433, nazwany wolumen. Dev Services wyłączone.
- Flyway zarządza schematem; Hibernate tylko waliduje. Lokalizacja db/demo w dev/test zawiera deterministyczne UUID i wykonuje się raz, bez nadpisywania danych przy restarcie.
- Jawne DTO; lista sortowana po dacie i UUID. Test API korzysta z PostgreSQL Compose w oddzielnym schemacie travel_buddy_test, bez H2 ani dodatkowego kontenera.
- Nuxt 4.6.4, i18n 10.6.0, Vue 3.5.45, Vue Router 5.4.0, TypeScript 5.9.3, vue-tsc 3.1.1; drzewo zależności zapisane w package-lock.json.
- Nitro proxy obsługuje względne /api/v1 dla SSR i przeglądarki. Prywatny NUXT_BACKEND_URL wskazuje backend. CORS nie jest potrzebny.
- Proste adresy / i /trips/:id oraz warianty /en. Docelowe slugi i pełne SEO są poza etapem 1.
- Dokumentacja: https://quarkus.io/guides/flyway/ oraz https://nuxt.com/docs/4.x/api/composables/use-fetch.

# Decyzje — etap 2A

- Dodano wyłącznie lokalne konta, sesje i reset. Bez OIDC, profili,
  kontaktów i auth_identities. Migracja V3 nie zmienia wypraw ani seedów.
  Dane auth są mapowane przez Panache i walidowane przez Hibernate.
- users.email ma unikalny indeks lower(email); zapisujemy małe litery.
  password_hash i email_verified_at są nullable. Rolę USER i status ACTIVE
  ustala serwer. Akceptowana lokalna wersja regulaminu: local-draft-1,
  jej wersję i czas zapisuje backend. To nie jest regulamin gotowy do publikacji.
- Password4j 1.8.4, Argon2id v19: 19456 KiB pamięci, 2 iteracje,
  parallelism 1, losowa sól 16 bajtów, wynik 32 bajty. Weryfikacja odczytuje
  parametry z zapisanego hasha (nie z domyślnej konfiguracji biblioteki).
  Hasła: 12–1024 jednostek UTF-16, bez obcinania i normalizowania; limit
  całego body HTTP 16 KiB. Długie frazy sprawdzane w teście. Nieistniejące
  konto przechodzi weryfikację zastępczego hasha o tych samych parametrach.
  Parametry wymagają ponownego pomiaru na ewentualnym przyszłym serwerze.
- Sesja i token resetu: SecureRandom, 32 bajty, Base64 URL. Baza przechowuje
  SHA-256 tokenu, nie wartość używaną przez klienta. Ważność odpowiednio
  7 dni i 30 minut. Konto ACTIVE sprawdzane przy każdym odczycie sesji.
  SessionService.create może zostać użyte po przyszłej zweryfikowanej
  tożsamości Google; w tym etapie nie ma żadnego mechanizmu OIDC.
- Cookie produkcyjne: __Host-session, Secure, HttpOnly, SameSite=Lax,
  Path=/, bez Domain. Dev/test: session, bez Secure. Dane konta wracają
  wyłącznie z prywatnego GET auth/session (DTO z własnym e-mailem).
  Żądania sesji są tylko klientowe; odpowiedzi auth mają no-store.
- quarkus-rest-csrf z BOM 3.40.1 generuje 32-bajtowy token przy GET
  /api/v1/auth/csrf. Cookie jest HttpOnly, a token jest zwracany w prywatnym
  JSON. Przed każdym POST frontend pobiera token i przekazuje X-CSRF-TOKEN.
  require-form-url-encoded pozostaje true: JSON bez nagłówka nie może
  ominąć filtra. Dodatkowo każda operacja zapisu wymaga Origin dokładnie
  zgodnego z auth.frontend-url, również login i logout. Brak Origin jest
  odrzucany. Produkcyjne cookie CSRF ma nazwę __Host-csrf i Secure;
  dev/test używa csrf-token. Nie uruchamiamy CORS.
- Proxy Nitro dopuszcza wyłącznie konkretne ścieżki GET/POST, przekazuje
  Cookie i wszystkie Set-Cookie. Playwright sprawdza logowanie, atrybuty
  cookie, logout i reset przez rzeczywiste proxy. Usuwamy Forwarded,
  X-Forwarded-For i X-Real-IP; Quarkus nie interpretuje nagłówków proxy.
- Limiter jest synchronizowanym, ograniczonym do 10000 wpisów magazynem
  okien w pamięci. Usuwa wygasłe wpisy przy kolejnych żądaniach, po
  zapełnieniu odrzuca nowe klucze (429), nie wyrzuca aktywnych limitów.
  Klucze kont są hashami znormalizowanych adresów. Domyślne limity:
  login 10/15 min/IP i 10/15 min/konto; rejestracja 5/h/IP;
  reset request 10/h/IP i 3/h/adres; reset confirm 10/15 min/IP.
  Liczone są także udane próby. Nie ma trwałej blokady użytkownika.
  Lokalny backend widzi IP proxy (loopback), więc przeglądarki współdzielą
  limit IP. To świadome ograniczenie lokalnego etapu. Przed wdrożeniem
  potrzebna jest konfiguracja zaufanego proxy i limitowanie przed aplikacją.
  Restart czyści liczniki; wiele instancji nie współdzieli stanu.
- Reset blokuje najpierw użytkownika, potem token. Sprawdzenie ważności,
  zmiana hasha, zużycie wszystkich jego tokenów i usunięcie wszystkich
  sesji są w jednej transakcji. Login blokuje tego samego użytkownika,
  co zapobiega utworzeniu sesji ze starym hasłem w trakcie resetu.
  Równoczesne użycie tokenu ma dokładnie jednego zwycięzcę (test PostgreSQL).
- quarkus-mailer i quarkus-scheduler z BOM 3.40.1; Mailpit v1.33.0
  dostępny tylko przez loopback. Mail jest tekstowy PL/EN. Zaufana baza
  linku pochodzi z konfiguracji; token w fragmencie #token= nie trafia
  do HTTP URL ani Referer. Frontend usuwa fragment z historii po odczycie.
  Strona resetu ma Referrer-Policy: no-referrer i wyłącznie lokalne zasoby.
  Błąd dostarczenia pozostawia neutralną odpowiedź i usuwa niewysłany token;
  ostrzeżenie nie zawiera odbiorcy, treści ani wyjątku SMTP.
- Kategorie quarkus-mailer i io.quarkus.mailer mają poziom ERROR:
  szczególnie mock mailer domyślnie logowałby pełne treści. Tokeny CSRF
  również nie są logowane. Zadanie co godzinę usuwa wygasłe sesje oraz
  wygasłe/zużyte tokeny; nie usuwa użytkowników.
- Playwright 1.65.0 + Chromium: scenariusze PL/EN z rzeczywistym Mailpit.
  Testy API używają istniejącego schematu travel_buddy_test PostgreSQL,
  unikalnych adresów i usuwają tylko konto utworzone w danym teście.
  E2E zostawia lokalne konta e2e-…@example.test; nie kasuje danych użytkownika.

Źródła integracji:
- https://quarkus.io/guides/security-csrf-prevention/
- https://quarkus.io/guides/mailer-reference/
- https://github.com/Password4j/password4j
- https://github.com/axllent/mailpit

# Decyzje — etap 2B (2026-11-11)

- quarkus-oidc z istniejącego BOM 3.40.1 obsługuje Authorization Code Flow.
  Jawnie wymagamy nonce i PKCE S256 oraz weryfikujemy issuer Google,
  audience/client ID i ważność ID tokenu. Podpis sprawdza biblioteka przez
  JWKS. Zakresy: openid, email, profile; bez dodatkowych Google API.
- Migracja V4 dodaje auth_identities z UNIQUE(issuer, subject),
  UNIQUE(user_id, provider) i FK ON DELETE CASCADE. Nie modyfikuje kont
  lokalnych ani wypraw. Adres e-mail nie służy do wiązania tożsamości.
- POST google/start wymaga istniejącej ochrony CSRF/Origin. Ma dwa tryby:
  register wymaga local-draft-1 i akceptacji, login nie daje zgody na
  utworzenie nowego konta. Język, wersja i czas akceptacji są zapamiętane
  w zaufanym magazynie po stronie serwera, nigdy odczytywane z callbacku.
- GoogleAttempts przechowuje maksymalnie 1000 prób, przez 10 minut,
  w pamięci pojedynczego procesu. Zapamiętuje hash losowego powiązania
  z HttpOnly cookie, język, zgodę i state wygenerowany przez Quarkusa.
  Usuwa stare wpisy co minutę oraz przed operacjami. Restart unieważnia
  rozpoczęte przepływy, nie istniejące sesje aplikacji.
- OidcRedirectFilter wiąże wygenerowany state z próbą; jest jawnie
  Unremovable (inaczej optymalizacja CDI usuwała filtr). Callback musi
  przejść weryfikację Quarkusa i mieć zgodne powiązanie cookie/state.
  Najnowszy start w tej samej przeglądarce zastępuje cookie wcześniejszej
  próby; stary callback jest odrzucany, zamiast korzystać z nowej zgody.
- Nie utrzymujemy sesji OIDC. Własny TokenStateManager odrzuca ID/access/
  refresh tokeny i zwraca wyłącznie stały, nieautoryzujący placeholder.
  Quarkus weryfikuje callback w tym samym żądaniu, bez dodatkowego redirectu
  usuwającego parametry. Endpoint usuwa cookie q_session i tworzy zwykłą
  sesję przez SessionService. Tokeny Google nie trafiają do bazy,
  localStorage ani odpowiedzi dla frontendu.
- Callback i ścieżka błędu są pod origin frontendu. Nitro zachowuje query
  (code/state), Cookie, wszystkie Set-Cookie i Location. Fetch w proxy ma
  redirect: manual — przekierowanie do Google ma wykonać przeglądarka.
  Test check-google-proxy.mjs potwierdza te właściwości na zbudowanym Nuxt.
- Cel sukcesu jest stały: /account albo /en/account. returnUrl w body lub
  query startu jest odrzucany. Wynik błędu zawiera wyłącznie kod z aplikacji;
  UI nie renderuje surowych parametrów dostawcy. Filtr HTTP dodaje no-store
  również dla błędów uwierzytelniania powstających przed REST i przekierowuje
  je do stałej strony błędu. Anulowanie ma osobny komunikat.
- Istniejąca tożsamość zawsze wskazuje dotychczasowe konto, nawet gdy Google
  zmieni e-mail. Nowa wymaga email_verified=true, akceptacji i wolnego e-maila.
  Konflikt nigdy nie łączy kont, nie zmienia hasła ani tożsamości. Konta
  BLOCKED/DELETION_PENDING nie dostają sesji. Konto Google ma NULL hasła.
- Transakcja obejmuje konto, tożsamość i sesję. PostgreSQL advisory lock
  na issuer+subject szereguje równoległe tworzenie tej samej tożsamości;
  indeksy UNIQUE pozostają ostatecznym zabezpieczeniem także konfliktów
  między różnymi subject i rejestracją hasłem.
- Google jest domyślnie wyłączone; nie są potrzebne credentials ani
  połączenie z Google, aby uruchomić konta lokalne. GET google/config steruje
  widocznością przycisków. Nie zmieniamy TLS, certyfikatów ani CORS.
- Logi io.quarkus.oidc są wyłączone, aby błędy dostawcy nie ujawniły tokenów
  ani parametrów callbacku. Wyłączono też komunikaty błędów SQL Hibernate,
  które przy konflikcie UNIQUE mogłyby zawierać subject. Publiczne błędy
  pozostają kodami aplikacji. HTTP access log nie jest włączony.
- OidcProvider w testach udostępnia lokalne discovery, JWKS i token endpoint.
  Wydaje podpisane tokeny testowe, sprawdza PKCE i nie wymaga Google.
  Testujemy działającą integrację Quarkusa, a nie własną walidację podpisów.
  Prawdziwy Google wymaga ręcznego sprawdzenia przez właściciela credentials.

Źródła:
- https://quarkus.io/version/3.40/guides/security-oidc-code-flow-authentication/
- https://developers.google.com/identity/openid-connect/openid-connect
- https://developers.google.com/identity/protocols/oauth2/web-server

Weryfikacja: 29 testów backendu (9 OIDC) oraz 2 E2E PL/EN zaliczone;
proxy OIDC, typecheck/build i 4 ścieżki SSR również zaliczone. Brak
credentials oznacza, że nie potwierdzono prawdziwego logowania Google.
Start Google jest ograniczony do 10 prób na 15 minut na adres proxy/IP.

## Etap 3 — profil i prywatne kontakty (2026-11-13)

- Migracja V5 dodaje dwie tabele 1:1 z users i ON DELETE CASCADE. Konto
  może nie mieć profilu ani kontaktów; brak fikcyjnych danych i kopiowania
  e-maila logowania. Dotychczasowe migracje i dane pozostają zachowane.
- PublicProfile to osobne DTO z dokładnie sześcioma polami: userId,
  displayName, age, bio, languages, travelStyles. OwnProfile zawiera też
  ageUpdatedAt i version. Me zawiera własny e-mail i kontakty. Encje nie
  są serializowane. Nieaktywne konto ma publiczne 404 i prywatne 401.
- PATCH stosuje jawną listę pól i rozróżnia brak od null. Pierwszy zapis
  wymaga nazwy 2–60 znaków po strip, wieku 18–120, języków i stylów.
  Bio do 1000 znaków można usunąć przez null/pusty tekst. Teksty nie
  dopuszczają znaków < ani >; interfejs renderuje tekst bez v-html.
- Wiek jest deklarowany, bez daty urodzenia. age_updated_at to data UTC
  serwera przy pierwszym zapisie lub zmianie wartości wieku. Zapis tego
  samego wieku albo samego bio nie odświeża daty.
- Lokalny słownik 22 języków: pl, en, de, fr, es, it, pt, uk, cs, sk, nl,
  sv, no, da, fi, el, tr, ar, zh, ja, ko, hi. Maksymalnie 10 unikalnych.
  Style: backpacking, comfort, trekking, city_break. Słowniki backendu
  i frontend/shared/profile.ts używają tych samych kodów; etykiety PL/EN
  są w i18n/locales. Bez API zewnętrznego. Tablice wejściowe do 32 pozycji,
  duplikaty usuwane z zachowaniem kolejności, nieznane kody odrzucane.
- profileComplete oznacza istnienie poprawnie zapisanego profilu;
  hasContact co najmniej jeden kontakt; readyToParticipate jest ich
  koniunkcją. Flagi wyliczamy, nie zapisujemy. Nie blokują przeglądania.
- Kontakty zastępuje PUT: brak pola, null i pusty tekst usuwają wartość.
  E-mail jest niezależny, przycinany i walidowany przez Bean Validation.
  Instagram to 1–30 znaków ASCII (litery, cyfry, kropka, podkreślenie),
  opcjonalne pojedyncze początkowe @ usuwamy. WhatsApp: + i 2–15 cyfr,
  pierwsza niezerowa. To jedynie sprawdzenie formatu, bez weryfikacji.
- Wersja 0 oznacza utworzenie; pierwszy zapis zwraca 1. Kolejne wymagają
  aktualnej wersji i korzystają z Hibernate @Version. Krótka blokada
  wiersza właściciela serializuje również równoległe tworzenie profilu
  i kontaktów; nie zastępuje sprawdzenia wersji. Stare żądanie dostaje
  409 PROFILE_VERSION_CONFLICT. UI zachowuje szkic do jawnego przeładowania.
- Właściciel pochodzi wyłącznie z aktywnej sesji. Zapis korzysta z istniejącego
  CSRF oraz kontroli Origin, przez ten sam proxy Nuxta. Nieznane pola
  (w tym userId/role/status/email) są odrzucane. Kontakty nie mają publicznego API.
- Prywatny edytor działa dopiero po mounted w ClientOnly. Brak danych konta
  w SSR/hydratacji. Publiczny profil SSR ma tylko publiczne DTO, noindex,
  bez katalogu i sitemap. API profili, /me oraz strony profili mają
  Cache-Control: private, no-store, także na odpowiedziach błędów API.
- Specyfikacja nowych endpointów: docs/openapi-profiles.yaml (OpenAPI 3.0.3).
  Dotychczas projekt nie udostępniał generatora OpenAPI; specyfikacja jest
  utrzymywana w repozytorium bez dodawania zależności runtime.
- Testy zwykłego auth wymuszają wyłączenie Google w profilu test, niezależnie
  od lokalnego .env. Osobny kontrolowany dostawca OIDC włącza integrację
  tylko na czas swoich testów. Nie wymaga prawdziwych credentials.

## Organizacja weryfikacji i statusu (2026-11-14)

- Bieżące ukończone zakresy, datowane wyniki testów, otwarte sprawdzenia
  i następny krok zapisujemy w docs/STATUS.md. PLAN opisuje dalszy zakres,
  README polecenia i scenariusze ręczne, DECISIONS decyzje techniczne.
- Testy Maven uruchamiamy przy zatrzymanym backendzie dev: oba procesy
  korzystają z backend/target, a równoległa przebudowa wywołała konflikt
  classloaderów hot reload. Dopiero po testach uruchamiamy dev dla E2E.
- Wynik testów kontrolowanego OIDC nie potwierdza ręcznego logowania
  przez Google. Status rozróżnia te sprawdzenia i podaje datę wyników.

## 2026-11-14 — początek migracji etapu 4 (implementacja nieukończona)

V6 addytywnie zachowuje kolumny etapu 1, UUID i treść; kopiuje opis i daty
 do nowych pól. Starsze rekordy bez właściciela pozostają DRAFT.
V7 znajduje się wyłącznie w db/demo (dev/test): przypisuje dwa znane UUID
konta demonstracyjnego bez hasła i tożsamości logowania. Nie przypisuje
wypraw pierwszemu zalogowanemu użytkownikowi. Nieznane starsze rekordy
wymagają osobnej, jawnej decyzji o właścicielu.
Migracje są początkiem pracy: dotychczasowy model ORM i API nadal używają
kolumn etapu 1. Przed ukończeniem etapu trzeba zmienić ograniczenia starych
kolumn umożliwiając niekompletne szkice oraz wdrożyć walidację publikacji.

## 2026-11-14 — backend cyklu życia wypraw

- Zachowano V6/V7 bez przepisywania. V8 usuwa NOT NULL ze starych pól
  i poszerza język treści; stare kolumny/dane pozostają. V9 tylko dev/test
  publikuje demonstracyjne rekordy z dodatkowymi warunkami, aby stare
  publiczne strony działały. Nie tworzy hasła ani tożsamości logowania.
- Nowe zapisy używają nowych pól; publiczne aliasy description,
  startDate/endDate zachowują kompatybilność. organizer jest minimalnym
  publicznym DTO albo null dla demonstracyjnego konta bez profilu.
- Jeden serwis transakcyjny zapisuje wyprawę i lokalizacje. Blokada
  użytkownika serializuje zapisy, kontrolę kontaktów i limitów;
  @Version i obowiązkowe version odrzucają stary formularz przez 409.
  Aktualizacja samej trasy też aktualizuje znacznik wyprawy i wersję.
- Publikacja korzysta z rzeczywistych flag ProfileService; edycja OPEN
  sprawdza kompletność ogłoszenia. CLOSED nie jest edytowalne ani otwierane
  ponownie. Limity 3/dzień UTC i 5 OPEN są konfigurowalne.
- Publiczna lista: OPEN/VISIBLE/aktywny organizator. Szczegóły dopuszczają
  CLOSED. Szkice, HIDDEN i nieaktywne konta dają 404. Jawne DTO nie
  zawierają encji, kontaktów ani e-maila logowania.
- Test migracji używa dwóch osobnych baz PostgreSQL i Flyway
  (od zera oraz target V2 → latest), bez clean i bez usuwania baz.
  Nazwy pozostawionych baz są wypisywane w logu testu.

## 2026-11-14 — prywatny edytor wypraw

- /my-trips oraz /my-trips/edit?id=UUID (i warianty /en) mają ClientOnly,
  noindex i no-store. Dane są lokalnym stanem komponentu, bez SSR payloadu.
  Pusty edytor nie tworzy rekordu. Pierwszy zapis zamienia URL na UUID;
  kolejne zapisy używają PATCH i wersji z odpowiedzi.
- Publikacja to zapis, następnie POST publish. Po odmowie publikacji
  zapisany szkic pozostaje pod tym samym UUID. Bez automatycznych retry.
  Pola kompletności są wymagane dopiero przy publikacji lub edycji OPEN.
- Konflikt nie nadpisuje formularza. Jawne przeładowanie ostrzega, że
  zastąpi wpisane dane. Zamknięcie działa na zapisanej wyprawie; potwierdzenie
  informuje również o niezapisanych zmianach. CLOSED jest tylko do odczytu.
- Kody krajów ISO są lokalną listą; nazwy PL/EN pochodzą z Intl.DisplayNames.
  Języki i style współdzielą istniejący słownik profilu.
- Publiczne szczegóły pokazują status, aby link do CLOSED był czytelny.
  Nie zmieniano publicznych filtrów, paginacji, adresów ani SEO.

## 2026-11-14 — wyszukiwanie i adresy etapu 4

- GET /trips zwraca kopertę items,total,page,size. Wcześniej nie było
  konwencji paginacji; wybieramy numerację od 1. Rozmiar poza 1–50,
  niepoprawny kraj/styl i odwrócony zakres dają 400 INVALID_SEARCH.
- Parametryzowany SQL: EXISTS dla kraju, ANY dla tablicy stylów,
  wspólne warunki licznika i wyników. Przedziały domknięte; paginacja
  oraz sortowanie published_at DESC,id DESC są wykonywane w bazie.
- Slug wyliczamy deterministycznie z aktualnego tytułu w DTO, bez
  przebudowy starych danych. UUID identyfikuje rekord. Zmiana tytułu
  automatycznie zmienia slug, stary URL przekierowuje po kontroli widoczności.
- Kanoniczna wersja treści EN: /en/trips, pozostałe języki: /pl/wyprawy.
  Drugi wariant UI ma ten sam canonical; nie dodajemy hreflang do treści
  autora. Origin canonical: runtimeConfig.public.siteUrl, lokalnie localhost.
- Stare / i /en nadal udostępniają listę dla zgodności; nowe lokalizowane
  listy są pod /pl/wyprawy i /en/trips. Pełna sitemap i końcowe SEO: etap 7.

## 2026-11-14 — zgłoszenia i kontakty (etap 5)

- V10 dodaje applications z UNIQUE(trip_id,applicant_id). Zgłoszenie
  można wysłać raz, także po odrzuceniu/wycofaniu nie jest tworzone ponownie.
  Wiadomość to prywatny plain text, 1–2000 znaków. Limit: 20/dzień UTC.
- Wszystkie zmiany zgłoszenia blokują rekord wyprawy. Akceptacja po
  blokadzie odświeża zgłoszenie i liczy ACCEPTED + organizator. Ta sama
  blokada obejmuje edycję limitu miejsc i zamknięcie. Zamykanie odrzuca
  PENDING w tej samej transakcji; ACCEPTED pozostają.
- first_accepted_at w trips trwale oznacza pierwszą akceptację. Samo
  decided_at nie wystarcza, ponieważ występuje także przy odrzuceniu.
  Pole nie jest usuwane po wycofaniu; kraje, daty i budżet pozostają
  zablokowane, liczba miejsc może jedynie wzrosnąć.
- Kontakty są wyliczane z aktualnej relacji dla konkretnej wyprawy,
  bez kopiowania do applications. Odczyt transakcyjny sprawdza VISIBLE,
  opublikowany stan i aktywność obu kont. CLOSED zachowuje relację.
  Administrator nie dostaje wyjątku. Wyłącznie organizer ↔ ACCEPTED.
- Prywatne DTO zgłoszenia zawiera wiadomość; publiczni uczestnicy
  otrzymują wyłącznie istniejący PublicProfile. ClientOnly dla wiadomości
  i kontaktów; publiczna lista uczestników korzysta z SSR. Proxy
  przepuszcza tylko jawne endpointy/metody. Prywatne odpowiedzi no-store.

## 2026-11-15 — zgłoszenia nadużyć i moderacja

- V11 przechowuje reports i nieusuwalny przez API audyt moderation_actions.
  Dokładnie jeden publiczny cel jest walidowany w serwisie; URL musi być
  wewnętrzną ścieżką do tego UUID, bez query/fragmentów/obcego hosta.
  Kategorie: SPAM, HARASSMENT, FRAUD, UNSAFE, OTHER. Opis 1–4000 znaków,
  imię anonimowego zgłaszającego 1–120 i poprawny e-mail do 254 znaków,
  potwierdzenie dobrej wiary. Reporter zalogowany zawsze pochodzi z sesji.
- Wszystkie zapisy wymagają CSRF/Origin. Limit raportów 5/h/IP, osobny
  limit wydania lokalnego tokenu 20/h/IP. Stosujemy dotychczasowy limiter
  procesu i zaufany adres połączenia, bez akceptowania X-Forwarded-For.
  Lokalny proxy powoduje współdzielenie limitu IP; restart resetuje licznik.
- Brak wcześniejszej integracji Turnstile. Adapter używa oficjalnego
  Siteverify i sprawdza success, hostname z auth.frontend-url oraz action
  report. Błędy sieci/konfiguracji/tokenów nie przepuszczają raportu.
  https://developers.cloudflare.com/turnstile/get-started/server-side-validation/
- Dev/test domyślnie używa jawnego symulatora: losowy token wydany przez
  serwer, jeden odczyt, ważność 5 min, maks. 1000 wpisów. Nie jest to
  zabezpieczenie antybot dla internetu. LaunchMode.NORMAL odrzuca lokalny
  tryb przy inicjalizacji. Poza dev/test brak kluczy nie pozwala zgłaszać.
- ADMIN jest sprawdzany w backendzie przy każdej operacji; UI nie stanowi
  zabezpieczenia. Panel pokazuje cel (tytuł/plan lub publiczny profil),
  opis raportu i status, ale nie profile_contacts, e-mail logowania ani
  dane kontaktowe anonimowego zgłaszającego. Dane anonimowego raportu
  pozostają w tabeli i służą wysłaniu informacji o rozstrzygnięciu.
- Hide/unhide zmienia tylko moderation_status; CLOSED pozostaje CLOSED.
  Block/unblock używa users.status. Block usuwa wszystkie sesje, unblock
  ich nie odtwarza. DELETION_PENDING nie może zostać przypadkiem odblokowane.
  Administrator nie moderuje własnego konta.
- Każda decyzja zapisuje aktora, cel, akcję, uzasadnienie i czas.
  Rozstrzygnięcie raportu jest odrębne od ukrycia/blokady; brak automatycznego
  kasowania treści. Powiadomienie e-mail po commit: właściciel moderowanego
  celu lub zgłaszający po rozstrzygnięciu. Lokalnie Mailpit; awaria wysyłki
  nie cofa decyzji, nie ma jeszcze trwałej kolejki ponowień.
- Roli ADMIN nie można uzyskać przez publiczne API. Właściciel nadaje ją
  lokalnie konkretnemu UUID SQL-em. E2E wymaga E2E_SETUP_ADMIN=1, tworzy
  nowe konto i nadaje rolę tylko jemu; finally przywraca USER, bez usuwania
  kont, raportów i audytu. Brak konta admina z hasłem w seedzie.

## 2026-11-18 — początek etapu 7: fizyczne usunięcie konta

Usunięcie na żądanie zalogowanego użytkownika odbywa się od razu, w jednej
transakcji, przez POST /api/v1/auth/delete-account chroniony Origin/CSRF.
UI wymaga zaznaczenia potwierdzenia. Usuwamy własne wyprawy, aplikacje
własne i do własnych wypraw oraz dane kaskadowo zależne od konta.
Raporty powiązane z kontem (także decyzją moderatora) i audyt są usuwane,
ponieważ mogą zawierać dane osobowe w tekście; nie ustanowiono wyjątku
retencji dowodów nadużyć. Nie jest to mechanizm wyszukiwania wzmianek
w dowolnym tekście innych użytkowników. Retencja okresowa pozostaje do realizacji.

## 2026-11-18 — etap 7A: zadania usuwania i retencja

Ta decyzja zastępuje wcześniejszy wariant natychmiastowego kasowania oraz
usuwania całych powiązanych raportów. DELETE /api/v1/me wymaga aktywnej
sesji, Origin/CSRF oraz potwierdzenia ważnego 300 sekund w tej samej sesji.
Hasło sprawdzamy ponownie, z limitem prób. OIDC sprawdza issuer/subject
istniejącej tożsamości, powiązanie przepływu z sesją i świeże auth_time.
Brak auth_time lub inna tożsamość oznacza odmowę. max_age=0 żąda świeżego
uwierzytelnienia u dostawcy; rzeczywisty Google wymaga osobnego odbioru.

Żądanie atomowo ustawia DELETION_PENDING, usuwa wszystkie sesje i tworzy
trwały deletion_jobs. Uproszczony model zadania: obecność oznacza pending,
blokada użytkownika zastępuje RUNNING; po udanym fizycznym kasowaniu FK
usuwa zadanie. Błąd wycofuje całą transakcję konta; next_attempt_at odsuwa
ponowienie o godzinę. Restart nie usuwa kolejki. Worker przetwarza do 50
kont na przebieg, co godzinę, w osobnej transakcji per konto. Wymagane
jest działanie lokalnej aplikacji; przed produkcją potrzebny jest alarm
na zadania starsze niż 7 dni. Nie zapisujemy danych osobowych w logu błędu.

Fizycznie usuwane: użytkownik (email i hash), profil, kontakty, tożsamości,
sesje, tokeny, jego aplikacje z wiadomościami, własne wyprawy, lokalizacje
oraz wszystkie aplikacje do tych wypraw. FK i transakcja chronią spójność.
Blokady i ponowny odczyt ACTIVE serializują zapis profilu/wyprawy,
akceptację zgłoszenia oraz żądanie kasowania. Zgłoszenia do usuniętej
wyprawy znikają z listy; istniejący otwarty widok obsługuje odpowiedź 404.

Powiązane raporty (reporter/target/resolver, własna wyprawa lub zgodny email
anonimowego reportera) tracą wszystkie identyfikatory użytkowników i celu,
nazwę/email reportera oraz URL. Opis i uzasadnienie zastępuje [removed].
Powiązany audyt traci identyfikatory osób/celu i całe uzasadnienie.
Pozostają UUID sprawy/akcji, powiązanie akcji ze sprawą, kategoria, status,
good_faith, typ akcji i daty — minimalny przebieg obsługi moderacji.
Nie próbujemy automatycznie rozpoznawać osoby w niepowiązanych cudzych
tekstach: takie żądanie wymaga wskazania treści i ręcznej minimalizacji.
Zakończone raporty: 12 miesięcy od resolved_at. Audyt: 12 miesięcy od
utworzenia decyzji/akcji. OPEN wymaga rozpatrzenia przez administratora;
nie ustanawiamy automatycznego przedłużenia zakończonych spraw.

Daty podróży interpretujemy w Europe/Warsaw. OPEN z date_to < dzisiaj
zamyka wspólna reguła z zamykaniem ręcznym, odrzucając PENDING.
CLOSED usuwamy dopiero gdy date_to < dzisiaj minus 12 miesięcy.
Każda grupa porządkowania ma limit 50 rekordów. Sesje/tokeny wygasłe
oraz tokeny zużyte sprzątane są co godzinę (częściej niż minimum w planie).
Konfiguracja: privacy.batch-size, privacy.trip-months,
privacy.moderation-months, privacy.cleanup-interval,
privacy.reauthentication-seconds. Wartości domyślne: 50, 12, 12, 1h, 300.

Logi: aplikacja używa konsoli, brak zarządzanego pliku i gwarancji 14 dni
dla zapisu terminala/IDE. Etap 9 musi skonfigurować 14-dniowe wygaszanie
logów wszystkich warstw, z wyłączeniem haseł, tokenów, kontaktów i wiadomości.
Backupy: lokalny wolumen pozostaje; brak produkcyjnych kopii w tym etapie.
Etap 9: 7 kopii dziennych + 4 tygodniowe (maks. ok. 35 dni), osobny minimalny
rejestr wykonanych usunięć przez czas życia kopii i obowiązkowe ponowienie
usunięć po restore, przed otwarciem ruchu. Bieżąca kolejka nie zastępuje
tego rejestru. Test odtworzenia i kontroli usunięć jest bramką wdrożenia.

## 2026-11-19 — lokalne dokumenty, cookies i indeksowanie

Rozszerzonemu regulaminowi nadano wersję local-draft-2. Nowe rejestracje
hasłem i Google wymagają tej wersji. Historyczne akceptacje zachowują
dotychczasową wartość. Link do polityki jest osobny od checkboxa regulaminu.
Lista opcjonalnych integracji jest pusta. Ustawienia stają się aktywne
po dodaniu integracji, której loader musi respektować zgodę i jej cofnięcie.

Mapa witryny pobiera wyłącznie ID, slug, język treści i datę aktualizacji
widocznych OPEN/CLOSED aktywnych autorów. CLOSED pozostaje kanonicznym
publicznym zasobem do usunięcia przez retencję. Odpowiedź mapy ma no-store.
Listy PL/EN i strony informacyjne mają własne canonical i hreflang.

## Odbiór etapu 1 — odporność na restart i prezentacja wypraw

- Pula Agroal sprawdza połączenie JDBC przy każdym wypożyczeniu. Oznacza to koszt walidacji również przy zdrowej bazie. W lokalnym MVP priorytet ma poprawny pierwszy odczyt po restarcie PostgreSQL.
- Wybór, filtr i zapis kraju mają wspólny identyfikator ISO 3166-1 alpha-2. Lokalny słownik zawiera 249 kodów, grupy geograficzne i aliasy wyszukiwania. Nazwy krajów pobieramy z lokalnego Intl.DisplayNames dla PL i EN. Nazwy kontynentów są zapisane jawnie, ponieważ obsługa numerycznych kodów regionów różni się między przeglądarką a Node.
- Na potrzeby kart przypisujemy jeden kontynent do kraju lub terytorium. Rosję pokazujemy w Europie, Turcję, Kazachstan, Gruzję, Armenię, Azerbejdżan i Cypr w Azji, Egipt w Afryce. Terytoria mają własne wpisy, np. Grenlandia należy na karcie do Ameryki Północnej, a Gujana Francuska do Południowej. To konwencja prezentacji. Powtarzające się kraje i kontynenty pokazujemy raz, w kolejności pierwszego wystąpienia.
- Pole remainingPlaces w publicznych szczegółach korzysta z tej samej reguły co zapis zgłoszenia. Organizator i każda zaakceptowana osoba zajmują po jednym miejscu. Ostateczna kontrola dostępności przy zapisie nadal odbywa się w transakcji backendu.

## 2026-11-25 — rozszerzenie produktu przed zamkniętą betą

- Na podstawie badań autora rozszerzamy plan o dobór towarzystwa, stopniowe budowanie zaufania i przygotowania do wyjazdu. Znaczenie relacji dla głównej grupy docelowej oraz wpływ porównań i checklisty na decyzję o wyjeździe to hipotezy do sprawdzenia w wywiadach podczas bety. Zachowujemy opcjonalność preferencji i samodzielny wybór.
- Najpierw kończymy odbiór 1–7B. Etap 8 rozwijamy lokalnie w obecnym modularnym monolicie. Hosting i beta otrzymują numer 9.
- Potwierdzamy konkretną informację o koncie. Opinie dotyczą doświadczeń zadeklarowanych przez obie strony. Porównania pokazują jawne wartości bez automatycznej oceny bezpieczeństwa człowieka.
- Rozmowa przez REST jest możliwa przed decyzją. Rezerwacja miejsca, wzajemna akceptacja wersji ustaleń, jednostronna zgoda na ujawnienie kanału kontaktowego i powyjazdowa deklaracja to odrębne decyzje. Blokada odbiera dostęp. Moderator otrzymuje ograniczony materiał powiązany ze sprawą.
- Prywatna checklista pozostaje pod kontrolą uczestnika. Kosztorys służy uzgodnieniu szacunku na osobę w PLN. Reguły migracji, uprawnień i odbioru opisano w [planie](PLAN.md).
- Autor przed implementacją zatwierdzi okres historii rozmów i zakres dowodu, czas rezerwacji bez potwierdzenia, widoczność preferencji i historii oraz dzielnik kosztów. Przed betą zatwierdzi procedury moderacji, treść dokumentów i budżet usług.

## Wspólny przebieg Google OIDC po odbiorze 2B — 26 listopada 2026

Oba formularze rozpoczynają ten sam przebieg z wyborem konta przez `prompt=select_account`. Zastępuje to wcześniejszą decyzję o trybach login/register. Istniejąca aktywna tożsamość issuer + subject otrzymuje sesję w callbacku. Dla nowej tożsamości zgoda następuje po powrocie od dostawcy. Backend przechowuje zweryfikowane dane w pamięci do końca dziesięciominutowej próby. Cookie HttpOnly wiąże ją z przeglądarką, a identyfikator potwierdzenia wiąże decyzję z formularzem tej konkretnej próby. POST z poprawnym Origin i CSRF jednorazowo zużywa stan przy zgodzie lub rezygnacji. Przy akceptacji transakcja ponownie sprawdza tożsamość i e-mail oraz zapisuje konto, tożsamość, wersję i czas zgody oraz sesję. Ponowne uwierzytelnienie przy usuwaniu konta zachowuje powiązanie z bieżącą sesją, dotychczasową tożsamością i czasem uwierzytelnienia.

## Jawne powiązanie Google z kontem lokalnym — uwaga 3 do etapu 2B

Po zweryfikowanym callbacku konflikt adresu wskazuje kandydata do połączenia. Druga ścieżka zaczyna się w ustawieniach konta lokalnego i jest związana z jego konkretną sesją. W obu przypadkach wymagamy aktualnego hasła docelowego użytkownika. W ustawieniach dopuszczamy inny zweryfikowany adres Google, jeśli jest wolny w aplikacji. Podstawowy adres Travel Buddy zostaje zachowany. Jedno konto może mieć jedną tożsamość Google, identyfikowaną przez issuer i subject.

Magazyn prób wiąże zweryfikowaną tożsamość z UUID konta, wersją hasła, ciasteczkiem przeglądarki i jednorazowym potwierdzeniem. Ważność wynosi maksymalnie 10 minut od startu. Rezygnacja i przejście do odzyskiwania hasła zużywają próbę. Po zmianie hasła poprzednie potwierdzenie jest nieważne. Błędne hasło pozwala ponowić próbę w granicach limitów IP i konta. POST wymaga Origin i CSRF. Transakcja blokuje tożsamość i użytkownika, ponownie sprawdza status, właściciela, hasło i dostępność powiązania, dopisuje identity i tworzy sesję. W ścieżce ustawień zastępuje sesję inicjującą. Schemat z V4 ma już oba potrzebne ograniczenia unikalności. Profil, kontakty, wyprawy, zgłoszenia i historia zachowują dotychczasowe klucze.

### Poprawki odbiorowe etapu 4 — 29 XI 2026

Organizator może przywrócić OPEN do DRAFT do pierwszego zgłoszenia. Blokada wiersza wyprawy szereguje tę operację ze zgłoszeniem. Flaga historii zachowuje informację również po usunięciu zgłaszającego. Ponowna publikacja wymaga pełnej walidacji. Wyszukiwanie interpretuje parametr country jako oddzielone przecinkami kody ISO połączone operatorem OR wewnątrz EXISTS.

Liczba osób obejmuje organizatora i mieści się w zakresie 2–32767. Nowe kwoty PLN są dodatnie, z dokładnością do grosza. V14 zachowuje historyczne zera do korekty przez organizatora, V15 aktualizuje dwa kontrolowane ogłoszenia demonstracyjne. Przed migracją w bazie ręcznej wykryto 2 z 2 rekordów z zerem.

PhotoStore zapisuje wyłącznie przeskalowane obrazy JPEG, bez metadanych wejścia. PostgreSQL przechowuje identyfikator awatara i uporządkowaną tablicę maksymalnie pięciu zdjęć wyprawy. Usunięcie rekordu lub zastąpienie zdjęcia od razu odbiera dostęp przez API. Co godzinę zadanie usuwa niepowiązane pliki starsze niż godzina, także po wycofanym zapisie. Każdy schemat otrzymuje własny katalog. Zdjęcie profilowe jest opcjonalne i nie potwierdza tożsamości.

Przy edycji opublikowanego ogłoszenia z historycznym zerem formularz pomija niezmienioną granicę w PATCH. Organizator może zmienić inne dozwolone pola. Jawne przesłanie zera jest błędem. Blokada warunków po pierwszej akceptacji obejmuje również taki historyczny budżet. Przy ponownej publikacji obie granice muszą być dodatnie.

## 2 XII 2026 — poprawki odbiorowe etapu 5

Publiczny spis uczestników zawiera profile. Prywatną listę z kontaktami pobiera zalogowany klient dla jednej wyprawy. Nowe zgłoszenie przekazuje zgodę z formularza. Zgłoszenie bez tej zgody, również historyczne, zachowuje dotychczasowy zakres organizator–uczestnik. Osoba przyjęta wcześniej może rozszerzyć zgodę w prywatnym widoku danej wyprawy. Zgoda dotyczy jednej próby udziału.

Po wycofaniu oczekującej prośby można złożyć kolejną z nową wiadomością. Odrzucenie i rezygnacja po przyjęciu są ostateczne. Częściowy indeks chroni jedną blokującą próbę, a pierwotny rekord pozostaje w historii do usunięcia zgodnie z retencją.

Wyprawa z zaakceptowanymi uczestnikami ma jedną prywatną propozycję opartą na wersji wyprawy. Zastąpienie propozycji tworzy nową rewizję i nowy zestaw głosów. Negatywna decyzja, anulowanie, zmiana składu i zamknięcie kończą propozycję bez modyfikowania publicznej treści. Limit miejsc można zmienić od razu w granicach zajętości. Zmiana limitu unieważnia propozycję opartą na poprzedniej wersji. Akceptacja wszystkich uczestników stosuje nową treść atomowo.

### Do przemyślenia

- **8C** — komu i kiedy udostępniać kontakty po wprowadzeniu komunikatora?
- **8C** — czy po uruchomieniu czatu grupowego zewnętrzne kanały powinny być udostępniane wyłącznie z inicjatywy użytkownika?
- **8D** — czy moment ujawnienia kontaktu powiązać ze wzajemnym potwierdzeniem wyjazdu?
- **8C/8H** — jak powinny wyglądać panel organizatora i prywatna grupa po zmianie UI?
- **8D/8H** — jak wykorzystać wersje ustaleń w planowaniu, prezentować zmiany dużej grupie, powiadamiać o nich i określać ich istotność? Wymaga dalszej walidacji UX.

## 3 grudnia 2026 — uwagi 15–23 etapu 5

Wspólny formularz wysyła profil i opcjonalne kontakty przez PATCH /api/v1/me. Blokada użytkownika, wersja profilu oraz jedna transakcja chronią obie części. Starsze operacje profilowe i kontaktowe pozostają dostępne. Osobny zapis kontaktów aktualizuje wersję istniejącego profilu.

Publiczna lista używa pełnego DTO profilu. Prywatna karta pobiera dane po zamontowaniu przez chronione API grupy. GET /me/trips zwraca role ORGANIZER i PARTICIPANT. Akceptacja dodaje uczestnikowi wyprawę, rezygnacja usuwa ją z tego widoku i zachowuje zapis zgłoszenia.

Zwiększenie limitu przy zaakceptowanym uczestniku jest polem propozycji. Zmniejszenie do granicy zajętości działa bezpośrednio i unieważnia wcześniejszą rewizję. Przy jednoczesnej edycji treści i zmniejszeniu limitu nowa propozycja treści opiera się na wersji po zmniejszeniu. Zwiększenie i inne proponowane zmiany wchodzą w życie w jednej transakcji po ostatniej zgodzie.

Migracja V22 dodaje historię oddanych głosów według rewizji i głosującego. Istniejące pozytywne głosy aktywnych rewizji zachowuje bez przypisywania im fikcyjnej daty. Nowa rewizja ma osobny komplet głosów. Organizator widzi listę decyzji aktywnej rewizji.

Tabela notifications wiąże odbiorcę, wyprawę, typ i UUID zdarzenia z datą powstania i odczytu. Wyzwalacz przy dodaniu lub usunięciu propozycji zapisuje zdarzenie w tej samej transakcji, również przy unieważnieniu przez zmianę składu. Uczestnicy dostają nową propozycję, a organizator i zaakceptowani uczestnicy otrzymują wynik. Ograniczenie UNIQUE chroni przed powtórzeniem. Klucze obce usuwają wpisy przy usunięciu odbiorcy lub wyprawy, także w ramach retencji wypraw. Historia decyzji podlega temu samemu cyklowi życia. Dzwonek odświeża REST przy otwarciu i co 30 sekund. Odczyt wymaga sesji, zapis dodatkowo Origin i CSRF. Rozszerzenie dla następnych etapów wymaga zdefiniowania nowego zdarzenia, jego odbiorców i etykiet PL/EN.

## 7 grudnia 2026 — odbiór 7B: poprawki zgodności z późniejszymi etapami

Strona publicznej listy uczestników ma `noindex`, tak jak profile. Link do polityki prywatności w formularzu rejestracji otwiera nową kartę, tak jak regulamin. Komunikat zamykania wyprawy informuje, że szczegóły pozostają publiczne z oznaczeniem „Zamknięta”. Teksty dokumentów i wersja `local-draft-2` pozostają bez zmian; uzupełnienie o zdjęcia, powiadomienia, propozycje i dane zgłaszającego czeka na decyzję autora, a starsze konta zachowają poprzednią wersję. W profilu dev SMTP przedstawia się jako `localhost`, bo lokalne rozwiązywanie nazwy hosta macOS opóźniało pierwszy e-mail o ok. 5 s.

## 7 grudnia 2026 — etap 8A2 (draft przed odbiorem MVP)

`phone_verifications` trzyma jeden wiersz na konto: oczekujący numer z kodem (skrót SHA-256 z identyfikatorem użytkownika, licznik prób, termin) oraz potwierdzony numer (HMAC-SHA256 z sekretem `PHONE_HMAC_SECRET` i dwie ostatnie cyfry). Wysłanie nowego kodu nie odbiera obecnej etykiety. Częściowy UNIQUE na potwierdzonym HMAC gwarantuje jeden numer na konto. Błędna próba jest zapisywana, bo potwierdzenie zwraca wynik zamiast rzucać wyjątek w transakcji. Odrzucona próba z zajętym numerem liczy się do limitu wysyłek, co utrudnia sprawdzanie, czy numer jest w serwisie. `AuthCleanup` usuwa wygasłe kody, a usunięcie konta kasuje wiersz kaskadowo. Adapter `SmsSender` ma tryb `mailpit` (dev, test) i `none` (domyślny, odmawia wysyłki). Furtka D1: wymóg telefonu dla organizatorów wymagałby jednej reguły w `TripService` obok `EmailVerification.require`.


Weryfikacja korzysta z `auth_tokens` z celem `EMAIL_VERIFY` (V23), z tymi samymi zasadami co reset: skrót SHA-256, token w fragmencie URL, blokada użytkownika przed tokenem, ważność 24 h, nowy link unieważnia poprzednie, limit 3 wysyłek na godzinę na konto. Reset hasła unieważnia teraz tylko tokeny resetu. Wcześniej oznaczał jako zużyte wszystkie tokeny użytkownika, co po 8A1 kasowałoby też link weryfikacyjny.

Odstępstwo od PLAN-8 §6.1: bez tabeli `account_verifications`. Etykiety wynikają bezpośrednio z `users.email_verified_at`, co jest prostsze i nie wymaga synchronizacji projekcji. 8A2 doda etykietę `PHONE` z własnej tabeli weryfikacji telefonu, a wspólna lista `verifications` w DTO pozostaje bez zmian dla frontendu.

Wymóg potwierdzenia sprawdza serwer (`EmailVerification.require`) przy publikacji i nowym zgłoszeniu; 8C doda wiadomości. Przełącznik `auth.email-verification.required` jest domyślnie włączony, a w dev wyłączony do czasu zakończenia ręcznych odbiorów MVP. Po odbiorze należy usunąć `%dev` z application.properties. Profil publiczny pokazuje `memberSince` w formacie rok-miesiąc (strefa Europe/Warsaw) i listę `verifications`, bez adresu.


Na prośbę autora 8.0 zrealizowano przed zakończeniem odbioru MVP i oznaczono jako draft w STATUS.md. Nazwa produktu pochodzi z `app.name` (`APP_NAME`) i `runtimeConfig.public.appName` (`NUXT_PUBLIC_APP_NAME`), a i18n używa `{appName}` przekazywanego jawnie w miejscach wywołania. Nie wstrzykujemy go globalnie, żeby nie zależeć od leniwego ładowania słowników. Adres nadawcy poczty w dev pozostaje `no-reply@travel-buddy.test`; prawdziwy adres i nazwa nadawcy przychodzą w etapie 9.

`NotificationService.notify` wymaga istniejącej transakcji (`MANDATORY`), pomija nieaktywnych odbiorców i nieistniejące wyprawy, a powtórzenie zdarzenia jest no-opem dzięki UNIQUE z V22. Triggery propozycji pozostają bez zmian. `shared.Vocabulary` przejęło walidację list kodów z ProfileService bez zmiany zachowania. TripService zachował własną walidację stylów, bo liczy limit przed deduplikacją; ujednolicenie nastąpi w 8B razem z nowymi polami. Komponent wyboru kodów we frontendzie i tablica linków dzwonka powstaną w 8B i 8C, gdy pojawią się pierwsi użytkownicy, żeby nie dodawać nieużywanego kodu.

Polityka prywatności PL/EN opisuje teraz zdjęcia (kopia JPEG do 1600 px bez metadanych, widoczność jak zasób, sprzątanie nieużywanych plików), powiadomienia, propozycje i historię decyzji oraz dane zgłaszającego. Zmiany regulaminu z tej zaległości wejdą z `local-draft-3` w 8C (D13).

## 7 grudnia 2026 — plan etapów 8A–8H

Szczegółowy plan w `docs/PLAN-8.md`, oparty na odpowiedziach autora w `docs/PLAN-8-PYTANIA.md` i FigJam. Przyjęte: istniejące propozycje i głosowania stają się mechanizmem wersji ustaleń (bez drugiego systemu); niepotwierdzony e-mail blokuje publikację, zgłoszenie i wiadomość; preferencje z widocznością per pole (publiczne / tylko do porównań); rozmowy wyłącznie 1:1 przy zgłoszeniu z odpytywaniem REST, czat grupowy jako pierwszy punkt Fazy 2; neutralny komunikat dla zablokowanego; rezerwacja wygasa po 7 dniach bez potwierdzenia; organizator może usunąć uczestnika z powodem z listy, bez wpływu na reputację; kontakt zawsze wymaga zgody właściciela na kanał, także wcześniej z jego inicjatywy; opinie z tagami, double-blind, okno 14 dni, bez gwiazdek; porównanie bez wyniku, do 5 kandydatów; kosztorys dzielony przez jawny dzielnik w wersji ustaleń, publiczny, przygotowania tylko dla grupy. Zakres rozszerzono o 8.0, 8A2 (telefon), 8D2 (skład, lista oczekujących, przekazanie roli) i 8H2 (księga rozliczeń). Decyzje D1–D15 (`docs/PLAN-8-DECYZJE.md`, §3 planu) autor podjął tego samego dnia. Bez wspólnego wskaźnika zaufania, tylko osobne oznaczenia. Telefon opcjonalny, a wymóg telefonu dla organizatorów do rozważenia po becie. Weryfikacja dokumentu poza etapem 8, z kontraktem niezależnym od dostawcy. Płeć poza etapem 8, a warunki udziału w jednym komponencie, żeby dodać ją bez przebudowy. Po potwierdzeniu składu ubytek uzupełnia zastępstwo zatwierdzane przez pozostałych, a spadek poniżej minimum uruchamia doradcze głosowanie grupy (zastępca / mniejszy skład / nowy termin / anulowanie), wykonywane istniejącymi propozycjami. Opisowe zmiany wyprawy bez głosowania, warunki składu zawsze przez głosowanie. Kamper/van w transporcie i noclegu. Brak danych kontaktu alarmowego. Księga rozliczeń wielowalutowa, budżet w PLN. Regulamin `local-draft-3` w 8C i `local-draft-4` w 8F; zaległość dokumentów z 7B w 8.0 i 8C. Kontakty 14 dni po wyjeździe. Deklaracja spotkania na żywo albo online.

## 8 grudnia 2026 — etap 8B część 1: preferencje profilu (draft przed odbiorem MVP)

Odstępstwo od PLAN-8 §7.3: preferencje z §7.2 (11 pól) trzymamy w jednej kolumnie `traveler_profiles.preferences jsonb NOT NULL DEFAULT '{}'` (V25) zamiast w osobnych kolumnach. Wszystkie pola są opcjonalne, nie służą do filtrowania wypraw i są czytane tylko w całości z profilem, więc jedna kolumna upraszcza migrację, encję i DTO. Słownik, limity list i skalę 1–5 sprawdza `profiles.Preferences` w API (nieznany klucz → `400 INVALID_PREFERENCES`, zła wartość → `400 INVALID_PREFERENCE_<POLE>`); w bazie jest tylko CHECK, że wartość jest obiektem. Zapis normalizuje dane: `null`, pusta lista i brak klucza oznaczają „nie podano”, duplikaty na listach są usuwane. Encja mapuje kolumnę jako `String` z `@JdbcTypeCode(SqlTypes.JSON)`. Gdyby porównanie w 8G wymagało zapytań po pojedynczych polach, można dodać indeks wyrażeniowy albo wydzielić kolumny osobną migracją.

Widoczność per pole: `public_preferences text[]` zawiera kody pól jawnych. Pusta lista (domyślna, także dla starych profili) oznacza, że żadna preferencja nie jest publiczna. Publiczne DTO (`GET /profiles/{id}`) zawiera tylko pola z tej listy (`Preferences.visible`). Pola „tylko do porównań” widzi właściciel w `GET /me`; dostęp organizatora pojawi się dopiero z porównaniem kandydatów w 8G. Istniejące style, języki i bio pozostają publiczne jak dotąd.

Style podróży (D5): nowy słownik 8 kodów (`ProfileService.STYLES`). `comfort` jest archiwalny (`LEGACY_STYLES`): profil lub wyprawa, które już go mają, mogą go zachować przy zapisie, ale nie można go wybrać na nowo ani przywrócić po usunięciu. Wyszukiwarka nadal przyjmuje `style=comfort`, żeby stare linki działały. Frontend pokazuje w edytorze tylko style wybieralne plus archiwalny styl już zapisany w rekordzie.

Polityka prywatności PL/EN ma akapit `legal.preferences`: zakres pól, wybór „publiczne / tylko do porównań”, domyślnie niejawne, przyszły odbiorca porównań (organizator wyprawy, do której użytkownik się zgłosi) i usuwanie z kontem.

## 8 grudnia 2026 — uwagi 1–12 z odbioru etapu 6

Wdrożone: uwagi 2–9, 11 i 12. Uwagi 1 i 10 mają tylko decyzję; wdrożenie po akceptacji autora jako osobne zadanie.

### Panel moderacji (uwagi 2–6, 8, 11)

- Zakładki „Wyprawy” i „Użytkownicy” oraz dwa **niezależne** filtry: status zgłoszenia (Otwarte, Rozstrzygnięte, Oddalone, Wszystkie) i **bieżący** stan celu. Dla wypraw: Wszystkie, Widoczne, Ukryte. Dla kont: Wszystkie, Aktywni, Zablokowani. Filtry łączą się (iloczyn), np. „otwarte zgłoszenia dotyczące zablokowanych kont”. Filtr stanu dotyczy celu, nie zgłoszenia. Zakładka i filtry są w parametrach URL (`?tab=users&status=OPEN&target=BLOCKED`). API: `GET /api/v1/admin/reports?type=TRIP|USER|ALL&status=…&target=…`. Niedozwolone połączenie (np. `USER` + `HIDDEN`) daje 400. Raporty usuniętego celu (oba identyfikatory puste) pojawiają się w obu zakładkach, tylko przy stanie „Wszystkie”. Filtrowanie odbywa się w pamięci po odczycie raportów danego statusu; przy dużej liczbie raportów trzeba przenieść je do SQL.
- Przyciski działań zależą od stanu celu: widoczna wyprawa ma aktywne tylko „Ukryj”, ukryta tylko „Przywróć”, aktywne konto tylko „Zablokuj”, zablokowane tylko „Odblokuj”. Nieaktywny przycisk jest wyszarzony, ma podpowiedź i tekst pod przyciskami. Backend niezależnie odrzuca zmianę na ten sam stan: 409 `TARGET_STATE`, bez audytu i bez e-maila.
- Każde działanie (ukryj, przywróć, zablokuj, odblokuj, rozstrzygnij, oddal) przechodzi przez wspólny `ConfirmDialog`, ten sam co przy zamknięciu wyprawy. Okno pokazuje cel, skutki i pole uzasadnienia. Pusty powód zatrzymuje okno, oznacza pole (`aria-invalid`, czerwona ramka) i pokazuje komunikat obok pola. „Anuluj” niczego nie zapisuje. Dotychczasowe wywołanie `ask()` działa bez zmian.
- Wynik i błędy pokazuje jeden przyklejony u góry komunikat: zielony `role=status` z faktycznym skutkiem („Wyprawa ukryta: …”, „Użytkownik zablokowany: …”, „Zgłoszenie rozstrzygnięte”) albo czerwony `role=alert` „Operacja nie została wykonana” z przyczyną.

### Zgłaszający widoczny dla ADMIN (uwaga 7) — zmiana decyzji z 15 XI 2026

Wcześniej panel nie pokazywał danych zgłaszającego. Teraz DTO panelu zawiera `reporter`: konto (`USER`, identyfikator i pseudonim z linkiem do publicznego profilu, bez e-maila logowania), gość (`GUEST`, podane imię i e-mail) albo `NONE` („Anonimowy — brak danych”, np. po minimalizacji danych). Dane są wyłącznie w `/api/v1/admin/**` (sprawdzana rola, `Cache-Control: private, no-store`), poza publicznym API, SSR i logami. Nie ujawniamy ich zgłoszonej osobie ani autorowi treści, zgodnie z polityką prywatności.

### Blokada uczestnika (uwaga 9)

- Blokada kończy udział konta we wszystkich cudzych wyprawach: ACCEPTED i PENDING zmieniają się na nowy status `REMOVED` (migracja V26, `retry_allowed=true`). REMOVED nie zajmuje miejsca, nie głosuje, nie daje dostępu do kontaktów ani prywatnych widoków i nie pojawia się w panelu zgłoszeń organizatora. Wszystkie miejsca, które liczą ACCEPTED, działają bez zmian.
- Celowe odstępstwo od wcześniej omawianego „PENDING → WITHDRAWN”: WITHDRAWN pokazywałby organizatorowi „Wycofane”, czyli fałszywą informację, że osoba sama zrezygnowała. Uwaga wymaga, by takie zgłoszenie zniknęło z panelu.
- Trwająca propozycja zmian zostaje unieważniona (trigger V20 przy zmianie ACCEPTED), a grupa dostaje to w dzwonku. Nie zatwierdzamy jej automatycznie, nawet gdy po wykluczeniu pozostali już się zgodzili: organizator składa ją ponownie. To samo zachowanie co przy rezygnacji uczestnika.
- Po odblokowaniu udział **nie wraca**. Miejsce mogło zostać zajęte, a organizator nie podejmował decyzji. Osoba może zgłosić się ponownie, jeśli wyprawa jest otwarta i ma miejsce. W „Moich zgłoszeniach” widzi status „Zakończone przez moderację”.
- Jedna transakcja: wiersz użytkownika `FOR NO KEY UPDATE`, potem wyprawy z jego zgłoszeniami w kolejności identyfikatorów, dopiero potem zmiana statusu. Test współbieżności wykrył deadlock przy wcześniejszej kolejności (zmiana statusu uruchamiała trigger V21 na propozycjach przed blokadą wyprawy, równolegle z głosowaniem). `FOR NO KEY UPDATE` nie koliduje z blokadą klucza obcego przy wstawianiu powiadomień przez głosowanie. Testy: blokada kontra przyjęcie na ostatnie miejsce i blokada kontra rozstrzygający głos (`ModerationRemarksTest`, 5 powtórzeń bez błędu).
- Blokada organizatora działa na razie jak dotąd (patrz uwaga 10). Jego udział w cudzych wyprawach też kończy się jako REMOVED.

### Konto moderatora nie może być zgłoszone (uwaga 12)

Publiczny profil ma pole `moderator` i etykietę „Moderator serwisu” (PL/EN), bez przycisku „Zgłoś”. Ponieważ ukrycie przycisku i tak ujawnia rolę, wybrano jawną etykietę zamiast ukrytej flagi. `POST /reports` dla konta ADMIN (z sesją i bez) zwraca 403 `REPORT_TARGET_FORBIDDEN` w `application/problem+json` i nie tworzy rekordu. Zastrzeżenia do działań moderatora trafiają na adres kontaktowy z polityki prywatności. Wyprawy organizowane przez ADMIN nadal można zgłaszać.

### Uwaga 1 — zgłoszenie osoby, której profilu nie można łatwo znaleźć (decyzja, bez wdrożenia)

Problem: „Zgłoś” jest tylko na publicznym profilu, a bez wyszukiwarki trudno do niego trafić. Warianty:

1. **Zgłoszenie z kontekstu (rekomendowane, zatwierdzone przez autora).** „Zgłoś” przy osobie tam, gdzie zgłaszający ją widzi: skład wyprawy, prywatna grupa, panel zgłoszeń organizatora (także odrzucone i wycofane), „Moje zgłoszenia” (organizator wyprawy, także po odrzuceniu lub rezygnacji), w etapie 8C rozmowa. Raport zapisuje kontekst (identyfikator wyprawy lub zgłoszenia na nią), a serwer sprawdza, że relacja istnieje i zgłaszający miał do niej dostęp. Gość tylko z publicznych kontekstów. Zalety: zgodne z PLAN 4.1.9 (bez wyszukiwarki ludzi), moderator dostaje kontekst sprawy, trudniej zgłaszać przypadkowe osoby. Wady: osoby bez wspólnego kontekstu nie da się zgłosić. Ryzyka: kontrola relacji musi uwzględniać zablokowane i usunięte konta, a historia musi zachować identyfikator drugiej strony.
2. Zgłoszenie po adresie lub identyfikatorze profilu. Proste, ale wymaga znajomości adresu (problem pozostaje) i pozwala sprawdzać istnienie kont.
3. Zgłoszenie bez celu („inny problem z osobą”). Obejmuje wszystko, także sprawy spoza serwisu, ale moderator musi ustalić osobę ręcznie, a opis łatwo zawiera dane osobowe.
4. Wyszukiwarka profili. Odrzucona: PLAN 4.1.9 zakazuje osobnej wyszukiwarki ludzi.

Decyzja: wariant 1. Wdrożenie jako osobne zadanie, z rozmową w 8C.

### Uwaga 10 — blokada organizatora (decyzja, bez wdrożenia)

Rekomendacja zatwierdzona przez autora: **zamrożenie z terminem**.

- Po blokadzie wyprawa pozostaje niepubliczna, jak obecnie. Grupa widzi komunikat „wyprawa wstrzymana przez moderację”, uczestnicy mogą zrezygnować. Oczekujące zgłoszenia czekają, nowe nie są możliwe. Trwająca propozycja wygasa, jak dziś (trigger V21). Kontakty pozostają niedostępne.
- Jeśli konto nie zostanie odblokowane w ciągu 14 dni (wartość do potwierdzenia), wyprawa zostaje automatycznie **zamknięta**, nigdy usunięta. Oczekujące zgłoszenia są odrzucane, a uczestnicy dostają powiadomienie. Dalej działa zwykła retencja zamkniętych wypraw (PLAN 4.6), a raporty i audyt zachowują dowody.
- Po odblokowaniu przed terminem wszystko wraca. Po terminie organizator widzi wyprawę jako zamkniętą.

Wariant autora (przekazanie roli najwcześniej przyjętemu według `decided_at`, usunięcie przy braku uczestników) — odpowiedzi na pytania:

1. Wybór następcy według `decided_at` jest prosty i przewidywalny, ale narzuca odpowiedzialność bez zgody. Głosowanie wymaga nowego procesu, terminu i kworum.
2. Odmowa lub blokada wskazanej osoby wymaga kolejki kandydatów i stanu „oczekuje na przejęcie”, czyli praktycznie zamrożenia.
3. Usunięcie jest nieodwracalne, a blokada bywa cofana. Niszczy też kontekst raportów (FK raportów są nullable, ale tracimy treść). Zamknięcie zachowuje dowody i podlega retencji. Kolejność kasowania zależności (głosy, propozycje, zgłoszenia, zdjęcia, wyprawa) obsługuje już kolejka usuwania kont z 7A, ale nie powinna być uruchamiana przez decyzję moderacyjną.
4. Przy przekazaniu: oczekujące zgłoszenia trafiłyby do nowej osoby, która ich nie wybierała. Propozycja wygasa. Kontakty organizatora znikają, a nowy organizator dostaje wgląd w zgody grupy. Opublikowane ogłoszenie zmienia autora bez zgody czytelników.
5. „Organizator jest uczestnikiem” i `target_people` (liczony z organizatorem) zostają spełnione tylko wtedy, gdy następca przestaje zajmować osobne miejsce. Wymaga zmiany jego zgłoszenia i liczników.
6. Po odblokowaniu dawny organizator nie odzyskałby wyprawy, a jego rola w niej jest niejasna (zwykły uczestnik? brak udziału?).

Przekazanie organizacji można rozważyć później jako dobrowolne przejęcie w czasie zamrożenia (osobny etap).

## 13 grudnia 2026 — poprawki luk 7A przed ręcznym odbiorem

- **Zgłaszający a cel raportu.** Usunięcie konta, które tylko zgłosiło cel, usuwa dane zgłaszającego, opis i uzasadnienie decyzji oraz tekst uzasadnień w audycie tego raportu. Zachowuje powiązanie z istniejącym celem, żeby moderator mógł nadal działać. Raporty o usuwanej osobie, jej wyprawach lub rozstrzygnięte przez nią są minimalizowane w całości, jak dotąd. Puste uzasadnienie decyzji pozostaje puste.
- **Ostatni administrator.** Konto ADMIN może się usunąć tylko wtedy, gdy istnieje inne aktywne konto ADMIN (409 `LAST_ADMIN`). Kontrola blokuje wiersze administratorów w kolejności id. Nie obejmuje blokady administratora przez innego administratora (osobna sprawa z etapu 6).
- **Wynik usunięcia w UI.** Sukces kończy się stroną `/account-deleted` (noindex). Błędy usuwania są pokazywane przy przycisku, z konkretnym kodem przyczyny. Tekst `[removed]` z bazy panel moderacji tłumaczy na „Treść usunięta wraz z kontem”.
- **Zgłoszenia bez celu są usuwane (uwaga autora 03.5, 13 XII).** Zastępuje regułę „raport z usuniętym celem pozostaje do rozpatrzenia”. Usunięcie konta kasuje zgłoszenia o tej osobie i jej wyprawach, a retencja kasuje zgłoszenia usuwanej wyprawy. Zminimalizowany audyt zostaje do 12-miesięcznej retencji. Zgłoszenia rozstrzygnięte przez usuwanego moderatora zachowują cel, tracą tylko powiązanie z nim i tekst uzasadnienia. Istniejące wcześniej osierocone zgłoszenia nie są usuwane automatycznie.

## 13 grudnia 2026 — polityka prywatności: limity prób i Turnstile (etap 7B)

Polityka prywatności ma akapit „Bezpieczeństwo” (`legal.security`). Opisuje liczniki prób per IP, konto lub numer, trzymane wyłącznie w pamięci aplikacji (od 15 min do doby), oraz przekazanie Cloudflare danych potrzebnych do weryfikacji Turnstile przy zgłoszeniu nadużycia. Regulamin się nie zmienił, więc wersja akceptacji pozostaje `local-draft-2`; zmiana polityki nie wymaga ponownej zgody, bo polityka jest informacją, a nie umową.

## 15 grudnia 2026 — slug w sitemap liczony z tytułu

Sitemap wylicza slug wyprawy z tytułu (`TripSearch.slug`), tak jak strona szczegółów i API. Wcześniej czytała nieużywaną kolumnę `trips.slug` i podawała adresy `/null`. Kolumny nie usuwamy ani nie wypełniamy, bo wymagałoby to migracji, a jedynym źródłem slugu pozostaje tytuł.

## 18 grudnia 2026 — plan 8 w wersji 1.2 (ustalenia zespołu)

Dokument zespołu („JAZDA plan wdrożenia dla Claude Code”, autorzy A1, A2, L) został porównany z PLAN-8 1.1 i kodem. Wnioski są w PLAN-8.md §3a. Zasady bez zmian: brak pośrednictwa w płatnościach, kontakty po akceptacji i za zgodą, dokument tożsamości poza etapem 8. D1–D15 obowiązują.

Nowy podetap 8A3 (limity nowych kont, odwołanie od blokady przez formularz zgłoszeń z kategorią `ACCOUNT_APPEAL`). Nowe elementy w 8B–8H opisują sekcje „Zmiany w wersji 1.2” w każdym podetapie. Szacunek etapu 8 rośnie z 226–330 h do 278–408 h. Kolejność: pola wyprawy z 8B cz. 2 przed 8C/8D, bo należą do umowy podróży. Rozszerzony profil (8B cz. 3) po 8F, zgodnie z priorytetem zespołu.

Nierozstrzygnięte, do decyzji autora (PLAN-8.md §3b): K1 telefon wymagany, K2 płeć, K3 dwa zdjęcia, K4 powód `non_payment`, K5 widoczność opłat w grupie, K6 support i SOS, K7 historia późnych rezygnacji (zmienia zasadę „rezygnacja nie wpływa na reputację”), K8 linki społecznościowe na publicznym profilu (sprzeczne z AGENTS.md), K9 czat przed zgłoszeniem, K10 termin potwierdzenia ustawiany przez organizatora, K11 wartości limitów nowych kont, K12 uczestnicy w podsumowaniu dla zaufanej osoby, K13 tryb wyjazdu zamiast `together_scale`, K14 pytania o zachowanie w konflikcie i „typ podróżnika”, K15 rezerwowi zamiast odrzucenia, K16 automatyczna oferta przejęcia roli.

Korekta planu: furtka z D1 nie istnieje jako `Verifications.requireForPublish`. Warunek sprawdza `auth.EmailVerification.require`, wywoływane w `TripService` i `ApplicationService`.

## 18 grudnia 2026 — decyzje K1–K16 do planu 8 (wersja 1.2)

Autor przyjął rekomendacje z PLAN-8.md §3b poza trzema punktami:

- **K10:** każda wyprawa ma jeden termin potwierdzenia (`trips.confirm_deadline`) ustalany przez organizatora, zamiast stałych 7 dni od akceptacji. Do terminu uczestnik jest „zainteresowany”: poznaje grupę i rezygnuje bez skutków. Po potwierdzeniu staje się „potwierdzony”. Niepotwierdzeni tracą miejsce po terminie, a organizator dostaje zbiorcze powiadomienie. Osoba przyjęta po terminie albo mniej niż 7 dni przed nim ma 7 dni. Przedłużenie terminu bez głosowania, skrócenie przez propozycję. Statusy wynikają z potwierdzeń, bez nowego statusu w bazie (PLAN-8.md §9.11).
- **K11:** bez limitów dla nowych kont, wartości do ustalenia. 8A3 obejmuje tylko odwołanie od blokady. Limity MVP bez zmian.
- **K14:** szybkie pytania i „typ podróżnika” wejdą później w osobnym quizie (backlog), nie w 8B cz. 3.

Przyjęte według R: telefon opcjonalny (K1), bez płci (K2), jedno opcjonalne zdjęcie profilu (K3), powód usunięcia `non_payment` (K4), status opłat widoczny dla potwierdzonej grupy (K5), bez własnego supportu i SOS (K6), historia późnych rezygnacji tylko dla organizatora, z progami 30/14 dni i karami bez automatycznego usuwania (K7), bez linków społecznościowych na publicznym profilu (K8), bez czatu przed zgłoszeniem (K9), pseudonimy za zgodą w podsumowaniu dla zaufanej osoby (K12), tryb wyjazdu zamiast `together_scale` w wyprawie (K13), „Na listę rezerwową” zamiast odrzucenia (K15), automatyczna oferta przejęcia roli (K16).

Szacunek etapu 8 po decyzjach: 274–402 h. Istniejąca implementacja (1–7B, 8.0, 8A1, 8A2, 8B cz. 1) nie wymaga zmian przed kolejnymi podetapami.

## 23 grudnia 2026 — start bety po etapach B0–B8 (PLAN-BETA)

Zamknięta beta startuje po etapach B0–B8 z `docs/PLAN-BETA.md`, a nie po odbiorze całego 8A–8H, jak zakładał `PLAN.md` (etap 9). `PLAN-BETA.md` jest nadrzędny wobec `PLAN.md` i `PLAN-8.md` w sprawie zakresu i kolejności prac. Tamte dokumenty pozostają źródłem szczegółów technicznych (model, reguły, testy). Funkcje spoza B0–B8 wchodzą po starcie (etapy P w części 3 PLAN-BETA). Zasada „następny etap dopiero po odbiorze poprzedniego” została tego samego dnia zastąpiona decyzją o odłożonych odbiorach (niżej).

## 23 grudnia 2026 — etap B0: flagi, baner potwierdzenia e-maila, publiczne preferencje

**Flagi funkcji.** Kod gotowy, ale niewchodzący do startu, jest ukryty flagą wyłączoną domyślnie, bez usuwania kodu i migracji. `app.features.phone-verification` (`APP_FEATURES_PHONE_VERIFICATION`) w backendzie i `NUXT_PUBLIC_FEATURES_PHONE_VERIFICATION` we frontendzie włącza się razem. Backend jest źródłem prawdy: przy wyłączonej fladze trzy endpointy telefonu zwracają `404 NOT_FOUND`, `phoneLast2` jest puste, a etykieta `PHONE` znika z publicznych DTO także u osób, które potwierdziły numer wcześniej. Ich wiersze w `phone_verifications` zostają i znikają z kontem. Frontend ukrywa sekcję na koncie i akapit `legal.phone` w polityce.

**Preferencje „Jak podróżuję” (D-1 z PLAN-BETA).** Zostają na start, a każde wypełnione pole jest publiczne. Przełącznik „publiczne / tylko do porównań” ukrywa flaga `NUXT_PUBLIC_FEATURES_COMPARE_ONLY_PREFERENCES`. Istnieje tylko we frontendzie, bo model danych i API z widocznością per pole się nie zmieniły i backend nie miałby czego sprawdzać. Zastępuje to na czas bety regułę „domyślnie niejawne” z 8 XII: decyduje edytor, który wysyła w `publicPreferences` wszystkie wypełnione pola.

**Wcześniejsze wartości prywatne.** Bez migracji widoczności. Pole, które przy wczytaniu ma wartość, a nie jest na liście publicznej, edytor oznacza jako niepubliczne i publikuje dopiero po zaznaczeniu „Pokaż ją na moim profilu publicznym”. Sama zmiana wartości takiego pola nie jest potwierdzeniem. Po wyczyszczeniu i zapisaniu pole traci to oznaczenie i kolejna odpowiedź jest publiczna jak każda inna. Przed włączeniem flagi w P7 trzeba ponownie zmienić akapit `legal.preferences`, bo opisuje on stan na start.

**Baner przy `EMAIL_NOT_VERIFIED`.** Odmowa publikacji lub zgłoszenia pokazuje baner z przyciskiem wysyłki, licznikiem i linkiem do konta; ten sam komponent działa na koncie. Licznik pochodzi z serwera: `GET /me/email-verification` i odpowiedź `202` na wysyłkę zwracają `limit`, `remaining` i `retryAfterSeconds`. Odczyt nie zużywa próby. Po trzeciej wysyłce przycisk jest zablokowany do końca okna godzinnego, z odliczaniem. Limit nadal żyje w pamięci procesu, więc restart backendu go zeruje. Po powrocie na kartę baner sprawdza, czy adres został potwierdzony w innej karcie.

**Temat e-maila.** Nazwa produktu jest konfigurowalna, więc kod nie może jej odmienić. Polski temat ma formę „{nazwa}: potwierdź adres e-mail”, z nazwą w mianowniku. Temat angielski bez zmian.

**Proxy Nuxta.** `server/api/v1/[...path].ts` przepuszcza tylko wymienione ścieżki. Endpointów 8A1 i 8A2 nigdy na niej nie było, więc wysyłka i potwierdzenie linku z przeglądarki kończyły się 404, mimo zielonych testów backendu. B0 dodaje je do listy. Każdy nowy endpoint wymaga dopisania do tej listy i przejścia w przeglądarce albo E2E.

## 23 grudnia 2026 — ręczne odbiory odłożone do wspólnego odbioru

Decyzja autora: ręczny odbiór B0 jest odłożony. Odbiory B0 i kolejnych etapów połączymy w jeden wspólny ściągacz, najpóźniej przed B7. Etap może się zacząć, gdy poprzedni jest zaimplementowany i zweryfikowany technicznie; odbiór autora nie jest już warunkiem.

Etap bez odbioru ma status „zaimplementowany, ręczny odbiór odłożony” i nie jest oznaczany jako odebrany. Lista tego, co zostało do sprawdzenia, jest w `ACCEPTANCE.md`, sekcja „Odłożone odbiory”. Osobnych seedów, ściągaczy i środowisk dla pojedynczych etapów nie przygotowujemy. Narzędzia B0 (`scripts/odbior-b0.sh`, `scripts/seed-stageb0.mjs`, `../odbior-narzedzia/testerB0`) zostają jako materiał do wspólnego odbioru; nie były jeszcze uruchomione.

## 23 grudnia 2026 — etap B1: powiadomienia o zgłoszeniach

**D-3: bez wyłączania e-maili.** E-maile o zgłoszeniach są transakcyjne, więc przed betą nie ma ustawienia, które je wyłącza. Wyłączanie wejdzie razem z powiadomieniami o pasujących wyprawach. Polityka prywatności mówi o tym wprost.

**Jedno miejsce na oba kanały.** `ApplicationNotices.record` zapisuje wpis przez `NotificationService` w transakcji zmiany stanu, a e-mail wysyła po jej zatwierdzeniu. E-mail powstaje tylko wtedy, gdy powstał wpis, więc wycofana transakcja, powtórzenie i nieaktywny odbiorca nie dostają niczego. `eventKey` to id zgłoszenia. Bez migracji: `notifications.kind` jest tekstem bez listy dozwolonych wartości.

**Wysyłka nie blokuje odpowiedzi.** Decyzja jest już zapisana, więc aplikacja nie czeka na serwer pocztowy. Nieudana wysyłka zostawia w logu ostrzeżenie bez adresu i nie jest ponawiana; wpis w dzwonku zostaje.

**Piąty rodzaj `application_closed`.** Odrzucenie przez zamknięcie naboru ma mieć osobny tekst, więc dostało osobny rodzaj zamiast `application_rejected`. Tekst brzmi „Nabór został zamknięty…”, a nie „Organizator zamknął nabór”, bo ten sam komunikat wysyła automatyczne zamknięcie po dacie wyjazdu. `TripService.close` nie jest już statyczne.

**Treść e-maila.** Temat ma formę „{nazwa}: …” w PL i EN. Treść zawiera tylko tytuł wyprawy i link, bez pseudonimu, wiadomości i kontaktów. Organizator trafia do zgłoszeń wyprawy, zgłaszający do „Moich zgłoszeń”.

**Linki z dzwonka.** Kliknięcie odświeża listę także wtedy, gdy ta strona jest już otwarta. Strona zgłoszeń otwarta z e-maila bez sesji prosi o zalogowanie; wcześniej pisała, że wyprawy nie znaleziono.

**Bez nowych endpointów**, więc lista w proxy Nuxta się nie zmieniła.

## 23 grudnia 2026 — etap B2: zmiana hasła i usuwanie wypraw

**D-2 zatwierdzona przez autora.** Wyprawę z oczekującymi zgłoszeniami można usunąć od razu, a zgłaszający dostają e-mail. Wyprawy z przyjętym uczestnikiem usunąć nie można (`409 TRIP_HAS_PARTICIPANTS`), także zamkniętej; staje się to możliwe, gdy wszyscy zrezygnują. Dotyczy to też wyprawy ukrytej przez moderację. Przycisk jest wtedy nieaktywny, z wyjaśnieniem.

**E-mail bez wpisu w dzwonku.** Wpis zniknąłby razem z wyprawą, więc `ApplicationNotices.tripDeleted` wysyła samą wiadomość, po zatwierdzeniu transakcji i tylko do aktywnych kont. Link prowadzi do listy wypraw, bo zgłoszenia już nie ma.

**Zgłoszenia nadużyć i audyt (V27).** Reguła 7A „zgłoszenia bez celu są usuwane” działa w dwóch miejscach: przy usunięciu konta i przy retencji wyprawy. Usunięcie wyprawy przez organizatora do nich nie należy, bo pozwalałoby pozbyć się zgłoszenia. Samo `ON DELETE SET NULL` zostawiłoby jednak zgłoszenie bez tytułu, treści i autora. Dlatego tabela `removed_trips` zachowuje tytuł, opis (plan i „kogo szukam”) oraz organizatora, a `reports` i `moderation_actions` wskazują ją przez `removed_trip_id`. Moderator widzi zgłoszenie w zakładce wypraw jako „Usunięta przez organizatora” i może je rozstrzygnąć. Odpowiedź API i ekran organizatora są takie same bez względu na to, czy zgłoszenie istnieje; ogólną zasadę opisuje polityka prywatności.

**Jak długo zostaje ślad.** Bez zgłoszeń i audytu zapisujemy tylko organizatora i czasy, i tylko gdy wyprawę opublikowano tego samego dnia (UTC). Retencja usuwa ślad po tym dniu, a przy sprawie moderacyjnej razem z jej ostatnim zapisem (12 miesięcy). Usunięcie konta organizatora działa jak dotąd: kasuje zgłoszenia o jego wyprawach, także usuniętych wcześniej, minimalizuje audyt i usuwa ślad.

**Dzienny limit.** Do 3 publikacji liczą się też wyprawy usunięte tego dnia, również po cofnięciu do szkicu. Limit 5 otwartych wypraw zwalnia się od razu.

**Współbieżność.** Usuwanie blokuje organizatora, potem wyprawę (`FOR UPDATE`), w tej samej kolejności co akceptacja. Druga operacja czeka i dostaje odmowę. Zapis zgłoszenia nadużycia i jego rozstrzygnięcie najpierw blokują wyprawę, więc równoczesne usunięcie nie zostawi zgłoszenia bez śladu.

**Zmiana hasła.** `POST /me/password` ma wspólny licznik prób z `/auth/reauthenticate` (10 na 15 minut), bo oba sprawdzają aktualne hasło. Zmiana kończy pozostałe sesje i unieważnia wysłane wcześniej linki resetu. E-mail nie zawiera żadnego linku; odsyła słownie do „Nie pamiętam hasła”. Konto wyłącznie Google nie widzi sekcji, a API zwraca `409 PASSWORD_NOT_SET`.

**Wersja regulaminu bez zmian** (`local-draft-2`). Ponowna akceptacja po zmianie treści to osobna funkcja (P2).
