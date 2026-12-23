# Plan do wersji beta — Travel Buddy

Wersja 1.1 — 22 grudnia 2026. Podstawa: tabela „Zakres pierwszego wydania” (uzgodniona z autorem 21 XII), `PLAN.md` 1.2, `PLAN-8.md` 1.2, `FEATURES.md`, `STATUS.md` i kod (migracje V1–V27).

## 0. Jak korzystać z tego planu

**Ten plik jest nadrzędny wobec `PLAN.md` i `PLAN-8.md` w sprawie zakresu i kolejności prac.** Mówi, co jest gotowe, czego brakuje i w jakiej kolejności to robimy, aż do wersji beta dla użytkowników. `PLAN.md` i `PLAN-8.md` zostają źródłem szczegółów technicznych (model, reguły, testy). Gdy różnią się od tego pliku co do zakresu albo kolejności, obowiązuje ten plik.

**Zmiana względem `PLAN.md` (etap 9):** beta startuje po etapach B0–B7 tego planu, a nie po odbiorze całego 8A–8H. Pozostałe funkcje wchodzą po starcie (część 3). Pierwsze zadanie etapu B0 to zapisanie tej decyzji w `DECISIONS.md`.

### 0.1. Cykl jednego etapu

Każdy etap przechodzi kroki 1–4. Następny etap może się zacząć, gdy poprzedni jest zaimplementowany i zweryfikowany technicznie. Ręczne odbiory są odłożone i połączone w jeden wspólny odbiór, najpóźniej przed B7 (decyzja autora z 23 XII 2026, `DECISIONS.md`).

1. **Implementacja.** Claude Code realizuje wyłącznie wskazany etap (polecenie na końcu etapu).
2. **Testy automatyczne.** Backend: `@QuarkusTest` na PostgreSQL. Frontend: `npm run typecheck`, `npm run build`, Playwright PL/EN dla nowych przepływów. Słowniki PL i EN mają identyczny zestaw kluczy.
3. **Weryfikacja przez Claude Code.** Próba w prawdziwej przeglądarce na lokalnym frontendzie, backendzie i PostgreSQL, według `docs/INSTRUKCJE-ODBIORU.md` („Próba funkcjonalna przed odbiorem autora”). Do tego kontrola prywatności: anonimowy HTML, payload SSR, publiczne DTO i logi nie zawierają prywatnych danych.
4. **Zamknięcie implementacji.** Aktualizacja `STATUS.md`, `FEATURES.md`, `DECISIONS.md`, README (jeśli zmieniły się polecenia) i tabeli statusów w części 1 tego pliku (`Brak` → `Gotowe` z dopiskiem *(odbiór odłożony)*). Krótkie scenariusze ręczne trafiają do sekcji „Odłożone odbiory” w `docs/ACCEPTANCE.md`.
5. **Wspólny odbiór autora, najpóźniej przed B7.** Na polecenie autora powstaje jeden ściągacz dla wszystkich odłożonych etapów. Autor zgłasza uwagi albo potwierdza odbiór; dopiero wtedy znika dopisek *(odbiór odłożony)*.

### 0.2. Polecenie bazowe dla Claude Code

Do każdego polecenia etapu dołączamy:

```text
Przeczytaj AGENTS.md, docs/PLAN-BETA.md (nadrzędny co do zakresu i kolejności),
a dla szczegółów docs/PLAN.md, docs/PLAN-8.md i docs/DECISIONS.md.
Wykonaj wyłącznie etap <ETAP> z PLAN-BETA.md. Najpierw sprawdź stan repozytorium
i to, co już istnieje w kodzie. Nie dodawaj funkcji z kolejnych etapów.
Dodaj migracje Flyway i testy zachowań. Uruchom sprawdzenia; nie deklaruj testów,
których nie uruchomiłeś. Przejdź główną ścieżkę etapu w przeglądarce (PL i EN).
Zaktualizuj README, DECISIONS.md, STATUS.md i FEATURES.md.
Dopisz krótkie scenariusze do „Odłożonych odbiorów” w docs/ACCEPTANCE.md.
Zakończ listą zmian, wynikami testów i ograniczeniami.
Bez automatycznego commita, pushowania i wdrożenia.
```

Skill `/odbior-etapu` uruchamiamy dopiero dla wspólnego odbioru, na polecenie autora.

### 0.3. Zasady wspólne (skrót z PLAN-8 §4 i AGENTS.md)

- Migracje Flyway od **V28** (V27 dodał etap B2), addytywne i zgodne wstecz, sprawdzone na kopii schematu z danymi poprzedniego etapu i z walidacją Hibernate. Numery w tym planie są orientacyjne.
- Prywatne endpointy: sesja, aktywne konto, kontrola relacji przy każdym żądaniu, osobne DTO, `Cache-Control: private, no-store`, CSRF i Origin przy zapisie.
- Nowe powiadomienia w dzwonku: `NotificationService.notify(recipient, tripId, eventKey, kind)` w tej samej transakcji co zmiana stanu. Każdy nowy `kind` ma zdefiniowanych odbiorców, etykiety PL/EN i link docelowy.
- Zdarzenia zależne od czasu (przypomnienia, wygaśnięcia) obsługuje harmonogram z `DataRetention` z `DataClock`, żeby dało się je testować kontrolowanym zegarem.
- Każda nowa tabela ma w tym samym etapie ustalone kasowanie przy usunięciu konta (`AccountDeletion`) i retencję (`DataRetention`), z testem DELETION_PENDING.
- Zmiana celu, odbiorców, widoczności lub czasu przechowywania danych wymaga aktualizacji polityki prywatności PL/EN, a zmiana zasad korzystania — regulaminu PL/EN.
- Interfejs zawsze w PL i EN.

---

## 1. Stan funkcji

`Gotowe` oznacza, że kod istnieje. Pozycje oznaczone *(odbiór odłożony)* mają kod i są zweryfikowane technicznie, ale czekają na wspólny ręczny odbiór autora przed B7. *(DRAFT, ukryte)* oznacza kod wyłączony flagą.

### 1.1. Niezbędne do wypuszczenia aplikacji — podstawowe funkcje

