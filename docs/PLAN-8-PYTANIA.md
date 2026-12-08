# Travel Buddy — pytania przed szczegółowym planem etapów 8A–8H

Data: 7 grudnia 2026. Ten plik służy do zebrania odpowiedzi autora. Na ich podstawie powstanie `docs/PLAN-8.md`, czyli szczegółowy plan implementacji etapów 8A–8H.

## Kontekst dla osoby odpowiadającej

Travel Buddy to platforma do publikowania wypraw i szukania współtowarzyszy (Quarkus + PostgreSQL + Nuxt, PL/EN). Etapy 1–7B (MVP) są zaimplementowane lokalnie i przechodzą ręczne odbiory. Etap 8 rozszerza produkt o wiarygodność konta, preferencje, komunikację, potwierdzanie wspólnej podróży, bezpieczeństwo, opinie, porównania i koszty. Etap 9 to wdrożenie i zamknięta beta.

Obecny opis etapu 8 w `PLAN.md` powstał 25 XI 2026, **przed** poprawkami etapu 5 (2–3 XII). Od tego czasu aplikacja ma funkcje, które częściowo pokrywają się z etapem 8:

- **Propozycje zmian z jednomyślnym głosowaniem.** Gdy wyprawa ma zaakceptowanych uczestników, organizator nie może sam zmienić treści. Tworzy propozycję, a wszyscy uczestnicy muszą ją zaakceptować. Jest historia głosów. To w praktyce zalążek „wersji ustaleń” planowanych w 8D.
- **Dzwonek z powiadomieniami.** Pokazuje historię zdarzeń (nowa propozycja, wynik głosowania) i odświeża się co 30 s. Pokrywa część „liczników” planowanych w 8C.
- **Zgoda grupowa na kontakty.** Zgłaszający zaznacza w formularzu, czy jego kontakty zobaczą też inni uczestnicy, a nie tylko organizator. Pokrywa się ze „zgodą na kanał” z 8D.
- **Ponowne zgłoszenie po wycofaniu.** Po wycofaniu oczekującego zgłoszenia można wysłać kolejne. Odrzucenie i rezygnacja po akceptacji są ostateczne.
- **Kontakty.** Po akceptacji organizator i uczestnik widzą nawzajem swoje prywatne kontakty (e-mail, Instagram, WhatsApp). Dziś organizator nie może usunąć zaakceptowanego uczestnika, uczestnik może sam zrezygnować.

Plan zakłada osobne, dobrowolne preferencje, samodzielny wybór współpodróżnika przez użytkownika, brak automatycznej oceny bezpieczeństwa osoby, brak płatności i brak real-time.

## Jak odpowiadać

Przy każdym pytaniu jest **rekomendacja (R)**. Wystarczy np. „wszystko wg R, poza 7: B, 14: 5 dni”. Przy pytaniach otwartych (0, 6) najlepiej podać konkretne dane: listy wartości, wnioski z badań i ankiety, linki do FigJam. Można też dopisać uzasadnienie z badań, jeśli wpływa na decyzję.

---

## Ogólne

**0. Projekt w FigJam.** Czy FigJam zawiera ekrany lub przepływy dla etapu 8? Jeśli tak, podaj link (najlepiej do konkretnych ramek). Plan UI zostanie z nimi uzgodniony.

**1. Kolejność etapów.**
- A) Zostaje 8A → 8B → 8C → 8D → 8E → 8F → 8G → 8H.
- B) 8D (wersje ustaleń) przed 8C, bo bazuje na istniejących propozycjach.
- **R: A.**

**2. Istniejące propozycje i głosowania a „wersje ustaleń” z 8D.**
- A) Rozbudować istniejący mechanizm propozycji w wersje ustaleń: jedna ścieżka wprowadzania i zatwierdzania zmian.
- B) Zbudować osobny mechanizm wersji ustaleń, jak w obecnym planie, obok propozycji.
- **R: A.** Dwa równoległe systemy zatwierdzania zmian byłyby mylące dla użytkownika.

