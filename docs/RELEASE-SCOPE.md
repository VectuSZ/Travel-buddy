# Zakres pierwszego wydania i kolejność usprawnień

Stan na 21 grudnia 2026. Podstawa: `FEATURES.md`, `PLAN.md`, `PLAN-8.md` 1.2, kod.

**Cel:** jak najszybciej wydać działającą, kompletną aplikację dla prawdziwych użytkowników, a resztę dostarczać falami jako widoczne usprawnienia.

> **Uwaga: to propozycja zmiany planu.** `PLAN.md` (etap 9) wymaga odbioru całego 8A–8H przed zaproszeniem bety. Ten dokument proponuje start po MVP+ (sekcja 1), a etap 8 falami po starcie. Wymaga to decyzji autora i zapisu w `DECISIONS.md`.

**Kryterium „niezbędne”:** bez tego użytkownik nie przejdzie głównej ścieżki (znajdź wyprawę → zgłoś się → zostań przyjęty → skontaktuj się → pojedź) albo start byłby niebezpieczny, nielegalny lub technicznie niemożliwy.

**Statusy:** ✅ gotowe i odebrane · 🟡 gotowe jako DRAFT, do odbioru · 📋 do zrobienia · ❗ brak w planie, luka znaleziona w kodzie.

---

## 1. Niezbędne do startu (MVP+)

### 1.1. Już gotowe — zostaje bez zmian

| Funkcja | Etap | Stan | Dlaczego niezbędne |
| --- | --- | --- | --- |
| Rejestracja i logowanie: e-mail + hasło, Google | 2 | ✅ | Bez konta nie ma udziału |
| Reset hasła, wylogowanie, sesje, CSRF, limity prób | 2 | ✅ | Odzyskanie dostępu, bezpieczeństwo |
| Profil podróżnika (pseudonim, wiek, języki, style, bio, zdjęcie) | 3, 4 | ✅ | Organizator ocenia kandydata |
| Prywatne kontakty (e-mail, Instagram, WhatsApp) | 3 | ✅ | Jedyny kanał kontaktu po akceptacji |
| Publiczny profil bez kontaktów | 3 | ✅ | Zaufanie, prywatność |
| Tworzenie, edycja, publikacja, cofnięcie i zamknięcie wyprawy | 4 | ✅ | Rdzeń produktu |
| Zdjęcia wyprawy (do 5) | 4 | ✅ | Atrakcyjność ogłoszeń |
| Limity publikacji (3 dziennie, 5 otwartych) | 4 | ✅ | Ochrona przed spamem |
| Lista, filtry (kraj, termin, budżet, styl), szczegóły, czytelne URL-e | 1, 4 | ✅ | Znalezienie wyprawy |
| SSR, meta tagi, sitemap, robots | 4, 7 | ✅ | Ruch z wyszukiwarek |
| Zgłoszenie z wiadomością, akceptacja i odrzucenie, wycofanie, rezygnacja | 5 | ✅ | Główna ścieżka |
| Kontakty po akceptacji, zgody grupowe, prywatna lista grupy | 5 | ✅ | Bez tego nie ma wspólnego wyjazdu |
| Publiczna lista uczestników | 5 | ✅ | Przejrzystość składu |
| Propozycje zmian z głosowaniem grupy | 5 | ✅ | Ochrona przyjętych przed zmianą warunków |
| Dzwonek powiadomień (dla propozycji) | 5 | ✅ | Głosowanie musi do kogoś dotrzeć |
| Zgłaszanie nadużyć (także bez konta), Turnstile | 6 | ✅ | Bezpieczeństwo, DSA |
| Panel moderacji: ukrywanie, blokada, audyt, e-maile | 6 | ✅ | Bez moderacji nie wolno startować |
| Usuwanie konta, retencja, minimalizacja danych | 7A | ✅ | RODO |
| Regulamin, polityka, cookies (PL/EN) | 7B | ✅ | Wymóg prawny |
| Interfejs PL/EN | 1–7 | ✅ | Założenie produktu |

### 1.2. Do dokończenia lub dodania przed startem

