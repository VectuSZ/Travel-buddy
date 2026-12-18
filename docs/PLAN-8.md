# Plan implementacji etapów 8A–8H

Wersja: 1.2 — 18 grudnia 2026 (1.1: decyzje D1–D15; 1.2: ustalenia zespołu, §3a). Źródła: `PLAN.md` (§5, etap 8), odpowiedzi autora w `PLAN-8-PYTANIA.md` i `PLAN-8-DECYZJE.md`, FigJam „projekt-JAZDA” (tabela rozwiązań zaufania, badania 1–8, 19 user stories, ścieżki użytkownika) i obecny kod (migracje V1–V22).

Ten dokument **zastępuje szczegółowy opis 8A–8H z `PLAN.md`**. Ogólne zasady z `PLAN.md` (§2–§4, §5.1, wspólne warunki odbioru etapu 8) i `AGENTS.md` nadal obowiązują. Plan to specyfikacja do realizacji podetap po podetapie, a nie polecenie wykonania całości naraz.

**Bramka.** Implementacja 8A zaczyna się po odbiorze całego dotychczasowego MVP (1–7B), zgodnie z `PLAN.md`. Decyzje D1–D15 są podjęte (§3).

---

## 1. Najważniejsze wnioski ze źródeł

| Źródło | Wniosek dla etapu 8 |
| --- | --- |
| Tabela rozwiązań zaufania (FigJam) | Priorytet „bardzo wysoki”: weryfikacja tożsamości, wzajemne opinie, rozbudowany profil, zgłaszanie i blokowanie. „Wysoki”: komunikator, rozmowy wideo przed wyjazdem, wyjazdy grupowe. „Średni”: udostępnianie planu bliskim, centrum bezpieczeństwa, kontakt z poprzednimi współpodróżnikami. |
| Badanie 1 | Dopasowanie (budżet, styl, doświadczenie, oczekiwania) ważniejsze niż identyczny termin. Cztery cechy towarzysza: inteligencja emocjonalna, doświadczenie, dopasowanie, sumienność. |
| Badania 2, 6 | Pomoc w barierach organizacyjnych i podziale kosztów. Dwa tryby: „planujemy razem” albo „dołączam do istniejącego planu i akceptuję zasady”. |
| Badanie 4 | Filtry budżetu, tempa i stylu; tempo ważne dla 76,9%. Weryfikacja profilu. |
| Badanie 5 | Łatwe porównywanie konkretnych informacji, także kilku kandydatów obok siebie. |
| Badania 7, 8 | Zaufanie budują zweryfikowane profile, opinie i rozmowy przed wyjazdem. |
| Ankieta (40 odp., kierunkowo) | Spotkanie na żywo 78%, wideo 5%. Czas razem/osobno: 50% wybiera środek skali. Grupa 3–4 osoby: 40%. Brak zaangażowania jest problemem dla 55%, a obawa o podział kosztów dla 28%. Czat grupowy ważny dla 35%. Weryfikacja tożsamości 38%. |

Liczby z ankiety traktujemy kierunkowo i weryfikujemy w becie (§16).

### Pokrycie user stories z FigJam

| US | Treść (skrót) | Gdzie |
| --- | --- | --- |
| 1, 2, 11, 12 | Przeglądanie, własne ogłoszenie, termin, zatwierdzanie | MVP (gotowe) |
| 3 | Opinie innych użytkowników | 8F |
| 4 | Profil ze zdjęciami i stylem | MVP + 8B |
| 5, 9 | Filtrowanie, wyprawa pod styl | 8B |
| 6 | Komunikacja ze współpodróżnikami | 8C (1:1); czat grupowy jako pierwszy punkt backlogu Fazy 2 |
| 7 | Zgłoś lub zablokuj | MVP (etap 6) + 8C |
| 8 | Ograniczenia płci, liczby osób i wieku | 8B (wiek, min/max); płeć poza etapem 8 (D4), schemat przygotowany na późniejszy warunek |
| 10 | Orientacyjny budżet | MVP + 8H1 |
| 13 | Wstępny plan i atrakcje | MVP + prywatne przygotowania w 8H1 |
| 14 | Wpływ uczestnika, głosowanie | Propozycje z etapu 5 + wersje ustaleń 8D1; głosowanie nad aktywnościami w backlogu |
| 15 | Dołączenie na wybranym etapie podróży | Backlog Fazy 2 |
| 16 | Minimalna i maksymalna liczba osób | 8B (pola), 8D2 (reguły spadku poniżej minimum) |
| 17 | Odznaka organizatora po udanych wyjazdach | 8F (liczba obustronnie potwierdzonych wyjazdów, bez wyniku punktowego) |
| 18 | Udostępnienie planu bliskiej osobie | 8E |
| 19 | Porady bezpieczeństwa | 8E |

---

## 2. Zmiany względem `PLAN.md`

1. **Jedna ścieżka zmian (pytanie 2 A).** Istniejące propozycje i głosowania (V20–V22) stają się sposobem tworzenia nowej **wersji ustaleń**. Zatwierdzona propozycja tworzy niezmienną migawkę. Nie ma osobnego, równoległego mechanizmu.
2. **Podział 8A, 8D i 8H.** 8A1 obejmuje e-mail, 8A2 telefon. 8D1 to wersje, potwierdzenia, zgody i usunięcie uczestnika, 8D2 skład grupy, lista oczekujących i przekazanie roli. 8H1 to kosztorys i przygotowania, 8H2 księga rozliczeń. Powodem jest rozszerzenie zakresu w uwagach autora 1, 3 i 5.
3. **Etap przygotowawczy 8.0** obejmuje nazwę produktu w konfiguracji (uwaga 7), wspólny serwis powiadomień i słowniki wartości.
4. **Weryfikacja telefonu** przechodzi z backlogu Fazy 2 do 8A2 (D1). Weryfikacja dokumentu pozostaje poza etapem 8: plan opisuje tylko kontrakt integracji niezależny od dostawcy (D3).
5. **Księga rozliczeń** przechodzi z backlogu Fazy 3 do 8H2 (D12).
6. **Palenie i alkohol** znikają z preferencji profilu. Dzielenie pokoju staje się polem wyprawy. Dochodzą: motywacje, poziom aktywności, sposób organizacji, rola w grupie, wielkość grupy, forma poznania przed wyjazdem, tryb planowania wyprawy i spotkanie zapoznawcze.
7. **Kontakt.** Zawsze wymaga zgody właściciela na konkretny kanał. Po wzajemnym potwierdzeniu ustaleń UI zachęca do udostępnienia. Właściciel może udostępnić kanał wcześniej z własnej inicjatywy (pytanie 16).
8. **Opisowe zmiany wyprawy** (opis, zdjęcia, tytuł) przy zaakceptowanych uczestnikach organizator wprowadza bez głosowania, a uczestnicy dostają powiadomienie. To zmiana reguły z etapu 5 (D9).
9. Wszystkie funkcje etapu 8 są bezpłatne (uwaga 8).

---

## 3. Decyzje autora (D1–D15)

Pytania i pełne odpowiedzi: `PLAN-8-DECYZJE.md`. Wszystkie decyzje podjęte 7 grudnia 2026. Kolumna „Gdzie” wskazuje miejsce w planie.

| # | Temat | Decyzja | Gdzie |
| --- | --- | --- | --- |
| D1 | Weryfikacja telefonu | Podetap 8A2. Telefon opcjonalny, niczego nie blokuje. Lokalnie SMS przez Mailpit, dostawca w etapie 9. Furtka: warunki publikacji sprawdza jedna metoda (`Verifications.requireForPublish`), więc wymóg telefonu dla organizatorów po becie to zmiana jednej reguły i dokumentów, bez migracji. Pytanie w §16. | §6.1, §6.2 |
| D2 | Wiarygodność na profilu | Osobne oznaczenia (e-mail, telefon, staż, wspólne wyjazdy), bez wspólnego wskaźnika ani wyniku. | §6, §12 |
| D3 | Weryfikacja dokumentu | Poza etapem 8. Kontrakt integracji niezależny od dostawcy: wymienny adapter, zapisujemy tylko wynik, poziom, dostawcę i datę, nigdy obrazu dokumentu. | §5.3 |
| D4 | Płeć | Na razie bez płci. 8B wprowadza przedział wieku i min/max liczbę osób. Warunki udziału sprawdza jeden komponent `TripEligibility`, więc późniejszy warunek płci to nowa kolumna wyprawy, nowe pole profilu i jedna reguła, bez przebudowy. Pytanie o grupy jednopłciowe w §16. | §7.4, §16, §17 |
| D5 | Styl `comfort` | Zostaje widoczny w starych danych, niedostępny do wyboru. | §7.2 |
| D6 | Waluty | Budżet, filtry i kosztorys w PLN. Księga rozliczeń wielowalutowa (krótka lista ISO 4217), salda osobno dla każdej waluty, bez kursów. | §14 |
| D7 | Skład potwierdzony | Organizator ogłasza skład potwierdzony: nabór się zamyka, rezygnacja wymaga powodu i stosuje opublikowane zasady. Po rezygnacji organizator może otworzyć miejsce jako **zastępstwo**: przyjęcie zastępcy to propozycja składu zatwierdzana przez pozostałych i tworząca nową wersję ustaleń. Spadek poniżej minimum uruchamia **głosowanie grupy** z czterema opcjami: szukamy zastępcy / mniejszy skład z przeliczeniem kosztów / przesunięcie terminu / anulowanie. | §10 |
| D8 | Sygnał „pojechał(a)bym ponownie” | Widzi tylko autor. Moderator wyłącznie w zgłoszeniu dotyczącym tej pary. W becie tylko anonimowe agregaty. | §12 |
| D9 | Zmiany bez głosowania | Tytuł, opis planu, „kogo szukam”, zdjęcia i język bez głosowania, z powiadomieniem. Warunki składu (wiek, min/max) są osobnymi polami i zawsze idą przez głosowanie. Tekst „kogo szukam” nie może ich zmieniać: edytor to wyjaśnia i kieruje do pól składu. | §9.2 |
| D10 | Wartości pól wyprawy | Według §7.2, z dopisanym „kamper/van” w transporcie i noclegu. Dzielenie pokoju to pole wyprawy. Palenie i alkohol nie są polami profilu. | §7.2 |
| D11 | Kontakt alarmowy | Nie przechowujemy danych osoby trzeciej. Podsumowanie wyjazdu do skopiowania lub wydruku, które użytkownik sam przekazuje. | §11.4 |
| D12 | Księga rozliczeń | 8H2, statusy „zapłaciłem” i „otrzymałem”, bez płatności i numerów kont. | §14.2 |
| D13 | Dokumenty | Regulamin: `local-draft-3` w 8C, `local-draft-4` w 8F, z ponowną akceptacją. Polityka prywatności w każdym podetapie. Zaległość z 7B (zdjęcia, powiadomienia, propozycje, dane zgłaszającego) w 8.0 dla polityki, a w regulaminie razem z `local-draft-3`. | §4.8, §5, §8.8 |
| D14 | Kontakt po wyjeździe | Udostępnienia działają 14 dni po COMPLETED, potem wygasają. Rozmowa tylko do odczytu, usuwana po 90 dniach. „Zostańmy w kontakcie” trafia do backlogu. | §9.4, §17 |
| D15 | Spotkanie zapoznawcze | Pole wyprawy: brak / zalecane / wymagane. Przy „wymaganym” obie strony deklarują „spotkaliśmy się”, wybierając na żywo albo online. Na żywo rekomendowane. To deklaracja, bez weryfikacji. | §7.2, §9.4 |

## 3a. Ustalenia zespołu z 18 grudnia 2026 (wersja 1.2)

Źródło: dokument „JAZDA plan wdrożenia dla Claude Code” (odpowiedzi trzech autorów: A1, A2, L). Decyzje D1–D15 nadal obowiązują. Punkty sprzeczne z D1–D15, z tym planem albo z `AGENTS.md` są zebrane w §3b i rozstrzygnięte przez autora 18 grudnia 2026. W tekście podetapów oznaczono je „(K…)”.

### Zasady potwierdzone ponownie

- Aplikacja nie pośredniczy w płatnościach: nie przyjmuje, nie trzyma i nie inicjuje płatności, nie pobiera opłat, nie przechowuje numerów kont.
- Kontakty dopiero po akceptacji i za zgodą właściciela (§9.4).
- Weryfikacja dokumentu poza etapem 8 (D3). Przechowujemy najwyżej wynik.

### Co już było w planie 1.1 (bez zmian)

Osobne odznaki weryfikacji (D2), telefon w 8A2, pole spotkania zapoznawczego (D15), blokowanie i zgłaszanie (8C), usunięcie uczestnika z powodem (8D1), lista oczekujących i przekazanie roli (8D2), opinie po wyjeździe (8F), liczba wspólnych wyjazdów jako odznaka, porównanie kandydatów (8G), księga rozliczeń bez pośrednictwa (8H2), budżet w PLN i wielowalutowa księga (D6).

### Nowe elementy według podetapów

| Podetap | Nowe w wersji 1.2 | Szczegóły |
| --- | --- | --- |
| **8A3 (nowy)** | Odwołanie od blokady konta (limity nowych kont odłożone, K11) | §6.3 |
| 8B | Tryb wyjazdu (Razem / Mieszany / Luźny) i reguła „można się odłączyć”, sposób rozliczania w ogłoszeniu, miejsce zamieszkania organizatora jako filtr; część 3 profilu: kraje odwiedzone, wishlist, opcjonalne pola, dostępność w kalendarzu, wskaźnik kompletności profilu, pytania pomocnicze do „O mnie” (szybkie pytania i „typ podróżnika” przechodzą do późniejszego quizu, K14) | §7.9 |
| 8C | Nieobowiązkowe podpowiedzi „Wasza wspólna droga” w rozmowie | §8.10 |
| 8D1 | Statusy „zainteresowany” i „potwierdzony” z jednym terminem potwierdzenia ustalanym przez organizatora (K10), nazwa „Umowa podróży” dla wersji ustaleń i jej treść, powód usunięcia `non_payment` | §9.11 |
| 8D2 | Rezygnacja z powodem i wiadomością do grupy, opis skutków i ostrzeżenie finansowe, rezerwowi z kolejnością ustalaną przez organizatora (K15), filtr „Zastępstwo” na liście wypraw, automatyczna oferta przejęcia roli (K16), historia późnych rezygnacji (K7) | §10.8 |
| 8E | Awaryjne opuszczenie podróży (informacja i numery, bez własnego supportu), podsumowanie dla zaufanej osoby z uczestnikami za ich zgodą (K12), treści ostrzegawcze o płatnościach, plan B w checkliście | §11.7 |
| 8F | Prawo do publicznej odpowiedzi na opinię | §12.10 |
| 8G | Dopasowanie do wyprawy z uwzględnieniem obecnych uczestników, zbieżność dostępności | §13.5 |
| 8H1 | Pozycje kosztorysu z wariantami ceny (np. pokoje), kolejność płatności | §14.3 |
| 8H2 | Lista opłat ze statusem każdego uczestnika, terminy i przypomnienia, opcjonalny link do zewnętrznego Splitwise | §14.4 |

Poza etapem 8 (backlog, §17): SOS z lokalizacją, logowanie przez inne serwisy społecznościowe, odznaki za quizy, wspólne quizy i „travel challenges”, wideo, weryfikacja dokumentu + selfie, afiliacja, premium, narzędzia i konta organizatorów/biur, wspólne planowanie noclegów i atrakcji z partnerami, własne biuro podróży i wyjazdy platformy. Opłata za ogłoszenie odrzucona.

## 3b. Decyzje K1–K16 (podjęte 18 grudnia 2026)

