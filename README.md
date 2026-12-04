# StudyPlanner

Projekt zaliczeniowy – Programowanie aplikacji internetowych MVC.

Autor: Illia Pryimak, numer albumu 164657.

Repozytorium: https://github.com/PryimakIllia/mvc-projekt-pryimak

## Cel i zakres części I

StudyPlanner pomaga organizować naukę. Zadanie (Task) należy do jednego przedmiotu (Subject).
Część I oferuje listę, szczegóły, dodawanie, edycję i usuwanie zadań przez POST.
Wyszukiwanie działa po nazwie zadania i przedmiotu, bez rozróżniania wielkości liter.
Checkbox „Ukończone” pozwala zmieniać status podczas dodawania i edycji.

Dane są przechowywane w pamięci, wspólne dla całej aplikacji.
Restart lub ponowne wdrożenie przywraca trzy zadania i trzy przedmioty przykładowe.
Aplikacja nie ma jeszcze bazy danych ani logowania.

## Struktura

- czesc1-servlet-jsp – Servlet + JSP + JSTL, pakowanie WAR.
- czesc2-spring-boot – miejsce na część II, Spring Boot + Thymeleaf.
- docs – dokumentacja kolejnych etapów.

Kod Javy jest podzielony na model, repository, listener, controller i pomocniczy util.
Widoki są w WEB-INF/views; pliki CSS w css/style.css.

## Wymagania uruchomienia części I

- JDK 21.
- Maven 3.9 lub nowszy albo Bundled Maven w IntelliJ IDEA.
- Apache Tomcat 10.1.
- Wolny port HTTP 8090; przy innym porcie należy zmienić adresy poniżej.
- Git i internet przy klonowaniu oraz pierwszym pobieraniu zależności.

Java używana przez IntelliJ, Maven i Tomcat powinna być ustawiona na JDK 21.
W środowisku testowym użyto JDK 21.0.2, Maven 3.9.9 i Tomcat 10.1.60.
Na domowym Windows serwerem jest Tomcat 10.1.62.

## Uruchomienie części I z czystego klonu

1. Sklonuj repozytorium:

   ~~~bat
   cd /d C:\Projects
   git clone https://github.com/PryimakIllia/mvc-projekt-pryimak.git
   cd mvc-projekt-pryimak
   ~~~

   Jeśli katalog już istnieje, użyj swojej czystej kopii i git pull --ff-only.

2. Otwórz czesc1-servlet-jsp/pom.xml w IntelliJ jako projekt Maven.
   Wybierz Project SDK 21 oraz JDK 21 dla Maven Runner.
   Zsynchronizuj projekt i uruchom Lifecycle > clean, następnie package.

   Alternatywnie, jeśli mvn -v pokazuje Maven i Java 21:

   ~~~bat
   cd czesc1-servlet-jsp
   mvn clean package
   cd ..
   ~~~

3. Rozpakuj Tomcat 10.1, np. do C:\tomcat.
   W C:\tomcat\conf\server.xml ustaw port="8090" w aktywnym HTTP Connectorze.
   Nie zmieniaj przykładowych Connectorów w komentarzach XML.

4. Zatrzymaj poprzednio działający Tomcat i skopiuj WAR z katalogu repozytorium:

   ~~~bat
   copy /Y "czesc1-servlet-jsp\target\studyplanner.war" "C:\tomcat\webapps\studyplanner.war"
   ~~~

5. W CMD ustaw ścieżki i uruchom serwer:

   ~~~bat
   set "JAVA_HOME=%USERPROFILE%\.jdks\openjdk-21.0.2"
   set "CATALINA_HOME=C:\tomcat"
   set "PATH=%JAVA_HOME%\bin;%PATH%"
   cd /d C:\tomcat\bin
   catalina.bat run
   ~~~

   Ścieżka JAVA_HOME jest przykładem z domowego komputera autora. Jeśli Twój JDK jest
   w innym miejscu, wskaż jego katalog główny, bez końcówki bin.
   Zostaw okno CMD otwarte. Ctrl+C zatrzymuje serwer.

6. Otwórz http://localhost:8090/studyplanner/tasks.

Pierwsze wywołanie JSP może trwać dłużej, ponieważ Tomcat kompiluje widok.

## Obsługa

- Lista i wyszukiwanie: /tasks, np. /tasks?q=MVC.
- Szczegóły: /tasks/details?id=1.
- Dodawanie: GET formularza i POST /tasks/add.
- Edycja: GET /tasks/edit?id=1, zapis POST /tasks/edit z ukrytym id.
- Usuwanie: wyłącznie formularz POST /tasks/delete; GET zwraca 405.
- Po poprawnym zapisie lub usunięciu następuje przekierowanie na listę (PRG).
- Przy błędach walidacji formularz zachowuje wszystkie wpisane wartości i checkbox.

Dodatkowe przykłady z wcześniejszych etapów: /, /home, /start, /info,
/lifecycle, /forward-demo. Stary /tasks/added nie jest już używany.

Walidacja: nazwa wymagana, do 120 znaków; istniejący przedmiot; czas 1–1440 minut.
Nieznany identyfikator zadania zwraca 404.
Przycisk „Anuluj” i anulowanie potwierdzenia usunięcia nie modyfikują danych.

## Widoki JSTL

Użyto c:out, c:forEach, c:if, c:choose i c:url, dodatkowo c:param i c:set.
JSP nie zawierają skryptletów. Wartości użytkownika są wyświetlane przez c:out.
Licznik addedCount w stopce dotyczy dodawania w jednej sesji;
nie zmienia się przy edycji, usuwaniu ani odświeżaniu listy.

## Dokumentacja i etapy

- etap-01 – środowisko, Maven i pierwszy servlet.
- etap-02 – walidacja, PRG, informacje o żądaniu i cykl życia.
- etap-03 – JSP, wspólne fragmenty, EL i sesja.
- etap-04 – model, repozytoria, powiązane encje i kontroler MVC.
- etap-05 – pełny CRUD, wyszukiwanie i JSTL.

Dokumentacja etapu 5: docs/Pryimak_Illia_dokumentacja_etap05.docx.

Część II będzie realizowana na kolejnych zajęciach.
