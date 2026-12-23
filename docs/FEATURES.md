# Funkcje produktu — stan i plan

Stan na 23 grudnia 2026. Zakres i kolejność prac do bety: `PLAN-BETA.md`. Źródła: kod (`backend/`, `frontend/`, migracje V1–V27), `PLAN.md`, `PLAN-8.md` (wersja 1.2, decyzje D1–D15 i K1–K16), `DECISIONS.md`, `STATUS.md`.

Dokument zbiera funkcje z perspektywy użytkownika. Szczegóły reguł, API i modelu danych są w planach i decyzjach.

**Oznaczenia statusu:**

- ✅ — zaimplementowane i odebrane przez autora (etapy 1–7B, MVP),
- 🟡 — zaimplementowane i zweryfikowane technicznie, ręczny odbiór odłożony do wspólnego odbioru przed B7 (B0 z 8.0, 8A1 i 8B cz. 1, B1 oraz B2); 8A2 jest dodatkowo ukryte flagą,
- 📋 — zaplanowane, jeszcze niezaimplementowane (8A3, 8B cz. 2–3, 8C–8H, 9),
- 💡 — backlog po etapie 8 (bez terminu),
- ⏸ — decyzja podjęta, wdrożenie odłożone jako osobne zadanie.

**Role:** gość (bez konta), użytkownik (zalogowany), zgłaszający (wysłał zgłoszenie do wyprawy), uczestnik (zgłoszenie zaakceptowane), organizator (właściciel konkretnej wyprawy, nie rola globalna), administrator (ADMIN, moderator).

---

## 1. Konto, logowanie i bezpieczeństwo konta

### ✅ Zaimplementowane (etap 2, 7A)

- Jako gość mogę założyć konto e-mailem i hasłem (min. 12 znaków, Argon2id), akceptując regulamin (`local-draft-2`) i z linkiem do polityki prywatności.
- Jako gość mogę zarejestrować się i zalogować przez Google (OIDC, wybór konta, osobny ekran zgody na regulamin przy pierwszym logowaniu).
- Jako użytkownik mogę się zalogować i wylogować. Sesja jest przechowywana w PostgreSQL i przeżywa restart aplikacji.
- Jako gość mogę odzyskać hasło linkiem z e-maila (Mailpit lokalnie). Odpowiedź jest neutralna i nie ujawnia, czy konto istnieje. Reset unieważnia wszystkie sesje.
- Jako użytkownik konta lokalnego mogę jawnie powiązać konto Google po podaniu aktualnego hasła, z ustawień konta albo po konflikcie adresu przy logowaniu Google. Konta nigdy nie łączą się automatycznie po zgodnym e-mailu.
- Jako użytkownik jestem chroniony przez CSRF, kontrolę Origin i limity prób: logowania, rejestracji, resetu hasła, ponownego uwierzytelnienia.
- Jako użytkownik mogę usunąć konto po ponownym uwierzytelnieniu (hasło albo świeże logowanie Google). Konto od razu przechodzi w DELETION_PENDING, sesje znikają, a fizyczne kasowanie wykonuje zadanie ponawiane w tle. Na koniec widzę stronę `/account-deleted`.
- Jako ostatni administrator nie mogę usunąć swojego konta (`409 LAST_ADMIN`).

### 🟡 Zaimplementowane w B2, ręczny odbiór odłożony

- Jako użytkownik z hasłem lokalnym zmieniam hasło w ustawieniach konta po podaniu aktualnego. Inne urządzenia są wylogowane, a ja dostaję e-mail z informacją. Konto wyłącznie Google nie ma tej sekcji.

### 🟡 DRAFT (8A1, 8A2)

- Jako użytkownik konta lokalnego potwierdzam adres e-mail linkiem z wiadomości (ważny 24 h, ponowne wysłanie maks. 3 razy na godzinę, nowy link unieważnia poprzedni). Strona `/verify-email`.
- Jako użytkownik bez potwierdzonego e-maila nie mogę opublikować wyprawy ani wysłać nowego zgłoszenia (`403 EMAIL_NOT_VERIFIED`). Wymóg jest wyłączony w profilu dev, włączony w produkcji i w testach.
- Jako użytkownik Google mam adres potwierdzony automatycznie, gdy Google potwierdza ten sam adres.
- Po odmowie widzę baner z przyciskiem wysyłki linku i licznikiem limitu (pozostałe wysyłki, a po trzeciej odliczanie do następnej). Ten sam przycisk i licznik są na koncie. Po potwierdzeniu w innej karcie baner informuje, że mogę ponowić próbę.
- **Ukryte na start (flaga wyłączona domyślnie, backlog po becie):** jako użytkownik mogę opcjonalnie potwierdzić numer telefonu kodem SMS (6 cyfr, 10 min, 5 prób, limity wysyłek). Lokalnie SMS trafia do Mailpit. Numer przechowujemy tylko jako HMAC i dwie ostatnie cyfry, jeden numer na jedno konto. Mogę usunąć weryfikację telefonu. Telefon niczego nie blokuje (D1).