K1–K7 pochodzą z dokumentu zespołu, K8–K16 to sprzeczności znalezione przy porównaniu z planem i kodem.

**Odpowiedź autora: wszystko według R, poza K10, K11 i K14:**
- **K10:** termin potwierdzenia nie jest liczony od akceptacji. Organizator ustala **jeden termin dla całej wyprawy**. Do niego uczestnik jest „zainteresowany”: może poznać grupę, rozmawiać i zrezygnować bez skutków. Przed terminem zaznacza „potwierdzam”. Kto nie potwierdzi, traci miejsce, a organizator od razu wie, że ma wolne. Cel: uniknąć sytuacji, w której ktoś był na czacie i pytał, ale ostatecznie nie jedzie. Szczegóły w §9.11.
- **K11:** limitów dla nowych kont na razie nie ma, wartości do ustalenia później. 8A3 obejmuje tylko odwołanie od blokady (§6.3). Istniejące limity z MVP bez zmian.
- **K14:** szybkie pytania (w tym „zachowanie w konflikcie”) i „typ podróżnika” wejdą później w osobnym quizie (backlog, §17). Nie wchodzą do 8B cz. 3.
- **K3:** według R zostaje jedno opcjonalne zdjęcie profilu, model z etapu 4 bez zmian.

Tabela poniżej pokazuje pytania i rekomendacje w pierwotnej postaci.

| # | Pytanie | R | Blokuje |
| --- | --- | --- | --- |
| K1 | Telefon wymagany do publikacji i zgłoszenia (L) czy opcjonalny (D1)? | D1 bez zmian; ewentualny wymóg po becie | 8A3 |
| K2 | Płeć i preferencje składu w profilu (A1, A2) czy D4? | D4 bez zmian | — |
| K3 | Dwa obowiązkowe zdjęcia profilu (A1)? | Nie. Jedno opcjonalne jak dziś; ewentualnie do 3 opcjonalnych w 8B cz. 3 | 8B cz. 3 |
| K4 | Usuwanie zaakceptowanego uczestnika: już zdecydowane w 8D1 (pytanie 15). Czy dodać powód „nie płaci” (A2)? | Tak, `non_payment` | 8D1 |
| K5 | Czy cała grupa widzi status opłat każdego uczestnika („kto komu wisi”)? | Tak, tylko potwierdzona grupa, bez kwot spoza wyprawy | 8H2 |
| K6 | Własny support i SOS (L)? | Nie w etapie 8: tylko informacja i numery alarmowe | 8E |
| K7 | Historia późnych rezygnacji: czy w ogóle (dziś „rezygnacja nie wpływa na reputację”, §10.1, §12.2), progi i kary po 3+ późnych? | Tak, widoczna tylko organizatorowi przy rozpatrywaniu zgłoszenia, wygasa po 12 mies. Progi: ≥ 30 dni przed `date_from` bez wpisu, 14–29 dni „późna”, < 14 dni „bardzo późna”. Kary: ostrzeżenie po 2 wpisach, limit 1 aktywnego zgłoszenia po 3 wpisach w 12 mies. Bez automatycznego usuwania ze społeczności | 8D2 |
| K8 | Linki do mediów społecznościowych na publicznym profilu (A1) łamią zasadę „publiczne DTO bez kontaktów” (`AGENTS.md`) i model kontaktów po akceptacji | Nie publikować. Instagram zostaje kanałem udostępnianym w 8D1 | 8B cz. 3 |
| K9 | Czat z organizatorem przed wysłaniem zgłoszenia (A2) narusza model „rozmowa = zgłoszenie” (8C) | Bez osobnego czatu. Zgłoszenie już otwiera rozmowę przed decyzją, a wycofanie PENDING nie ma skutków | 8C |
| K10 | Termin potwierdzenia: stałe 7 dni (pytanie 14) czy ustawiany przez organizatora i „okres zobowiązania 2–4 tyg.” (A1, A2)? | Organizator wybiera 7–28 dni, domyślnie 14, liczone od akceptacji | 8D1 |
| K11 | Limity nowych kont i zawieszenie (A1, L): wartości, znaczenie „max 2 zgłoszenia” (L), czy zawieszenie automatyczne? | Konto < 14 dni: 1 otwarta wyprawa i 2 zgłoszenia PENDING. Zawieszenie tylko decyzją moderatora, z odwołaniem | 8A3 |
| K12 | Podsumowanie dla zaufanej osoby z listą uczestników (A1) vs D11 i §11.4 („bez cudzych danych”) | Tylko pseudonimy uczestników, którzy wyrazili zgodę na tej wyprawie; nic nie przechowujemy o osobie trzeciej | 8E |
| K13 | Tryb wyjazdu Razem / Mieszany / Luźny dubluje pole wyprawy `together_scale` 1–5 (§7.2) | Tryb zastępuje `together_scale` w wyprawie (pole jeszcze niezaimplementowane). Profil zachowuje skalę; porównanie: 1–2 = luźny, 3 = mieszany, 4–5 = razem | 8B cz. 2 |
| K14 | Szybkie pytanie „zachowanie w konflikcie” i „typ podróżnika” vs „poza zakresem: profilowanie psychologiczne” (`PLAN.md` §7) | Dopuścić jako opcjonalne deklaracje, domyślnie „tylko do porównań”. Etykieta „typ podróżnika” tylko z wyboru użytkownika, bez wyliczania typu osobowości | 8B cz. 3 |
| K15 | Rezerwowi z odrzuconych (A1) vs „brak ponownego zgłaszania po odrzuceniu” | Organizator zamiast odrzucenia wybiera „Na listę rezerwową”. REJECTED pozostaje ostateczne | 8D2 |
| K16 | Automatyczne przejęcie roli organizatora (A2) vs obecna reguła „odejście bez przekazania = odwołanie” | Oferta kolejno dla potwierdzonych uczestników według daty akceptacji, 3 dni na każdą; brak chętnych → odwołanie | 8D2 |

## 4. Zasady przekrojowe

### 4.1. Migracje i model

- Numeracja od **V23**. Każdy podetap ma własne migracje, a numery w tym planie są orientacyjne.
- Konwencje z `PLAN.md` §2.1: UUID z aplikacji, `timestamptz`, `numeric(10,2)`, `varchar` + `CHECK` zamiast ENUM, `version` do optimistic locking.
- Migracje rozszerzające są zgodne wstecz. Usuwanie kolumn (np. `group_consent` po 8D1) robimy dopiero w następnym podetapie, gdy kod już z nich nie korzysta.
- Każdą migrację sprawdzamy na kopii schematu z danymi poprzedniego etapu, z walidacją Hibernate (`validate`).
- Słowniki wartości to stałe kody w Javie, jeden plik `Vocabulary` na moduł. Etykiety PL/EN trzymamy w i18n. W bazie `CHECK` tylko tam, gdzie lista jest stabilna (statusy). Słowniki preferencji walidujemy w API, żeby rozszerzenie listy nie wymagało migracji.

### 4.2. Powiadomienia

- Tabela `notifications` (V22) zostaje. Istniejące triggery propozycji też zostają.
- Nowe zdarzenia tworzy `NotificationService.notify(recipient, tripId, eventKey, kind)` w tej samej transakcji co zmiana stanu. Pomija odbiorców nieaktywnych i zablokowanych przez nadawcę. `ON CONFLICT DO NOTHING` chroni przed duplikatami.
- Każdy nowy `kind` ma zdefiniowanych odbiorców, etykiety PL/EN i link docelowy. Listy rodzajów są w podetapach.
- Wiadomości z 8C **nie** tworzą wpisów w `notifications`. Licznik nieprzeczytanych liczony jest z kursorów odczytu, żeby nie zalewać dzwonka.
- Zdarzenia zależne od czasu (przypomnienia, wygaśnięcia, retencja) obsługuje istniejące zadanie harmonogramu z `DataRetention`, z `DataClock` umożliwiającym testy z kontrolowanym zegarem.

### 4.3. Uprawnienia i prywatność

- Prywatne endpointy: sesja, aktywne konto, kontrola relacji przy każdym żądaniu, osobne DTO, `Cache-Control: no-store`. Zapis wymaga dodatkowo Origin i CSRF.
- Blokada (8C) to jeden predykat `Blocks.between(a, b)` używany we wszystkich ścieżkach: rozmowy, kontakty, zgłoszenia, porównania, grupa, powiadomienia, opinie.
- Niepotwierdzony e-mail (8A1) blokuje publikację, nowe zgłoszenie i wysłanie wiadomości. Serwer zwraca `403 EMAIL_NOT_VERIFIED`.
- Anonimowy HTML, payload SSR i logi sprawdzamy w każdym podetapie pod kątem prywatnych danych: kontaktów, wiadomości, preferencji „tylko do porównań”, checklist, prywatnego feedbacku i księgi.

### 4.4. Usuwanie konta i retencja

- Każda nowa tabela ma w tym samym podetapie zdefiniowane: kasowanie kaskadowe albo kontrolowane w `AccountDeletion.erase`, kolejność względem `applications` i `trips`, retencję w `DataRetention.clean` oraz test DELETION_PENDING z ponowieniem zadania.
- `AccountDeletion.request` już wycofuje aktywne zgłoszenia. W 8D1 rozszerzamy to o przekazanie roli lub anulowanie wypraw organizatora (§10.3) oraz o wygaszenie udostępnień kontaktu.

### 4.5. Nazwa produktu (uwaga 7)

Nazwa trafia do jednej konfiguracji: `app.name` w backendzie i `runtimeConfig.public.appName` w Nuxt. W treściach i18n używamy interpolacji `{appName}`. Szczegóły w 8.0.

### 4.6. Testy (każdy podetap)

- Backend: testy integracyjne `@QuarkusTest` na PostgreSQL z `TestDataClock`. Obejmują uprawnienia (obce ID, blokada, nieaktywne konto), wyścigi (`SELECT … FOR UPDATE`), migrację starych danych i usunięcie konta.
- Frontend: `npm run typecheck`, `npm run build` i Playwright PL/EN dla nowych przepływów. Słowniki PL i EN mają identyczny zestaw kluczy.
- Ręczny odbiór przygotowuje skill `odbior-etapu` w `ACCEPTANCE.md`. Scenariusze podane w podetapach to podstawa do tej instrukcji.
- Polecenia uruchamiania zgodne z README. Nie deklarujemy wyniku testu, którego nie uruchomiono.

### 4.7. Dokumenty i decyzje

Każdy podetap aktualizuje `DECISIONS.md`, `STATUS.md` i README (jeśli zmieniają się polecenia) oraz politykę prywatności PL/EN (cel, odbiorcy, widoczność, retencja).

### 4.8. Ponowna akceptacja regulaminu

Jeśli w kodzie nie ma przepływu ponownej akceptacji, dodaje go 8C: po zalogowaniu użytkownik ze starszym `terms_version` widzi ekran akceptacji, a zapisy (POST/PATCH/PUT/DELETE, poza wylogowaniem i usunięciem konta) zwracają `403 TERMS_UPDATE_REQUIRED`.

---

## 5. Etap 8.0 — Przygotowanie (4–6 h)

> **Status 7 XII 2026: zaimplementowany jako DRAFT przed zakończeniem odbioru MVP** (STATUS.md, DECISIONS.md). Komponent `<CodeSelect>` / `<CodeChips>` i tablica linków dzwonka zostały przeniesione do 8B i 8C, gdzie powstaną razem z pierwszym użyciem.

**Cel.** Rzeczy wspólne, których potrzebują wszystkie dalsze podetapy.

- **Nazwa produktu.** Dziś „Travel Buddy” jest wpisane na stałe m.in. w `app.vue`, `usePublicHead.ts`, `login.vue`, `register.vue`, `forgot-password.vue`, `reset-password.vue`, `trip-detail/[id]/[[slug]].vue`, `ModerationMail.java` i 6 wpisach w każdym słowniku i18n. Należy je zastąpić konfiguracją (§4.5). Nadawcę poczty bierzemy z konfiguracji. Test: zmiana `APP_NAME` w `.env` zmienia nagłówek, tytuły stron i temat e-maila.
- **`NotificationService`** (§4.2) z testem duplikatu i pominięcia nieaktywnego odbiorcy. Dzwonek mapuje `kind` na etykietę i link przez jedną tablicę w frontendzie.
- **Wzorzec słowników.** Wspólna walidacja kodów: pojedynczych, list z limitem i skali 1–5. Komponent `<CodeSelect>` / `<CodeChips>` z etykietami z i18n.
- **Zaległość z 7B (D13).** Polityka prywatności PL/EN uzupełniona o zdjęcia profilu i wypraw, powiadomienia, propozycje i głosowania oraz dane osoby zgłaszającej nadużycie. Zmiany w regulaminie wynikające z tej zaległości wchodzą razem z `local-draft-3` w 8C, żeby użytkownicy akceptowali regulamin tylko raz.
- Bez migracji.

### 5.3. Kontrakt przyszłej weryfikacji dokumentu (dokumentacja, bez kodu)

Integracja ma być niezależna od dostawcy (D3): interfejs `IdentityVerificationProvider` (rozpoczęcie sesji, odbiór wyniku przez webhook lub odpytanie), a każdy dostawca to osobny adapter wybierany w konfiguracji. Dostawca zwraca identyfikator sesji, wynik (zweryfikowano / odrzucono), poziom, datę i kraj dokumentu (opcjonalnie). Aplikacja zapisuje wyłącznie te pola oraz kod dostawcy w tabeli weryfikacji z 8A1 jako `kind = 'ID_DOCUMENT'`, dodawanym migracją dopiero przy wdrożeniu. Nie przechowujemy obrazów, numerów dokumentów ani biometrii. Wymaga DPIA i zmiany polityki. Zmiana dostawcy nie zmienia schematu ani etykiety na profilu. Koszt zależy od dostawcy, decyzja po becie. W FigJam to rozwiązanie ma priorytet „bardzo wysoki”, a w ankiecie wskazuje je 38% osób.

---

## 6. Etap 8A — Wiarygodność konta

### 6.1. Etap 8A1 — Potwierdzenie e-maila i data dołączenia (12–18 h)

> **Status 7 XII 2026: zaimplementowany jako DRAFT.** Odstępstwa: bez tabeli `account_verifications` (etykiety z `users.email_verified_at`), wymóg wyłączony w profilu dev do końca odbioru MVP (DECISIONS.md).

**Historyjki.**
- Jako nowy użytkownik konta lokalnego potwierdzam e-mail linkiem, żeby móc publikować, zgłaszać się i pisać wiadomości.
- Jako przeglądający widzę na profilu, od kiedy ktoś jest na platformie i czy potwierdził e-mail, bez poznania adresu.

**Model i migracja (V23).**
- `auth_tokens.purpose` CHECK rozszerzone o `EMAIL_VERIFY`.
- Nowa tabela `account_verifications(user_id FK CASCADE, kind varchar(24) CHECK IN ('EMAIL'), verified_at timestamptz, PRIMARY KEY(user_id, kind))`. Etykiety na profilu wynikają z tej tabeli. 8A2 dodaje `PHONE`. Dlaczego osobna tabela, skoro jest `users.email_verified_at`? Każdy rodzaj weryfikacji ma osobną etykietę (D2). `email_verified_at` pozostaje źródłem prawdy dla e-maila, a wiersz `EMAIL` jest jego projekcją utrzymywaną w tej samej transakcji.
- Konta Google z `email_verified_at` dostają wiersz `EMAIL` w migracji. Konta lokalne z NULL pozostają niepotwierdzone. Bez zbiorczego potwierdzania.

