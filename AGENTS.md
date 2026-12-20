# Instrucciones de Desarrollo del Proyecto

## Reglas de Versión para Actualizaciones de la Aplicación
- **Incremento automático de versión en cada mejora:** Cada vez que se implemente una nueva mejora, característica o corrección en la aplicación, se debe incrementar el `versionCode` de forma secuencial en `app/build.gradle.kts` (por ejemplo, de `2` a `3`, luego `4`, etc.). De igual forma, se debe actualizar el `versionName` correspondientemente (por ejemplo, `1.1` a `1.2` o de acuerdo al nivel del cambio). Esto asegura que los usuarios puedan actualizar la aplicación en sus dispositivos sin tener que desinstalarla y sin perder sus datos locales (bases de datos, reportes, configuraciones).