| Funkcja | Stan | Etap |
| --- | --- | --- |
| Jako nowy użytkownik mogę założyć konto e-mailem i hasłem albo przez Google | Gotowe | — |
| Jako użytkownik mogę się zalogować i wylogować | Gotowe | — |
| Jako użytkownik mogę zresetować zapomniane hasło linkiem z e-maila | Gotowe | — |
| Jako zalogowany użytkownik mogę zmienić hasło w ustawieniach konta | Gotowe *(odbiór odłożony)* | B2 |
| Jako użytkownik mogę uzupełnić profil: pseudonim, wiek, języki, style podróżowania, bio i zdjęcie | Gotowe | — |
| Jako użytkownik mogę wyszukać inne osoby po pseudonimie i wybrać z listy pasujących profili tego, kogo szukam | Brak | B3 |
| Jako użytkownik mogę podać prywatne kontakty (e-mail, Instagram, WhatsApp), które zobaczy tylko moja grupa po akceptacji | Gotowe | — |
| Jako organizator mogę utworzyć wyprawę i dodać do niej do 5 zdjęć | Gotowe | — |
| Jako organizator mogę edytować wyprawę | Gotowe | — |
| Jako organizator mogę opublikować wyprawę, cofnąć publikację (dopóki nikt się nie zgłosił) i zamknąć nabór | Gotowe | — |
| Jako organizator mogę usunąć szkic albo wyprawę, której już nie chcę | Gotowe *(odbiór odłożony)* | B2 |
| Jako organizator widzę „Moje wyprawy”: szkice, otwarte, zamknięte i te, w których jestem uczestnikiem | Gotowe | — |
| Jako organizator widzę listę zgłoszeń na moją wyprawę z wiadomościami kandydatów | Gotowe | — |
| Jako użytkownik mogę przeglądać listę wypraw i filtrować ją po kraju, terminie, budżecie i stylu | Gotowe | — |
| Jako użytkownik mogę otworzyć szczegóły wyprawy | Gotowe | — |
| Jako użytkownik mogę zgłosić się na wyprawę z wiadomością do organizatora | Gotowe | — |
| Jako użytkownik widzę „Moje zgłoszenia” ze statusami | Gotowe | — |
| Jako organizator mogę przyjąć albo odrzucić zgłoszenie | Gotowe | — |
| Jako użytkownik mogę wycofać zgłoszenie, a po przyjęciu zrezygnować z udziału | Gotowe | — |
| Jako przyjęty uczestnik widzę listę osób w grupie i kontakty organizatora; kontakty innego uczestnika widzę, gdy oboje zgodziliśmy się na wymianę kontaktów w grupie | Gotowe | — |
| Jako uczestnik widzę „umowę podróży”: aktualne ustalenia wyjazdu i historię ich zmian | Brak | B5 |
| Jako przyjęty uczestnik jestem najpierw „zainteresowany”, a do terminu organizatora potwierdzam udział i staję się „potwierdzony” | Brak | B6 |
| Jako organizator dostaję powiadomienie (w dzwonku i e-mailem) o nowym zgłoszeniu | Gotowe *(odbiór odłożony)* | B1 |
| Jako użytkownik dostaję powiadomienie o przyjęciu mojego zgłoszenia | Gotowe *(odbiór odłożony)* | B1 |
| Jako użytkownik dostaję powiadomienie o odrzuceniu zgłoszenia, także automatycznym przy zamknięciu naboru | Gotowe *(odbiór odłożony)* | B1 |
| Jako organizator dostaję powiadomienie, gdy uczestnik zrezygnuje z wyprawy | Gotowe *(odbiór odłożony)* | B1 |

### 1.2. Niezbędne do wypuszczenia aplikacji — pozostałe funkcje

| Funkcja | Stan | Etap |
| --- | --- | --- |
| Jako użytkownik mogę obejrzeć publiczny profil innej osoby, a jej kontakty pozostają ukryte | Gotowe | — |
| Jako użytkownik widzę publiczną listę uczestników wyprawy | Gotowe | — |
| Jako przyjęty uczestnik głosuję nad propozycją zmiany warunków wyprawy i dostaję o niej powiadomienie w dzwonku | Gotowe | — |
| Jako organizator nie muszę zamykać wyprawy po terminie, bo zamyka się automatycznie | Gotowe | — |
| Jako organizator mogę opublikować najwyżej 3 wyprawy dziennie i mieć najwyżej 5 otwartych | Gotowe | — |
| Jako użytkownik mam konto chronione przed nadużyciami: bezpieczne sesje, CSRF, limity prób logowania | Gotowe | — |
| Jako użytkownik mogę zgłosić nadużycie, także bez konta | Gotowe | — |
| Jako moderator mogę ukrywać treści, blokować konta i przeglądać historię działań | Gotowe | — |
| Jako użytkownik mogę usunąć konto, a moje dane są usuwane zgodnie z zasadami retencji | Gotowe | — |
| Jako użytkownik mogę przeczytać regulamin, politykę prywatności i politykę cookies | Gotowe | — |
| Jako użytkownik mogę korzystać z aplikacji po polsku albo po angielsku | Gotowe | — |
| Jako użytkownik muszę potwierdzić e-mail, zanim opublikuję wyprawę albo się na nią zgłoszę | Gotowe *(odbiór odłożony)* | B0 |
| Jako użytkownik widzę na profilu innej osoby, od kiedy jest na platformie i czy potwierdziła e-mail | Gotowe *(odbiór odłożony)* | B0 |
| Jako użytkownik mogę opisać w profilu, jak podróżuję (opcjonalne pola, widoczne publicznie) | Gotowe *(odbiór odłożony)* | B0 |
| Jako zablokowany użytkownik mogę odwołać się od blokady konta | Brak | B4 |

### 1.3. Do wdrożenia później