**Reguły.**
- Link ważny 24 h. Ponowne wysłanie maksymalnie 3 razy na godzinę na konto (istniejący `RateLimiter`). Nowy token unieważnia poprzednie (`consumed_at`).
- Potwierdzenie zużywa token w transakcji (`UPDATE … WHERE consumed_at IS NULL AND expires_at > now()`). Dwa równoczesne użycia kończą się jednym sukcesem.
- Token resetu hasła nie potwierdza e-maila i odwrotnie.
- Wymagane potwierdzenie przy: publikacji wyprawy, nowym zgłoszeniu i wiadomości (8C). Istniejące wyprawy i zgłoszenia zachowują stan.
- Warunki sprawdzają metody `Verifications.requireForPublish`, `requireForApply` i `requireForMessage`. Furtka z D1: wymóg telefonu dla organizatorów to po becie zmiana reguły w `requireForPublish` i dokumentów, bez migracji.
- Zmiana adresu e-mail nie istnieje w MVP. Gdyby powstała, zeruje weryfikację.
- Google: zaufane `email_verified` dla tego samego adresu przy rejestracji i powiązaniu. Bez łączenia kont po adresie.

**API.**

| Metoda i ścieżka | Dostęp | Opis |
| --- | --- | --- |
| `POST /me/email-verification` | Zalogowany, aktywny, niepotwierdzony | Wysyła link. Odpowiada `202`, a przy przekroczeniu limitu `429`. |
| `POST /auth/email-verification/confirm` | Publiczny, `{token}` | Potwierdza adres. Odpowiada `204`, a dla tokenu błędnego, wygasłego lub zużytego `400 TOKEN_INVALID`. |
| `GET /me` | Właściciel | Dodaje `emailVerified`, `verifications[]`. |
| `GET /profiles/{id}`, karty uczestników | Publiczny | Dodaje `memberSince` (rok-miesiąc), `verifications: ["EMAIL"]`. Bez adresu. |

**UI PL/EN.**
- Baner na koncie i przy próbie publikacji, zgłoszenia lub wiadomości: „Potwierdź adres e-mail” z przyciskiem wysyłki i licznikiem limitu.
- Strona `/verify-email?token=…` (`noindex`) z komunikatem sukcesu lub błędu i linkiem do ponownego wysłania.
- Na profilu: „Na platformie od: grudzień 2026” oraz etykieta „Potwierdzony adres e-mail” z dymkiem: „Oznacza tylko dostęp do skrzynki, nie weryfikację tożsamości”.
- Treść e-maila PL/EN według `ui_locale`, z nazwą produktu z konfiguracji.

**Retencja.** Tokeny sprząta istniejące `AuthCleanup`. `account_verifications` usuwa kaskada z `users`.

**Dokumenty.** Polityka: cel wysyłki e-maila weryfikacyjnego i publiczna etykieta.

**Testy automatyczne.** Stare konto lokalne, konto Google, zły cel tokenu, wygaśnięcie (zegar), dwa równoczesne potwierdzenia, limit 3/h, unieważnienie poprzedniego linku, `403` przy publikacji i zgłoszeniu, brak adresu w publicznym DTO. E2E PL/EN: odmowa publikacji → e-mail w Mailpit → kliknięcie → udana publikacja i zgłoszenie.

**Odbiór ręczny.** Rejestracja, próba publikacji, link z Mailpit, ponowne wysłanie 4 razy, profil w trybie anonimowym.

**Ryzyka.** Istniejące lokalne konta testowe tracą możliwość publikacji do czasu potwierdzenia. Rozwiązanie: instrukcja w README i Mailpit.

### 6.2. Etap 8A2 — Potwierdzenie telefonu (10–14 h)

> **Status 7 XII 2026: zaimplementowany jako DRAFT.** Kod przechowywany jako skrót w tej samej tabeli; bez tabeli `account_verifications` (etykieta wynika z `phone_verifications`).

**Historyjka.** Jako użytkownik chcę opcjonalnie potwierdzić numer telefonu, żeby zwiększyć zaufanie do profilu.

**Model (V24).**
- `account_verifications.kind` dopuszcza `PHONE`.
- `phone_verifications(user_id PK FK CASCADE, phone_hmac bytea, phone_last2 char(2), code_hash bytea, attempts smallint, expires_at, verified_at?)`. UNIQUE na `phone_hmac` dla zweryfikowanych: jeden numer, jedno konto.
- Pełnego numeru nie przechowujemy po weryfikacji, tylko HMAC z sekretem spoza repozytorium (`.env.example`). Numer z `profile_contacts.whatsapp_e164` jest osobnym polem i nie zostaje automatycznie zweryfikowany.

**Reguły.** Kod 6 cyfr, ważny 10 min, 5 prób, maksymalnie 3 wysyłki na godzinę i 5 na dobę na konto i na numer. Adapter `SmsSender`: w dev i test zapisuje wiadomość do Mailpit pod adresem `sms+<last2>@sms.local`, a w produkcji (etap 9) korzysta z dostawcy. Telefon nie jest warunkiem żadnej akcji (D1).

**API.** `POST /me/phone-verification {phone}` → `202`; `POST /me/phone-verification/confirm {code}` → `204`; `DELETE /me/phone-verification` usuwa weryfikację.

**UI.** Sekcja w ustawieniach konta, etykieta „Potwierdzony telefon” na profilu. Numer nie jest nigdzie publikowany.

**Dokumenty.** Polityka: HMAC numeru, cel, dostawca SMS (do uzupełnienia w etapie 9).

**Testy.** Błędny kod, wyczerpanie prób, wygaśnięcie, numer zajęty przez inne konto, usunięcie konta zwalnia numer, brak numeru w logach i DTO.

**Ryzyka.** Koszt SMS i nadużycia (pompowanie SMS) po wdrożeniu. Limity są obowiązkowe przed etapem 9.

> **Uwaga 1.2 (stan kodu).** Metody `Verifications.requireForPublish/Apply/Message` nie powstały. Warunek sprawdza jedna metoda `auth.EmailVerification.require`, wywoływana w `TripService` (publikacja) i `ApplicationService` (zgłoszenie). Ewentualny wymóg telefonu (K1) to nowa reguła w tym miejscu, bez migracji.

### 6.3. Etap 8A3 — Odwołanie od blokady konta (3–5 h, nowy w 1.2)

**Historyjka.** Jako zablokowany użytkownik mogę się odwołać, podając powód (L).

**Poza zakresem (K11).** Osobne limity dla nowych kont (A1, L) są odłożone do ustalenia wartości. Istniejące limity MVP (`TripService`: 3 publikacje dziennie, maks. 5 otwartych; `ApplicationService`: 20 zgłoszeń dziennie) zostają bez zmian. Kod 8A3 ich nie dotyka.

**Reguły.**
- Zawieszenie to istniejący status `BLOCKED` (etap 6), wyłącznie decyzją moderatora. Bez automatycznego blokowania.
- **Odwołanie.** Zablokowany nie może się zalogować, więc odwołanie przyjmuje istniejący formularz `POST /reports` bez konta, z nową kategorią `ACCOUNT_APPEAL` (e-mail konta, powód 50–2000 znaków, Turnstile, limit 1 na dobę na adres). Link do formularza jest w e-mailu o blokadzie. Decyzja admina (`unblock` albo odrzucenie) ma powód i audyt jak dziś.
- „Czerwona lista” (L) bez decyzji, poza zakresem.

**Model.** Bez migracji: `reports.category` (V11) nie ma CHECK, kategoria `ACCOUNT_APPEAL` dochodzi tylko do słownika walidowanego w API. Cel raportu: `target_user_id` ustalany po stronie serwera z adresu, bez ujawniania wyniku w odpowiedzi.

**Testy.** Odwołanie anonimowe z limitem 1 na dobę, brak ujawnienia, czy adres ma konto (neutralna odpowiedź), odwołanie widoczne w panelu admina, odblokowanie z powodem i audytem.

**Dokumenty.** Regulamin (w `local-draft-3`): procedura odwołania. Polityka: dane w odwołaniu.

---

## 7. Etap 8B — Rozbudowane profile, preferencje i filtry (24–34 h)

> **Status 8 XII 2026: część 1 (profil) zaimplementowana jako DRAFT** (STATUS.md, DECISIONS.md). Zakres: nowy słownik stylów z archiwalnym `comfort` (D5), preferencje profilu z §7.2 i widoczność per pole (§7.4), DTO własne i publiczne, edytor „Jak podróżuję”, polityka prywatności. Odstępstwo od §7.3: preferencje w jednej kolumnie `preferences jsonb` zamiast osobnych kolumn. Część 2 (pola wyprawy, `TripEligibility`, przedział wieku, filtry wyszukiwarki) nie jest rozpoczęta.

### 7.1. Historyjki

- Jako podróżnik opisuję tempo, aktywność, doświadczenie, motywacje i sposób organizacji, żeby inni mogli ocenić dopasowanie (US 4, badanie 1).
- Jako użytkownik decyduję przy każdej preferencji, czy jest publiczna, czy tylko do porównań (pytanie 7 B).
- Jako organizator określam tempo, transport, nocleg, tryb planowania, dzielenie pokoju, spotkanie zapoznawcze, minimalną liczbę osób i przedział wieku (US 8, 9, 16).
- Jako szukający filtruję wyprawy po tempie, transporcie, noclegu, czasie razem i wielkości grupy (pytanie 8).

### 7.2. Słowniki (kody stabilne, etykiety w i18n)

**Profil** (wszystkie pola opcjonalne):

| Pole (kolumna) | Typ | Wartości |
| --- | --- | --- |
| `travel_styles` (istnieje) | lista 1–4 | `backpacking` (backpacking i niskobudżetowe), `trekking` (trekking i góry), `nature_wildlife`, `road_trip`, `city_break`, `culture_local`, `relax_beach`, `sports_extreme`; `comfort` archiwalny (D5) |
| `motivations` | lista 0–5 | `discovery`, `adventure`, `nature`, `rest`, `meeting_people`, `local_culture`, `personal_growth`, `low_cost`, `independence` |
| `pace` | jedna | `calm`, `moderate`, `intense` |
| `activity_level` | jedna | `low`, `medium`, `high` |
| `experience` | jedna | `beginner`, `intermediate`, `experienced` |
| `organization_style` | jedna | `self_full`, `together`, `mixed`, `others_organize` |
| `group_role` | jedna | `co_decide`, `single_coordinator`, `selected_influence`, `assigned_tasks`, `join_ready` |
| `together_scale` | 1–5 | 1 = głównie osobno … 5 = głównie razem |
| `group_size` | jedna | `two`, `three_four`, `five_six`, `seven_ten`, `depends` |
| `meet_before` | lista 0–4 | `in_person`, `text`, `video`, `joint_planning` |
| `spending_level` | jedna | `saving`, `moderate`, `comfort` |
| `accommodation_standard` | jedna | `camping`, `campervan`, `hostel`, `room_apartment`, `hotel` |

**Wyprawa** (opcjonalne, poza istniejącymi wymaganymi do publikacji):

| Pole | Typ | Wartości |
| --- | --- | --- |
| `pace`, `activity_level` | jedna | jak w profilu |
| `transport` | lista 0–4 | `car`, `campervan`, `train`, `bus`, `plane`, `ferry`, `bike` (D10) |
| `accommodation` | lista 0–3 | `camping`, `campervan`, `hostel`, `room_apartment`, `hotel` (D10) |
| `planning_mode` | jedna | `together` (planujemy razem), `ready_plan` (gotowy plan i zasady), `mixed` (badanie 6) |
| `flexibility` | jedna | `fixed`, `framework`, `spontaneous` |
| `together_scale` | 1–5 | jak w profilu |
| `room_sharing` | jedna | `yes`, `no`, `negotiable` |
| `meetup` | jedna | `none`, `recommended`, `required` (D15) |
| `meetup_form` | jedna | `in_person`, `online`, `any` (domyślnie `in_person`, ankieta 78%; informacja dla zgłaszających, deklaracja z 8D1 dopuszcza obie formy) |
| `min_people` | 2…`target_people` | minimalny skład, organizator wliczony |
| `age_min`, `age_max` | 18–120 | przedział deklarowanego wieku uczestników |

Zakres pola „oczekiwania” pokrywa istniejące `looking_for`, więc nie dodajemy osobnego pola. Palenie i alkohol nie wchodzą do modelu profilu (D10). „Zasady wyprawy” jako tekst dochodzą w 8D2.

### 7.3. Model i migracja (V25)

- `traveler_profiles`: nowe kolumny nullable (listy `text[] NOT NULL DEFAULT '{}'`), `together_scale smallint CHECK 1–5`, `public_preferences text[] NOT NULL DEFAULT '{}'` (kody pól jawnych).
- `trips`: nowe kolumny nullable. CHECK: `min_people BETWEEN 2 AND target_people`, `age_min <= age_max`, zakres 18–120.
- Stare rekordy: NULL i puste listy, bez domniemanych wartości. `public_preferences` pusta oznacza, że nic nie jest publiczne, dopóki użytkownik nie zdecyduje. Istniejące `travel_styles`, języki i bio pozostają publiczne jak dziś.
- Indeksy: GIN na `trips.transport` i `trips.accommodation` dopiero, gdy `EXPLAIN ANALYZE` na danych testowych (np. 10 tys. wypraw) to uzasadni. Wynik zapisujemy w `DECISIONS.md`.

### 7.4. Reguły

- **Widoczność.** Publiczne DTO profilu zawiera tylko pola z `public_preferences`. Pola „tylko do porównań” widzi właściciel oraz organizator wypraw, do których użytkownik złożył zgłoszenie (porównanie w 8G). Nikt inny ich nie widzi.
- **Warunki udziału (D4).** Sprawdza je jeden komponent `TripEligibility.check(trip, profile)`, zwracający listę kodów niespełnionych warunków. Używa go zgłoszenie, akceptacja i porównanie (8G), a frontend pokazuje te same kody. Dziś jest jedna reguła (wiek), a późniejszy warunek płci doda kolumnę wyprawy, pole profilu i regułę bez zmiany API ani przepływów.
- **Przedział wieku.** Zgłoszenie z wiekiem poza przedziałem → `409 AGE_OUTSIDE_RANGE`. Komunikat PL/EN przed formularzem. Zmiana przedziału po akceptacji przechodzi przez propozycję (pole istotne w 8D1) i nie usuwa przyjętych uczestników.
- **Minimalna liczba osób** jest informacyjna w 8B. Reguły spadku poniżej minimum wprowadza 8D2.
- **Spotkanie zapoznawcze** jest informacyjne w 8B. Wymóg przy potwierdzeniu wprowadza 8D1 (D15).
- **Edytor** przy polu „kogo szukam” wyjaśnia, że warunki wieku i liczby osób ustawia się w sekcji „Skład grupy”, a ich zmiana po akceptacji wymaga głosowania (D9).
- **Pola wyprawy** dostępne w edytorze przed akceptacjami. Po akceptacji: `pace`, `transport`, `accommodation`, `room_sharing`, `min_people`, `age_min/max` i `meetup` to pola propozycji (dopisane do `ProposalService.FIELDS`).

### 7.5. API

| Metoda i ścieżka | Zmiana |
| --- | --- |
| `GET /me`, `PATCH /me`, `PATCH /me/profile` | Nowe pola + `publicPreferences`. Nieznany kod → `400 INVALID_<POLE>`. |
| `GET /profiles/{id}` | Tylko pola jawne. |
| `POST /trips`, `PATCH /trips/{id}` | Nowe pola wyprawy. |
| `GET /trips/{id}` | Nowe pola + informacja o wymaganiach (wiek, min/max). |
| `GET /trips` | Filtry: `pace`, `transport` (lista, dowolna zgodność), `accommodation` (lista), `together` (`apart` = 1–2, `balanced` = 3, `together` = 4–5), `groupSize` (`two`, `three_four`, `five_six`, `seven_ten`, wg `target_people`). Brak parametru nie zmienia wyników. Aktywny filtr wymaga znanej, zgodnej wartości; wyprawy z NULL go nie spełniają. Nieznany kod → `400`. |

