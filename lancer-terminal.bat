@echo off
REM Lance le Domino en mode texte dans le terminal
chcp 65001 > nul
java -Dfile.encoding=UTF-8 -jar DominoCarcassonne.jar terminal
pause