### 📋 Zaplanowane

- **8A3** — jako zablokowany użytkownik mogę się odwołać od blokady przez formularz zgłoszeń bez logowania (kategoria `ACCOUNT_APPEAL`, limit 1 na dobę, neutralna odpowiedź). Link do formularza jest w e-mailu o blokadzie.
- **8C** — jako użytkownik ze starszą wersją regulaminu muszę zaakceptować nową wersję (`local-draft-3`) po zalogowaniu, inaczej zapisy zwracają `403 TERMS_UPDATE_REQUIRED`. W 8F nowa wersja `local-draft-4`.
- **9** — produkcyjny Google OIDC, Turnstile i dostawca poczty i SMS.

### 💡 Backlog

- Limity dla nowych kont (K11, wartości do ustalenia).
- Wymóg potwierdzonego telefonu dla organizatorów, jeśli beta to uzasadni (D1).
- Logowanie przez Facebook, Instagram i inne serwisy.
- Weryfikacja dokumentu tożsamości u zewnętrznego dostawcy (kontrakt opisany w PLAN-8 §5.3, D3).

---

## 2. Profil podróżnika i kontakty

### ✅ Zaimplementowane (etapy 3, 4)

- Jako użytkownik uzupełniam profil po rejestracji: pseudonim, deklarowany wiek 18–120 (z datą aktualizacji), języki (słownik 22, maks. 10), style podróży, bio do 1000 znaków.
- Jako użytkownik dodaję jedno opcjonalne zdjęcie profilowe (przeskalowany JPEG bez metadanych).
- Jako użytkownik podaję prywatne kontakty: e-mail kontaktowy (inny niż e-mail logowania), Instagram, WhatsApp. Kontakty nigdy nie trafiają do publicznego API, HTML ani SSR.
- Jako użytkownik zapisuję profil i kontakty jednym formularzem. Konflikt wersji (`409`) nie nadpisuje moich zmian.
- Jako dowolna osoba oglądam publiczny profil (`/profiles/{id}`, `noindex`): pseudonim, wiek, języki, style, bio, zdjęcie. Bez kontaktów i e-maila.
- Profil administratora ma etykietę „Moderator serwisu” i nie można go zgłosić.

### 🟡 DRAFT (8A1, 8A2, 8B cz. 1)

- Jako przeglądający widzę na profilu „Na platformie od: miesiąc rok” oraz etykietę „Potwierdzony adres e-mail”, z wyjaśnieniem, że nie oznacza weryfikacji tożsamości. Etykieta „Potwierdzony telefon” jest ukryta razem z 8A2.
- Jako użytkownik wypełniam sekcję „Jak podróżuję” (11 opcjonalnych pól): motywacje, tempo, poziom aktywności, doświadczenie, sposób organizacji, rola w grupie, czas razem i osobno (1–5), wielkość grupy, forma poznania przed wyjazdem, poziom wydatków, standard noclegu.
- Wypełnione pola „Jak podróżuję” są publiczne i edytor mówi o tym przed zapisem. Wyczyszczone pole znika z profilu.
- Odpowiedzi zapisane wcześniej jako „tylko do porównań” pozostają niepubliczne, dopóki ich publikacji nie potwierdzę w edytorze.
- Ukryte flagą do etapu P7: wybór „publiczne” albo „tylko do porównań” przy każdym polu.
- Nowy słownik 8 stylów podróży. Styl `comfort` jest archiwalny: zostaje w starych rekordach, ale nie można go wybrać na nowo (D5).

### 📋 Zaplanowane