| Funkcja | Stan | Etap |
| --- | --- | --- |
| Jako użytkownik widzę na profilu swoje i cudze odbyte podróże: dodane samodzielnie (także sprzed aplikacji) i odbyte przez aplikację, wyróżnione | Brak | P4 |
| Jako organizator mogę opisać charakter wyjazdu i skład grupy (min. liczba osób, przedział wieku), a użytkownicy mogą po tym filtrować | Brak | P1 |
| Jako zgłaszający i organizator możemy pisać do siebie na czacie tekstowym od chwili wysłania zgłoszenia | Brak | P2 |
| Jako użytkownik akceptuję ponownie regulamin po jego zmianie | Brak | P2 |
| Jako uczestnik decyduję, komu udostępniam który kanał kontaktu, i mogę to cofnąć | Brak | P3 |
| Jako organizator mogę usunąć uczestnika z podaniem powodu oraz zakończyć albo odwołać wyjazd | Brak | P3 |
| Jako uczestnik po wyjeździe potwierdzam, z kim podróżowałem, i wystawiam opinię; opinie obu osób pokazują się jednocześnie; mogę raz odpowiedzieć na opinię o mnie | Brak | P5 |
| Jako użytkownik mogę sprawdzić, na ile pasuję do innego użytkownika pod względem stylu podróżowania | Brak | P7 |
| Jako organizator mogę potwierdzić ostateczny skład wyprawy | Brak | P6 |
| Jako użytkownik mogę zapisać się na listę oczekujących lub rezerwową i szukać wypraw, które potrzebują zastępstwa | Brak | P6 |
| Jako organizator mogę przekazać swoją rolę innej osobie (także automatycznie, gdy odejdę) | Brak | P6 |
| Jako organizator widzę historię wszystkich rezygnacji kandydata, a późne są wyraźnie oznaczone | Brak | P6 |
| Jako organizator mogę przygotować kosztorys z pozycjami i wariantami, a uczestnik widzi koszt na osobę | Brak | P8 |
| Jako uczestnik mam w jednym miejscu przygotowania: nocleg, transport, plan i kolejność płatności | Brak | P8 |
| Jako uczestnik mogę rozliczać wspólne wydatki we wbudowanym kalkulatorze (podobnym do Splitwise) | Brak | P8 |
| Jako użytkownik mogę dodać do profilu listę marzeń i dostępność oraz widzę kompletność profilu | Brak | P9 |
| Jako uczestnik mogę pisać na czacie grupowym | Brak | Backlog |
| Jako użytkownik dostaję powiadomienia o nowych pasujących wyprawach i mogę je wyłączyć | Brak | Backlog |
| Jako użytkownik mogę potwierdzić numer telefonu i dostać etykietę (jeśli po starcie okaże się potrzebne) | Gotowe *(DRAFT, ukryte)* | Backlog |
| Jako użytkownik mogę podać płeć i szukać grup jednopłciowych | Brak | Backlog |
| Jako użytkownik mogę rozwiązać quiz i poznać swój „typ podróżnika” | Brak | Backlog |
| Jako organizator albo biuro podróży mogę za opłatą wyróżnić swoją wyprawę lub ofertę | Brak | Backlog |
| Monetyzacja: afiliacja, reklamy, konto premium | Brak | Backlog |

---

## 2. Etapy do wersji beta

Kolejność: **B0 → B1 → B2 → B3 → B4 → B5 → B6 → B7 → B8.** B1–B4 są od siebie niezależne i można zmienić ich kolejność. B6 wymaga B5. B7 i B8 zamykają całość.

Szacunki są orientacyjne i obejmują implementację oraz weryfikację techniczną, bez czasu odbioru autora.

| Etap | Zakres | Szacunek |
| --- | --- | --- |
| B0 | Odbiór istniejących DRAFT-ów i decyzje startowe | 3–6 h |
| B1 | Powiadomienia o zgłoszeniach | 8–12 h |
| B2 | Zmiana hasła i usuwanie wypraw | 6–10 h |
| B3 | Wyszukiwarka profili po pseudonimie | 4–7 h |
| B4 | Odwołanie od blokady konta | 3–5 h |
| B5 | Umowa podróży | 14–20 h |
| B6 | Statusy „zainteresowany” i „potwierdzony” | 14–20 h |
| B7 | Przegląd przed betą | 6–10 h |
| B8 | Wdrożenie i zamknięta beta | 16–24 h + czas autora |

### Etap B0 — Odbiór DRAFT-ów i decyzje startowe

**Cel.** Zamknąć to, co już jest w kodzie jako DRAFT, i zapisać decyzje, od których zależą dalsze etapy.

**Zakres.**
1. Zapis w `DECISIONS.md`: beta startuje po B0–B8 z tego planu, a nie po całym 8A–8H. `PLAN-BETA.md` jest nadrzędny co do zakresu i kolejności.
2. **8.0** (nazwa produktu z konfiguracji, `NotificationService`, `shared.Vocabulary`) — odbiór według przygotowanej instrukcji w `ACCEPTANCE.md` („Etapy 8.0 i 8A1”).
3. **8A1** (potwierdzenie e-maila, „Na platformie od”, etykieta) — dokończenie znanych luk przed odbiorem:
   - przy odmowie `403 EMAIL_NOT_VERIFIED` baner z przyciskiem „Wyślij link ponownie” i licznikiem limitu, zamiast samego komunikatu z linkiem do konta;
   - poprawna odmiana nazwy produktu w temacie e-maila;
   - E2E PL/EN: odmowa publikacji i zgłoszenia → link z Mailpit → powodzenie obu akcji.
4. **8A2** (potwierdzenie telefonu) — funkcja odłożona na później. Ukryj ją za flagą konfiguracyjną (np. `app.features.phone-verification=false` w backendzie i odpowiednik w Nuxt), wyłączoną domyślnie. Endpointy przy wyłączonej fladze zwracają 404, a sekcja w ustawieniach i etykieta na profilu się nie pokazują. Kod i migracja V24 zostają.
5. **8B cz. 1** (preferencje „Jak podróżuję”) — zostają na start, z ukrytą opcją „tylko do porównań” (decyzja D-1, 22 XII 2026):
   - edytor profilu nie pokazuje przełącznika „Publiczne / Tylko do porównań”. Sekcja jasno informuje, że wypełnione pola są widoczne na profilu publicznym, a wszystkie są opcjonalne;
   - pole wypełnione i zapisane w tym edytorze trafia do `public_preferences`, wyczyszczone z niego znika;
   - wartości zapisane wcześniej jako „tylko do porównań” nie stają się publiczne po cichu: bez migracji zmieniającej widoczność, a edytor oznacza takie pola i publikuje je dopiero po wyraźnym potwierdzeniu użytkownika;
   - model danych i API z widocznością per pole zostają bez zmian. Przełącznik jest za flagą (np. `app.features.compare-only-preferences=false`) i wraca w P7;
   - polityka prywatności PL/EN opisuje stan faktyczny na start.

**Poza zakresem.** Nowe funkcje.

**Testy.** Istniejące testy backendu i frontendu przechodzą. Nowe: E2E 8A1, test flagi telefonu (wyłączona → 404 i brak UI; włączona → dotychczasowe zachowanie). Preferencje: zapisane pole widać na profilu publicznym, wyczyszczone znika, wcześniejsza wartość „tylko do porównań” nie pojawia się w publicznym DTO ani HTML bez potwierdzenia, przełącznika nie widać przy wyłączonej fladze.

