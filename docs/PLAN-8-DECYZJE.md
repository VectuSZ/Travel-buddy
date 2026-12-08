# Travel Buddy — decyzje D1–D15 do planu etapów 8A–8H

Kontekst: Travel Buddy to platforma do publikowania wypraw i szukania współtowarzyszy (Quarkus + PostgreSQL + Nuxt, PL/EN). Etapy 1–7B (MVP) są zrobione. Przygotowuję plan etapu 8 (8A–8H): wiarygodność konta, preferencje, rozmowy, potwierdzanie wspólnej podróży, bezpieczeństwo, opinie, porównania i koszty. Poniżej 15 decyzji do podjęcia. Przy każdej jest rekomendacja (R). Odpowiedź może wyglądać np. tak: „wszystko wg R, poza D4: B”.

Źródło: `docs/PLAN-8.md`, sekcja 3.

---

**D1. Weryfikacja telefonu w etapie 8?** (przed 8A2)
- A) Tak, jako osobny podetap 8A2. Lokalnie kody SMS trafiają do Mailpit, a prawdziwego dostawcę SMS wybieramy dopiero przy wdrożeniu (etap 9). Telefon jest opcjonalny i niczego nie blokuje.
- B) Nie, zostaje w backlogu.
- **R: A.**

**D2. Jak pokazywać wiarygodność na profilu?** (przed 8A1)
- A) Osobne oznaczenia: „Potwierdzony e-mail”, „Potwierdzony telefon”, „Na platformie od…”, „X wspólnych wyjazdów potwierdzonych obustronnie”. Bez wspólnego poziomu.
- B) Wspólny wskaźnik „poziom zaufania”.
- **R: A.** Wspólny wskaźnik byłby odbierany jako ocena bezpieczeństwa osoby, a plan projektu tego zabrania.

**D3. Weryfikacja dokumentu tożsamości?**
- A) Poza etapem 8. Plan opisuje tylko, co zapiszemy przy przyszłej integracji z zewnętrznym dostawcą: sam wynik weryfikacji, nigdy zdjęcie dokumentu.
- B) Wdrożyć już w etapie 8.
- **R: A.**

**D4. Płeć i wyprawy z ograniczeniem płci** (user story: „chcę zorganizować podróż z ograniczeniem płci, liczby osób i wieku”)? (przed 8B)
- A) Na razie bez płci. W 8B są tylko przedział wieku oraz minimalna i maksymalna liczba osób. Wyprawy z ograniczeniem płci wracają po becie.
- B) Opcjonalna, deklarowana płeć w profilu. Jest prywatna i służy tylko do sprawdzenia warunku wyprawy („wyłącznie kobiety” albo „wyłącznie mężczyźni”). Wymaga zmian w regulaminie i polityce prywatności.
- **R: A.**

**D5. Co zrobić ze stylem „comfort”?** W kodzie są 4 style: backpacking, comfort, trekking, city_break. Nowa lista 8 stylów (backpacking i niskobudżetowe, trekking i góry, przyroda i zwierzęta, road tripy, city breaki, podróże kulturowe, wypoczynek i plażowanie, sporty ekstremalne) nie ma odpowiednika „comfort”. (przed 8B)
- A) Zostaje widoczny w starych profilach i wyprawach, ale nie można go już wybrać.
- B) Zamienić go na „wypoczynek i plażowanie”.
- **R: A.**

**D6. Waluty?** (przed 8H1)
- A) Budżet, filtry i kosztorys zostają w PLN. Księga rozliczeń przyjmuje kilka walut (PLN, EUR, USD, GBP, CZK, HUF, CHF, NOK, SEK, DKK), a salda liczy osobno dla każdej waluty, bez przeliczania kursów.
- B) Wszystko w PLN.
- C) Wiele walut również w budżecie i filtrach.
- **R: A.**

