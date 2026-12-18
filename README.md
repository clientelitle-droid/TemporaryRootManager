# Temporary Root Manager

Aplicación Android en Kotlin para diagnóstico y administración controlada del dispositivo.

## Estado actual

Versión inicial de interfaz informativa. **No ejecuta comandos root, no desinstala aplicaciones y no modifica particiones.** Las operaciones avanzadas se habilitarán solo después de implementar comprobaciones específicas del dispositivo, copias verificadas y recuperación compatible.

## Modos previstos

- **Desinstalación parcial:** retirar un paquete para el usuario actual sin borrar su APK de la imagen del sistema.
- **Eliminación de imagen:** modo avanzado independiente, sujeto a root, compatibilidad de particiones, AVB y recuperación comprobada.
- **Restauración:** recuperar paquetes o componentes desde copias compatibles; una restauración de fábrica no reconstruye una imagen de sistema modificada.
- **Copias y auditoría:** respaldo, verificación de integridad y registro de operaciones.
- **Diagnóstico:** información del dispositivo, red, batería y rendimiento bajo demanda.

## Compilación

GitHub Actions ejecuta `gradle assembleDebug` con JDK 17 y publica el APK como artefacto del workflow.

También puede compilarse localmente con Gradle 8.9 y JDK 17:

```bash
gradle assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Seguridad

No se deben habilitar cambios irreversibles sin identificar exactamente la variante y compilación del firmware, verificar la copia y disponer de una vía de recuperación probada.