**Odbiór ręczny.** Scenariusze 8.0 i 8A1 z `ACCEPTANCE.md`, uzupełnione o baner przy odmowie i temat e-maila. Dodatkowo: na koncie i profilu nie widać nic o telefonie. Preferencje: wypełnienie kilku pól „Jak podróżuję”, podgląd profilu z drugiego konta, wyczyszczenie pola; czy przed zapisem jest jasne, że te dane zobaczą inni?

**DoD.** 8.0, 8A1 i 8B cz. 1 zaimplementowane i zweryfikowane technicznie, telefon i opcja „tylko do porównań” ukryte, decyzje zapisane w `DECISIONS.md`.

**Stan (23 XII 2026):** zaimplementowany, ręczny odbiór odłożony.

```text
Wykonaj etap B0 z docs/PLAN-BETA.md: zapisz decyzję o starcie bety w DECISIONS.md,
dokończ luki 8A1 (baner z przyciskiem i licznikiem przy EMAIL_NOT_VERIFIED,
odmiana nazwy w temacie e-maila, E2E PL/EN), ukryj potwierdzenie telefonu za flagą
wyłączoną domyślnie. Preferencje „Jak podróżuję” (8B cz. 1) zostaw, ale ukryj za
flagą opcję „tylko do porównań”: wypełnione pola są publiczne i UI o tym informuje,
a wcześniejsze wartości prywatne nie stają się publiczne bez potwierdzenia.
```

### Etap B1 — Powiadomienia o zgłoszeniach

**Cel.** Obie strony dowiadują się o każdym kroku głównej ścieżki bez ręcznego zaglądania do panelu. Dziś dzwonek obsługuje tylko propozycje zmian, a `ApplicationService` niczego nie powiadamia.

**Zakres (historyjki).**
- Organizator dostaje powiadomienie o nowym zgłoszeniu na swoją wyprawę.
- Zgłaszający dostaje powiadomienie o przyjęciu zgłoszenia.
- Zgłaszający dostaje powiadomienie o odrzuceniu: ręcznym oraz automatycznym, gdy organizator zamknie nabór (`TripService.close` odrzuca wtedy wszystkie PENDING).
- Organizator dostaje powiadomienie, gdy przyjęty uczestnik zrezygnuje z wyprawy.

**Reguły.**
- Nowe `kind`: `application_received`, `application_accepted`, `application_rejected`, `participant_withdrew`. `eventKey` = id zgłoszenia (z `ON CONFLICT DO NOTHING` chroni przed duplikatami).
- Wpis w dzwonku i e-mail w tej samej operacji co zmiana stanu. E-mail wysyłany po zatwierdzeniu transakcji (żeby wycofana zmiana nie wysłała wiadomości), z szablonami PL/EN w języku odbiorcy i linkiem do właściwego ekranu.
- Odrzucenie z powodu zamknięcia naboru ma osobny tekst („Organizator zamknął nabór”), żeby zgłaszający nie odebrał tego jako oceny siebie.
- Wycofanie zgłoszenia w stanie PENDING nie powiadamia organizatora (zgłoszenie po prostu znika z listy oczekujących).
- Powiadomienia dostają tylko aktywne konta (zachowanie `NotificationService`).
- Dzwonek wyświetla nowe rodzaje z etykietą PL/EN i linkiem: organizator → lista zgłoszeń wyprawy, zgłaszający → „Moje zgłoszenia” albo widok wyprawy.
- Polityka prywatności PL/EN: e-maile o zgłoszeniach (cel, odbiorca).

**Poza zakresem.** Ustawienie wyłączenia e-maili (patrz §4, D-3). Powiadomienia z etapów P.

**Testy.** Każde z czterech zdarzeń tworzy dokładnie jeden wpis u właściwego odbiorcy i jeden e-mail w Mailpit, a nikt inny nic nie dostaje. Zamknięcie naboru z trzema oczekującymi tworzy trzy powiadomienia. Nieaktywny odbiorca nic nie dostaje. Wycofana transakcja nie wysyła e-maila. E2E PL/EN na dwóch kontach: zgłoszenie → dzwonek organizatora → akceptacja → dzwonek zgłaszającego → rezygnacja → dzwonek organizatora.

**Odbiór ręczny.** Dwa okna (organizator i podróżnik), Mailpit w trzeciej karcie. Scenariusze: nowe zgłoszenie, przyjęcie, odrzucenie, zamknięcie naboru z oczekującym zgłoszeniem, rezygnacja. Przy każdym: czy autor rozumie treść powiadomienia i czy link prowadzi we właściwe miejsce.

**DoD.** Cztery historyjki działają w dzwonku i e-mailu, PL/EN.

**Stan (23 XII 2026):** zaimplementowany, ręczny odbiór odłożony. Zamknięcie naboru ma piąty rodzaj `application_closed` z neutralnym tekstem (`DECISIONS.md`).

```text
Wykonaj etap B1 z docs/PLAN-BETA.md: powiadomienia w dzwonku i e-mailem o nowym
zgłoszeniu, przyjęciu, odrzuceniu (także automatycznym przy zamknięciu naboru)
i rezygnacji uczestnika. Użyj NotificationService, e-mail po commicie transakcji,
szablony PL/EN, nowe rodzaje w dzwonku z linkami.
```

### Etap B2 — Zmiana hasła i usuwanie wypraw

**Cel.** Uzupełnić dwie podstawowe funkcje, których nie ma w kodzie ani w żadnym planie.

**Zakres (historyjki).**
- Zalogowany użytkownik zmienia hasło w ustawieniach konta.
- Organizator usuwa szkic albo wyprawę, której już nie chce.

**Reguły — zmiana hasła.**
- `POST /me/password {currentPassword, newPassword}`, tylko dla kont z hasłem lokalnym. Konto wyłącznie Google nie widzi tej sekcji.
- Te same wymagania co przy rejestracji (min. 12 znaków, Argon2id), limit prób jak przy ponownym uwierzytelnieniu, CSRF i Origin.
- Po zmianie wszystkie inne sesje użytkownika są unieważniane, bieżąca zostaje. E-mail z informacją o zmianie hasła (bez linku do zmiany).

