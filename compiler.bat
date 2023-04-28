@echo off
REM Compile le projet et refait le fichier DominoCarcassonne.jar
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
del sources.txt
xcopy /e /i /q src\Ressources bin\Ressources > nul
echo Main-Class: Jeu.Controleur.Jeu> manifest.txt
jar cfm DominoCarcassonne.jar manifest.txt -C bin .
del manifest.txt
echo Compilation terminee : DominoCarcassonne.jar
pause
