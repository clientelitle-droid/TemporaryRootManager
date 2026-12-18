# Temporary Root Manager

Aplicación Android Kotlin para el Moto G15 y Android moderno.

## Implementado en 0.2.0
- Diagnóstico local de fabricante, modelo, dispositivo, Android/API, compilación, parche de seguridad y ABI.
- Comprobación de root solo tras pulsar el botón; no intenta concederse privilegios por sí misma.
- Inventario de aplicaciones con filtro y distinción entre paquetes del sistema y de usuario.
- Ficha de Android para cada paquete.
- Retirada para usuario 0 y restauración de paquetes del sistema mediante comandos su, tras confirmación explícita. Se bloquea una lista de componentes esenciales.
- Exportación del inventario y datos de firmware mediante selector de documentos, que permite elegir almacenamiento interno o microSD.
- Diagnóstico básico de conexión, batería y memoria de la aplicación.

## Límites importantes
- La exportación actual es un inventario/registro, no una copia de los APK ni una imagen de partición.
- La retirada pm uninstall --user 0 no borra el APK de la partición del sistema. Solo debe usarse en paquetes del sistema que se puedan restaurar con cmd package install-existing --user 0.
- La restauración solo funciona si el paquete original sigue presente en la imagen.
- No se ejecuta borrado de particiones, escritura de system/vendor/product, modificación de AVB ni flasheo.
- La lista de paquetes protegidos es una defensa adicional, no una garantía universal. El usuario debe revisar el nombre y la función antes de actuar.
- Root requiere un método externo compatible y autorización concedida por su gestor. La aplicación no desbloquea el bootloader ni instala root.
- El diagnóstico de red avanzado (celdas, bandas, PCI/TAC) y controles de batería/performance específicos del módem/OEM siguen pendientes.

## Compilación
GitHub Actions compila con JDK 17, Gradle 8.9 y Android Gradle Plugin. El APK debug se publica como artefacto del workflow.