- **8B cz. 3** (po 8F) — kraje odwiedzone i lista marzeń, zawód, wykształcenie, region zamieszkania, muzyka, odpowiedzi na pytania pomocnicze do „O mnie”, dostępność w kalendarzu (do 5 przedziałów, domyślnie tylko do porównań), wskaźnik kompletności profilu widoczny tylko dla właściciela. Bez linków społecznościowych na publicznym profilu (K8) i bez obowiązkowych zdjęć (K3).
- **8F** — na profilu: liczba obustronnie potwierdzonych wspólnych wyjazdów (odznaka) i opublikowane opinie.
- **8G** — organizator widzi preferencje „tylko do porównań” kandydatów na swoją wyprawę.

### 💡 Backlog

- Quiz z szybkimi pytaniami i „typem podróżnika” wybieranym przez użytkownika (K14).
- Płeć w profilu i warunek płci w wyprawie (D4).

---

## 3. Wyprawy — organizator

### ✅ Zaimplementowane (etapy 4, 5)

- Jako organizator tworzę szkic wyprawy. Szkic zapisuje się, gdy podam choć jedno pole albo zdjęcie.
- Jako organizator wypełniam: tytuł, język treści, plan (tekst), kogo szukam, lokalizacje (kraje ISO i ręcznie wpisane miasta, uporządkowane), daty dokładne albo elastyczne (okno i liczba dni), liczbę osób (z organizatorem), budżet na osobę w PLN (min–maks), style.
- Jako organizator dodaję do 5 zdjęć wyprawy i ustalam kolejność. Pierwsze trafia na kartę.
- Jako organizator publikuję wyprawę (DRAFT → OPEN). Publikacja wymaga kompletnego ogłoszenia, kompletnego profilu i co najmniej jednego kontaktu. Limit: 3 publikacje dziennie i maks. 5 otwartych wypraw.
- Jako organizator edytuję wyprawę z kontrolą wersji (`409` przy konflikcie).
- Jako organizator cofam publikację (OPEN → DRAFT), dopóki nikt się nie zgłosił.
- Jako organizator zamykam nabór (OPEN → CLOSED). Oczekujące zgłoszenia są odrzucane, przyjęci zostają, a strona pozostaje publiczna z oznaczeniem „Zamknięta”.
- Jako organizator widzę „Moje wyprawy”: szkice, otwarte, zamknięte i ukryte, oraz wyprawy, w których jestem uczestnikiem, z oznaczeniem roli.
- Jako organizator zmniejszam limit miejsc od razu (do liczby zajętych). Gdy nikt nie jest przyjęty, zmieniam wszystko sam.
- Jako organizator wyprawy z przyjętymi uczestnikami zmieniam treść (tytuł, plan, daty, budżet, trasa, zdjęcia, zwiększenie limitu itd.) przez **propozycję zmian**. Grupa musi ją jednomyślnie zatwierdzić, a do tego czasu obowiązują dotychczasowe warunki. Jest jedna aktywna propozycja, nowa rewizja resetuje głosy, a ja widzę decyzje uczestników i mogę anulować propozycję.

### 🟡 Zaimplementowane w B2, ręczny odbiór odłożony

- Jako organizator usuwam szkic albo wyprawę (otwartą lub zamkniętą), która nie ma przyjętych uczestników. Oczekujący zgłaszający dostają e-mail. Usunięcie nie zwalnia dziennego limitu publikacji.
- Jako organizator wyprawy z przyjętymi uczestnikami widzę, dlaczego nie mogę jej usunąć.

### 📋 Zaplanowane

- **8B cz. 2** — pola charakteru wyjazdu: tempo, poziom aktywności, transport, nocleg, tryb planowania, elastyczność, tryb wyjazdu (Razem / Mieszany / Luźny) i „można się odłączyć”, dzielenie pokoju, spotkanie zapoznawcze (brak / zalecane / wymagane) i jego forma, sposób rozliczania. Do tego sekcja „Skład grupy”: minimalna liczba osób i przedział wieku (`TripEligibility`).
- **8D1** — zmiany opisowe (tytuł, opis, „kogo szukam”, zdjęcia, język) bez głosowania, z powiadomieniem grupy (D9). Pola istotne idą przez głosowanie i tworzą nową wersję „Umowy podróży”.
- **8D1** — ustalam jeden termin potwierdzenia dla wyprawy (K10). Po terminie niepotwierdzeni tracą miejsce, a ja dostaję zbiorcze powiadomienie.
- **8D1** — usuwam uczestnika z powodem z listy (w tym `non_payment`).
- **8D1** — oznaczam wyjazd jako zakończony albo odwołany (wynik PLANNED / COMPLETED / CANCELLED, niezależny od naboru).
- **8D2** — podaję zasady wyprawy i zasady rezygnacji.
- **8D2** — ogłaszam skład potwierdzony, otwieram zastępstwo i proponuję zastępcę grupie do głosowania.
- **8D2** — prowadzę listę rezerwową (z kolejnością) zamiast odrzucania.
- **8D2** — przekazuję rolę organizatora potwierdzonemu uczestnikowi. Gdy rezygnuję bez następcy, system automatycznie oferuje rolę kolejnym uczestnikom (K16).
- **8D2** — otwieram zwolnione miejsce jednym kliknięciem z powiadomienia.
- **8H1** — publikuję orientacyjny kosztorys: pozycje wspólne, na osobę i warianty ceny, dzielnik, zgodność z budżetem.
- **8H1** — prowadzę prywatne przygotowania: nocleg, transport, plan, kolejność płatności.