### 7.6. UI PL/EN

- Edytor profilu: zwijana sekcja „Jak podróżuję”, przy każdym polu przełącznik „Publiczne / Tylko do porównań” i podgląd „Tak widzą Cię inni”.
- Edytor wyprawy: zwijana sekcja „Charakter wyjazdu” oraz „Skład grupy” (min/max, wiek, spotkanie). Minimalna publikacja nie wydłuża się.
- Wyszukiwarka: nowe filtry w panelu „Więcej filtrów”, zachowane w URL (SSR i SEO).
- Szczegóły wyprawy: blok „Charakter wyjazdu” i „Kogo szukamy” z wymaganiami wieku.

### 7.7. Usuwanie i dokumenty

Kolumny znikają razem z profilem lub wyprawą, bez nowych zależności. Polityka: preferencje, dwa poziomy widoczności, odbiorcy porównań.

### 7.8. Testy i odbiór

- API: stare filtry (kraj, budżet, daty) łączone z nowymi; NULL nie pasuje do filtra; błędne kody; zakaz cudzej edycji; pole „tylko do porównań” nieobecne w publicznym DTO ani w HTML/SSR; wiek poza przedziałem; migracja starych profili.
- E2E PL/EN: minimalna publikacja bez preferencji → uzupełnienie tempa i transportu → odnalezienie po filtrze; profil z jednym polem publicznym i jednym prywatnym w widoku anonimowym.
- **Szacunek:** 24–34 h (1.1) + 8–12 h za §7.9.

### 7.9. Zmiany w wersji 1.2

**Część 2 (pola wyprawy) — dodatkowo:**
- `travel_mode` (jedna): `together`, `mixed`, `loose` (Razem / Mieszany / Luźny) oraz `split_allowed boolean?` („każdy może w każdej chwili odłączyć się na własną rękę”). Według K13 zastępuje pole wyprawy `together_scale`, a filtr `together` korzysta z `travel_mode`. Oba pola widoczne na karcie wyprawy, w szczegółach i w umowie podróży (§9.11).
- `settlement_method` (jedna): `each_own` (każdy płaci za siebie), `shared_ledger` (wspólna księga w aplikacji), `external_app` (zewnętrzna aplikacja, np. Splitwise), `to_agree`. Informacja dla zgłaszających, część umowy podróży.
- Filtr `organizerRegion` na liście wypraw (A2), według miejsca zamieszkania organizatora, tylko gdy organizator oznaczył je jako publiczne.
- `travel_mode`, `split_allowed` i `settlement_method` po akceptacji są polami propozycji (§7.4).

**Część 3 (profil, nowa, po 8F; K3 i K8 według R):**
- Nowe opcjonalne preferencje w istniejącej kolumnie `preferences jsonb` (V25), bez nowych kolumn. Słownik w `profiles.Preferences`:
  - `visited_countries` (lista kodów ISO, do 100), `wishlist_countries` (do 30),
  - pola tekstowe (A1): `occupation`, `education` (do 80 znaków), `residence_region` (region/miasto, do 80 znaków), `music` (do 120), `prompts` (do 3 odpowiedzi na stałe pytania pomocnicze, po 300 znaków).
- **Migracja.** CHECK `cardinality(public_preferences) <= 16` z V25 trzeba podnieść (11 istniejących + 7 nowych pól = 18; zapas na przyszły quiz, np. do 40). Walidacja tekstów w API (limity, wykrywanie kontaktów jak w opisach).
- **Dostępność w kalendarzu** (A1): `availability_windows(user_id FK CASCADE, date_from, date_to)`, maks. 5 przedziałów w przyszłości, domyślnie „tylko do porównań”. Używa 8G (§13.5). Przeterminowane przedziały usuwa `DataRetention`.
- **Szybkie pytania i „typ podróżnika”** (A1, L) nie wchodzą do 8B (K14). Powstaną później jako quiz z dobranymi pytaniami (§17). Odpowiedzi trafią do tej samej kolumny `preferences jsonb`, z widocznością per pole.
- **Wskaźnik kompletności profilu** (A1): procent wypełnionych pól widoczny tylko dla właściciela, z podpowiedzią brakujących pól. Niczego nie blokuje.
- **Pytania pomocnicze w „O mnie”** (A1): podpowiedzi w edytorze, bez zmian modelu.
- Bez linków do mediów społecznościowych na publicznym profilu (K8) i bez obowiązkowych zdjęć (K3).
- Polityka prywatności: nowe pola, dostępność, widoczność.
- Testy: pola tekstowe z kontaktem odrzucone, „tylko do porównań” nieobecne w HTML/SSR, migracja starych profili, limit przedziałów dostępności.

---

## 8. Etap 8C — Komunikacja i blokowanie (30–44 h)

### 8.1. Historyjki

- Jako zgłaszający i organizator rozmawiamy w aplikacji od wysłania zgłoszenia, także przed decyzją (US 6).
- Jako użytkownik blokuję osobę, która mnie niepokoi. Ona widzi tylko neutralny komunikat (pytanie 12 A).
- Jako użytkownik zgłaszam rozmowę lub wskazane wiadomości moderacji (US 7).

### 8.2. Model (V26)

- `messages(id uuid, application_id FK applications ON DELETE CASCADE, author_id FK users ON DELETE CASCADE, body varchar(2000), created_at)`, indeks `(application_id, created_at, id)`.
- `conversation_reads(application_id FK CASCADE, reader_id FK users CASCADE, last_read_at timestamptz, PRIMARY KEY(application_id, reader_id))`.
- `user_blocks(blocker_id, blocked_id, created_at, PRIMARY KEY(blocker_id, blocked_id), CHECK blocker<>blocked)`, indeks `(blocked_id, blocker_id)`.
- `report_evidence(id, report_id FK reports ON DELETE CASCADE, source_message_id uuid NULL (bez FK), author_role varchar(16) ORGANIZER/APPLICANT, excerpt varchar(2000), sent_at)`, indeks `report_id`.
- `reports`: kolumna `target_application_id uuid FK SET NULL`.
- `applications`: `ended_at timestamptz?` (moment zakończenia relacji, start retencji) i `end_reason varchar(24)?`. Status `CANCELLED` (koniec relacji z przyczyn systemowych, np. blokady) dochodzi do CHECK. Pierwotne `message` staje się nullable i można je wyczyścić przy retencji (`message_erased_at`).
- Migracja: `ended_at` dla istniejących REJECTED i WITHDRAWN = `updated_at`. Pierwsza wiadomość zostaje w `applications.message`, bez duplikowania. API zwraca ją jako pierwszy element wątku.

### 8.3. Reguły

- **Strony wątku:** organizator wyprawy i zgłaszający. Zapis jest możliwy, gdy zgłoszenie ma status PENDING lub ACCEPTED (w 8D1 także potwierdzone), oba konta są aktywne, nie ma blokady i nadawca ma potwierdzony e-mail. Po REJECTED, WITHDRAWN, CANCELLED, EXPIRED lub REMOVED historia jest tylko do odczytu.
- **Limity:** 30 wiadomości na 10 min i 200 na dobę na nadawcę. Treść to zwykły tekst renderowany z escapowaniem, bez HTML i podglądu linków.
- **Odświeżanie:** otwarta rozmowa co ~15 s (`GET … ?after=<cursor>`), licznik w dzwonku przy istniejącym odświeżaniu co 30 s. Bez WebSocketów.
- **Blokada** (obustronna w skutkach, między wszystkimi wyprawami):
  - Natychmiast ukrywa historię, wyłącza wysyłkę, kontakty, liczniki i powiadomienia dla tej pary.
  - Kończy aktywne zgłoszenie między organizatorem a zgłaszającym (status `CANCELLED`, `end_reason = 'BLOCK'`) w tej samej transakcji. Odblokowanie nie przywraca relacji.
  - Zablokowany nie może zgłosić się do wypraw blokującego i odwrotnie. Zwracamy neutralne `404` / „Wyprawa jest niedostępna”.
  - Między dwoma uczestnikami tej samej wyprawy (nie organizatorem) blokada ukrywa ich wzajemne dane w grupie, ale nikogo nie usuwa z wyprawy.
  - Blokowanie i wysyłkę serializujemy blokadą rekordów `users` pary w stałej kolejności (wzorzec z `ApplicationService.decide`).
  - Blokujący widzi listę swoich blokad. Zablokowany nie dostaje żadnej informacji.
- **Raport z rozmowy:** strona wątku wybiera do 20 wiadomości lub całą rozmowę (ostatnie 50). Serwer sprawdza członkostwo i pochodzenie każdej wiadomości, a wycinek kopiuje do `report_evidence`. Formularz ma opcję „Zablokuj także tę osobę” w tej samej operacji. Dowody czyta tylko ADMIN, a odczyt zapisujemy w `moderation_actions` (`EVIDENCE_VIEWED`).

### 8.4. API

| Metoda i ścieżka | Dostęp |
| --- | --- |
| `GET /me/conversations` | Lista wątków: wyprawa, druga strona, status, ostatnia wiadomość, `unread`. Bez zablokowanych. |
| `GET /applications/{id}/messages?before=&after=&limit=` | Strona wątku. Pierwsza pozycja to `applications.message`. |
| `POST /applications/{id}/messages` | Strona wątku, warunki z §8.3; `201`. |
| `PUT /applications/{id}/read` | Ustawia kursor. |
| `GET /me/unread-count` | Licznik dla dzwonka. |
| `GET /me/blocks`, `PUT /me/blocks/{userId}`, `DELETE /me/blocks/{userId}` | Właściciel blokady. |
| `POST /reports` | Rozszerzenie: `targetApplicationId`, `messageIds[]`, `alsoBlock`. |
| `GET /admin/reports/{id}/evidence` | ADMIN, audytowany. |

### 8.5. UI PL/EN

- Strona `/messages` (lista) i widok rozmowy, dostępne też z panelu zgłoszeń organizatora i „Moje zgłoszenia”.
- W rozmowie menu: „Zgłoś”, „Zablokuj” (z potwierdzeniem i wyjaśnieniem skutków). Tryb tylko do odczytu z opisem powodu.
- Neutralny komunikat dla zablokowanego: „Rozmowa jest niedostępna”.
- Ustawienia konta: lista zablokowanych osób z możliwością odblokowania.
- Licznik nieprzeczytanych w dzwonku i nawigacji.

### 8.6. Powiadomienia

Wiadomości liczy licznik z kursorów, nie wpisy w `notifications`. Nowe `kind`: `application_cancelled` (dla organizatora, gdy relację kończy system, bez podawania przyczyny „blokada”).

### 8.7. Retencja i usuwanie

- Treść wiadomości, kursory i `applications.message` usuwamy **90 dni po `ended_at`** (dla zakończonych wypraw od COMPLETED + 14 dni, D14). Zadanie partiami w `DataRetention.clean`.
- `report_evidence` zostaje do 12 miesięcy po zamknięciu sprawy (istniejąca retencja `reports`), także po skasowaniu źródła.
- Usunięcie konta: wątki i blokady obu kierunków usuwane. Dowody minimalizowane według 7A: `author_role` zostaje, identyfikatory są zerowane, wycinek zostaje do zamknięcia sprawy, a potem jest usuwany.
- Projekcje istniejących list zgłoszeń (`ApplicationService.view`) nie zwracają `message` po wyczyszczeniu ani przy blokadzie.

### 8.8. Dokumenty

Regulamin `local-draft-3` (D13): zasady rozmów, blokad, zgłaszania i retencji wiadomości. Polityka: treść wiadomości, 90 dni, dowody 12 miesięcy, dostęp moderatora. Przepływ ponownej akceptacji (§4.8).

### 8.9. Testy i odbiór

- API: obcy `application_id` lub `messageId` w raporcie, wysyłka podczas blokady (wyścig), brak kontaktów mimo ACCEPTED przy blokadzie, zgłoszenie do wyprawy blokującego, retencja na granicy 90 dni (zegar), uprawnienia do dowodu, usunięcie konta z otwartą sprawą, niepotwierdzony e-mail.
- E2E na trzech kontach (A organizator, B zgłaszający, C obcy): rozmowa przed decyzją, licznik i odczyt, C nie widzi wątku, raport z blokadą, neutralny komunikat po stronie B.
- **Szacunek:** 30–44 h (1.1) + 2 h za §8.10.

### 8.10. Zmiany w wersji 1.2

- **„Wasza wspólna droga”** (A1): w widoku rozmowy zwijana sekcja z nieobowiązkowymi, pomijalnymi sugestiami: porozmawiajcie o oczekiwaniach, porównajcie preferencje (link do 8G, gdy dostępne), umówcie spotkanie (z informacją o polu `meetup`), sprawdźcie umowę podróży. Podpowiedź pojawia się po co najmniej 10 wiadomościach w wątku. Stan „ukryj” zapisany lokalnie w przeglądarce, bez nowych tabel i bez zadań wymuszonych.
- **Rozdzielenie „niedopasowania” od „naruszenia”** (A2, L): formularz zgłoszenia z rozmowy wyjaśnia, że zgłaszamy złe zachowanie, a nie brak sympatii. Do niedopasowania służy blokada albo prywatny sygnał w 8F.
- Czat przed zgłoszeniem (A2) nie wchodzi (K9). Zgłoszenie otwiera rozmowę przed decyzją.

---

## 9. Etap 8D1 — Wersje ustaleń, potwierdzenia i zgody na kontakt (34–48 h)

### 9.1. Historyjki

- Jako uczestnik po akceptacji jestem „zainteresowany”: poznaję grupę i mogę zrezygnować bez skutków. Do terminu ustalonego przez organizatora potwierdzam aktualną wersję ustaleń i staję się „potwierdzony”. Wcześniej dostaję przypomnienia (pytanie 14, K10, §9.11).
- Jako organizator wiem zaraz po terminie, kto nie potwierdził i ile mam wolnych miejsc.
- Jako organizator i uczestnik zatwierdzamy istotne zmiany przez głosowanie, które tworzy nową wersję ustaleń (pytanie 2, 17).
- Jako właściciel kontaktu udostępniam wybrane kanały wybranej osobie lub grupie i mogę to cofnąć (pytanie 16).
- Jako organizator mogę usunąć uczestnika, podając powód z listy i opis (pytanie 15).
- Jako organizator oznaczam wyjazd jako zakończony albo odwołany.

### 9.2. Pola istotne (nowa wersja ustaleń)

Termin (`date_mode`, `date_from`, `date_to`, `duration_days`), lokalizacje (kierunek i trasa), budżet i kosztorys (8H1), `target_people`, `min_people`, przedział wieku i inne przyszłe warunki składu, `meetup`, zasady rezygnacji i wyprawy (8D2) oraz skład grupy przy zastępstwie (8D2). Tytuł, opis planu, „kogo szukam”, zdjęcia i język treści organizator zmienia bezpośrednio, a uczestnicy dostają powiadomienie `trip_updated` (D9). Warunki składu nie mogą być wyrażone wyłącznie w tekście „kogo szukam”: mają osobne pola i zawsze idą przez głosowanie.

### 9.3. Model (V27)

