# NudosApp

Aplicación Android (Kotlin + Jetpack Compose) con 100 nudos explicados paso a paso:
náutica, escalada, pesca, camping/supervivencia y decorativos.

## Compilación

La compilación oficial es en GitHub Actions (`.github/workflows/android.yml`):
en cada push a `main` se generan tests + APK firmado como artefacto, y con una
etiqueta `v*` se publica además una Release con el APK descargable e instalable
(sobre la versión anterior, conservando datos, gracias a la misma firma).

La firma vive solo en los *Secrets* del repositorio (`KEYSTORE_BASE64`,
`KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Nunca va en el código.

## Seguridad

Guía educativa. Practica primero con supervisión y verifica cada nudo antes de
depender de él, especialmente en escalada o rescate.