## 8A — Wiarygodność konta (potwierdzenie e-maila, data dołączenia)

**3. Co blokuje niepotwierdzony adres e-mail?**
- A) Publikację wyprawy i wysłanie zgłoszenia (obecny plan).
- B) Jak A oraz pisanie wiadomości w rozmowach (8C).
- C) Nic nie blokuje; konto po prostu nie ma oznaczenia „Potwierdzony adres e-mail”.
- **R: B.**

**4. Link weryfikacyjny.** Ważny 24 h; ponowne wysłanie maksymalnie 3 razy na godzinę; nowy link unieważnia poprzedni.
- **R: tak.** Jeśli inaczej, podaj czas ważności i limit.

**5. „Data dołączenia” na publicznym profilu.**
- A) Miesiąc i rok („Dołączył(a): grudzień 2026”).
- B) Pełna data.
- **R: A.**

## 8B — Rozbudowane profile, preferencje i filtry

**6. Listy wartości preferencji.** Plan przewiduje dla profilu: tempo podróży, standard noclegu, poziom wydatków, doświadczenie podróżnicze, zainteresowania i aktywności, planowanie vs spontaniczność, proporcję czasu razem/osobno, stosunek do palenia, alkoholu i dzielenia pokoju. Dla wyprawy: tempo, transport, nocleg, oczekiwania, elastyczność, czas wspólny/indywidualny.
- Czy badania lub ankieta wskazują konkretne pola i wartości (np. tempo: spokojne / umiarkowane / intensywne)? Jeśli tak, podaj je. Podaj też pola do usunięcia lub dodania.
- Jeśli nie, plan zaproponuje po 3–5 wartości na pole do zatwierdzenia.

**7. Widoczność preferencji na profilu.**
- A) Wszystko, co użytkownik wypełni, jest publiczne.
- B) Przy każdym polu użytkownik wybiera: publiczne albo tylko do porównań.
- C) Palenie, alkohol i dzielenie pokoju widzą tylko zalogowani i porównanie; reszta publiczna.
- **R: B.**

**8. Nowe filtry na liście wypraw.**
- A) Tempo, transport, nocleg, czas razem/osobno (obecny plan).
- B) Inny zestaw (wskaż).
- **R: A.**

## 8C — Komunikacja i blokowanie

**9. Zakres rozmów.**
- A) Tylko rozmowa 1:1 organizator–zgłaszający, powiązana ze zgłoszeniem (od wysłania zgłoszenia, także przed decyzją).
- B) 1:1 oraz czat grupowy zaakceptowanych uczestników.
- **R: A.** Czat grupowy zostaje w backlogu Fazy 2.

**10. Odświeżanie rozmów.** Zapytania REST co ok. 15 s przy otwartej rozmowie, licznik nieprzeczytanych w dzwonku, bez WebSocketów i real-time.
- **R: tak.**

**11. Retencja wiadomości.** Treść rozmowy usuwana 90 dni po zakończeniu relacji (odrzucenie, rezygnacja, zakończenie wyjazdu). Wyjątkiem są fragmenty zgłoszone do moderacji, przechowywane w sprawie do 12 miesięcy.
- **R: tak.** Jeśli inaczej, podaj okres.

**12. Czy zablokowana osoba wie o blokadzie?**
- A) Nie. Widzi neutralny komunikat „Rozmowa jest niedostępna”.
- B) Tak, komunikat wprost mówi o blokadzie.
- **R: A.**

**13. Udostępnianie kontaktów po wprowadzeniu komunikatora.**
- A) Do czasu 8D zostaje jak dziś: po akceptacji, plus zgoda grupowa.
- B) Od 8C kontakty ujawniane tylko z inicjatywy właściciela (ręczne „Udostępnij”).
- **R: A.** Właściwa zmiana zasad następuje w 8D.