- `trip_agreements(id uuid, trip_id FK trips ON DELETE CASCADE, version integer, snapshot jsonb, source_revision uuid?, created_at)`, UNIQUE `(trip_id, version)`. Migawka zawiera pola istotne w znormalizowanej postaci (ta sama projekcja co `ProposalService.snapshot`, zawężona do §9.2). Wiersze są niezmienne.
- `trips.agreement_version integer?` (bieżąca), `trips.outcome varchar(16) NOT NULL DEFAULT 'PLANNED' CHECK IN ('PLANNED','COMPLETED','CANCELLED')`, `trips.outcome_at?`.
- `agreement_confirmations(agreement_id FK CASCADE, application_id FK CASCADE, user_id FK users CASCADE, confirmed_at, met_mode varchar(10)? CHECK IN ('IN_PERSON','ONLINE'), PRIMARY KEY(agreement_id, application_id, user_id))`. Para organizator–uczestnik potwierdza wspólnie.
- `applications`: `confirm_by timestamptz?`, status w CHECK rozszerzony o `EXPIRED` i `REMOVED`, `removal_reason varchar(24)?` CHECK IN (`no_contact`, `rules_violation`, `agreement_breach`, `other`), `removal_note varchar(500)?`. `EXPIRED` i `REMOVED` ustawiają `ended_at`.
- `contact_shares(id uuid, trip_id FK CASCADE, owner_id FK users CASCADE, recipient_id uuid FK users CASCADE NULL (NULL = potwierdzona grupa), channel varchar(16) CHECK IN ('EMAIL','INSTAGRAM','WHATSAPP'), created_at, revoked_at?)`. Częściowy UNIQUE `(trip_id, owner_id, coalesce(recipient_id, '00000000-0000-0000-0000-000000000000'), channel) WHERE revoked_at IS NULL`.
- **Migracja starych danych.** Dla wypraw z ACCEPTED tworzymy wersję 1 z bieżących warunków, bez potwierdzeń i bez udostępnień. Stare ACCEPTED dostają `confirm_by = migracja + 7 dni` i powiadomienie `agreement_migrated`. `group_consent` i `organizer_group_consent` zostają w tej migracji i znikają w 8D2. Uczestnicy tracą dostęp do kontaktów do czasu potwierdzenia i udostępnienia, a UI wyjaśnia, jak go odzyskać.

### 9.4. Reguły

- **Liczba miejsc** = `target_people − 1 − ACCEPTED` (z potwierdzeniem i bez). ACCEPTED rezerwuje miejsce. Każda decyzja, zmiana warunków, rezygnacja, usunięcie i wygaśnięcie blokuje wyprawę `PESSIMISTIC_WRITE`.
- **Pierwsza wersja** powstaje przy pierwszej akceptacji, jeśli jej brak. Akceptacja przez organizatora jest jego potwierdzeniem bieżącej wersji dla tej pary. Termin uczestnika (`confirm_by`) wynika z terminu wyprawy (§9.11).
- **Przypomnienia** `confirmation_due` 7 dni i 48 h przed `confirm_by`. Po terminie zadanie ustawia `EXPIRED`, zwalnia miejsce i wysyła powiadomienia `confirmation_expired` do obu stron. Po wygaśnięciu można złożyć nowe zgłoszenie (`retry_allowed = true`).
- **Wymagane spotkanie** (D15): potwierdzenie wymaga od obu stron deklaracji „spotkaliśmy się” z wyborem: na żywo albo online (`met_mode`). UI rekomenduje spotkanie na żywo w miejscu publicznym. Organizator może złożyć deklarację przy akceptacji lub później. Aplikacja niczego nie weryfikuje.
- **Propozycja zmian pól istotnych** działa jak dziś (jednomyślność, jedna aktywna, reset głosów przy nowej rewizji). Zatwierdzenie tworzy w tej samej transakcji nową wersję ustaleń i zapisuje potwierdzenia wszystkich głosujących oraz organizatora. Uczestnik, który nie chce zmiany, głosuje „nie” albo rezygnuje. W trakcie głosowania przyjmowanie nowych osób jest wstrzymane (bez zmian).
- **Nowa wersja nie wygasza udostępnień.** Powstaje przy jednomyślności, więc wszyscy potwierdzają ją jednocześnie. Jedynym wyjątkiem jest przekazanie roli organizatora (8D2): pozostali uczestnicy potwierdzają wtedy nową wersję w 7 dni, a do tego czasu zachowują udostępnienia wobec siebie. Udostępnienia wygasają przy: rezygnacji, usunięciu, wygaśnięciu, blokadzie, ukryciu wyprawy, blokadzie konta oraz 14 dni po COMPLETED (D14).
- **Widoczność kontaktu** liczona przy każdym żądaniu. Właściciel i odbiorca muszą być aktywni, bez blokady, w aktywnej relacji na tej wyprawie: para organizator–zgłaszający (PENDING lub ACCEPTED), a dla `recipient_id NULL` obaj potwierdzeni na bieżącej wersji. Do tego aktywne udostępnienie tego kanału przez właściciela. Udostępnienie przed wzajemnym potwierdzeniem jest dozwolone z ostrzeżeniem („Udostępniasz przed potwierdzeniem ustaleń”). Po potwierdzeniu UI proponuje udostępnienie.
- **Cofnięcie udostępnienia** natychmiast odbiera dostęp w aplikacji. UI informuje, że odbiorca mógł już zapisać dane.
- **Usunięcie uczestnika przez organizatora:** wymaga podania powodu z listy, opis jest opcjonalny dla `no_contact` i wymagany dla `other`. Status `REMOVED`, miejsce zwolnione raz, udostępnienia wygaszone, rozmowa tylko do odczytu. Uczestnik widzi powód i może zgłosić nadużycie. Bez wpływu na reputację. Usuniętym nie przysługuje ponowne zgłoszenie.
- **Zakończenie** (`POST /trips/{id}/complete`): organizator, po `date_to` (dla FLEXIBLE po końcu okna). Automatycznie zadanie 7 dni po `date_to`, gdy są potwierdzone pary. Utrwala listę potwierdzonych osób (`trip_final_members(trip_id, user_id)`) dla 8F i zamyka nabór. Stare wyprawy bez potwierdzeń nie dostają COMPLETED.
- **Odwołanie** (`POST /trips/{id}/cancel {reason}`): przed `date_to`. Zamyka nabór, kończy wszystkie aktywne zgłoszenia (`CANCELLED`, `end_reason = 'TRIP_CANCELLED'`) w jednej transakcji, wygasza udostępnienia i powiadamia grupę.
- **Zamknięcie naboru** (CLOSED) pozostaje niezależne od wyniku wyprawy.

### 9.5. API

| Metoda i ścieżka | Dostęp |
| --- | --- |
| `GET /trips/{id}/agreements` | Organizator i uczestnicy ACCEPTED: lista wersji z migawkami i stanem potwierdzeń (dla organizatora wszystkie pary, dla uczestnika własna). |
| `PUT /applications/{id}/confirmations/{version}/me` | Strona pary, `{metMode?}`; `409 AGREEMENT_VERSION_STALE` dla nieaktualnej wersji. |
| `GET/PUT/DELETE /trips/{id}/contact-shares[/{channel}]` | Właściciel, `{recipientId? (null = grupa)}`. |
| `GET /trips/{id}/contacts/{userId}`, `GET /trips/{id}/group` | Istniejące, filtrowane według §9.4. |
| `POST /applications/{id}/remove` | Organizator, `{reason, note}`. |
| `POST /trips/{id}/complete`, `POST /trips/{id}/cancel` | Organizator. |

### 9.6. UI PL/EN

- Panel wyprawy dla uczestnika: status „Miejsce zarezerwowane — potwierdź ustalenia do …”, podgląd wersji (termin, trasa, budżet, skład, zasady), przycisk potwierdzenia, historia wersji z różnicami.
- Panel organizatora: tabela uczestników ze stanem potwierdzenia i terminem, akcja „Usuń z wyprawy” z formularzem powodu, „Zakończ wyjazd” i „Odwołaj wyjazd”.
- Sekcja „Moje kontakty na tej wyprawie”: przełączniki per kanał i odbiorca (organizator, wybrany uczestnik, cała potwierdzona grupa), ostrzeżenia, cofnięcie.
- Edytor wyprawy przy zaakceptowanych uczestnikach rozdziela „Zmiany bez głosowania” i „Zmiany wymagające zgody grupy”.

### 9.7. Powiadomienia (nowe `kind`)

`application_accepted`, `confirmation_due`, `confirmation_expired`, `agreement_confirmed` (dla organizatora), `agreement_migrated`, `participant_removed`, `trip_updated`, `trip_completed`, `trip_cancelled`, `contact_shared`.

### 9.8. Usuwanie i retencja

- Migawki istnieją do usunięcia wyprawy (istniejąca retencja 12 miesięcy po `date_to`).
- Usunięcie konta uczestnika: potwierdzenia i udostępnienia kaskadowo. Usunięcie konta organizatora: wyprawy PLANNED są odwoływane z powiadomieniem przed skasowaniem; w 8D2 zamiast tego proponowane jest przekazanie roli.
- `removal_note` usuwana razem ze zgłoszeniem.

### 9.9. Dokumenty

Polityka: udostępnienia per kanał, zakres odbiorców, wygaszanie. Regulamin: zasady usuwania uczestnika, odwołania i zakończenia (w ramach `local-draft-3`, jeśli 8C jeszcze nie opublikowane, albo jako `local-draft-3.1`).

### 9.10. Testy i odbiór

- API i współbieżność na PostgreSQL: dwie równoczesne akceptacje ostatniego miejsca; rezygnacja równolegle z potwierdzeniem; zatwierdzenie propozycji równolegle z rezygnacją; potwierdzenie starej wersji (`409`); wygaśnięcie na granicy terminu i przypomnienia 7 dni i 48 h wcześniej (zegar), testy z §9.11; usunięcie zwalnia miejsce raz; widoczność kontaktu po cofnięciu, blokadzie, ukryciu wyprawy i 14 dniach po zakończeniu; migracja starych ACCEPTED; usunięcie konta.
- E2E: stare ACCEPTED → potwierdzenie przez uczestnika → udostępnienie WhatsApp tylko organizatorowi → organizator widzi WhatsApp, a nie Instagram → cofnięcie → brak dostępu. Odwołanie wyprawy przez organizatora i komunikaty u uczestników.
- **Szacunek:** 34–48 h (1.1) + 3–5 h za §9.11.

### 9.11. Zmiany w wersji 1.2

- **Dwa statusy uczestnika: „zainteresowany” i „potwierdzony”** (A1, decyzja K10). Zastępują stałe 7 dni z pytania 14.
  - **Zainteresowany** = ACCEPTED bez potwierdzenia bieżącej wersji. Zajmuje miejsce, widzi prywatną listę grupy, rozmawia z organizatorem (8C) i może udostępniać kontakty wybranym osobom (§9.4, z ostrzeżeniem). Rezygnuje bez powodu, bez skutków i bez wpisu późnej rezygnacji (§10.8). Przycisk „Potwierdzam” jest dostępny przez cały czas do terminu.
  - **Potwierdzony** = potwierdził bieżącą wersję umowy podróży. Rezygnacja potwierdzonego idzie według §10.1 i §10.8.
  - W bazie bez nowego statusu: stan wynika z `agreement_confirmations`. Etykiety PL/EN „Zainteresowany(-a)” / „Potwierdzony(-a)” w panelu organizatora, grupie i „Moich wyprawach”.
- **Jeden termin potwierdzenia dla wyprawy, ustalany przez organizatora** (K10):
  - `trips.confirm_deadline date?`. Organizator ustawia go w edytorze. Jeśli jest pusty, ustawia go w oknie pierwszej akceptacji, bo bez terminu nie można przyjąć uczestnika. Warunek: dziś < termin < `date_from` (dla FLEXIBLE `date_from` okna). UI podpowiada termin 2–4 tygodnie przed wyjazdem i wyjaśnia, że po nim zalecamy opłacanie lotów i noclegów (okres zobowiązania z 5.2 dokumentu zespołu to ten sam termin).
  - Termin uczestnika: `applications.confirm_by` = koniec dnia `confirm_deadline` (strefa Europe/Warsaw). Osoba przyjęta później albo mniej niż 7 dni przed terminem (np. zastępca) dostaje 7 dni od akceptacji, ale nie dłużej niż do dnia przed `date_from`.
  - **Po terminie** zadanie harmonogramu w jednej transakcji pod blokadą wyprawy ustawia niepotwierdzonym `EXPIRED`, zwalnia miejsca i wysyła organizatorowi jedno zbiorcze powiadomienie `confirmation_expired` (liczba zwolnionych miejsc, link do panelu), a uczestnikom osobne. Od razu działa „Otwórz miejsce” i lista rezerwowa (§10.8).
  - **Zmiana terminu:** przedłużenie organizator robi bez głosowania, z powiadomieniem `trip_updated`, i przelicza `confirm_by` niepotwierdzonych. Skrócenie po akceptacji idzie przez propozycję (pole istotne, należy do migawki).
  - Panel organizatora: licznik „potwierdzeni / zainteresowani / wolne” i data terminu. Ogłoszenie składu potwierdzonego (8D2) jest naturalnym krokiem po terminie.
  - Migracja starych ACCEPTED bez zmian: `confirm_by` = migracja + 7 dni, a organizator dostaje prośbę o ustawienie terminu.
  - Testy: termin w przeszłości i ≥ `date_from` odrzucony (`400 INVALID_CONFIRM_DEADLINE`), akceptacja bez terminu wymaga jego podania, późna akceptacja dostaje 7 dni, przedłużenie przelicza terminy, wygaśnięcie dokładnie na granicy (zegar), jedno zbiorcze powiadomienie organizatora, rezygnacja zainteresowanego bez wpisu.
- **„Umowa podróży”** (L, A1) to nazwa wersji ustaleń w UI. Migawka obejmuje dodatkowo: `travel_mode`, `split_allowed`, `settlement_method` (§7.9), `confirm_deadline`, a od 8D2 zasady rezygnacji. Po skompletowaniu grupy każdy widzi przycisk „Akceptuję” (to istniejące potwierdzenie wersji). UI wyjaśnia, że to deklaracja uczestników, a nie umowa prawna z platformą.
- **Powód usunięcia `non_payment`** (A2, K4) dopisany do CHECK `removal_reason`, opis wymagany.
- Nowe `kind`: bez zmian.

---

## 10. Etap 8D2 — Skład grupy, rezygnacje, zastępstwa, przekazanie roli (28–40 h)

### 10.1. Historyjki i reguły

- **Zasady wyprawy i rezygnacji.** Organizator może podać `cancellation_rules varchar(1000)` i `trip_rules varchar(1000)` (np. palenie, alkohol, cisza nocna). Zgłaszający widzi je przed zgłoszeniem. Są polami istotnymi i należą do migawki.
- **Skład potwierdzony (D7).** Organizator może ogłosić skład potwierdzony, gdy wszystkie ACCEPTED potwierdziły bieżącą wersję i liczba osób (z organizatorem) ≥ `min_people`. Skutki: nabór CLOSED, `trips.composition_locked_at`, powiadomienie `composition_locked`. Rezygnacja po tym momencie wymaga wybrania powodu z listy (`health`, `personal`, `plans_changed`, `group_issue`, `other`). Powód widzi tylko organizator. UI przypomina opublikowane zasady rezygnacji. Rezygnacja nie wpływa na reputację.
- **Zastępstwo (D7).** Po rezygnacji lub usunięciu osoby ze składu potwierdzonego organizator może otworzyć zastępstwo: `trips.replacement_slots` = liczba zwolnionych miejsc, maksymalnie tyle, ile ubyło od ogłoszenia składu. Skutki:
  - Wyprawa przyjmuje zgłoszenia z oznaczeniem „szukamy zastępstwa” i wraca na publiczną listę. Skład pozostaje potwierdzony, a `composition_locked_at` się nie zmienia.
  - Organizator wybiera kandydata i składa **propozycję składu** (nowy rodzaj propozycji: `kind = 'COMPOSITION'`, `candidate_application_id`). Pozostali potwierdzeni uczestnicy głosują jednomyślnie, jak przy innych propozycjach. Widzą przy tym profil kandydata i porównanie z 8G.
  - Zatwierdzenie w jednej transakcji: zgłoszenie kandydata → ACCEPTED, `replacement_slots − 1`, nowa wersja ustaleń z potwierdzeniami głosujących i organizatora. Zastępca potwierdza ją w 7 dni, jak przy zwykłej akceptacji.
  - Odrzucenie propozycji zostawia kandydata w PENDING. Organizator może wtedy odrzucić zgłoszenie albo zaproponować inną osobę.
  - Gdy `replacement_slots` spada do 0, nabór wraca do CLOSED.