### 💡 Backlog

- Plan dnia (osobne dni i punkty).
- Dołączanie na wybranym etapie podróży.
- Narzędzia dla organizatorów (statystyki, szablony, wyróżnione ogłoszenia), konta biur podróży.

---

## 4. Przeglądanie i wyszukiwanie wypraw

### ✅ Zaimplementowane (etapy 1, 4, 7)

- Jako dowolna osoba przeglądam publiczną listę otwartych wypraw (SSR), z paginacją (domyślnie 20, maks. 50), od najnowszych.
- Jako dowolna osoba filtruję po kraju (kilka krajów naraz), terminie (nachodzenie przedziałów, dla dat elastycznych orientacyjne), budżecie (przecięcie przedziałów) i stylu. Filtry są w URL.
- Jako dowolna osoba oglądam szczegóły wyprawy pod czytelnym adresem `/pl/wyprawy/{uuid}/{slug}` lub `/en/trips/...`: trasę, daty, budżet, zdjęcia, organizatora, liczbę wolnych miejsc, status. Zmiana tytułu przekierowuje stary slug.
- Jako dowolna osoba widzę publiczną listę uczestników wyprawy (profile, organizator pierwszy, `noindex`).
- Szkice, wyprawy ukryte i wyprawy nieaktywnych organizatorów zwracają publicznie 404.
- SEO: meta tagi, canonical, Open Graph, sitemap (tylko publiczne adresy), robots.txt, `noindex,follow` dla kombinacji filtrów, `hreflang` dla zlokalizowanych list i stron informacyjnych.

### 📋 Zaplanowane

- **8B cz. 2** — nowe filtry w „Więcej filtrów”: tempo, transport, nocleg, czas razem (tryb wyjazdu), wielkość grupy, region organizatora. Szczegóły wyprawy dostaną bloki „Charakter wyjazdu” i „Kogo szukamy” z wymaganiami wieku.
- **8D2** — filtr i oznaczenie „Szukamy zastępstwa”.
- **8G** — „Porównaj ze mną” na stronie wyprawy: moje preferencje kontra wyprawa, organizator i publiczne preferencje uczestników (zgodność / niewielka różnica / różnica / brak danych, bez procentów i rankingu).
- **8H1** — publiczny kosztorys w szczegółach wyprawy.

### 💡 Backlog

- Zapisane filtry i powiadomienia o nowych dopasowaniach.
- Personalizowane rekomendacje (do walidacji).

---

## 5. Zgłoszenia do wypraw — zgłaszający i uczestnik

### ✅ Zaimplementowane (etap 5)

- Jako użytkownik z kompletnym profilem i kontaktem wysyłam zgłoszenie „Chcę dołączyć” z wiadomością do organizatora (1–2000 znaków). Limit: 20 dziennie. Nie mogę zgłosić się do własnej wyprawy ani do pełnej.
- Jako zgłaszający przed wysłaniem widzę jasną informację, że udział jest publiczny i kiedy ujawniane są kontakty. Mogę też wyrazić zgodę na zasady grupowe (wymiana kontaktów z innymi uczestnikami).
- Jako zgłaszający widzę „Moje zgłoszenia” ze statusami: oczekuje, przyjęte, odrzucone, wycofane, zakończone przez moderację.
- Jako zgłaszający wycofuję oczekujące zgłoszenie i mogę potem złożyć nowe z nową wiadomością. Odrzucenie i rezygnacja po przyjęciu są ostateczne.
- Jako uczestnik rezygnuję z udziału. Tracę wtedy od razu dostęp do kontaktów, a miejsce się zwalnia.
- Jako uczestnik widzę wyprawę w „Moich wyprawach” z rolą „Uczestnik”.
- Jako uczestnik widzę prywatną listę grupy (`/group/{id}`) z kontaktami organizatora. Kontakty innych uczestników widzę, jeśli obie strony zgodziły się na zasady grupowe. Zgodę mogę wyrazić później w widoku wyprawy.
- Jako uczestnik głosuję nad propozycją zmian (zatwierdź / odrzuć) i widzę jej podgląd, także ze zdjęciami.

