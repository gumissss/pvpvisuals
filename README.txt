Budowanie (JDK 21 + Gradle):
  1. gradle wrapper --gradle-version 8.12     (tylko raz)
  2. ./gradlew build        (Windows: gradlew.bat build)
  3. Plik .jar jest w build/libs/pvpvisuals-1.0.0.jar  (NIE ten -sources)
Instalacja: Fabric Loader + Fabric API dla 1.21.4, jar do .minecraft/mods
Klawisz: Right Shift wlacza/wylacza wizualki.

Bez instalowania czegokolwiek (GitHub Actions):
  1. Utworz puste repo na github.com i wrzuc tam wszystkie pliki z tego folderu (razem z .github).
  2. Wejdz w zakladke Actions -> build -> po zakonczeniu pobierz artifact "pvpvisuals-jar" (w srodku .jar).