- **Spadek poniżej minimum (D7).** Gdy liczba osób z potwierdzeniem (z organizatorem) spadnie poniżej `min_people`, system otwiera **głosowanie grupy** (`trip_polls`, `kind = 'BELOW_MINIMUM'`) i wysyła `below_minimum` wszystkim potwierdzonym osobom:
  - Opcje: `find_replacement` (szukamy zastępcy), `smaller_group` (jedziemy w mniejszym składzie z przeliczeniem kosztów), `reschedule` (przesuwamy termin), `cancel` (anulujemy).
  - Głosują organizator i potwierdzeni uczestnicy, każdy jedną opcję, z możliwością zmiany do zamknięcia. Głosowanie trwa 5 dni albo kończy się wcześniej, gdy zagłosują wszyscy. Wyniki są widoczne dla grupy na bieżąco, z imionami głosujących.
  - Wynik ma charakter **wskazania dla organizatora**, który wykonuje wybraną opcję. Każda opcja korzysta z istniejących mechanizmów, żeby nie omijać ochrony uczestników:
    - `find_replacement` otwiera zastępstwo,
    - `smaller_group` tworzy propozycję obniżenia `min_people` i, jeśli jest kosztorys (8H1), zmiany `cost_divisor` z podglądem nowej kwoty na osobę,
    - `reschedule` tworzy propozycję zmiany terminu,
    - `cancel` uruchamia odwołanie wyprawy (8D1).
  - Propozycje wymagają jednomyślności. Kto się nie zgadza, może zrezygnować bez powodu i bez skutków, bo zmieniają się warunki.
  - Przy remisie lub braku głosów decyduje organizator. Jeśli w ciągu 7 dni od zamknięcia głosowania organizator nic nie zrobi, uczestnicy dostają przypomnienie. Wyprawa nie jest automatycznie odwoływana.
- **Lista oczekujących.** Gdy brak miejsc, zgłoszenie można wysłać jako `waitlisted = true` (maks. 10 na wyprawę). Organizator nie może go zaakceptować, dopóki nie zwolni się miejsce. Zwolnienie miejsca wysyła `place_freed` do organizatora i oczekujących. Bez automatycznego przyjmowania, bo użytkownik sam wybiera współpodróżnika. Rozmowa działa jak przy PENDING. Przy zastępstwie oczekujący są pierwszymi kandydatami w panelu organizatora.
- **Przekazanie roli organizatora.** Organizator wskazuje potwierdzonego uczestnika. Ten przyjmuje lub odrzuca ofertę w ciągu 7 dni (`organizer_transfers(trip_id PK, candidate_id, offered_at, expires_at)`). Przyjęcie w jednej transakcji:
  - `trips.organizer_id` = kandydat,
  - zgłoszenie kandydata dostaje status `PROMOTED` (terminalny, nie liczy się do ACCEPTED),
  - stary organizator wychodzi z wyprawy, a jego udostępnienia są wygaszane,
  - powstaje nowa wersja ustaleń, a pozostali uczestnicy potwierdzają ją w 7 dni.

  Odejście organizatora może uruchomić regułę minimum. Rezygnacja organizatora bez przekazania lub usunięcie jego konta oznacza odwołanie wyprawy, chyba że oferta jest w toku.
- **Usunięcie kolumn** `group_consent` i `organizer_group_consent` (zastąpione przez `contact_shares`).

### 10.2. Model (V28–V29)

- `trips`: `cancellation_rules`, `trip_rules`, `composition_locked_at`, `replacement_slots smallint NOT NULL DEFAULT 0 CHECK >= 0`.
- `applications`: `waitlisted boolean NOT NULL DEFAULT false`, status `PROMOTED`, `withdraw_reason varchar(24)?`.
- `trip_proposals`: `kind varchar(16) NOT NULL DEFAULT 'FIELDS' CHECK IN ('FIELDS','COMPOSITION')`, `candidate_application_id uuid? FK applications ON DELETE CASCADE`. Trigger unieważniania propozycji przy zmianie składu (V20) obejmuje też wycofanie kandydata.
- `trip_polls(id, trip_id FK CASCADE, kind varchar(24) CHECK IN ('BELOW_MINIMUM'), opened_at, closes_at, closed_at?, result varchar(24)?)`, częściowy UNIQUE `(trip_id) WHERE closed_at IS NULL`.
- `trip_poll_votes(poll_id FK CASCADE, voter_id FK users CASCADE, option varchar(24), voted_at, PRIMARY KEY(poll_id, voter_id))`.
- `organizer_transfers`.
- Druga migracja usuwa `group_consent` i `organizer_group_consent`.

### 10.3. API

| Metoda i ścieżka | Dostęp |
| --- | --- |
| `POST /trips/{id}/lock-composition` | Organizator, warunki z §10.1. |
| `POST /trips/{id}/replacement` `{slots}`, `DELETE /trips/{id}/replacement` | Organizator, tylko przy składzie potwierdzonym i ubytku. |
| `POST /trips/{id}/proposals` `{kind: "COMPOSITION", applicationId}` | Organizator; kandydat PENDING tej wyprawy. |
| `GET /trips/{id}/poll`, `PUT /trips/{id}/poll/vote` `{option}` | Organizator i potwierdzeni uczestnicy. |
| `POST /trips/{id}/organizer-transfer` `{candidateId}`, `…/accept`, `…/decline`, `DELETE …` | Organizator / kandydat. |
| `POST /trips/{id}/applications` `{waitlist: true}` | Zgłaszający. |
| `POST /applications/{id}/withdraw` `{reason}` | Uczestnik; powód wymagany po ogłoszeniu składu. |

### 10.4. UI PL/EN

- Zasady wyprawy i rezygnacji w szczegółach wyprawy i w formularzu zgłoszenia.
- Panel organizatora: „Potwierdź skład”, licznik względem minimum, „Szukamy zastępstwa” z kandydatami (najpierw lista oczekujących), propozycja zastępcy, przekazanie roli.
- Panel grupy: karta głosowania „Jest nas mniej niż minimum” z czterema opcjami, wynikami i terminem; propozycja zastępcy z profilem i porównaniem.
- U uczestnika: oferta przejęcia roli. Na publicznej liście oznaczenie „Szukamy zastępstwa”.

### 10.5. Powiadomienia

`composition_locked`, `participant_withdrew` (dla organizatora), `replacement_opened`, `replacement_proposed`, `replacement_joined`, `below_minimum`, `poll_closing` (24 h przed końcem), `poll_closed`, `poll_action_reminder`, `place_freed`, `waitlist_joined`, `organizer_transfer_offered`, `organizer_transfer_accepted`, `organizer_changed`.

### 10.6. Usuwanie i retencja

Głosowania, głosy i oferty usuwane z wyprawą. Usunięcie konta usuwa głosy osoby (wynik przeliczany), a jej odejście może uruchomić regułę minimum.

### 10.7. Testy i odbiór

- Spadek poniżej minimum po rezygnacji otwiera jedno głosowanie (nie dwa przy równoczesnych rezygnacjach).
- Zmiana głosu, zamknięcie po 5 dniach i po głosach wszystkich (zegar), remis.
- Opcja `smaller_group` tworzy propozycję z przeliczoną kwotą na osobę.
- Zastępstwo: limit miejsc, propozycja składu odrzucona przez jedną osobę, wycofanie kandydata w trakcie głosowania unieważnia propozycję, zatwierdzenie tworzy wersję i termin 7 dni.
- Lista oczekujących przy pełnej wyprawie i limit 10. Zwolnienie miejsca bez automatycznej akceptacji.
- Przekazanie roli równolegle z rezygnacją kandydata. Usunięcie konta organizatora z ofertą w toku.
- Migracja bez `group_consent` (widoki grupy dalej działają).
- E2E (cztery konta): skład potwierdzony → rezygnacja z powodem → zastępstwo → propozycja zastępcy zatwierdzona przez pozostałych. Druga rezygnacja → głosowanie → „mniejszy skład” → propozycja → zatwierdzenie.

**Szacunek:** 28–40 h (1.1) + 10–14 h za §10.8.

### 10.8. Zmiany w wersji 1.2

- **Rezygnacja potwierdzonego uczestnika** (A1, A2): oprócz powodu z listy wymagana jest krótka wiadomość do grupy (20–500 znaków, trafia do powiadomienia `participant_withdrew` dla organizatora i potwierdzonych uczestników). Przed przyciskiem ekran skutków: powiadomienie grupy, zwolnienie miejsca, ewentualny wpis w historii (K7) oraz ostrzeżenie, że koszty wspólne i ryzyko finansowe rezygnacji ponoszą uczestnicy między sobą. Powód nadal widzi tylko organizator. Rezygnacja „zainteresowanego” (bez potwierdzenia) pozostaje bez powodu i skutków.
- **Ponowne otwarcie miejsca jednym kliknięciem** (A1): w powiadomieniu o rezygnacji przycisk „Otwórz miejsce” (zwykłe zwolnienie przed składem potwierdzonym, zastępstwo po nim). Rezygnacja nie zamyka wyprawy.
- **Rezerwowi** (A1, K15): organizator może przy zgłoszeniu PENDING wybrać „Na listę rezerwową” zamiast „Odrzuć”, także gdy są wolne miejsca. Lista oczekujących ma kolejność ustalaną przez organizatora: `applications.waitlist_position smallint?`. Kolejność to tylko podpowiedź w panelu; nadal bez automatycznego przyjmowania. Limit 10 bez zmian.
- **Filtr „Zastępstwo”** (A2): `GET /trips?replacement=true` zwraca wyprawy z `replacement_slots > 0`. Oznaczenie na karcie już było w planie. Kombinacja filtrów `noindex` jak inne.
- **Automatyczna oferta przejęcia roli** (A2, K16): gdy organizator rezygnuje bez wskazania następcy, system składa ofertę kolejno potwierdzonym uczestnikom według daty akceptacji, po 3 dni na osobę (`organizer_transfers` z `auto boolean`). Brak chętnych → odwołanie wyprawy jak dziś. Usunięcie konta organizatora działa tak samo.
- **Historia późnych rezygnacji** (A1, K7 według R; dotyczy tylko potwierdzonych, nie zainteresowanych):
  - `late_withdrawals(id, user_id FK users CASCADE, trip_id uuid NULL (bez FK), days_before smallint, zone varchar(16) CHECK IN ('LATE','VERY_LATE'), created_at)`, indeks `(user_id, created_at)`. Wpis powstaje przy rezygnacji potwierdzonego uczestnika według progów K7. Organizator rezygnujący też dostaje wpis.
  - Widoczna wyłącznie organizatorowi przy rozpatrywaniu zgłoszenia tej osoby (liczba i strefy z ostatnich 12 mies., bez nazw wypraw) i w porównaniu kandydatów 8G. Nie trafia do publicznego profilu, opinii ani `GET /profiles/{id}`.
  - Skutki według K7 (ostrzeżenie, limit aktywnych zgłoszeń `409 APPLICATION_LIMIT_LATE_WITHDRAWALS`). Usunięcie ze społeczności tylko decyzją moderatora z odwołaniem (§6.3).
  - Retencja: 12 miesięcy w `DataRetention.clean`, przy usunięciu konta kaskadowo. Rezygnacja z powodu zmiany warunków (§10.1, `smaller_group`, `reschedule`) i odwołanie wyprawy nie tworzą wpisu.
  - To zmienia zasadę „rezygnacja nie wpływa na reputację” z §10.1 i §12.2: wpis nie jest reputacją publiczną, ale jest widoczny dla organizatorów.
- Polityka i regulamin: wiadomość do grupy przy rezygnacji, historia późnych rezygnacji (cel, odbiorcy, 12 mies.).

## 11. Etap 8E — Centrum bezpieczeństwa (12–18 h)

### 11.1. Historyjki

- Jako podróżnik czytam porady bezpieczeństwa i źródła pomocy (US 19).
- Jako uczestnik prowadzę prywatną checklistę przygotowań (pytanie 19 B).
- Jako uczestnik przygotowuję podsumowanie wyjazdu dla bliskiej osoby i sam je przekazuję (US 18).

### 11.2. Treść (statyczna, PL/EN, w plikach treści utrzymywanych przez autora)

- **Pomoc w nagłych wypadkach:** 112 (cała UE), numery „Polak za granicą” (MSZ) i rejestracja w Odyseuszu dla obywateli PL. Dla innych krajów neutralnie: serwis podróżny MSZ swojego kraju, ambasada lub konsulat, lokalny numer alarmowy.
- **Przed wyjazdem:** spotkanie na żywo w miejscu publicznym (lub rozmowa wideo poza platformą), sprawdzenie profilu i opinii, ustalenia na piśmie w aplikacji, ubezpieczenie podróżne (najlepiej z kosztami rezygnacji), EKUZ dla krajów UE, plan awaryjnego powrotu i budżet rezerwowy, własny nocleg na pierwszą noc, zasady dzielenia pokoju.
- **W trakcie:** udostępnienie planu bliskiej osobie, kontakt alarmowy, samodzielny powrót, zaufanie intuicji.
- **Jak zgłosić nieodpowiednie zachowanie:** zgłoszenie w aplikacji (raport, blokada), kiedy dzwonić na 112 lub policję. Aplikacja nie jest służbą ratunkową.
- Daty przeglądu treści i źródeł w stopce strony.

### 11.3. Checklista

- Stałe punkty (kody): `insurance`, `ehic`, `emergency_contact`, `plan_shared`, `meetup_done`, `agreements_confirmed`, `return_plan`, `first_night`, `documents_visa`, `odyseusz` (tylko w PL UI, opcjonalnie), `budget_reserve`.
- Do 10 własnych punktów (`custom_text varchar(120)`).
- Model (V30): `checklist_items(id, user_id FK CASCADE, trip_id FK CASCADE, item_code varchar(32)?, custom_text?, done_at?, position, CHECK dokładnie jedno z code/text)`, UNIQUE `(user_id, trip_id, item_code)`. Wiersz stałego punktu powstaje dopiero przy zaznaczeniu.
- Dostęp: właściciel będący organizatorem lub uczestnikiem ACCEPTED tej wyprawy. Po rezygnacji lub usunięciu lista jest kasowana. Nikt inny nie widzi postępu.

### 11.4. Podsumowanie dla bliskiej osoby (D11)

`GET /me/trips/{id}/trusted-summary?include=cities` zwraca tekst z listy dozwolonych pól: tytuł, kraje (miasta opcjonalnie), termin, pseudonim organizatora, link do publicznej strony wyprawy, jeśli istnieje. Bez kontaktów, cudzych danych, wolnego tekstu i publicznego linku do podsumowania. Na stronie: podgląd, „Kopiuj” i „Drukuj”. Nic nie jest zapisywane ani wysyłane przez serwer.