### 📋 Zaplanowane

- **8B cz. 2** — zgłoszenie poza przedziałem wieku jest odrzucane (`409 AGE_OUTSIDE_RANGE`), a komunikat widzę przed formularzem.
- **8C** — rozmowa z organizatorem od chwili wysłania zgłoszenia (bez osobnego czatu przed zgłoszeniem, K9).
- **8D1** — po przyjęciu jestem „zainteresowany”: zajmuję miejsce, poznaję grupę i mogę zrezygnować bez skutków. Do terminu organizatora klikam „Potwierdzam” i staję się „potwierdzony”. Dostaję przypomnienia 7 dni i 48 h przed terminem. Po wygaśnięciu mogę zgłosić się ponownie.
- **8D1** — przy wymaganym spotkaniu deklaruję „spotkaliśmy się” (na żywo albo online).
- **8D1** — widzę historię wersji „Umowy podróży” z różnicami. Gdy organizator mnie usunie, widzę powód.
- **8D2** — zgłaszam się na listę oczekujących pełnej wyprawy (maks. 10). Dostaję powiadomienie o zwolnionym miejscu.
- **8D2** — rezygnacja po ogłoszeniu składu wymaga powodu i wiadomości do grupy. Przed rezygnacją widzę ekran skutków i ostrzeżenie finansowe. Późna rezygnacja trafia do historii widocznej tylko organizatorom (K7).
- **8D2** — głosuję w głosowaniu „Jest nas mniej niż minimum”: szukamy zastępcy / mniejszy skład / inny termin / odwołanie.
- **8D2** — przyjmuję albo odrzucam ofertę przejęcia roli organizatora.
- **8E** — prowadzę prywatną checklistę przygotowań i przygotowuję podsumowanie wyjazdu dla bliskiej osoby.
- **8H1** — jako potwierdzony uczestnik widzę prywatne przygotowania.
- **8H2** — prowadzę z grupą księgę rozliczeń.

---

## 6. Zgłoszenia do wypraw — organizator

### ✅ Zaimplementowane (etap 5)

- Jako organizator widzę panel zgłoszeń do mojej wyprawy z wiadomościami i profilami kandydatów.
- Jako organizator akceptuję albo odrzucam zgłoszenie oczekujące. Akceptacja ostatniego miejsca jest bezpieczna przy równoczesnych decyzjach (blokada rekordu wyprawy). Podczas trwającej propozycji zmian przyjmowanie nowych osób jest wstrzymane.
- Jako organizator po akceptacji widzę kontakty uczestnika, a on moje.
- Jako organizator widzę prywatną listę grupy.

### 📋 Zaplanowane

- **8C** — rozmowa z każdym zgłaszającym przed decyzją i po niej.
- **8D1** — tabela uczestników ze stanem potwierdzenia, licznik „potwierdzeni / zainteresowani / wolne”, usuwanie uczestnika, zakończenie i odwołanie wyjazdu.
- **8D2** — „Na listę rezerwową” zamiast „Odrzuć” (K15), kandydaci z listy oczekujących przy zastępstwie.
- **8D2, 8G** — historia późnych rezygnacji kandydata.
- **8G** — porównanie 2–5 kandydatów obok siebie (preferencje, weryfikacje, staż, wspólne wyjazdy, dostępność), z komunikatem „Porównanie pomaga, decyzja należy do Ciebie”.

---

## 7. Kontakty między uczestnikami

### ✅ Zaimplementowane (etap 5)

- Kontakty są ujawniane wyłącznie w parze organizator ↔ przyjęty uczestnik. Między uczestnikami potrzebna jest zgoda obu na zasady grupowe.
- Dostęp jest sprawdzany przy każdym żądaniu: wyprawa widoczna, oba konta aktywne. Wycofanie, ukrycie wyprawy i blokada konta od razu odbierają dostęp. Zamknięcie naboru go zachowuje.
- Administrator nie dostaje kontaktów przez zwykły endpoint. Prywatne odpowiedzi mają `Cache-Control: private, no-store`.

