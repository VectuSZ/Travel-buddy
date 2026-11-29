# Ponowny odbiór 16 uwag do etapu 4

Otwórz http://127.0.0.1:3104. Kontynuujesz na bazie `travel_buddy_manual_4_20261128`. A oznacza organizatora z 4-00 w zwykłym oknie, B podróżnika z 4-00 w osobnej przeglądarce, a gość okno prywatne bez logowania. Jeśli dopiero zaczynasz, zarejestruj konta według [4-00](ACCEPTANCE.md#4-00-zaczynam-z-nowymi-kontami). Istniejące konta wystarczy zalogować. Jako A użyj profilu „Mira Etap 4” i kontaktu z 4-00. Próba 11 zaczyna się od konta B z pustym profilem i kontaktami. Jeśli B ma już uzupełnione dane, na potrzeby tej próby zarejestruj w jego oknie dodatkowe fikcyjne konto, np. `etap4-poprawki-b@example.test`, według kroków 4-00.

Wynik każdej próby możesz przekazać jako numer uwagi, czynność, widoczny rezultat i oczekiwaną zmianę. Przy braku warunku początkowego podaj, czego zabrakło.

### Szkic i zdjęcia (2, 1, 8)

1. A → Moje wyprawy → Utwórz wyprawę. Kliknij **Zapisz szkic** bez danych, także po wpisaniu samych spacji w tytule. Oczekuj komunikatu o pustym szkicu i braku nowej wyprawy na liście.
2. W pustym formularzu dodaj niewielkie zdjęcie JPEG, PNG lub WebP. Obejrzyj podgląd i zapisz bez tytułu. Oczekuj „Szkic został zapisany”. Odśwież stronę. Zdjęcie powinno pozostać.
3. Dodaj kolejne zdjęcia do pięciu. Przestaw drugie na początek strzałką, usuń jedno, zapisz i odśwież. Zapamiętaj pierwsze zdjęcie. Spróbuj wybrać szósty plik lub obraz ponad 5 MB. Formularz powinien zachować prawidłowo wybrane zdjęcia.
4. Otwórz konto A w nowej karcie. W sekcji Profil publiczny dodaj zdjęcie, obejrzyj podgląd, kliknij **Zapisz profil** i otwórz publiczny profil. Następnie usuń zdjęcie i zapisz. Oczekuj inicjałów. Dodaj inne zdjęcie i zapisz. Wróć do karty szkicu.

### Poprawiam termin, wielkość grupy i koszt (3, 4, 5, 6, 8, 9)

1. A w tym samym szkicu wpisuje tytuł „Zakopane czerwiec”, opis „Spacer doliną”, w polu kogo szukam „Osoby lubiące góry”. Dodaj Polskę z miastem Zakopane, następnie Słowację bez miasta. Wybierz polski i trekking.
2. Wybierz termin elastyczny, początek 10.06.2027, koniec 09.06.2027, długość −1, grupa 1, budżet 0–500. Kliknij **Zapisz szkic** na dole strony. Oczekuj widocznego powiadomienia oraz oznaczonych pól, w tym „Nieprawidłowa data” i „Podaj liczbę dodatnią”.
3. Zmień koniec na 15.06.2027. Wypróbuj ułamek 2,5 w długości lub liczbie osób i ponów zapis. Oczekuj odmowy. Wpisz długość 3, liczbę osób 51, budżet 600–500. Przy zapisie oczekuj „Nieprawidłowy budżet”.
4. Popraw budżet na 100,50–500. Ustaw kursor w liczbie osób i przewiń stronę kółkiem w obu kierunkach. Oczekuj przewijania bez zmiany liczby. Zapisz, odśwież i sprawdź wartości oraz informację o organizatorze w liczbie 51. Ustaw grupę na 4, wybierz termin dokładny i zapisz.

### Decyduję o publikacji (10, 11, 7)