**D7. Co znaczy „potwierdzone jako punkt bez powrotu”?** (przed 8D2)
- Proponowana interpretacja: organizator ogłasza „skład potwierdzony”, gdy wszyscy potwierdzili ustalenia i jest minimum osób. Wtedy nabór się zamyka, a rezygnacja wymaga podania powodu i stosuje opublikowane zasady rezygnacji. Aplikacja nie może zabronić rezygnacji.
- **R: tak.** Jeśli chodziło o coś innego, opisz.

**D8. Kto widzi prywatny sygnał „pojechałbym z tą osobą ponownie”?** (przed 8F)
- A) Tylko autor, we własnej historii. Moderator widzi go wyłącznie w zgłoszeniu dotyczącym tej pary. W becie korzystamy tylko z anonimowych zbiorczych danych. Nie wpływa na profil ani porównania.
- B) Osoba oceniana też go widzi.
- C) Inaczej (opisz).
- **R: A.**

**D9. Czy organizator może zmieniać opis bez głosowania?** (przed 8D1) Dziś przy zaakceptowanych uczestnikach każda zmiana wyprawy wymaga zgody wszystkich.
- A) Tak: tytuł, opis planu, „kogo szukam”, zdjęcia i język treści zmienia od razu, a uczestnicy dostają powiadomienie. Głosowania wymagają tylko istotne zmiany: termin, trasa, koszty, liczba osób, wiek, zasady.
- B) Nie, wszystko nadal przez głosowanie.
- **R: A.**

**D10. Wartości pól wyprawy, których nie było w ankiecie?** (przed 8B)
- Transport: samochód, pociąg, autobus, samolot, prom, rower.
- Nocleg: camping, hostel, pokój/apartament, hotel.
- Tryb planowania: planujemy razem, gotowy plan, mieszany.
- Elastyczność: sztywny plan, ramowy, spontaniczny.
- Dzielenie pokoju: tak, nie, do ustalenia.
- **R: jak wyżej.** Dopisz lub usuń wartości, jeśli chcesz.

**D11. Czy przechowywać dane kontaktu alarmowego?** (przed 8E)
- A) Nie. Checklista ma punkt „ustal kontakt alarmowy”, a podsumowanie wyjazdu użytkownik sam przekazuje bliskiej osobie.
- B) Tak, aplikacja zapisuje dane osoby trzeciej.
- **R: A.**

**D12. Księga rozliczeń w etapie 8?** (przed 8H2)
- A) Tak, jako 8H2: statusy „zapłaciłem” i „otrzymałem”, bez płatności i bez numerów kont.
- B) Przesunąć ją za betę.
- **R: A.**

**D13. Kiedy podnosić wersję regulaminu?** (przed 8C)
- A) Polityka prywatności zmienia się w każdym podetapie. Regulamin dostaje nową wersję w 8C (rozmowy i blokady) i w 8F (opinie). Po zmianie użytkownik musi ponownie zaakceptować regulamin przy logowaniu.
- B) Jedna zbiorcza zmiana regulaminu na końcu etapu 8.
- **R: A.** Przy okazji trzeba rozstrzygnąć zaległą sprawę z odbioru 7B: czy uzupełnić dokumenty o zdjęcia, powiadomienia, propozycje i dane zgłaszającego.

**D14. Jak długo działa dostęp do kontaktów po zakończeniu wyjazdu?** (przed 8D1)
- A) Jeszcze 14 dni, tyle co okno na opinie. Potem udostępnienia wygasają, rozmowa jest tylko do odczytu i po 90 dniach zostaje usunięta.
- B) Kończy się od razu.
- C) Bez końca, dopóki właściciel nie cofnie zgody.
- **R: A.**

**D15. Spotkanie zapoznawcze?** (przed 8B)
- A) Pole wyprawy: brak, zalecane albo wymagane. Przy „wymaganym” obie strony przy potwierdzaniu ustaleń zaznaczają „spotkaliśmy się”. To tylko deklaracja, aplikacja niczego nie weryfikuje.
- B) Tylko informacja, bez wpływu na potwierdzenie.
- **R: A.**

---

## Odpowiedzi autora

Otrzymane 7 grudnia 2026. Uwzględnione w `docs/PLAN-8.md` (wersja 1.1, §3).