### 📋 Zaplanowane

- **8D1** — udostępnianie per kanał (e-mail, Instagram, WhatsApp) i per odbiorca (organizator, wybrany uczestnik albo cała potwierdzona grupa), z możliwością cofnięcia. Wcześniejsze udostępnienie jest możliwe z ostrzeżeniem. Udostępnienia wygasają przy rezygnacji, usunięciu, blokadzie, ukryciu wyprawy i 14 dni po zakończeniu (D14). Zastępuje to zgody grupowe z etapu 5.
- **8C** — blokada między osobami wyłącza dostęp do kontaktów.

### 💡 Backlog

- „Zostańmy w kontakcie” po wyjeździe, za zgodą obu stron (D14).
- Kontakt z poprzednimi współpodróżnikami.

---

## 8. Komunikacja i powiadomienia

### ✅ Zaimplementowane (etap 5)

- Jako organizator lub uczestnik dostaję w dzwonku (PL/EN) powiadomienia o propozycjach zmian: nowa propozycja, zatwierdzona, odrzucona, anulowana, unieważniona. Dzwonek odświeża się co 30 s. Mogę oznaczyć pojedyncze powiadomienie albo wszystkie jako przeczytane.
- E-maile transakcyjne (reset hasła, decyzje moderacji) trafiają lokalnie do Mailpit.

### 🟡 Zaimplementowane w B1, ręczny odbiór odłożony

- Jako organizator dostaję w dzwonku i e-mailem powiadomienie o nowym zgłoszeniu i o rezygnacji przyjętego uczestnika. Link prowadzi do zgłoszeń wyprawy.
- Jako zgłaszający dostaję w dzwonku i e-mailem powiadomienie o przyjęciu, odrzuceniu i zamknięciu naboru przed rozpatrzeniem zgłoszenia. Link prowadzi do „Moich zgłoszeń”.
- E-mail przychodzi w języku mojego konta i zawiera tylko tytuł wyprawy i link. Nie można go wyłączyć (D-3).

### 🟡 DRAFT (8.0)

- Wspólny `NotificationService` dla przyszłych zdarzeń (idempotentny, pomija nieaktywnych odbiorców).
- Nazwa produktu z konfiguracji (`APP_NAME`): nagłówek, tytuły stron, e-maile, dokumenty.

### 📋 Zaplanowane

- **8C** — rozmowy 1:1 organizator–zgłaszający powiązane ze zgłoszeniem: lista rozmów `/messages`, licznik nieprzeczytanych, odświeżanie co ok. 15 s, limity, historia tylko do odczytu po zakończeniu relacji, retencja 90 dni. Nieobowiązkowe podpowiedzi „Wasza wspólna droga”.
- **8C–8H** — nowe rodzaje powiadomień: akceptacja, termin potwierdzenia, wygaśnięcie, aktualizacja wyprawy, usunięcie uczestnika, zakończenie i odwołanie, udostępniony kontakt, skład potwierdzony, zastępstwo, głosowanie, zwolnione miejsce, przekazanie roli, deklaracje i opinie, przygotowania, terminy opłat.

### 💡 Backlog

- Czat grupowy (P1 Fazy 2).
- Real-time (WebSocket), załączniki, rozmowy wideo.

---

## 9. Zgłaszanie nadużyć, blokowanie i moderacja

### ✅ Zaimplementowane (etap 6)