1. A w edytorze klika **Opublikuj**, następnie **Anuluj**. Oczekuj zachowania szkicu. Ponów i wybierz **Opublikuj wyprawę**. Gość powinien znaleźć „Zakopane czerwiec” i pierwsze zapamiętane zdjęcie na karcie. Zapisz publiczny adres.
2. A → Moje wyprawy → **Cofnij publikację**. Anuluj, następnie powtórz i potwierdź. Gość odświeża listę i zapisany adres. Ogłoszenie znika, a A może otworzyć szkic i zobaczyć dane, kolejność trasy i zdjęcia. Opublikuj ponownie. Oczekuj działania tego samego adresu.
3. Jeżeli masz już wyprawę ze zgłoszeniem, otwórz Moje wyprawy jako jej właściciel. Akcja cofnięcia ma być niedostępna z wyjaśnieniem. W razie braku takiej wyprawy pomiń ten krok. Osobny odbiór uczestnictwa pozostaje w etapie 5.
4. B tworzy osobny szkic „Termin B” z danymi z poprzedniej próby, bez zdjęć. Przy kompletnym formularzu i pustym koncie potwierdza publikację. Powiadomienie wskazuje profil i kontakt. Kliknij odsyłacz do kontaktów, podaj `jan-kontakt4@example.test` i kliknij **Zapisz kontakty**. Wróć do szkicu i spróbuj opublikować. Teraz oczekuj wskazania samego profilu. Wróć na konto, usuń e-mail kontaktowy i zapisz kontakty. Następnie uzupełnij profil (np. Jan Etap 4, 32, polski, trekking), zapisz i wróć przez Moje wyprawy → Edytuj wyprawę. Przy ponownej publikacji komunikat powinien wskazać brak kontaktu. Uzupełnij e-mail `jan-kontakt4@example.test`, wróć do zapisanego szkicu i potwierdź publikację. Gość widzi czytelną kartę także bez zdjęcia.

### Oglądam wyprawę (12, 13, 14)

1. Gość otwiera kartę „Zakopane czerwiec”. Porównaj trasę na liście i w szczegółach. Oczekuj „Polska (Zakopane) → Słowacja” oraz „Od 10.06.2027 do 15.06.2027”. W EN oczekuj „From 10 June 2027 to 15 June 2027”. Obejrzyj wszystkie zdjęcia.
2. Sprawdź liczbę 1/4 i wybierz **Pokaż uczestników**. Pierwsza pozycja wskazuje organizatora, zdjęcie i publiczny profil A. Otwórz profil, wróć i wybierz **Ukryj uczestników**. Jeżeli istnieje już wyprawa z zaakceptowaną osobą, sprawdź również drugą pozycję i licznik. Oczekuj wyłącznie publicznych informacji.

### Odnajduję trasę w obu językach (15, 16)

1. Gość otwiera publiczną listę. Kliknij **Filtry** dwa razy. Kierunek strzałki powinien odpowiadać temu, czy pola są widoczne.
2. Otwórz filtry, wyszukaj pełną nazwę Polska, wybierz ją, następnie wyszukaj i wybierz Portugalię. Ustaw rozmiar strony 1 i zastosuj. Przejdź na kolejną stronę. Oczekuj różnych wypraw obejmujących co najmniej jeden z krajów, bez podwójnych kart.
3. Skopiuj adres do nowego okna. Odśwież, zmień język. Sprawdź wyniki, numer strony i obie nazwy po otwarciu filtrów. Dodaj minimalny budżet 501. Wyprawa z maksymalnym budżetem 500 znika.
4. Usuń jeden kraj przyciskiem ×, zastosuj, następnie wyczyść wybór krajów i zastosuj ponownie. Sprawdź też wcześniejszy adres `/pl/wyprawy?country=PL`. Na wąskim ekranie sprawdź dostęp do filtrów, listy uczestników i powiadomienia przy błędzie zapisu.

Tutaj zakończ ponowny odbiór. Przekaż numery uwag wymagających dalszych zmian lub potwierdzenie odbioru tych poprawek.