- **D1:** A. Telefon opcjonalny, niczego nie blokuje; SMS lokalnie przez Mailpit, dostawca w etapie 9.
- **D2:** A. Osobne oznaczenia, bez wspólnego wskaźnika.
- **D3:** A. Poza etapem 8; zapisujemy tylko wynik weryfikacji, nigdy zdjęcia dokumentu.
- **D4:** A. Na razie bez płci; w 8B tylko przedział wieku i min/max liczba osób.
- **D5:** A. „comfort” widoczny w starych danych, niedostępny do wyboru.
- **D6:** A. Budżet, filtry i kosztorys w PLN; księga rozliczeń wielowalutowa, salda osobno dla każdej waluty.
- **D7:** R (tak), z doprecyzowaniem w uwagach.
- **D8:** A. Tylko autor; moderator wyłącznie w zgłoszeniu dotyczącym pary.
- **D9:** A. Opis, tytuł, „kogo szukam”, zdjęcia i język bez głosowania; istotne zmiany przez głosowanie.
- **D10:** jak w propozycji, z dopiskami w uwagach.
- **D11:** A. Nie przechowujemy danych kontaktu alarmowego.
- **D12:** A. Księga rozliczeń w 8H2, statusy „zapłaciłem” i „otrzymałem”, bez płatności i numerów kont.
- **D13:** A. Regulamin: nowa wersja w 8C i 8F; polityka prywatności w każdym podetapie. Zaległa sprawa z 7B: uzupełnić dokumenty o zdjęcia, powiadomienia, propozycje i dane zgłaszającego.
- **D14:** A. 14 dni po zakończeniu; potem udostępnienia wygasają, rozmowa tylko do odczytu, po 90 dniach usunięta.
- **D15:** A. Pole wyprawy: brak / zalecane / wymagane; tylko deklaracja.

### Uwagi do wybranych decyzji

- **D1:** zostawić furtkę, żeby po becie rozważyć wymóg telefonu dla organizatorów publikujących wyprawy (ochrona przed fałszywymi ogłoszeniami).
- **D3:** weryfikacja dokumentu ma w FigJam priorytet „bardzo wysoki”, w ankiecie 38%. Integracja niezależna od jednego dostawcy (dostawca wymienny, przechowywany tylko wynik i data).
- **D4:** user story o ograniczeniu płci wypada z etapu 8. Schemat ma pozwolić dodać warunek wyprawy bez przebudowy. Pytanie do bety: czy użytkownicy (szczególnie kobiety podróżujące solo) potrzebują grup jednopłciowych. W ankiecie pytały o to 2 osoby; badanie 7: postrzegane ryzyko zmniejsza chęć wyjazdu.
- **D7:** po „składzie potwierdzonym” nabór się zamyka, ale po rezygnacji organizator może otworzyć jedno miejsce jako „zastępstwo” (nowa wersja ustaleń z potwierdzeniem przez pozostałych). Spadek poniżej minimum uruchamia głosowanie grupy: szukamy zastępcy / jedziemy w mniejszym składzie z przeliczeniem kosztów / przesuwamy termin / anulujemy.
- **D9:** jeśli zmiana „kogo szukam” zmienia warunki składu (wiek, min/max), traktować ją jako istotną.
- **D10:** dopisać „kamper/van” do noclegu i transportu (road tripy: 38%). Dzielenie pokoju zostaje polem wyprawy. Palenie i alkohol nie są polami profilu.
- **D11:** w podsumowaniu wyjazdu opcja skopiowania lub wydruku, użytkownik sam przekazuje je bliskiej osobie (US 18).
- **D14:** na później: wzajemne „zostańmy w kontakcie” po wyjeździe. Nie w etapie 8.
- **D15:** przy „wymaganym” spotkaniu dopuścić deklarację „spotkaliśmy się (na żywo lub online)”. Na żywo rekomendowane (78%), ale nie zawsze możliwe.
- **Ogólne:** ankieta ma 40 odpowiedzi bez demografii; liczby kierunkowo, weryfikacja w becie.