- Jako gość albo użytkownik zgłaszam wyprawę lub profil (kategorie: spam, nękanie, oszustwo, zagrożenie, inne), z opisem i potwierdzeniem dobrej wiary. Gość podaje imię i e-mail. Ochrona: Turnstile (lokalnie symulator) i limit 5 zgłoszeń na godzinę z IP.
- Jako zgłaszający dostaję e-mail o rozstrzygnięciu.
- Jako administrator mam panel moderacji: zakładki „Wyprawy” i „Użytkownicy”, filtry statusu zgłoszenia i bieżącego stanu celu (w URL), podgląd celu i danych zgłaszającego.
- Jako administrator rozstrzygam albo oddalam zgłoszenie z uzasadnieniem.
- Jako administrator ukrywam i przywracam wyprawę. Ukrycie nie zmienia stanu OPEN/CLOSED.
- Jako administrator blokuję i odblokowuję konto z uzasadnieniem. Blokada od razu kończy sesje i odbiera kontakty, a udział w cudzych wyprawach kończy się statusem REMOVED. Odblokowanie nie przywraca udziału.
- Każda decyzja ma potwierdzenie w oknie dialogowym, obowiązkowy powód, wpis w audycie (autor, cel, powód, czas) i e-mail do właściciela celu. Przyciski zależą od stanu celu, a zmiana na ten sam stan zwraca `409`.
- Rolę ADMIN nadaje się tylko lokalnie SQL-em. Konta moderatora nie można zgłosić.
- 🟡 (B2) Jako moderator widzę zgłoszenie także po usunięciu wyprawy przez organizatora: jej tytuł, opis i organizatora, i mogę je rozstrzygnąć.

### ⏸ Decyzje bez wdrożenia

- Uwaga 1 — „Zgłoś” z kontekstu: przy osobie w składzie wyprawy, w grupie, w panelu zgłoszeń, w „Moich zgłoszeniach”, a od 8C także w rozmowie.
- Uwaga 10 — blokada organizatora jako „zamrożenie z terminem”: wyprawa wstrzymana, a po 14 dniach bez odblokowania automatycznie zamknięta.

### 📋 Zaplanowane

- **8A3** — odwołanie od blokady konta (sekcja 1).
- **8C** — blokowanie użytkownika przeze mnie: obustronne skutki we wszystkich wyprawach (ukrycie rozmowy, kontaktów i powiadomień, zakończenie aktywnego zgłoszenia, brak możliwości zgłoszenia się do wypraw drugiej strony). Zablokowany widzi tylko neutralny komunikat. Mam listę blokad z możliwością odblokowania.
- **8C** — zgłoszenie rozmowy albo wybranych wiadomości (do 20) z opcją „Zablokuj także tę osobę”. Wycinki trafiają jako dowody do sprawy, a odczyt dowodów jest audytowany.
- **8F** — zgłaszanie opinii i odpowiedzi na opinię, ukrywanie przez administratora, odwołania.

---

## 10. Wspólna podróż: umowa, skład, bezpieczeństwo, opinie, koszty (etap 8)

Wszystko w tej sekcji ma status 📋.

### 8D1 — Umowa podróży i potwierdzenia

- „Umowa podróży”: niezmienne wersje ustaleń (termin, trasa, budżet, kosztorys, skład, warunki, tryb wyjazdu, sposób rozliczania, zasady). Zatwierdzona propozycja tworzy nową wersję.
- Statusy „zainteresowany” i „potwierdzony”, jeden termin potwierdzenia ustalany przez organizatora, wygasanie niepotwierdzonych.
- Usunięcie uczestnika z powodem, zakończenie i odwołanie wyjazdu.
- Migracja starych przyjętych zgłoszeń do wersji 1, bez domniemanych potwierdzeń.

### 8D2 — Skład grupy

- Zasady wyprawy i rezygnacji, skład potwierdzony, zastępstwa z głosowaniem grupy, głosowanie przy spadku poniżej minimum, lista oczekujących i rezerwowa, przekazanie roli organizatora (także automatyczne), historia późnych rezygnacji.

### 8E — Centrum bezpieczeństwa

- Publiczna strona `/safety`: numery alarmowe (112, MSZ, Odyseusz), porady przed wyjazdem i w trakcie, jak zgłosić nieodpowiednie zachowanie, ostrzeżenia o płatnościach.
- Prywatna checklista (13 stałych punktów + do 10 własnych). Postęp widzi tylko właściciel.
- Podsumowanie wyjazdu dla bliskiej osoby (kopiuj i drukuj), z pseudonimami uczestników tylko za ich zgodą (K12). Serwer nic nie wysyła ani nie zapisuje o osobie trzeciej.
- „Muszę wrócić / opuszczam wyjazd”: numery, wskazówki, rezygnacja z powodem `emergency`.

### 8F — Opinie i reputacja

- Po zakończonym wyjeździe każdy deklaruje, z kim faktycznie podróżował. Okno opinii otwiera się tylko po wzajemnej deklaracji pary, na 14 dni.
- Opinie double-blind: tekst i pozytywne tagi, ujawniane jednocześnie. Bez gwiazdek i średniej.
- Prywatny sygnał „pojechał(a)bym ponownie” i notatka o niezgodności charakterów. „Naruszenie zasad” zgłasza się do moderacji.
- Jednorazowa publiczna odpowiedź osoby ocenianej na opinię.
- Na profilu: liczba obustronnie potwierdzonych wyjazdów i opinie.