## 8D — Potwierdzenie wspólnej podróży

**14. Czy rezerwacja miejsca wygasa bez potwierdzenia ustaleń?** Po akceptacji uczestnik ma miejsce, ale musi jeszcze potwierdzić aktualną wersję ustaleń.
- A) Nie wygasa.
- B) Wygasa po X dniach (podaj X), z przypomnieniem w dzwonku przed wygaśnięciem.
- **R: B, 7 dni.**

**15. Czy organizator może usunąć zaakceptowanego uczestnika?** Dziś nie może.
- A) Tak, z obowiązkowym powodem widocznym dla uczestnika; miejsce się zwalnia.
- B) Nie; tylko uczestnik może zrezygnować.
- **R: A.**

**16. Moment ujawnienia kontaktu.** Kontakt widać dopiero po wzajemnym potwierdzeniu tej samej wersji ustaleń **oraz** po zgodzie właściciela na konkretny kanał (np. tylko WhatsApp). Obecna zgoda grupowa przechodzi w zgody per kanał. Cofnięcie zgody odbiera dostęp w aplikacji (z informacją, że odbiorca mógł już zapisać dane).
- **R: tak.**

**17. Co jest „istotną zmianą” wymagającą ponownego potwierdzenia przez uczestników?**
- Propozycja: termin, kierunek/trasa, koszty/budżet, limit osób. Opis i zdjęcia nie wymagają ponownego potwierdzenia, ale uczestnicy dostają powiadomienie.
- **R: tak.** Jeśli inaczej, wskaż pola.

## 8E — Centrum bezpieczeństwa

**18. Źródła pomocy.** Statyczna lista PL/EN: numer 112, serwis MSZ „Polak za granicą” i rejestracja w Odyseuszu, ogólne wskazówki (spotkanie w miejscu publicznym, rozmowa wideo przed wyjazdem, samodzielny powrót, nocleg). Treść utrzymuje autor.
- **R: tak.** Dopisz, jeśli badania wskazują inne potrzebne źródła lub tematy.

**19. Checklista przygotowań (prywatna, widoczna tylko dla właściciela).**
- A) Stała lista punktów.
- B) Stała lista oraz do 10 własnych punktów użytkownika.
- **R: B.** Podaj punkty stałej listy, jeśli wynikają z badań.

## 8F — Opinie i reputacja

**20. Forma opinii po wspólnym wyjeździe.**
- A) Tylko tekst.
- B) Tekst oraz gotowe tagi (np. „punktualność”, „dotrzymywanie ustaleń”, „dobra komunikacja”), bez gwiazdek i średniej.
- C) Skala 1–5 i tekst.
- **R: B.** Jeśli B, podaj tagi, jeśli badania je sugerują.

**21. Zasady ujawniania.** Opinię można wystawić tylko po obustronnym potwierdzeniu, że para faktycznie podróżowała razem. Okno 14 dni. Model double-blind: obie opinie stają się widoczne jednocześnie po wystawieniu drugiej, a pojedyncza po upływie okna.
- **R: tak.**

## 8G — Dopasowanie i porównywanie

**22. Forma porównania.** Bez procentu ani wyniku dopasowania. Tabela pokazuje przy każdej preferencji: zgodność, różnicę albo brak danych, wraz z wartościami obu stron. Użytkownik sam decyduje.
- **R: tak.**

## 8H — Planowanie podróży i koszty

**23. Dzielnik kosztów wspólnych.**
- A) Liczba planowanych osób podana jawnie przez organizatora (obecny plan); zmiana składu nie zmienia zaakceptowanej ceny bez nowej wersji ustaleń.
- B) Aktualna liczba potwierdzonych uczestników.
- **R: A.**

**24. Kto widzi kosztorys.**
- A) Suma i pozycje są publiczne na stronie wyprawy; prywatne szczegóły przygotowań (nocleg, transport, plan) tylko dla grupy.
- B) Cały kosztorys tylko dla organizatora i uczestników.
- **R: A.**