**Reguły — usuwanie wyprawy (zatwierdzone 23 XII 2026, §4 D-2).**
- `DELETE /trips/{id}` tylko dla organizatora.
- Szkic (DRAFT) można usunąć zawsze, o ile nie ma w nim przyjętych uczestników.
- Wyprawę OPEN albo CLOSED można usunąć, gdy nie ma przyjętych uczestników. Oczekujące zgłoszenia są wtedy odrzucane z powiadomieniem z B1 (`kind` z osobnym tekstem: „Organizator usunął wyprawę”). Ponieważ `notifications` ma `ON DELETE CASCADE` na `trips`, wpis w dzwonku zniknąłby razem z wyprawą, więc zgłaszający dostają e-mail.
- Wyprawy z przyjętymi uczestnikami nie da się usunąć. UI wyjaśnia, że trzeba najpierw poczekać na rezygnacje (odwołanie wyjazdu dochodzi w P3).
- Usunięcie w jednej transakcji pod blokadą wyprawy: zgłoszenia, propozycje, głosy, powiadomienia i zdjęcia (zdjęcia bez powiązania sprząta istniejące zadanie). `applications.trip_id` nie ma kaskady, więc usuwamy kontrolowanie, tak jak w `DataRetention`. Zgłoszenia moderacyjne i audyt zostają (`ON DELETE SET NULL`), zgodnie z zasadami 7A.
- Okno potwierdzenia w UI z informacją, czego nie da się cofnąć.

**Testy.** Zmiana hasła: złe aktualne hasło, za krótkie nowe, limit prób, unieważnienie innych sesji, konto Google bez hasła. Usuwanie: cudza wyprawa (404), wyprawa z ACCEPTED (409), szkic, OPEN z oczekującymi (odrzucenie i e-maile), brak pozostałości w bazie, raport moderacyjny po usunięciu wyprawy dalej czytelny. E2E PL/EN obu przepływów.

**Odbiór ręczny.** Zmiana hasła i logowanie nowym hasłem w drugim oknie (stara sesja wylogowana). Usunięcie szkicu, usunięcie otwartej wyprawy z oczekującym zgłoszeniem (e-mail u zgłaszającego), próba usunięcia wyprawy z przyjętym uczestnikiem (czytelny komunikat).

**DoD.** Obie funkcje działają, polityka prywatności i regulamin uzupełnione, jeśli zmienia się opis usuwania danych.

**Stan (23 XII 2026):** zaimplementowany, ręczny odbiór odłożony. Migracja V27 przechowuje ślad usuniętej wyprawy dla moderacji i dziennego limitu publikacji (`DECISIONS.md`).

```text
Wykonaj etap B2 z docs/PLAN-BETA.md: zmiana hasła po zalogowaniu (unieważnienie
innych sesji, e-mail informacyjny) i usuwanie wyprawy przez organizatora według
reguł z planu (bez przyjętych uczestników, oczekujące odrzucane z e-mailem).
```

### Etap B3 — Wyszukiwarka profili po pseudonimie

**Cel.** Można znaleźć konkretną osobę po pseudonimie. Dziś profil otwiera się tylko z linku, a pseudonim nie jest unikalny.

**Zakres.** Jako użytkownik wpisuję pseudonim i widzę listę wszystkich profili z takim lub podobnym pseudonimem, a potem wybieram z niej osobę, której szukam.

**Reguły.**
- `GET /profiles?q=…&page=…`, minimum 2 znaki, wynik stronicowany (np. 20 na stronę).
- Wyszukiwanie dostępne tylko dla zalogowanych (ochrona przed masowym zbieraniem profili, §4 D-4).
- Dopasowanie bez rozróżniania wielkości liter i polskich znaków, z podobieństwem (np. `unaccent` + `pg_trgm` z indeksem GIN na `display_name`). Najpierw dokładne trafienia, potem podobne.
- Tylko konta ACTIVE z uzupełnionym profilem. Bez zablokowanych i usuwanych kont, bez własnego profilu w wynikach.
- Karta wyniku: pseudonim, wiek, zdjęcie, języki, „Na platformie od” — wyłącznie pola z publicznego DTO profilu. Żadnych kontaktów ani e-maila.
- Limit zapytań na użytkownika (np. 60 na minutę), `Cache-Control: private, no-store`, strona wyników `noindex`.
- Wejście do wyszukiwarki w nawigacji, strona PL/EN.

**Testy.** Wielkość liter i polskie znaki („Łukasz” = „lukasz”), literówka znajduje podobny profil, krótkie zapytanie (400), anonim (401), zablokowane konto niewidoczne, brak prywatnych pól w odpowiedzi, stronicowanie, limit. Sprawdzenie planu zapytania (`EXPLAIN`) przy indeksie. E2E PL/EN.

**Odbiór ręczny.** Kilka kont o podobnych pseudonimach (seed). Wyszukanie po fragmencie, z literówką i bez polskich znaków, otwarcie profilu z listy.

**DoD.** Wyszukiwarka działa dla zalogowanych, w PL i EN, bez ujawniania prywatnych danych.

```text
Wykonaj etap B3 z docs/PLAN-BETA.md: wyszukiwarka profili po pseudonimie dla
zalogowanych, dopasowanie bez wielkości liter i polskich znaków z podobieństwem,
tylko pola publicznego DTO, stronicowanie i limit zapytań.
```

### Etap B4 — Odwołanie od blokady konta

**Cel.** Zablokowany użytkownik ma ścieżkę odwołania. To też wymóg DSA. Szczegóły: `PLAN-8.md` §6.3 (8A3).

**Zakres.** Jako zablokowany użytkownik mogę się odwołać od blokady, podając powód.

**Reguły (z PLAN-8 §6.3).**
- Zablokowany nie może się zalogować, więc odwołanie idzie przez istniejący formularz `POST /reports` bez konta, z nową kategorią `ACCOUNT_APPEAL`: e-mail konta, powód 50–2000 znaków, Turnstile, limit 1 na dobę na adres.
- Neutralna odpowiedź, która nie zdradza, czy adres ma konto.
- Link do formularza w e-mailu o blokadzie.
- W panelu moderacji odwołanie widać przy koncie. Decyzja (odblokowanie albo odrzucenie) z powodem i audytem jak dziś, e-mail z rozstrzygnięciem.
- Bez migracji: kategoria dochodzi do słownika walidowanego w API.
- Regulamin PL/EN: procedura odwołania. Polityka: dane w odwołaniu.

**Testy.** Anonimowe odwołanie, limit 1 na dobę, neutralna odpowiedź dla nieistniejącego adresu, widoczność w panelu, odblokowanie z audytem. E2E PL/EN.

