@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle 8.9 nao encontrado. Abra o projeto no Android Studio e instale a versao indicada no README.
  exit /b 1
)
call gradle testDebugUnitTest assembleDebug