### 11.5. API i UI

`GET /safety` (strona publiczna, indeksowana), `GET/PUT /me/trips/{id}/checklist`, `GET /me/trips/{id}/trusted-summary`. Panel wyprawy prowadzi do ustaleń, checklisty, zgłoszenia, blokady i rezygnacji. Link „Bezpieczeństwo” w stopce i nawigacji.

### 11.6. Testy i odbiór

Partner nie odczyta cudzej checklisty (`404`). Limit 10 własnych punktów. Lista znika po rezygnacji i usunięciu konta. Podsumowanie nie zawiera danych spoza listy dozwolonych pól (asercja na pełnej odpowiedzi). E2E PL/EN: postęp checklisty, podgląd i kopiowanie, rezygnacja usuwa dostęp.

**Szacunek:** 12–18 h (1.1) + 4–6 h za §11.7. Koszt redakcyjny: przegląd linków co kwartał.

### 11.7. Zmiany w wersji 1.2

- **Tryby wyjazdu** (A1) są polami wyprawy z 8B (§7.9). Centrum bezpieczeństwa i panel wyprawy przypominają wybrany tryb i regułę „można się odłączyć”.
- **Awaryjne opuszczenie podróży** (L, K6): w panelu wyprawy przycisk „Muszę wrócić / opuszczam wyjazd” prowadzi do strony z numerami alarmowymi (112, MSZ, ambasada), wskazówkami powrotu i noclegu oraz do rezygnacji i zgłoszenia. Bez własnego supportu, bez obietnicy pomocy operacyjnej i bez lokalizacji. Rezygnacja z tej ścieżki ma powód `emergency` i nie tworzy wpisu późnej rezygnacji.
- **Zaufana osoba z uczestnikami** (A1, K12): podsumowanie może zawierać pseudonimy uczestników, którzy na tej wyprawie zaznaczyli zgodę „Mój pseudonim może pojawić się w podsumowaniach dla bliskich” (`trusted_summary_consents(trip_id, user_id, created_at)`, PK obu kolumn, kasowane z wyprawą, kontem i przy rezygnacji). Bez kontaktów i zdjęć. Nadal nic nie jest wysyłane ani przechowywane o osobie trzeciej (D11).
- **Treści ostrzegawcze o płatnościach** (A1, A2) w centrum bezpieczeństwa i w 8H: płać za siebie, wybieraj taryfy z możliwością zmiany („flex”) i ubezpieczenie z kosztami rezygnacji, nie przelewaj całości osobie, której nie znasz, unikaj płatności bez możliwości anulacji. Przykład zaliczki (np. 20% teraz, reszta później) jako porada, nie funkcja.
- **Plan B w checkliście** (A1): nowy punkt `plan_b` („Mam plan B na wypadek rezygnacji kogoś z grupy”) oraz `flexible_booking`. Lista stałych punktów rośnie do 13.

---

## 12. Etap 8F — Opinie i reputacja (26–38 h)

### 12.1. Historyjki

- Jako uczestnik odbytego wyjazdu potwierdzam, z kim faktycznie podróżowałem (pytanie 21).
- Jako uczestnik piszę opinię z tagami o konkretnym doświadczeniu. Obie opinie pary ujawniają się jednocześnie (double-blind).
- Jako uczestnik zostawiam prywatny sygnał „pojechał(a)bym ponownie” (D8) i oddzielam „niezgodność charakterów” od „naruszenia zasad” (uwaga 6).
- Jako przeglądający widzę liczbę obustronnie potwierdzonych wyjazdów i opinie, bez gwiazdek i średniej (US 3, 17).

### 12.2. Reguły

- **Deklaracje:** po COMPLETED osoby z `trip_final_members` deklarują osobno, z kim podróżowały, w ciągu 30 dni od zakończenia. Jednostronna deklaracja jest prywatna.
- **Okno opinii:** 14 dni od drugiej (wzajemnej) deklaracji pary. W grupie każda para działa niezależnie.
- **Opinia:** tekst 50–1000 znaków + 0–4 tagi:
  - `punctual_responsible` — punktualność i odpowiedzialność,
  - `good_communication` — dobra komunikacja,
  - `keeps_agreements` — dotrzymywanie ustaleń i zaangażowanie,
  - `fair_settlement` — uczciwość w rozliczeniach,
  - `flexible` — elastyczność i spontaniczność,
  - `open_minded` — otwartość na nowe doświadczenia,
  - `style_match` — dopasowanie stylu i oczekiwań,
  - `respects_boundaries` — szacunek dla granic.

  Tagi są wyłącznie pozytywne. Problemy zgłaszamy kanałami opisanymi niżej, a nie w publicznej opinii.
- **Ujawnienie:** obie opinie pary publikujemy atomowo po wystawieniu drugiej, a pojedynczą po upływie okna. Przed ujawnieniem nie pokazujemy nawet metadanych („X napisał(a) opinię”).
- **Prywatne kanały:**
  - `would_travel_again` (tak/nie/pomiń) zgodnie z D8,
  - „niezgodność charakterów” (prywatna notatka, bez skutków, widoczna dla moderatora tylko w sprawie tej pary),
  - „naruszenie zasad” tworzy zgłoszenie moderacyjne (`POST /reports` z celem `REVIEW_PAIR`) z dowodami z 8C.
- **Reputacja publiczna:** liczba wyjazdów potwierdzonych obustronnie (w tym jako organizator), liczba opinii, lista opinii z tagami. Bez sumarycznych wskaźników (D2). Usunięcie uczestnika (8D1) i rezygnacje nie wpływają na reputację.
- **Moderacja:** zgłoszenie opinii, ukrycie przez ADMIN z powodem, odwołanie autora lub osoby ocenianej (raport z kategorią `APPEAL`). Publiczna informacja: „Opinia dotyczy konkretnego wyjazdu i nie jest gwarancją bezpieczeństwa”.
- Starsze wyjazdy bez deklaracji nie dostają opinii. Blokada między parą zamyka jej okno i ukrywa nieopublikowane opinie, a opublikowane pozostają do decyzji moderacji.

### 12.3. Model (V31)

- `travel_declarations(trip_id FK CASCADE, author_id FK users CASCADE, peer_id FK users CASCADE, traveled boolean, created_at, PRIMARY KEY(trip_id, author_id, peer_id), CHECK author<>peer)`.
- `reviews(id, trip_id FK CASCADE, author_id FK users CASCADE, subject_id FK users CASCADE, body varchar(1000), tags text[], status varchar(16) CHECK IN ('SUBMITTED','PUBLISHED','HIDDEN'), window_ends_at, submitted_at, published_at?, UNIQUE(trip_id, author_id, subject_id), CHECK author<>subject)`, indeks `(status, window_ends_at)` i `(subject_id, status)`.
- `review_private(trip_id, author_id, subject_id, would_travel_again boolean?, mismatch_note varchar(1000)?, created_at, PK jak w deklaracjach)`.
- `reports`: cel `target_review_id FK SET NULL`, kategorie `REVIEW_PAIR`, `APPEAL`.

### 12.4. API

| Metoda i ścieżka | Dostęp |
| --- | --- |
| `GET /trips/{id}/travel-declarations` | Członek końcowej listy: własne deklaracje + status okna par (bez cudzej decyzji). |
| `PUT /trips/{id}/travel-declarations/{peerId}` | Jw., `{traveled}`. |
| `POST /trips/{id}/reviews/{peerId}` | Para z otwartym oknem; `409 REVIEW_EXISTS`, `409 REVIEW_WINDOW_CLOSED`. |
| `PUT /trips/{id}/reviews/{peerId}/private` | Autor. |
| `GET /profiles/{id}/reviews` | Publiczny: tylko `PUBLISHED`. |
| `GET /admin/reports/{id}/review-context` | ADMIN sprawy, audyt. |

### 12.5. UI PL/EN

„Moje wyjazdy → Zakończone”: deklaracje, opinie z licznikiem dni do końca okna, prywatne pola. Profil: sekcja „Wspólne wyjazdy i opinie”. Formularz z objaśnieniem double-blind.

### 12.6. Powiadomienia

`declare_travel` (po COMPLETED), `review_window_open`, `review_window_closing` (2 dni przed końcem), `review_published`.

### 12.7. Usuwanie i retencja

Usunięcie konta usuwa deklaracje, opinie (wystawione i otrzymane) i dane prywatne, poza minimalnymi dowodami sprawy. Opinie nie wygasają z retencją wyprawy: przed jej usunięciem zachowujemy tytuł i miesiąc w opinii (zdenormalizowane), a `trip_id` przechodzi na SET NULL. **Wymaga zmiany FK na `ON DELETE SET NULL` z kopią tytułu.**

### 12.8. Dokumenty

Regulamin `local-draft-4`: zasady opinii, zakaz treści o osobach trzecich, moderacja i odwołania. Polityka: publikacja opinii, prywatny sygnał, retencja.

### 12.9. Testy i odbiór

Granica 14 dni (zegar), równoczesne dwie opinie (atomowe ujawnienie), duplikat, opinia bez wzajemnej deklaracji, anulowany wyjazd lub REMOVED bez okna, blokada w trakcie okna, brak metadanych przed ujawnieniem, brak prywatnych pól w SSR. E2E: trzyosobowa grupa, jednostronna deklaracja, niezależne ujawnienie opinii pary.

**Szacunek:** 26–38 h (1.1) + 4–6 h za §12.10. Główny koszt operacyjny to moderacja.

### 12.10. Zmiany w wersji 1.2

- **Prawo do odpowiedzi** (L): osoba oceniana może raz opublikować odpowiedź na opublikowaną opinię (`reviews.reply_body varchar(1000)?`, `reply_at?`), w ciągu 30 dni od publikacji, bez edycji po upływie 24 h. Odpowiedź widoczna pod opinią i podlega tym samym zgłoszeniom i ukryciu (cel `REVIEW_REPLY`). Ścieżka `APPEAL` do moderacji zostaje dla opinii naruszających zasady.
- **Odznaka wspólnych wyjazdów** (A1, A2): liczba obustronnie potwierdzonych wyjazdów, jak w 1.1. Bez sformułowania „zweryfikowany” po 2 wyjazdach (D2: weryfikacja oznacza e-mail, telefon albo dokument).
- Wzajemne opinie zostają w wersji z §12.1–§12.2 (dokument zespołu, pkt 7.4).

---

## 13. Etap 8G — Dopasowanie i porównywanie (12–20 h)

### 13.1. Reguły (pytanie 22, badanie 5)

- Bez procentu, wyniku i rankingu. Tabela pokazuje przy każdej preferencji obie wartości i ocenę:
  - **zgodność** — ta sama wartość albo część wspólna list,
  - **niewielka różnica** — sąsiednie stopnie skal porządkowych: tempo, aktywność, doświadczenie, wydatki, nocleg, czas razem ±1,
  - **różnica** — pozostałe przypadki,
  - **brak danych** — gdy którejś strony brakuje.
- Budżet: przecięcie przedziałów. Wiek: spełnia lub nie spełnia przedziału wyprawy.
- Bez nowych tabel i bez utrwalania wyników.

### 13.2. API

- `GET /trips/{id}/comparison`: zalogowany, wyprawa widoczna. Porównuje profil pytającego z polami wyprawy i **publicznymi** preferencjami organizatora.
- `GET /trips/{id}/applications/comparison?ids=a,b,c`: tylko organizator, 1–5 zgłoszeń w statusie PENDING, ACCEPTED lub z listy oczekujących **tej** wyprawy. Jeden obcy lub zablokowany identyfikator albo nieaktywne konto oznacza odrzucenie całej listy (`404`). Zawiera preferencje kandydatów „tylko do porównań”, etykiety weryfikacji, staż, liczbę wspólnych wyjazdów i opinii.
- Bez loginów, kontaktów, wiadomości, prywatnych deklaracji i feedbacku.

### 13.3. UI PL/EN

- Na stronie wyprawy: „Porównaj ze mną” (tabela).
- W panelu organizatora: zaznaczenie 2–5 kandydatów i widok kolumn obok siebie z wyróżnieniem zgodności i różnic oraz własne preferencje jako punkt odniesienia.
- Komunikat: „Porównanie pomaga, decyzja należy do Ciebie”.

### 13.4. Testy i odbiór

Lista z obcym zgłoszeniem odrzucona w całości. Blokada omijana przez porównanie → `404`. Pola „tylko do porównań” niewidoczne w porównaniu użytkownik–wyprawa. Brak danych po obu stronach. E2E: dwie osoby z różnymi i brakującymi danymi, porównanie trzech kandydatów.

**Szacunek:** 12–20 h (1.1) + 4–6 h za §13.5.

### 13.5. Zmiany w wersji 1.2

- **Dopasowanie do konkretnej wyprawy** (A2, L): `GET /trips/{id}/comparison` porównuje profil pytającego także z **publicznymi** preferencjami potwierdzonych uczestników (nie tylko organizatora). Wynik per preferencja: u ilu osób zgodność / niewielka różnica / różnica / brak danych, bez imion i bez procentu. Pola „tylko do porównań” uczestników nie są używane. Komunikat: „To wskazówka, nie ocena osoby”.
- **Dostępność** (A1): jeśli obie strony mają przedziały z §7.9, porównanie pokazuje część wspólną z terminem wyprawy. W porównaniu kandydatów organizator widzi, czy dostępność kandydata obejmuje termin.
- **Przy rozpatrywaniu kandydatów** (L) organizator widzi też historię późnych rezygnacji (K7) obok porównania.

## 14. Etap 8H — Planowanie podróży i koszty

### 14.1. Etap 8H1 — Kosztorys i prywatne przygotowania (20–30 h)

**Historyjki.** Jako organizator publikuję orientacyjny kosztorys z pozycjami wspólnymi i indywidualnymi (US 10, pytanie 23 A, 24 A). Jako potwierdzony uczestnik widzę prywatne przygotowania: nocleg, transport i plan.

**Model (V32).**
- `trip_cost_items(id, trip_id FK CASCADE, position, category varchar(16) CHECK IN ('transport','accommodation','food','activities','other'), label varchar(120), amount numeric(10,2) CHECK >= 0, split varchar(12) CHECK IN ('SHARED','PER_PERSON'))`, indeks `trip_id`.
- `trips.cost_divisor smallint?` (planowana liczba osób z organizatorem, 2…`target_people`).
- `trip_preparations(trip_id PK FK CASCADE, accommodation text?, transport text?, plan text?, version integer, updated_at)`, limity 4000 znaków.

**Reguły.**
- Na osobę = Σ PER_PERSON + Σ SHARED / `cost_divisor`, zaokrąglone HALF_UP do groszy dopiero na końcu. Pokazujemy też sumę grupową.
- Kosztorys jest opcjonalny. Jeśli istnieje, wartość na osobę musi mieścić się w [`budget_min`, `budget_max`] (`409 COST_OUTSIDE_BUDGET`). UI proponuje „Ustaw budżet = suma”. Filtry nadal używają przedziału budżetu.
- Kosztorys i dzielnik są polami istotnymi i należą do migawki (pytanie 23). Zmiana składu nie zmienia ceny. Gdy liczba potwierdzonych osób ≠ `cost_divisor`, organizator dostaje wskazówkę, a zmiana dzielnika idzie przez propozycję.
- Waluta PLN (D6).
- **Przygotowania:** widzą je organizator i ACCEPTED, które potwierdziły bieżącą wersję. Organizator edytuje przez PUT z `version` (`409` przy konflikcie). Zmiany przygotowań nie są istotne, ale wysyłają `preparations_updated`. Rezygnacja natychmiast odbiera dostęp.