**Odbiór ręczny.** Admin blokuje konto → e-mail z linkiem → odwołanie → admin odblokowuje → użytkownik loguje się ponownie.

**DoD.** Pełna ścieżka odwołania działa, dokumenty uzupełnione.

```text
Wykonaj etap B4 z docs/PLAN-BETA.md (8A3 z PLAN-8 §6.3): odwołanie od blokady
przez formularz zgłoszeń bez logowania, kategoria ACCOUNT_APPEAL, link w e-mailu
o blokadzie, obsługa w panelu moderacji.
```

### Etap B5 — Umowa podróży

**Cel.** Każda grupa ma jedną, widoczną dla wszystkich „umowę podróży”: aktualne ustalenia wyjazdu i historię ich zmian. Działa jako zobowiązanie psychologiczne uczestników wobec siebie, które ma ograniczać rezygnacje. Nie jest umową prawną z platformą. Podstawa: `PLAN-8.md` §9 (8D1), zawężona.

**Zakres.** Jako uczestnik widzę „umowę podróży”: aktualne ustalenia wyjazdu i historię ich zmian, które grupa zaakceptowała jako wspólne zobowiązanie.

**Reguły.**
- Tabela `trip_agreements(id, trip_id, version, snapshot jsonb, source_revision, created_at)`, `UNIQUE(trip_id, version)`, wiersze niezmienne. `trips.agreement_version` wskazuje bieżącą wersję.
- **Migawka (pola istotne)** z istniejących pól: termin (`date_mode`, `date_from`, `date_to`, `duration_days`), lokalizacje, budżet, `target_people`. Format migawki jest rozszerzalny: pola z P1 (skład grupy, charakter wyjazdu) i P8 (kosztorys) dołączą w kolejnych wersjach bez zmiany starych migawek. To świadome odstępstwo od kolejności z PLAN-8 (8B cz. 2 przed 8D1) — zapisać w `DECISIONS.md`.
- **Wersja 1** powstaje przy pierwszej akceptacji uczestnika.
- **Kolejne wersje** powstają tylko z zatwierdzonej propozycji zmian (istniejące `ProposalService`: jednomyślność, jedna aktywna, reset głosów). Zatwierdzenie w tej samej transakcji tworzy nową wersję. Zmiany opisowe (tytuł, opis, „kogo szukam”, zdjęcia, język) nie tworzą wersji.
- **Migracja starych danych:** dla wypraw z ACCEPTED tworzymy wersję 1 z bieżących warunków.
- UI: na stronie wyprawy dla organizatora i przyjętych uczestników sekcja „Umowa podróży” z bieżącymi ustaleniami i historią wersji z różnicami (co, z czego na co, kiedy). Tekst wyjaśnia, że to wspólna deklaracja grupy, a nie umowa prawna z platformą.
- `GET /trips/{id}/agreements` tylko dla organizatora i uczestników ACCEPTED, `no-store`.
- Usunięcie wyprawy usuwa wersje. Retencja jak wyprawy (12 miesięcy po `date_to`).
- Regulamin i polityka PL/EN: czym jest umowa podróży, kto ją widzi, jak długo jest przechowywana.

**Poza zakresem.** Potwierdzanie wersji i statusy (B6), kontakty per kanał, usunięcie uczestnika, zakończenie i odwołanie wyjazdu (P3).

**Testy.** Pierwsza akceptacja tworzy wersję 1, druga akceptacja nie tworzy nowej. Zatwierdzona propozycja tworzy wersję 2 z poprawną migawką, odrzucona — nie. Zmiana opisowa nie tworzy wersji. Obcy użytkownik i zgłaszający PENDING nie widzą umowy (403/404). Migracja starych ACCEPTED. Brak umowy w anonimowym HTML i SSR. E2E PL/EN: akceptacja → umowa v1 → propozycja zmiany terminu → głosowanie → umowa v2 z różnicą.

**Odbiór ręczny.** Organizator i dwóch uczestników (trzy okna albo kolejne logowania). Umowa po pierwszej akceptacji, zmiana budżetu przez propozycję, historia wersji. Pytanie do autora: czy z ekranu jasno wynika, na co grupa się umówiła i co się zmieniło?

**DoD.** Umowa podróży widoczna dla grupy, historia wersji działa, dokumenty uzupełnione.

```text
Wykonaj etap B5 z docs/PLAN-BETA.md: umowa podróży jako niezmienne wersje ustaleń
(trip_agreements) tworzone przy pierwszej akceptacji i z zatwierdzonych propozycji,
widok bieżących ustaleń i historii z różnicami dla grupy. Bez potwierdzeń, statusów
i zgód na kontakt.
```

### Etap B6 — Statusy „zainteresowany” i „potwierdzony”

**Cel.** Przyjęty uczestnik najpierw rezerwuje miejsce jako „zainteresowany”, a do terminu wyznaczonego przez organizatora potwierdza umowę podróży i staje się „potwierdzony”. Organizator zaraz po terminie wie, kto jedzie, a niepotwierdzone miejsca się zwalniają. Podstawa: `PLAN-8.md` §9.4 i §9.11, zawężona. Wymaga B5.

**Zakres.** Jako przyjęty uczestnik mam najpierw status „zainteresowany”, a do terminu wyznaczonego przez organizatora potwierdzam udział i staję się „potwierdzony”.