### 8G — Porównania

- „Porównaj ze mną” (sekcja 4) i porównanie kandydatów (sekcja 6), z uwzględnieniem dostępności.

### 8H1 — Kosztorys i przygotowania

- Kosztorys z kategoriami (transport, nocleg, wyżywienie, atrakcje, inne), pozycje wspólne, na osobę i z wariantami. Kalkulator „na osobę / cała grupa”, zgodność z budżetem. Kosztorys należy do wersji umowy.
- Prywatne przygotowania dla potwierdzonej grupy.

### 8H2 — Księga rozliczeń

- Wpisy „kto za co zapłacił”, udziały, salda w każdej walucie osobno (bez kursów), statusy „zapłaciłem”, „otrzymałem”, „sporne”.
- Lista opłat ze statusem każdego uczestnika, terminy i przypomnienia.
- Opcjonalny link do grupy w Splitwise.
- Aplikacja nie pośredniczy w płatnościach i nie przechowuje numerów kont.

---

## 11. Prywatność, dokumenty, język i SEO

### ✅ Zaimplementowane (etapy 1, 7A, 7B)

- Interfejs PL/EN od początku (przełącznik języka, zlokalizowane adresy). Treść autora jest bez automatycznego tłumaczenia, z atrybutem `lang` zgodnym z językiem treści.
- Regulamin, polityka prywatności i strona cookies w PL/EN (`/terms`, `/privacy`, `/cookies`), z miejscami na dane administratora.
- Ustawienia cookies przygotowane pod przyszłe opcjonalne integracje. Dziś działają tylko niezbędne mechanizmy, bez reklam i analityki.
- Retencja: wygasłe sesje i tokeny sprzątane co godzinę. Przeterminowane otwarte wyprawy zamykane automatycznie. Zamknięte wyprawy usuwane 12 miesięcy po końcu wyjazdu, a zgłoszenia moderacyjne i audyt 12 miesięcy po decyzji. Niepowiązane zdjęcia sprzątane co godzinę.
- Usunięcie konta kasuje profil, kontakty, tożsamości, sesje, tokeny, zgłoszenia, własne wyprawy i zdjęcia. Raporty i audyt są minimalizowane.

### 🟡 DRAFT (8.0, 8A1, 8A2, 8B cz. 1)

- Polityka prywatności uzupełniona o: zdjęcia, powiadomienia, e-maile o zgłoszeniach (B1), usuwanie wyprawy i e-mail o zmianie hasła (B2), propozycje i głosowania, dane zgłaszającego, weryfikację e-maila, publiczne preferencje, limity prób i Turnstile. Akapit o telefonie pokazuje się tylko przy włączonej fladze.

### 📋 Zaplanowane

- Każdy podetap 8 aktualizuje politykę, a 8C i 8F także regulamin z ponowną akceptacją.
- **9** — 14-dniowe logi, backup 7 dziennych + 4 tygodniowe, ponowienie usunięć po odtworzeniu kopii.

---

## 12. Wdrożenie i beta (etapy B7–B8 z PLAN-BETA) — 📋

- Produkcyjne obrazy i Compose, Caddy, domena i SSL, CI/CD z ręczną zgodą, szyfrowany backup poza VPS z próbą odtworzenia, monitoring, rollback.
- Prawdziwy dostawca poczty i SMS, produkcyjne Google OIDC i Turnstile.
- Zamknięta beta dla 5–10 osób po etapach B0–B8 z `PLAN-BETA.md`, a nie po całym 8A–8H.

## 13. Monetyzacja i dalszy backlog — 💡

- Afiliacja, wyróżnione ogłoszenia, reklamy kontekstowe (z obsługą zgód), premium wyłącznie z funkcjami wygody.
- Konta małych organizatorów i biur podróży, wyjazdy organizowane przez platformę.
- Aplikacja natywna.
- Głosowanie nad aktywnościami, wspólne quizy i „travel challenges”, odznaki.
- Poza zakresem: publiczny safety score, profilowanie psychologiczne, kopie dokumentów, GPS i SOS z lokalizacją, własny system alarmowy, płatności i przechowywanie środków. Opłata za wstawienie ogłoszenia została odrzucona.