## Forma planu

**25.** Plan powstanie w osobnym pliku `docs/PLAN-8.md`. Dla każdego podetapu zostaną rozpisane:
- cel i historyjki użytkownika,
- szkic migracji i zmiany istniejącego kodu,
- endpointy z uprawnieniami i DTO,
- ekrany PL/EN i powiadomienia w dzwonku,
- usuwanie konta i retencja,
- zmiany w regulaminie i polityce prywatności,
- testy automatyczne, scenariusze ręcznego odbioru, ryzyka i szacunek czasu.

`PLAN.md` dostanie odnośnik.
- **R: tak.**

---

## Odpowiedzi autora

Otrzymane 7 grudnia 2026. Plan na ich podstawie: [PLAN-8.md](PLAN-8.md), decyzje otwarte w jego §3.

- **0:** FigJam https://www.figma.com/board/eOh1XRdny9aYWF3tOEp6Dw/projekt-JAZDA — analiza konkurencji, tabela rozwiązań zaufania z priorytetami, 8 badań z wnioskami, VPC, 19 user stories z punktacją, MVP i dwie ścieżki użytkownika (organizator, zainteresowany podróżnik). Bez potwierdzonych ekranów UI etapu 8; lo-fi i ekrany do potwierdzenia przez autora.
- **1–5:** R (A, A, B, tak, A).
- **6:** listy wartości poniżej.
- **7:** B.
- **8:** A oraz opcjonalny filtr liczby osób (ankieta: 3–4 osoby preferuje 40%).
- **9:** A. Czat grupowy jako pierwszy punkt backlogu Fazy 2 (ścieżki w FigJam kończą się czatem grupowym; ankieta: ważny dla 35%).
- **10–13:** R.
- **14:** B, 7 dni, z przypomnieniem w dzwonku przed wygaśnięciem.
- **15:** A. Obowiązkowy powód widoczny dla uczestnika, wybierany z listy (np. brak kontaktu, naruszenie zasad, niewywiązanie się z ustaleń), plus pole opisowe. Nie wpływa automatycznie na reputację uczestnika.
- **16:** R. Dodatkowo właściciel może z własnej inicjatywy udostępnić kanał wcześniej, np. żeby umówić spotkanie zapoznawcze.
- **17:** R oraz zasady rezygnacji i warunki składu grupy (min/max osób, ograniczenia płci i wieku, jeśli zostaną wprowadzone).
- **18:** R oraz dopiski poniżej.
- **19:** B.
- **20:** B, tagi poniżej.
- **21:** R. Dodatkowo prywatny sygnał „pojechałbym z tą osobą ponownie” (niewidoczny publicznie).
- **22:** R. Możliwość porównania kilku kandydatów obok siebie (badanie 5).
- **23:** R (A). Zmiana składu przy zaakceptowanej cenie wymaga nowej wersji ustaleń.
- **24–25:** R; do 25 uwagi dodatkowe poniżej.

### Pytanie 6 — listy wartości (ankieta 40 odp. i badania z FigJam)

