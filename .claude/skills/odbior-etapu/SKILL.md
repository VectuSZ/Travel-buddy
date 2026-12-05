---
name: odbior-etapu
description: Przygotowanie ręcznego odbioru etapu Travel Buddy. Czyta dokumentację, analizuje kod i testy etapu, planuje testy i symulację użytkownika (bez ich uruchamiania) i zapisuje w docs/ACCEPTANCE.md instrukcję klikania oraz uruchamiania dla autora. Niczego sam nie uruchamia. Użyj, gdy autor prosi o przygotowanie lub ponowne przygotowanie odbioru etapu, np. "/odbior-etapu 6".
---

# Przygotowanie odbioru etapu

Argument: numer etapu (np. `6`, `7A`). Gdy go brak, ustal bieżący etap z docs/STATUS.md i potwierdź z autorem.
Komunikuj się po polsku, identyfikatory kodu po angielsku. Cel: autor dostaje instrukcję, która zgadza się z aplikacją, i poświęca czas na ocenę produktu, a nie na błędy techniczne.

## Zasady nadrzędne
- AGENTS.md i docs/INSTRUKCJE-ODBIORU.md są wiążące (wzór scenariusza, podział ról, miejsce zatrzymania).
- Nie commituj i nie pushuj. Nie kasuj danych ani wolumenów, nie ruszaj bazy ręcznego odbioru autora i jej kont.
- **Nie uruchamiaj bazy, backendu, frontendu, testów ani skryptów zakładających dane.** Nie używaj docker compose, quarkus:dev, npm run dev, Maven test, Playwright ani skryptów seed, dopóki autor wprost o to nie poprosi po przeczytaniu instrukcji. Dozwolone jest czytanie kodu i dokumentacji, `rg`, `git status` oraz sprawdzenie składni skryptów (np. `node --check`). Autor sam weryfikuje instrukcję przed pierwszym uruchomieniem.
- Nie wdrażaj i nie konfiguruj chmury. Nie zmieniaj globalnej konfiguracji komputera.
- Nie poprawiaj kodu funkcjonalnego. Błędy i luki opisz i zgłoś autorowi. Wyjątek: błąd samego testu lub dokumentacji.
- Nie deklaruj wyniku testu, którego nie uruchomiono. Podawaj rzeczywiste liczby i błędy.
- Używaj `rg`, czytaj tylko potrzebne fragmenty, unikaj długich logów.

## Kroki

1. **Kontekst.** Przeczytaj AGENTS.md i INSTRUKCJE-ODBIORU.md w całości. Z PLAN.md (sekcja etapu), STATUS.md, DECISIONS.md i ACCEPTANCE.md (sekcje etapu, poprzednie uwagi i poprawki) odczytaj wymagania, reguły i wcześniejsze wyniki. Przejrzyj reguły etapów, od których etap zależy (uprawnienia, prywatność, grupy, zdjęcia). Wykonaj `git status --short` i zachowaj istniejące zmiany.
2. **Analiza wymagań.** Dla każdego wymagania etapu znajdź kod i testy (`rg`). Oceń: zaimplementowane / częściowo / niezaimplementowane, z podstawą (kod, test, UI). Wypisz role i to, co każda widzi. Zanotuj niejasne reguły do decyzji autora.
3. **Plan testów (bez uruchamiania).** Ustal, jakie testy pokrywają etap: backend (Maven), typecheck i build frontendu, E2E Playwright oraz regresje funkcji, od których etap zależy. Wskaż pliki testów i dokładne polecenia, osobne bazy i porty dla każdego niezależnego przebiegu E2E (świeża baza z migracjami i danymi demo). Zapisz to w ACCEPTANCE.md jako „Plan sprawdzeń technicznych”, z oznaczeniem „nie uruchomiono”. Nie wpisuj żadnych wyników testów.
4. **Plan symulacji użytkownika (bez uruchamiania).** Opisz ścieżkę, którą Codex przejdzie w przeglądarce po zgodzie autora: role i osobne sesje, rejestracja przez formularz, tworzenie i edycja zasobów, kluczowe odmowy, PL i EN, jedna wąska szerokość (ok. 390 px). Wskaż, które istniejące E2E ją pokrywają i gdzie są luki. Zapisz jako plan w ACCEPTANCE.md.
5. **Sprawdzenia techniczne po stronie Codex (statycznie).** Na podstawie kodu i testów oceń uprawnienia, prywatność publicznych odpowiedzi i HTML/SSR, walidacja serwera, izolacja danych, konflikty zapisu. Próby wymagające uruchomienia (HTML/SSR, API, konflikty zapisu) dopisz do planu z kroków 3–4. Nie zlecaj ich autorowi.
6. **Środowisko dla autora (tylko instrukcja).** Opisz, jak autor sam uruchomi bazę, backend i frontend dla tego etapu: dokładne polecenia, nazwę nowej osobnej bazy, porty, zmienne (pamiętaj, że scripts/backend.sh czyta POSTGRES_DB z .env, a w trybie dev backend przyjmuje zapisy tylko z originem z auth.frontend-url, więc podaj jawny adres bazy i frontendu), kolejność startu oraz sposób sprawdzenia, że działa. Jeśli etap ma skrypt przygotowania stanu, opisz jego użycie. Nie wykonuj tych poleceń.
7. **Instrukcja dla autora w docs/ACCEPTANCE.md** pod właściwym etapem. Każdy scenariusz wg wzoru z INSTRUKCJE-ODBIORU.md: ID i cel użytkownika, początek (konto, dane, adres), numerowane kroki z dokładnymi napisami przycisków i momentem zmiany okna, oczekiwany wynik, miejsce na uwagi autora. Uwzględnij: przygotowanie kont (w tym ról specjalnych, np. ADMIN, zgodnie z rzeczywistą konfiguracją), fikcyjne dane, powrót do sesji, osobne profile przeglądarki, PL/EN, widok mobilny, czytelność komunikatów, modali i powiadomień oraz próby zależne od urządzenia. Dobierz wiele zasobów (np. otwarta i zamknięta wyprawa), aby scenariusze nie kolidowały. Dołącz krótką ścieżkę oceny UX. Szczegóły techniczne zostają po stronie Codex.
8. **Aktualizacja dokumentów.** ACCEPTANCE.md: wyniki analizy statycznej, plan testów i symulacji (oznaczone „nie uruchomiono”) oraz luki z datą i oceną wymagań. STATUS.md: aktualny stan i punkt wznowienia. DECISIONS.md: tylko nowe istotne decyzje. README: tylko gdy zmieniły się rzeczywiste polecenia. Oznacz etap jako oczekujący na ręczny odbiór.
9. **Zakończenie.** Podaj: zmiany, co sprawdzono statycznie, co czeka na uruchomienie (plan testów i symulacji), sposób ręcznej weryfikacji, pozostałe ograniczenia i pytania do decyzji autora. Zatrzymaj się i poczekaj na uwagi lub potwierdzenie odbioru. Decyzja o przejściu do następnego etapu należy do autora.

## Po zgodzie autora (osobne polecenie)
Gdy autor przeczyta instrukcję i poprosi o uruchomienie, wykonaj plan: nowe osobne bazy (nigdy baza developerska ani baza odbioru autora), testy z kroku 3 i symulację z kroku 4, zapisz rzeczywiste wyniki, błędy i luki z datą w ACCEPTANCE.md, popraw instrukcję, jeśli symulacja wykaże rozbieżność. Zadbaj, by nie naruszyć danych ani kont autora.
