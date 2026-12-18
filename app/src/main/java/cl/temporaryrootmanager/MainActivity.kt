package cl.temporaryrootmanager

import android.app.Activity
import android.app.AlertDialog
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.telephony.TelephonyManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val ink = 0xFF17212B.toInt()
    private val muted = 0xFF52616B.toInt()
    private val accent = 0xFF176B87.toInt()
    private val paper = 0xFFF3F6F7.toInt()
    private val executor = Executors.newSingleThreadExecutor()
    private val createBackup = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }

    private fun showHome() {
        val page = page()
        page.addView(label("TEMPORARY ROOT MANAGER", 13, accent, true))
        page.addView(label("Control claro. Cambios reversibles.", 26, ink, true))
        page.addView(label("Diagnóstico local, inventario de aplicaciones y administración por usuario. Las funciones de imagen del sistema permanecen bloqueadas hasta validar el firmware y la recuperación.", 15, muted))
        page.addView(section("Dispositivo"))
        card(page, "Diagnóstico del teléfono", "Modelo, Android, compilación, parche de seguridad, batería y conexión de red.", "Ver diagnóstico") { showDiagnostics() }
        card(page, "Comprobar acceso root", "Solo al pulsar el botón se solicitará comprobar su. Si existe un gestor root, Android puede mostrar su solicitud de autorización.", "Comprobar root") { checkRoot() }
        page.addView(section("Aplicaciones"))
        card(page, "Inventario de aplicaciones", "Lista aplicaciones instaladas, identifica paquetes del sistema y permite abrir su ficha de Android.", "Abrir inventario") { showPackages() }
        card(page, "Retirada para el usuario actual", "En paquetes del sistema compatibles, usa root para retirar el paquete solo del usuario 0. No borra el APK de la partición.", "Administrar paquetes") { showPackages() }
        page.addView(section("Copias y recuperación"))
        card(page, "Exportar inventario", "Guarda en la ubicación elegida (también microSD si aparece) un registro de paquetes y datos del firmware. No es una copia de los APK.", "Crear registro") { exportInventory() }
        card(page, "Restauración de paquete del sistema", "Permite volver a registrar para el usuario 0 un paquete del sistema que siga presente en la imagen.", "Ver paquetes restaurables") { showPackages(systemOnly = true) }
        page.addView(section("Funciones avanzadas"))
        card(page, "Imagen del sistema", "Bloqueada: requiere identificar variante exacta, firmware, estado de AVB/particiones, copia compatible y recuperación probada.", "Ver requisitos") { showSystemImageNotice() }
        card(page, "Red y señal", "Muestra el tipo de conexión disponible. Los datos celulares detallados dependen de permisos, módem y operador.", "Ver red") { showNetwork() }
        card(page, "Batería y rendimiento", "Consulta nivel, temperatura, voltaje y memoria de la aplicación.", "Ver estado") { showPerformance() }
        card(page, "Diagnóstico de celdas móviles", "Consulta celdas registradas y señal cuando Android concede permisos y el módem expone los datos.", "Consultar celdas") { requestCellInfo() }
        card(page, "Registro de operaciones", "Consulta el historial local de intentos de retirada y restauración.", "Ver registro") { showOperationLog() }
        page.addView(label("Versión 0.2.0 · Las acciones root requieren autorización explícita.", 12, muted))
        setContentView(ScrollView(this).apply { setBackgroundColor(paper); addView(page) })
    }

    private fun showDiagnostics() {
        val patch = Build.VERSION.SECURITY_PATCH
        val text = """
            Fabricante: ${Build.MANUFACTURER}
            Marca: ${Build.BRAND}
            Modelo: ${Build.MODEL}
            Dispositivo: ${Build.DEVICE}
            Producto: ${Build.PRODUCT}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Compilación: ${Build.DISPLAY}
            Parche de seguridad: $patch
            ABI: ${Build.SUPPORTED_ABIS.joinToString()}
            Huella: ${Build.FINGERPRINT}

            Esta información se obtiene localmente. La variante comercial exacta y la compatibilidad de desbloqueo/root deben verificarse por separado.
        """.trimIndent()
        showText("Diagnóstico del dispositivo", text)
    }

    private fun checkRoot() {
        AlertDialog.Builder(this)
            .setTitle("Comprobar acceso root")
            .setMessage("Se ejecutará únicamente el comando id mediante su para comprobar si existe un gestor root y si concede acceso. No se cambiará ninguna configuración ni partición. ¿Continuar?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Comprobar") { _, _ ->
                Toast.makeText(this, "Comprobando autorización root…", Toast.LENGTH_SHORT).show()
                executor.execute {
                    val result = RootShell.run("id")
                    runOnUiThread {
                        val message = if (result.granted) "ROOT DISPONIBLE\n${result.output}" else "ROOT NO DISPONIBLE O DENEGADO\n${result.output}\n\nLa app no puede concederse root a sí misma."
                        showText("Resultado de root", message)
                    }
                }
            }.show()
    }

    private fun showPackages(systemOnly: Boolean = false) {
        val pm = packageManager
        val apps = try {
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { !systemOnly || (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0 }
                .sortedBy { pm.getApplicationLabel(it).toString().lowercase(Locale.getDefault()) }
        } catch (e: Exception) {
            showText("Inventario", "No se pudo leer el inventario: ${e.message}")
            return
        }
        val root = page()
        root.addView(label(if (systemOnly) "Paquetes del sistema" else "Aplicaciones instaladas", 24, ink, true))
        root.addView(label("Total visible: ${apps.size}. Toca una aplicación para ver acciones disponibles. Los paquetes esenciales están protegidos.", 14, muted))
        val search = EditText(this).apply { hint = "Filtrar por nombre o paquete" }
        root.addView(search)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
        fun populate(query: String) {
            list.removeAllViews()
            apps.filter {
                val name = pm.getApplicationLabel(it).toString()
                name.contains(query, true) || it.packageName.contains(query, true)
            }.take(250).forEach { app ->
                val isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val name = pm.getApplicationLabel(app).toString()
                val item = Button(this).apply {
                    text = "$name\n${app.packageName} · ${if (isSystem) "Sistema" else "Usuario"}"
                    gravity = Gravity.START
                    setOnClickListener { showPackageDetails(app, name, isSystem) }
                }
                list.addView(item)
            }
        }
        search.addTextChangedListener(SimpleTextWatcher { populate(it) })
        populate("")
        root.addView(backButton())
        setContentView(ScrollView(this).apply { setBackgroundColor(paper); addView(root) })
    }

    private fun showPackageDetails(app: ApplicationInfo, name: String, isSystem: Boolean) {
        val protected = ProtectedPackages.isProtected(app.packageName)
        val options = mutableListOf("Abrir ficha de Android")
        if (isSystem && !protected) {
            options += "Retirar para usuario 0 (requiere root)"
            options += "Restaurar para usuario 0 (requiere root)"
        }
        AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage("Paquete: ${app.packageName}\nTipo: ${if (isSystem) "Sistema" else "Usuario"}\nProtección: ${if (protected) "Componente esencial protegido" else "Sin bloqueo especial"}\n\nLa retirada para usuario 0 no elimina el APK de la imagen del sistema.")
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "Abrir ficha de Android" -> startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply { data = android.net.Uri.parse("package:${app.packageName}") })
                    "Retirar para usuario 0 (requiere root)" -> confirmPackageAction(app.packageName, false)
                    "Restaurar para usuario 0 (requiere root)" -> confirmPackageAction(app.packageName, true)
                }
            }.show()
    }

    private fun confirmPackageAction(packageName: String, restore: Boolean) {
        if (ProtectedPackages.isProtected(packageName)) {
            showText("Operación bloqueada", "Este paquete está protegido porque su retirada puede impedir el funcionamiento básico del teléfono.")
            return
        }
        val action = if (restore) "restaurar" else "retirar para el usuario 0"
        val command = if (restore) "cmd package install-existing --user 0 $packageName" else "pm uninstall --user 0 $packageName"
        AlertDialog.Builder(this)
            .setTitle(if (restore) "Restaurar paquete" else "Retirar paquete")
            .setMessage("Se intentará $action:\n$packageName\n\nNo se borrará el APK de la partición del sistema. La operación requiere root autorizado y puede afectar funciones que dependan de esta aplicación. Exporta primero el inventario. ¿Continuar?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(if (restore) "Restaurar" else "Retirar") { _, _ ->
                executor.execute {
                    val result = RootShell.run(command)
                    val status = if (result.granted && result.exitCode == 0) "OK" else "ERROR"
                    val entry = "${Date()} | $status | $command | ${result.output.take(500)}"
                    val prefs = getSharedPreferences("operation_log", MODE_PRIVATE)
                    val old = prefs.getString("entries", "").orEmpty()
                    prefs.edit().putString("entries", (entry + "\\n" + old).lines().take(40).joinToString("\\n")).apply()
                    runOnUiThread {
                        showText("Resultado de la operación", "Comando: $command\n\n${result.output}\n\n${if (result.granted && result.exitCode == 0) "El comando terminó correctamente. Reinicia si Android lo solicita y verifica el funcionamiento." else "No se confirmó el cambio. Comprueba root, el nombre del paquete y su estado antes de repetir."}")
                    }
                }
            }.show()
    }

    private fun exportInventory() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "TemporaryRootManager-inventory-${System.currentTimeMillis()}.txt")
        }
        startActivityForResult(intent, createBackup)
    }

    @Deprecated("Legacy result callback used for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == createBackup && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            executor.execute {
                try {
                    val pm = packageManager
                    val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                    val content = buildString {
                        appendLine("Temporary Root Manager - Inventario, no es una copia de APK")
                        appendLine("Fecha: ${Date()}")
                        appendLine("Modelo: ${Build.MANUFACTURER} ${Build.MODEL}")
                        appendLine("Android: ${Build.VERSION.RELEASE} API ${Build.VERSION.SDK_INT}")
                        appendLine("Build: ${Build.DISPLAY}")
                        appendLine("Security patch: ${Build.VERSION.SECURITY_PATCH}")
                        appendLine()
                        apps.sortedBy { it.packageName }.forEach {
                            appendLine("${it.packageName}\t${if ((it.flags and ApplicationInfo.FLAG_SYSTEM) != 0) "SYSTEM" else "USER"}")
                        }
                    }
                    contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
                    runOnUiThread { Toast.makeText(this, "Inventario exportado correctamente.", Toast.LENGTH_LONG).show() }
                } catch (e: Exception) {
                    runOnUiThread { showText("Error al exportar", e.message ?: "No se pudo escribir el archivo.") }
                }
            }
        }
    }

    private fun showSystemImageNotice() = showText("Eliminación de imagen del sistema bloqueada", "Esta función no escribirá ni borrará particiones en esta versión. Para habilitarla se necesita confirmar la variante exacta del Moto G15, número de compilación y parche, estado del bootloader, esquema de particiones, AVB/dm-verity, método root compatible y una imagen de firmware exacta con recuperación probada.\n\nUn desbloqueo puede borrar todos los datos y una imagen incorrecta puede dejar el teléfono sin arrancar. No se ofrece un botón de borrado genérico.")

    private fun showNetwork() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val type = when {
            caps == null -> "Sin conexión activa detectada"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi‑Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Red móvil"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Otra conexión"
        }
        showText("Diagnóstico de red", "Conexión: $type\nInternet validado: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true}\nConexión no medida: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true}\n\nLa lectura de celdas, bandas, PCI y TAC requiere permisos de telefonía y ubicación, y puede estar limitada por Android, el módem o el operador.")
    }

    private fun requestCellInfo() {
        val required = arrayOf(Manifest.permission.READ_PHONE_STATE, Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = required.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), 71)
        } else {
            showCellInfo()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 71) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) showCellInfo()
            else showText("Permisos no concedidos", "Para consultar celdas, Android requiere permiso de teléfono y ubicación precisa. Puedes seguir usando el resto de la aplicación sin concederlos.")
        }
    }

    @Suppress("DEPRECATION")
    private fun showCellInfo() {
        try {
            val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
            val cells = tm.allCellInfo.orEmpty()
            val details = if (cells.isEmpty()) {
                "Android no entregó información de celdas. Comprueba que la ubicación esté activada y que exista cobertura. El fabricante o el operador pueden restringir estos datos."
            } else {
                cells.take(12).joinToString("\\n\\n") { cell ->
                    "${cell.javaClass.simpleName} | Registrada: ${cell.isRegistered} | Señal: ${cell.cellSignalStrength.dbm} dBm"
                }
            }
            showText("Celdas móviles", "Celdas detectadas: ${cells.size}\\n\\n$details\\n\\nAndroid y el módem pueden ocultar PCI, TAC, bandas o frecuencias a aplicaciones normales.")
        } catch (e: SecurityException) {
            showText("Celdas móviles", "Permiso insuficiente: ${e.message}")
        } catch (e: Exception) {
            showText("Celdas móviles", "No se pudo consultar el módem: ${e.message}")
        }
    }

    private fun showOperationLog() {
        val entries = getSharedPreferences("operation_log", MODE_PRIVATE).getString("entries", "").orEmpty()
        showText("Registro local", if (entries.isBlank()) "Todavía no hay operaciones registradas." else entries)
    }

    private fun showPerformance() {
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val runtime = Runtime.getRuntime()
        val used = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val max = runtime.maxMemory() / (1024 * 1024)
        showText("Batería y memoria", "Batería: ${if (level >= 0) "$level%" else "No disponible"}\nMemoria usada por esta app: $used MB\nLímite de heap de esta app: $max MB\n\nNo se aplican ajustes automáticos de CPU, governor, RAM ni procesos en segundo plano.")
    }

    private fun showText(title: String, message: String) {
        val root = page()
        root.addView(label("TEMPORARY ROOT MANAGER", 12, accent, true))
        root.addView(label(title, 24, ink, true))
        root.addView(label(message, 15, muted))
        root.addView(backButton())
        setContentView(ScrollView(this).apply { setBackgroundColor(paper); addView(root) })
    }

    private fun page() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(26), dp(20), dp(26))
        setBackgroundColor(paper)
    }

    private fun section(text: String) = label(text, 19, ink, true).apply { setPadding(0, dp(20), 0, dp(8)) }

    private fun card(parent: LinearLayout, title: String, description: String, action: String, onClick: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(10))
            setBackgroundColor(0xFFFFFFFF.toInt())
            elevation = dp(2).toFloat()
        }
        box.addView(label(title, 17, ink, true))
        box.addView(label(description, 14, muted))
        box.addView(Button(this).apply { text = action; setOnClickListener { onClick() } })
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(11) })
    }

    private fun backButton() = Button(this).apply { text = "Volver al panel"; setOnClickListener { showHome() } }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, dp(5), 0, dp(7))
        gravity = Gravity.START
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

private object ProtectedPackages {
    private val exact = setOf(
        "android", "com.android.systemui", "com.android.settings",
        "com.android.phone", "com.android.server.telecom",
        "com.android.permissioncontroller", "com.google.android.permissioncontroller",
        "com.android.packageinstaller", "com.google.android.packageinstaller",
        "com.android.providers.settings", "com.android.providers.telephony",
        "com.android.providers.media", "com.android.providers.downloads"
    )
    fun isProtected(name: String): Boolean = name in exact || name.startsWith("cl.temporaryrootmanager")
}