| Funkcja | Etap | Stan | Szacunek | Dlaczego niezbędne |
| --- | --- | --- | --- | --- |
| Nazwa produktu z konfiguracji | 8.0 | 🟡 | odbiór | Start wymaga ostatecznej nazwy, mechanizm już jest |
| Potwierdzenie e-maila jako warunek publikacji i zgłoszenia | 8A1 | 🟡 | odbiór + 2–4 h | Tania bariera przed fałszywymi kontami. Poprawić luki: baner z przyciskiem i licznikiem, odmiana nazwy w temacie e-maila, E2E |
| „Na platformie od” i etykieta potwierdzonego e-maila | 8A1 | 🟡 | w odbiorze 8A1 | Podstawowy sygnał zaufania, już zrobiony |
| **Powiadomienia o zgłoszeniach: nowe zgłoszenie (organizator), przyjęcie i odrzucenie (zgłaszający), rezygnacja uczestnika (organizator), w dzwonku i e-mailem** | — | ❗ | 6–10 h | Dziś organizator nie dowie się o zgłoszeniu, jeśli sam nie wejdzie do panelu, a zgłaszający o decyzji. Bez tego główna ścieżka się zatrzymuje. `NotificationService` już istnieje |
| Odwołanie od blokady konta | 8A3 | 📋 | 3–5 h | Zablokowany nie ma dziś żadnej ścieżki. Mechanizm odwołania od decyzji moderacji jest też oczekiwany przy DSA |
| Statyczna strona „Bezpieczeństwo” (112, MSZ, porady, jak zgłosić) | 8E (część treściowa) | 📋 | 2–4 h | Wspólne wyjazdy z obcymi bez żadnych porad to ryzyko wizerunkowe. Sama treść, bez checklisty i podsumowań |
| Dane administratora w dokumentach, przegląd prawny regulaminu i polityki | 7B / 9 | 📋 | autor | Dziś są miejsca do uzupełnienia |
| Wdrożenie: VPS, domena, SSL, produkcyjne Google, Turnstile, poczta, backup z próbą odtworzenia, monitoring, rollback | 9 | 📋 | 16–24 h | Bez tego nie ma aplikacji dla użytkowników |
| 10–20 prawdziwych ogłoszeń przed startem | PLAN §8 | 📋 | autor | Pusta platforma odstrasza |

**Razem praca programistyczna przed startem: ok. 30–45 h** plus odbiory i czas autora (dokumenty, ogłoszenia). Dla porównania pełne 8A–8H według planu to 274–402 h.

---

## 2. Po starcie — fale usprawnień

Kolejność wynika z wartości dla użytkownika i zależności technicznych. Fale 1–2 dają szybko widoczną różnicę. Opinie (fala 3) mają sens dopiero wtedy, gdy pierwsze wyprawy się odbędą, więc ich odłożenie nic nie kosztuje.

### Fala 1 — zaufanie i lepsze dopasowanie (szybkie, widoczne zmiany)

| Funkcja | Etap | Stan | Szacunek | Dlaczego może poczekać | Co zobaczą użytkownicy |
| --- | --- | --- | --- | --- | --- |
| Preferencje „Jak podróżuję” z widocznością per pole | 8B cz. 1 | 🟡 | odbiór | Profil działa bez nich. Kod gotowy, można włączyć zaraz po starcie | Bogatsze profile |
| Pola charakteru wyjazdu, skład grupy (min. osób, przedział wieku), nowe filtry | 8B cz. 2 | 📋 | ok. 15–25 h (cały 8B to 26–37 h, cz. 1 gotowa) | Obecne filtry wystarczą przy małej liczbie ogłoszeń | Lepsze wyszukiwanie, „wyprawa pod mój styl” |
| Potwierdzenie telefonu (etykieta) | 8A2 | 🟡 | odbiór + dostawca SMS | Opcjonalne, wymaga płatnego dostawcy SMS | Nowa etykieta zaufania |
| Rozmowy 1:1 w aplikacji | 8C | 📋 | 32–46 h (z blokadami) | Dziś jest wiadomość w zgłoszeniu i kontakty po akceptacji | Rozmowa przed decyzją, bez podawania numeru |
| Blokowanie użytkowników, zgłaszanie rozmów | 8C | 📋 | w ramach 8C | Ma sens dopiero razem z rozmowami. Do tego czasu jest moderacja | Kontrola nad tym, kto może pisać |
| „Zgłoś” z kontekstu (skład, grupa, panel zgłoszeń) | uwaga 1 | ⏸ | 4–6 h | Dziś zgłasza się z publicznego profilu | Łatwiejsze zgłaszanie |
| Ponowna akceptacja regulaminu | 8C §4.8 | 📋 | w ramach 8C | Potrzebna dopiero przy pierwszej zmianie regulaminu po starcie | — |

### Fala 2 — przygotowanie wspólnego wyjazdu

| Funkcja | Etap | Stan | Szacunek | Dlaczego może poczekać | Co zobaczą użytkownicy |
| --- | --- | --- | --- | --- | --- |
| „Umowa podróży”: wersje ustaleń i historia zmian | 8D1 | 📋 | 37–53 h (cały 8D1) | Propozycje z głosowaniem już chronią warunki | Jasne „na co się umówiliśmy” |
| Statusy „zainteresowany” i „potwierdzony”, termin organizatora | 8D1 | 📋 | w ramach 8D1 | Dziś przyjęcie oznacza udział | Mniej osób znikających w ostatniej chwili |
| Kontakty per kanał i odbiorca, z cofaniem | 8D1 | 📋 | w ramach 8D1 | Działa prostszy model zgód grupowych | Większa kontrola prywatności |
| Usunięcie uczestnika z powodem, zakończenie i odwołanie wyjazdu | 8D1 | 📋 | w ramach 8D1 | Organizator może zamknąć nabór, uczestnik zrezygnować | Pełny cykl życia wyjazdu |
| Prywatna checklista, podsumowanie dla bliskiej osoby, „Muszę wrócić” | 8E | 📋 | 14–20 h | Strona z poradami jest w MVP+ | Narzędzia bezpieczeństwa |
| Zamrożenie wyprawy po blokadzie organizatora | uwaga 10 | ⏸ | 4–6 h | Rzadki przypadek, dziś wyprawa znika | Uczestnicy nie zostają bez informacji |