**Reguły.**
- Stan wynika z potwierdzenia bieżącej wersji umowy (`agreement_confirmations(agreement_id, application_id, user_id, confirmed_at)`), bez nowego statusu w `applications`. ACCEPTED bez potwierdzenia = „zainteresowany”, z potwierdzeniem = „potwierdzony”. Akceptacja przez organizatora jest jego potwierdzeniem dla tej pary.
- `trips.confirm_deadline date`. Organizator ustawia go w edytorze, a jeśli jest pusty — w oknie pierwszej akceptacji (bez terminu nie można przyjąć). Warunek: dziś < termin < `date_from` (dla dat elastycznych początek okna). UI podpowiada 2–4 tygodnie przed wyjazdem.
- `applications.confirm_by` = koniec dnia terminu (Europe/Warsaw). Osoba przyjęta później albo mniej niż 7 dni przed terminem dostaje 7 dni od akceptacji, nie dłużej niż do dnia przed `date_from`.
- Przycisk „Potwierdzam” dostępny przez cały czas do terminu. `PUT /applications/{id}/confirmations/{version}/me`; nieaktualna wersja → `409 AGREEMENT_VERSION_STALE`.
- Zatwierdzona propozycja (nowa wersja z B5) zapisuje potwierdzenia wszystkich głosujących i organizatora.
- **Przypomnienia** `confirmation_due` 7 dni i 48 h przed `confirm_by` (dzwonek i e-mail).
- **Po terminie** zadanie harmonogramu w jednej transakcji pod blokadą wyprawy ustawia niepotwierdzonym `EXPIRED`, zwalnia miejsca, wysyła organizatorowi jedno zbiorcze powiadomienie `confirmation_expired`, a uczestnikom osobne. Po wygaśnięciu można zgłosić się ponownie (`retry_allowed = true`). Migracja rozszerza CHECK statusu `applications` o `EXPIRED`.
- Nowe `kind` także: `agreement_confirmed` (dla organizatora).
- Rezygnacja „zainteresowanego” bez powodu i bez skutków. (Historia rezygnacji dochodzi w P6.)
- Przedłużenie terminu organizator robi bez głosowania, z przeliczeniem `confirm_by` niepotwierdzonych. Skrócenie po akceptacji idzie przez propozycję (termin należy do migawki umowy).
- Migracja starych ACCEPTED: `confirm_by` = migracja + 7 dni, organizator dostaje prośbę o ustawienie terminu.
- UI: etykiety „Zainteresowany(-a)” / „Potwierdzony(-a)” w panelu organizatora, liście grupy i „Moich wyprawach”. Dla uczestnika: „Miejsce zarezerwowane — potwierdź umowę podróży do …”. Dla organizatora: licznik potwierdzeni / zainteresowani / wolne miejsca i data terminu.
- Dostęp do kontaktów bez zmian względem dzisiejszego modelu (zgody grupowe). Zmiana modelu kontaktów dopiero w P3.
- Regulamin i polityka PL/EN: termin potwierdzenia i skutki jego upływu.

**Testy (kontrolowany zegar).** Termin w przeszłości i ≥ `date_from` odrzucony (`400 INVALID_CONFIRM_DEADLINE`); akceptacja bez terminu wymaga jego podania; późna akceptacja dostaje 7 dni; przedłużenie przelicza terminy; przypomnienia 7 dni i 48 h; wygaśnięcie dokładnie na granicy; jedno zbiorcze powiadomienie organizatora; potwierdzenie starej wersji (409); równoległe potwierdzenie i rezygnacja; równoległa akceptacja ostatniego miejsca; wygaśnięcie zwalnia miejsce raz; ponowne zgłoszenie po wygaśnięciu; migracja starych ACCEPTED; usunięcie konta uczestnika. E2E PL/EN: akceptacja z terminem → „zainteresowany” → potwierdzenie → „potwierdzony”; drugi uczestnik nie potwierdza → wygaśnięcie (zegar testowy) → wolne miejsce.

**Odbiór ręczny.** Organizator ustawia termin przy pierwszej akceptacji, uczestnik potwierdza, drugi nie potwierdza. Wygaśnięcie i przypomnienia w środowisku odbioru przez przestawienie zegara aplikacji (zegar dev ustawiany w konfiguracji lub skrypcie odbioru — przygotowuje Claude Code).

**DoD.** Oba statusy, termin, przypomnienia i wygaśnięcie działają w PL i EN.

```text
Wykonaj etap B6 z docs/PLAN-BETA.md: statusy „zainteresowany” i „potwierdzony”
jako potwierdzenie bieżącej wersji umowy podróży, termin organizatora
(confirm_deadline), przypomnienia 7 dni i 48 h, wygaśnięcie niepotwierdzonych
ze zbiorczym powiadomieniem. Testy z kontrolowanym zegarem. Model kontaktów bez zmian.
```

### Etap B7 — Przegląd przed betą

**Cel.** Sprawdzić całość tak, jak zobaczy ją pierwszy użytkownik.

**Warunek startu.** Zakończony wspólny odbiór etapów z sekcji „Odłożone odbiory” w `ACCEPTANCE.md`.

**Zakres.**
- Regresja całej głównej ścieżki E2E PL/EN na świeżej bazie: rejestracja → potwierdzenie e-maila → profil i kontakty → utworzenie i publikacja wyprawy → wyszukanie wyprawy i profilu → zgłoszenie → powiadomienia → akceptacja z terminem → umowa podróży → potwierdzenie → kontakty w grupie → propozycja zmiany i nowa wersja umowy → rezygnacja → usunięcie konta.
- Moderacja: zgłoszenie, ukrycie wyprawy, blokada, odwołanie, odblokowanie.
- Prywatność: anonimowy HTML, payload SSR, publiczne DTO, sitemap i logi bez kontaktów, e-maili, umów i prywatnych danych. Wyszukiwarka profili bez danych prywatnych.
- Telefon (rozmiary 320 i 390 px) i desktop, PL i EN.
- Spójność regulaminu i polityki prywatności PL/EN z faktycznym działaniem po B1–B6 (nowa wersja regulaminu, np. `local-draft-3`). Ponowna akceptacja regulaminu nie jest potrzebna przed betą, bo nie ma jeszcze prawdziwych użytkowników.
- Pełny zestaw testów backendu i frontendu, lista znanych ograniczeń w `STATUS.md`.

**Odbiór ręczny.** Autor przechodzi główną ścieżkę na dwóch kontach i na telefonie.

**DoD.** Brak błędów blokujących, dokumenty zgodne z kodem, autor potwierdza gotowość do wdrożenia.

```text
Wykonaj etap B7 z docs/PLAN-BETA.md: pełna regresja głównej ścieżki E2E PL/EN na
świeżej bazie, kontrola prywatności HTML/SSR/DTO/sitemap/logów, widoki mobilne,
spójność regulaminu i polityki z kodem. Nie dodawaj nowych funkcji; zgłoś błędy
i popraw tylko te, które blokują betę.
```

### Etap B8 — Wdrożenie i zamknięta beta

**Cel.** Aplikacja działa pod prawdziwym adresem dla pierwszych użytkowników. Podstawa: `PLAN.md` etap 9, z warunkiem bety zastąpionym przez odbiór B0–B7.