**API.** `GET/PUT /trips/{id}/costs` (PUT organizatora; przy uczestnikach jako pole propozycji), publiczne `GET /trips/{id}` z kosztorysem (pytanie 24 A), `GET/PUT /trips/{id}/preparations`.

**UI PL/EN.** Edytor kosztorysu z podglądem „na osobę / cała grupa”. Szczegóły wyprawy pokazują sumę i pozycje. Zakładka „Przygotowania” w panelu grupy z linkiem do własnej checklisty.

**Testy.** Grosze przy dzieleniu przez 3, dzielnik spoza zakresu, kwota poza przedziałem, stary filtr budżetu, konflikt wersji, utrata dostępu po rezygnacji, brak przygotowań w publicznym DTO i SSR. E2E: publikacja kosztorysu → propozycja zmiany → potwierdzenie → rezygnacja odbiera widok.

### 14.2. Etap 8H2 — Księga rozliczeń (14–20 h)

**Historyjka.** Jako uczestnik zapisuję, kto za co zapłacił, i widzę deklaratywne salda (uwaga 5, badania 2 i 6).

**Model (V33).**
- `settlement_entries(id, trip_id FK CASCADE, payer_id FK users SET NULL, amount numeric(10,2) > 0, currency char(3), description varchar(200), created_by, created_at)`.
- `settlement_shares(entry_id FK CASCADE, debtor_id FK users SET NULL, amount numeric(10,2))`. Podział równy między wybranych lub ręczny, z sumą równą kwocie.
- `settlement_transfers(id, trip_id FK CASCADE, from_id, to_id, amount, currency, status CHECK IN ('DECLARED_PAID','CONFIRMED_RECEIVED','DISPUTED'), updated_at)`.

**Reguły.** Dostęp: potwierdzeni członkowie grupy, do 60 dni po zakończeniu. Później tylko odczyt, usuwane z retencją wyprawy. Salda per waluta, bez kursów. „Zapłaciłem” oznacza dłużnik, „Otrzymałem” wierzyciel. Spór to tylko status. **Bez numerów kont i bez płatności.** Ostrzeżenie w UI, żeby nie wpisywać danych bankowych. Edycję i usunięcie wpisu może wykonać autor do momentu pierwszego potwierdzenia.

**Usuwanie konta.** Wpisy zostają z „Byłym uczestnikiem” (`SET NULL`), żeby nie zmieniać sald pozostałych. Opis wpisu usuwanego autora czyścimy.

**Testy.** Suma udziałów = kwota, salda per waluta, brak dostępu po rezygnacji, osoba spoza grupy, usunięcie konta. E2E: trzy osoby, dwa wydatki, „zapłaciłem” i „otrzymałem”.

**Dokumenty.** Polityka: księga, deklaratywny charakter, retencja. Regulamin: aplikacja nie pośredniczy w płatnościach.

### 14.3. Zmiany w wersji 1.2 — 8H1 (+4–6 h)

- **Warianty ceny** (A1, np. pokoje o różnej cenie): pozycja może mieć `split = 'VARIANTS'` z listą wariantów (`trip_cost_variants(item_id FK CASCADE, label varchar(60), amount numeric(10,2), slots smallint)`). Kalkulator pokazuje kwotę na osobę jako przedział (najtańszy–najdroższy wariant), a suma grupowa liczy warianty × miejsca. Walidacja budżetu sprawdza przedział względem [`budget_min`, `budget_max`]. Przypisanie osoby do wariantu odbywa się w przygotowaniach (tekst), bez nowej logiki.
- **Kalkulator na osobę** (A2) to istniejący podgląd „na osobę / cała grupa”.
- **Kolejność płatności** (A1): pole przygotowań `payment_order text?` (np. „najpierw organizator: noclegi, potem…”), opisowe.
- Kategorie budżetu (A2) już są (transport, nocleg, wyżywienie, atrakcje, inne). Treści ostrzegawcze z §11.7 przy edytorze kosztorysu.

### 14.4. Zmiany w wersji 1.2 — 8H2 (+8–12 h)

- **Lista opłat ze statusem każdego uczestnika** (A2): `settlement_dues(id, trip_id FK CASCADE, label varchar(120), amount numeric(10,2), currency char(3), due_date date?, created_by)` i `settlement_due_status(due_id FK CASCADE, user_id FK users SET NULL, status CHECK IN ('UNPAID','DECLARED_PAID','CONFIRMED_RECEIVED'), updated_at)`. Organizator tworzy opłatę (np. „zaliczka za nocleg”) dla wybranych osób. Uczestnik oznacza „zapłaciłem”, odbiorca „otrzymałem”. „Oddałem” = istniejące `settlement_transfers`.
- **Widoczność** (K5): według R lista i salda widoczne dla potwierdzonej grupy. W przeciwnym razie każdy widzi tylko własne pozycje, a organizator wszystkie.
- **Przypomnienia** (A2): `payment_due` 3 dni i 1 dzień przed `due_date` dla osób ze statusem UNPAID, przez `NotificationService` i harmonogram `DataRetention`.
- **Splitwise** (A2): opcjonalny link do zewnętrznej grupy rozliczeń w przygotowaniach (`external_ledger_url`, tylko `https://`, dozwolona domena `splitwise.com`), widoczny tylko dla potwierdzonej grupy.
- Nadal bez numerów kont, płatności i przeliczania walut.

---

## 15. Kolejność, zależności i czas

| Podetap | Zależy od | Szacunek |
| --- | --- | --- |
| 8.0 Przygotowanie | odbiór 1–7B | 4–6 h |
| 8A1 E-mail i staż | 8.0 | 12–18 h |
| 8A2 Telefon | 8A1, D1 | 10–14 h |
| 8B Preferencje, filtry, skład | 8A1 | 24–34 h |
| 8C Rozmowy i blokady | 8B | 30–44 h |
| 8D1 Wersje, potwierdzenia, kontakty | 8C | 34–48 h |
| 8D2 Skład, rezygnacje, zastępstwa, rola organizatora | 8D1 (koszty w głosowaniu po 8H1, wcześniej bez przeliczenia) | 28–40 h |
| 8E Centrum bezpieczeństwa | 8D1 | 12–18 h |
| 8F Opinie | 8D1, 8C (dowody) | 26–38 h |
| 8G Porównania | 8B (opcjonalnie 8F dla historii) | 12–20 h |
| 8H1 Kosztorys i przygotowania | 8D1, 8E | 20–30 h |
| 8H2 Księga rozliczeń | 8H1, D12 | 14–20 h |
| **Razem** | | **226–330 h** |

Przy 18–20 h tygodniowo daje to ok. 12–18 tygodni. Pierwotny szacunek wynosił 156–240 h. Różnica wynika z 8.0, 8A2, 8D2 i 8H2. Przy braku czasu do bety najłatwiej przesunąć 8A2, 8H2 i przekazanie roli z 8D2. Nie upraszczamy kontroli dostępu, testów prywatności ani usuwania danych.

8E i 8G mogą być wykonane wcześniej (8G po 8B, część treściowa 8E w dowolnym momencie), gdyby autor chciał szybciej pokazać je w becie.

### 15.1. Kolejność i czas w wersji 1.2

Stan: 8.0, 8A1, 8A2 i 8B cz. 1 są zaimplementowane jako DRAFT (STATUS.md), MVP 1–7B odebrane.

Zespół proponuje kolejność: 8A → blokowanie (8C) → 8D → 8E → 8F → 8B/8G w tle → 8H. Pola wyprawy z 8B cz. 2 (`min_people`, przedział wieku, `meetup`, tryb wyjazdu, sposób rozliczania) są jednak częścią umowy podróży i reguł 8D, więc muszą powstać przed 8D1. Rekomendowana kolejność:

| Krok | Podetap | Zmiana szacunku 1.2 |
| --- | --- | --- |
| 1 | Przegląd DRAFT 8.0, 8A1, 8A2, 8B cz. 1 (decyzje K1–K16 podjęte) | — |
| 2 | 8A3 Odwołanie od blokady | +3–5 h (nowy) |
| 3 | 8B cz. 2 Pola wyprawy, `TripEligibility`, filtry | +2–3 h |
| 4 | 8C Rozmowy i blokady | +2 h |
| 5 | 8D1, potem 8D2 | +3–5 h, +10–14 h |
| 6 | 8E Centrum bezpieczeństwa | +4–6 h |
| 7 | 8F Opinie | +4–6 h |
| 8 | 8B cz. 3 Profil rozszerzony, potem 8G | +4–7 h, +4–6 h |
| 9 | 8H1, potem 8H2 | +4–6 h, +8–12 h |

**Razem 1.2: 274–402 h** (1.1: 226–330 h; dodatkowo 48–72 h). Przy 18–20 h tygodniowo ok. 14–22 tygodni. Przy braku czasu do bety najłatwiej przesunąć: 8A2, 8H2, przekazanie roli (także automatyczne), 8B cz. 3, warianty ceny i odpowiedzi na opinie.

---

## 16. Do walidacji w becie

- Czy etykiety weryfikacji i staż zwiększają skłonność do zgłoszeń (badanie 7, 38% oczekuje weryfikacji tożsamości)? Czy potrzebna jest weryfikacja dokumentu (D3)?
- Czy wymagać potwierdzonego telefonu od organizatorów publikujących wyprawy, jako ochrony przed fałszywymi ogłoszeniami (D1)?
- Czy użytkownicy, szczególnie kobiety podróżujące solo, potrzebują grup jednopłciowych (D4)? W ankiecie pytały o to 2 osoby, ale badanie 7 wskazuje, że postrzegane ryzyko zmniejsza chęć wyjazdu.
- Czy zastępstwa i głosowanie przy spadku poniżej minimum są zrozumiałe i wystarczające (D7)?
- Czy po 14 dniach brakuje dalszego kontaktu, czyli funkcji „zostańmy w kontakcie” (D14)?
- Wykorzystanie preferencji i proporcja pól publicznych do prywatnych.
- Czy podział na „zainteresowanych” i „potwierdzonych” z terminem organizatora ogranicza późne wycofania? Jakie terminy wybierają organizatorzy? Czy wymagane spotkanie jest akceptowalne?
- Użycie rozmów vs wczesnego udostępnienia kontaktów. Zapotrzebowanie na czat grupowy (35%).
- Czy opinie bez gwiazdek wystarczają do oceny zaufania? Rozkład tagów.
- Użycie porównania kilku kandydatów.
- Użycie kosztorysu i księgi. Potrzeba innych walut.
- Każde pytanie z liczbą z ankiety (40 odpowiedzi, bez demografii) powtórzyć na uczestnikach bety.

## 17. Zmiany w backlogu (`PLAN.md` §7)

- Faza 2: **czat grupowy jako pierwszy punkt (P1)**. Dołączanie na wybranym etapie podróży (US 15). Głosowanie nad aktywnościami i priorytetami (US 14). Wyprawy z ograniczeniem płci (D4; schemat przygotowany przez `TripEligibility`). Wzajemne „zostańmy w kontakcie” po wyjeździe (D14). Wymóg telefonu dla organizatorów, jeśli beta to uzasadni (D1). Kontakt z poprzednimi współpodróżnikami (tabela zaufania, „średni”) tylko za zgodą obu stron.
- Weryfikacja telefonu przechodzi do 8A2 (D1). Ewidencja wydatków przechodzi do 8H2 (D12). Weryfikacja dokumentu pozostaje w Fazie 3 z kontraktem niezależnym od dostawcy z §5.3 (D3).
- Nadal poza zakresem: publiczny safety score, automatyczna ocena bezpieczeństwa osoby, kopie dokumentów, GPS, własny system alarmowy, infrastruktura wideo, płatności.
- **Dopisane w 1.2 (P3, dokument zespołu §10):** logowanie przez inne serwisy (Instagram), odznaki i quiz z widokiem odpowiedzi, wspólne quizy i „travel challenges”, rozmowy wideo, SOS z lokalizacją (K6), „czerwona lista”, weryfikacja dokumentu + selfie u zewnętrznego dostawcy i mObywatel (D3), afiliacja, premium tylko z wygodą (nie z bezpieczeństwem), narzędzia dla organizatorów (statystyki, szablony, wyróżnienia), konta biur podróży, wspólne planowanie noclegów i atrakcji z partnerami, wyjazdy organizowane przez platformę z wyraźnym oznaczeniem, własne biuro podróży (osobny projekt). Opłata za wstawienie ogłoszenia odrzucona.
- **Decyzje z 18 XII 2026:** quiz z szybkimi pytaniami (poranki, wieczory, planowanie budżetu, zachowanie w konflikcie, czas dla siebie, jedzenie, ryzyko) i „typem podróżnika” z możliwością powtórzenia (K14), pytania dobierze zespół. Limity dla nowych kont i ewentualne zawieszenie po przekroczeniu (K11), wartości do ustalenia.

## 18. Polecenia dla kolejnych podetapów

Każde polecenie obejmuje §4 tego dokumentu i wspólne warunki odbioru z `PLAN.md`.

- **8.0:** „Wykonaj lokalnie 8.0 według PLAN-8.md: nazwa produktu w konfiguracji, NotificationService i wspólne słowniki.”
- **8A1:** „Wykonaj lokalnie 8A1 według PLAN-8.md. Rozszerz auth_tokens, dodaj account_verifications, zabezpiecz publikację i zgłoszenie, sprawdź ścieżki Mailpit i Google.”
- **8A2:** „Wykonaj lokalnie 8A2 według PLAN-8.md z adapterem SMS do Mailpit, bez zewnętrznego dostawcy.”
- **8A3:** „Wykonaj lokalnie 8A3 według PLAN-8.md: odwołanie od blokady przez formularz zgłoszeń, bez limitów nowych kont.”
- **8B:** „Wykonaj lokalnie 8B według PLAN-8.md. Rozszerz DTO, edytory i wyszukiwanie, sprawdź widoczność per pole i migrację starych profili.” Część 2 obejmuje §7.9 (tryb wyjazdu, sposób rozliczania), część 3 wykonuj osobno, bez szybkich pytań i „typu podróżnika” (K14).
- **8C:** „Wykonaj lokalnie 8C według PLAN-8.md. Powiąż rozmowę ze zgłoszeniem, wdróż blokady, dowody i retencję, sprawdź dostęp na trzech kontach.”
- **8D1:** „Wykonaj lokalnie 8D1 według PLAN-8.md. Rozbuduj propozycje o wersje ustaleń, dodaj potwierdzenia z terminem, udostępnienia per kanał i usuwanie uczestnika, przetestuj wyścigi na PostgreSQL.”
- **8D2:** „Wykonaj lokalnie 8D2 według PLAN-8.md: zasady rezygnacji, skład potwierdzony, zastępstwa przez propozycję składu, głosowanie przy spadku poniżej minimum, lista oczekujących i przekazanie roli.”
- **8E:** „Wykonaj lokalnie 8E według PLAN-8.md: treść centrum bezpieczeństwa, prywatna checklista i podsumowanie dla bliskiej osoby.”
- **8F:** „Wykonaj lokalnie 8F według PLAN-8.md: deklaracje parami, opinie double-blind z tagami, prywatne sygnały i moderacja, z kontrolowanym zegarem.”
- **8G:** „Wykonaj lokalnie 8G według PLAN-8.md: porównanie ze mną i porównanie do 5 kandydatów, z izolacją między wyprawami.”
- **8H1/8H2:** „Wykonaj lokalnie 8H1 (8H2) według PLAN-8.md: kosztorys w wersji ustaleń i prywatne przygotowania (księga rozliczeń bez płatności).”