Do profilu i wyprawy:
- Styl podróży: backpacking i niskobudżetowe, trekking i góry, przyroda i zwierzęta, road tripy, city breaki, podróże kulturowe i lokalne społeczności, wypoczynek i plażowanie, sporty i aktywności ekstremalne.
- Motywacje i zainteresowania: odkrywanie nowych miejsc, przygoda i spontaniczność, kontakt z naturą, odpoczynek, poznawanie ludzi, lokalna kultura, rozwój osobisty, niskie koszty, niezależność.
- Tempo: spokojne / umiarkowane / intensywne (badanie 4: ważne dla 76,9%).
- Poziom aktywności fizycznej: niski / średni / wysoki (ankieta: 35%).
- Doświadczenie: początkujący / średnio zaawansowany / doświadczony.
- Sposób organizacji: samodzielnie od początku do końca / wspólnie z innymi / łączę własne planowanie z gotowymi rozwiązaniami / zwykle ktoś inny organizuje.
- Rola w grupie: aktywnie współdecyduję / wolę jednego koordynatora / chcę wpływu na wybrane elementy / wolę przypisane zadania / dołączam do gotowego wyjazdu.
- Czas razem a osobno: skala 1–5 (ankieta: 50% wybrało 3).
- Preferowana wielkość grupy: 2 / 3–4 / 5–6 / 7–10 / zależy od wyjazdu.
- Jak chcę poznać grupę przed wyjazdem: spotkanie na żywo / rozmowa tekstowa / wideo / wspólne planowanie (ankieta: na żywo 78%, wideo 5%).
- Poziom wydatków i standard noclegu: zgodnie z planem (budżet ważny dla 45%, bez rozbicia standardu).

Do usunięcia lub przeniesienia: palenie i alkohol (brak oparcia w danych; odłożyć lub przenieść do opcjonalnych „zasad wyprawy”); dzielenie pokoju (jedna wskazówka; raczej pole wyprawy niż profilu).

### Pytanie 18 — dopiski

- Ubezpieczenie podróżne (najlepiej z rezygnacją) i plan awaryjnego powrotu.
- Kontakt alarmowy i udostępnienie planu bliskiej osobie (user story 18, ankieta 22%).
- Jak zgłosić nieodpowiednie zachowanie.
- Numery „Polak za granicą” obok neutralnych odnośników dla innych krajów (promocja także poza Polską).

### Pytanie 20 — tagi

Punktualność i odpowiedzialność (32%); dobra komunikacja (32%); dotrzymywanie ustaleń i zaangażowanie (brak zaangażowania problemem dla 55%); uczciwość w rozliczeniach (28%); elastyczność i spontaniczność (45%); otwartość na nowe doświadczenia (38%); dopasowanie stylu i oczekiwań (80% i 57%); szacunek dla granic drugiej osoby. Pokrywają cztery cechy z badania 1: inteligencję emocjonalną, doświadczenie, dopasowanie i sumienność.

### Dodatkowe uwagi do planu

1. 8A: weryfikacja telefonu i miejsce na opcjonalną weryfikację dokumentu u zewnętrznego dostawcy, ze wskaźnikiem poziomu zaufania na profilu; przechowywać tylko wynik, nie zdjęcia dokumentu; RODO (ankieta: weryfikacja tożsamości 38%).
2. Skład grupy (min/max osób, ewentualne ograniczenia płci lub wieku) jako pola wyprawy (US 8 i 16). Płeć w profilu jest wrażliwa — do decyzji autora. Preferencje szukającego („wolę grupy damskie”) jako filtr, nie publiczna cecha.
3. 8D: zasady rezygnacji w ogłoszeniu, status „potwierdzone” jako punkt bez powrotu, minimum osób z głosowaniem przy spadku poniżej, lista oczekujących i zastępstwo, przekazanie roli organizatora.
4. Spotkanie zapoznawcze: opcja organizatora „zalecane / wymagane” (na żywo 78%; wideo w FigJam „wysoki”, w ankiecie 5%).
5. 8H: koszty indywidualne i wspólne oraz księga rozliczeń ze statusami deklaratywnymi („zapłaciłem”, „otrzymałem”), bez płatności i numerów kont; rozstrzygnąć waluty.
6. 8F: prywatny sygnał „pojechałbym ponownie”; oddzielić „niezgodność charakterów” od „naruszenia zasad”.
7. „Travel Buddy” to nazwa robocza — trzymać w i18n i konfiguracji.
8. W etapie 8 nic płatnego; bezpieczeństwo i weryfikacja bezpłatne.
9. Ankieta ma 40 odpowiedzi bez demografii — liczby traktować kierunkowo i potwierdzić w becie.