**Zakres techniczny (Claude Code, po decyzji autora o wdrożeniu).** Sprawdzenie aktualnych cen i wybór hostingu, produkcyjne obrazy i Compose, Caddy, domena i SSL, produkcyjne Google OIDC, Turnstile i dostawca poczty, oddzielenie dev/test od prod (seedy, cookies, sekrety, flaga telefonu wyłączona), szyfrowany backup poza serwerem z próbą odtworzenia do czystej bazy, monitoring, rollback obrazu, krytyczne E2E na HTTPS.

**Zadania autora (poza kodem).**
- Ostateczna nazwa produktu w konfiguracji.
- Dane administratora w regulaminie i polityce prywatności, przegląd prawny obu dokumentów.
- 10–20 prawdziwych ogłoszeń przed zaproszeniem użytkowników.
- Lista 5–10 osób do zamkniętej bety i kanał zbierania uwag.

**DoD.** Restart serwera nie niszczy aplikacji, odtworzenie z backupu sprawdzone, rollback sprawdzony, brak wycieku kontaktów, sekrety produkcyjne różne od dev, pierwsi użytkownicy zaproszeni.

```text
Przygotuj etap B8 z docs/PLAN-BETA.md (PLAN.md etap 9): produkcyjne obrazy,
Compose, Caddy, backup z próbą odtworzenia, monitoring i rollback. Sprawdź aktualne
koszty przed wyborem usług. Przygotuj wdrożenie do ręcznego zatwierdzenia.
Nie kupuj usług i nie publikuj samodzielnie.
```

---

## 3. Etapy po starcie bety

Opis skrócony. Przed rozpoczęciem każdego etapu P Claude Code rozpisuje go w tym pliku w tym samym formacie co B (cel, zakres, reguły, testy, odbiór, DoD, polecenie), na podstawie wskazanych sekcji PLAN-8 i zmian ustalonych z autorem. Kolejność można zmienić po rozmowach z użytkownikami bety.

| Etap | Zakres | Podstawa | Zależności |
| --- | --- | --- | --- |
| P1 | Charakter wyjazdu i skład grupy (min. liczba osób, przedział wieku), nowe filtry; nowe pola trafiają do migawki umowy podróży | PLAN-8 §7 (8B cz. 2) | B5 |
| P2 | Czat tekstowy 1:1 organizator–zgłaszający od wysłania zgłoszenia; zgłoszenie rozmowy przez istniejące zgłoszenie użytkownika z kategorią „rozmowa”; ponowna akceptacja regulaminu po jego zmianie | PLAN-8 §8 (8C) bez blokowania użytkowników, §4.8 | — |
| P3 | Kontakty per kanał i odbiorca z cofaniem (zastępują zgody grupowe); usunięcie uczestnika z powodem; zakończenie i odwołanie wyjazdu | PLAN-8 §9.3–9.6 (reszta 8D1) | B6 |
| P4 | Odbyte podróże na profilu: dodawane samodzielnie (także sprzed aplikacji) i odbyte przez aplikację, wyróżnione | nowe; zakończenie wyjazdu z P3 | P3 |
| P5 | Opinie po wyjeździe: potwierdzenie wspólnej podróży, opinie obu osób ujawniane jednocześnie, jednorazowa odpowiedź | PLAN-8 §12 (8F) | P3 |
| P6 | Potwierdzenie ostatecznego składu; lista oczekujących i rezerwowa, szukanie wypraw potrzebujących zastępstwa; przekazanie roli organizatora; historia wszystkich rezygnacji z oznaczeniem późnych | PLAN-8 §10 (8D2) bez głosowania nad zastępcą i przy spadku poniżej minimum | B6, P1 |
| P7 | Kompatybilność z innym użytkownikiem pod względem stylu podróżowania | PLAN-8 §13 (8G), uproszczone; wraca opcja „tylko do porównań” ukryta w B0 | B0 |
| P8 | Kosztorys z wariantami i kosztem na osobę; prywatne przygotowania; wbudowany kalkulator rozliczeń (kto ile zapłacił, kto komu oddaje, przypomnienia), bez integracji ze Splitwise | PLAN-8 §14 (8H1, 8H2) | B5 |
| P9 | Lista marzeń, dostępność, kompletność profilu | PLAN-8 §7 (8B cz. 3) bez krajów odwiedzonych (są w P4) | — |

**Backlog (bez terminu):** czat grupowy; powiadomienia o nowych pasujących wyprawach z możliwością wyłączenia; włączenie potwierdzenia telefonu (kod gotowy, ukryty w B0), jeśli okaże się potrzebne; płeć i grupy jednopłciowe; quiz „typ podróżnika”; płatne wyróżnienie wyprawy lub oferty biura podróży; afiliacja, reklamy, konto premium.

**Usunięte z zakresu (decyzja autora 21 XII 2026):** blokowanie użytkowników przez użytkowników, „Zgłoś” z kontekstu, centrum bezpieczeństwa (strona, checklista, podsumowanie dla bliskiej osoby, „Muszę wrócić”), zamrożenie wyprawy po blokadzie organizatora, głosowanie przy spadku poniżej minimum, plan dnia i dołączanie na etapie podróży, limity dla nowych kont i wymóg telefonu dla organizatorów, weryfikacja dokumentu tożsamości, „Zostańmy w kontakcie”, aplikacja natywna, zapisane filtry, unikalny nick oraz imię i nazwisko w profilu.

---

## 4. Decyzje do podjęcia przez autora

| ID | Pytanie | Propozycja | Kiedy potrzebna |
| --- | --- | --- | --- |
| D-1 | Co z preferencjami „Jak podróżuję” (8B cz. 1, DRAFT)? | **Podjęta 22 XII 2026:** zostają na start, opcja „tylko do porównań” ukryta do P7. | — |
| D-2 | Reguły usuwania wyprawy (B2): czy wyprawę z oczekującymi zgłoszeniami można usunąć od razu? | **Podjęta 23 XII 2026:** tak, od razu, a zgłaszający dostają e-mail. Wyprawy z przyjętym uczestnikiem usunąć nie można. | — |
| D-3 | Czy przed betą potrzebne jest wyłączanie e-maili o zgłoszeniach w ustawieniach? | **Podjęta 23 XII 2026:** nie, to e-maile transakcyjne. Wyłączanie dodamy razem z powiadomieniami o pasujących wyprawach. | — |
| D-4 | Czy wyszukiwarka profili ma być dostępna dla gości? | Nie, tylko dla zalogowanych. | B3 |
| D-5 | Ostateczna nazwa produktu (lokalnie testowana „Wspólna Droga”). | — | B8 |