### Fala 3 — reputacja i dobór towarzysza (po pierwszych odbytych wyjazdach)

| Funkcja | Etap | Stan | Szacunek | Dlaczego może poczekać | Co zobaczą użytkownicy |
| --- | --- | --- | --- | --- | --- |
| Deklaracje wspólnej podróży, opinie double-blind, odpowiedź na opinię | 8F | 📋 | 30–44 h | Bez odbytych wyjazdów nie ma czego oceniać | Opinie i licznik wspólnych wyjazdów na profilu |
| Porównanie ze mną, porównanie kandydatów | 8G | 📋 | 16–26 h | Organizator może przejrzeć profile ręcznie | Szybszy wybór współpodróżnika |
| Skład potwierdzony, zastępstwa, głosowanie przy spadku poniżej minimum | 8D2 | 📋 | 38–54 h (cały 8D2) | Potrzebne przy większej liczbie grup i rezygnacji | Ratowanie wyjazdu po rezygnacji |
| Lista oczekujących i rezerwowa, filtr „Zastępstwo” | 8D2 | 📋 | w ramach 8D2 | Pełna wyprawa po prostu nie przyjmuje zgłoszeń | Szansa na miejsce |
| Przekazanie roli organizatora (także automatyczne) | 8D2 | 📋 | w ramach 8D2 | Rzadkie. Plan wskazuje je jako pierwsze do przesunięcia | Wyjazd nie przepada po odejściu organizatora |
| Historia późnych rezygnacji | 8D2 | 📋 | w ramach 8D2 | Wymaga statusów z 8D1 | Organizator widzi wiarygodność kandydata |

### Fala 4 — koszty i rozszerzony profil

| Funkcja | Etap | Stan | Szacunek | Dlaczego może poczekać | Co zobaczą użytkownicy |
| --- | --- | --- | --- | --- | --- |
| Kosztorys (pozycje, warianty, kalkulator na osobę) | 8H1 | 📋 | 24–36 h | Jest przedział budżetu na osobę | Przejrzyste koszty |
| Prywatne przygotowania (nocleg, transport, plan, kolejność płatności) | 8H1 | 📋 | w ramach 8H1 | Grupa ustala to w kanałach zewnętrznych | Plan w jednym miejscu |
| Księga rozliczeń, lista opłat, przypomnienia, link do Splitwise | 8H2 | 📋 | 22–32 h | Splitwise i inne narzędzia już istnieją | Rozliczenia w aplikacji |
| Kraje odwiedzone, lista marzeń, dostępność, kompletność profilu | 8B cz. 3 | 📋 | 4–7 h | Dodatek do i tak bogatego profilu | Pełniejszy profil |

### Później (backlog)

| Funkcja | Źródło |
| --- | --- |
| Czat grupowy | Faza 2 (P1) |
| Zapisane filtry i powiadomienia o dopasowaniach | Faza 2 |
| Plan dnia, dołączanie na etapie podróży, głosowanie nad aktywnościami | Faza 2 |
| Limity dla nowych kont, wymóg telefonu dla organizatorów | K11, D1 |
| Płeć i grupy jednopłciowe | D4 |
| Quiz i „typ podróżnika” | K14 |
| Weryfikacja dokumentu u zewnętrznego dostawcy | D3 |
| „Zostańmy w kontakcie” po wyjeździe | D14 |
| Monetyzacja: afiliacja, wyróżnienia, reklamy, premium, konta organizatorów i biur | Faza 3 |
| Aplikacja natywna | Faza 3 |

---

## 3. Uwagi do decyzji

- **Kolejność techniczna z PLAN-8 zostaje.** 8B cz. 2 musi powstać przed 8D1, bo pola składu należą do umowy podróży. 8C przed 8D1, bo rozmowa jest częścią relacji zgłoszenia.
- **Lukę z powiadomieniami** (❗) warto zaplanować jako osobny mały podetap przed startem. Wpisy w dzwonku pasują do modelu `NotificationService` z 8.0. E-maile wymagają szablonów PL/EN i rezygnacji z nich w ustawieniach (ewentualnie rezygnację dodać w fali 1).
- **Szacunki** fal pochodzą z PLAN-8 (wersja 1.1 + dodatki z 1.2). Szacunki MVP+ dla powiadomień, strony bezpieczeństwa i „Zgłoś z kontekstu” to moje oceny.
- **Do walidacji w becie** (PLAN-8 §16): które fale użytkownicy chcą najbardziej. Kolejność fal 2–4 można zmienić po pierwszych rozmowach z użytkownikami.
