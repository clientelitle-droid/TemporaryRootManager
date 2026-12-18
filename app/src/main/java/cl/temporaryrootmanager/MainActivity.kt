package cl.temporaryrootmanager

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val ink = 0xFF17212B.toInt()
    private val muted = 0xFF52616B.toInt()
    private val accent = 0xFF176B87.toInt()
    private val paper = 0xFFF3F6F7.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val scroll = ScrollView(this).apply { setBackgroundColor(paper) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }
        scroll.addView(page)

        page.addView(label("TEMPORARY ROOT MANAGER", 13, accent, true))
        page.addView(label("Control claro. Cambios reversibles.", 27, ink, true))
        page.addView(label("Panel inicial para diagnóstico y administración segura de Android. Las operaciones sensibles permanecerán bloqueadas hasta verificar el modelo, firmware, permisos y recuperación disponible.", 15, muted, false))
        page.addView(section("Estado del dispositivo"))
        page.addView(infoCard("Diagnóstico", "La primera versión prepara la interfaz. Todavía no se ha comprobado el acceso root ni se ha modificado el teléfono.", "Consultar estado") { showInfo("Diagnóstico", "En la siguiente etapa se incorporarán comprobaciones de versión Android, fabricante, modelo, compilación, parche de seguridad y disponibilidad de root. Esta pantalla no ejecuta cambios.") })
        page.addView(section("Administración de aplicaciones"))
        page.addView(infoCard("Desinstalación parcial", "Retira una aplicación para el usuario actual cuando Android lo permita. El APK del sistema permanece en la partición y puede ser recuperable.", "Ver explicación") { showInfo("Desinstalación parcial", "Esta modalidad no borra el APK de la imagen del sistema. Puede liberar datos y actualizaciones del usuario, pero no garantiza recuperar espacio de la partición del sistema. La restauración depende de que el paquete original siga presente.") })
        page.addView(infoCard("Eliminación de imagen del sistema", "Modo avanzado, separado y bloqueado hasta comprobar root, particiones, AVB y una copia compatible.", "Ver requisitos") { showInfo("Eliminación de imagen del sistema", "No se ejecuta en esta versión. Antes de habilitarla se deberá identificar exactamente la variante y firmware, comprobar permisos de escritura, obtener una copia verificable y definir una ruta real de recuperación. Un error puede impedir el arranque o las actualizaciones.") })
        page.addView(infoCard("Restauración", "Recuperación de paquetes o componentes desde copias compatibles.", "Ver explicación") { showInfo("Restauración", "La restauración parcial puede reinstalar un paquete del sistema que siga presente. Restaurar una imagen o partición exige una copia exacta y compatible o firmware oficial. Un restablecimiento de fábrica no reconstruye por sí solo una partición del sistema modificada.") })
        page.addView(section("Herramientas"))
        page.addView(infoCard("Copias de seguridad y registro", "Diseño previsto para guardar respaldos en almacenamiento elegido y registrar cada cambio.", "Ver detalles") { showInfo("Copias y registro", "Antes de cualquier operación sensible, la app deberá verificar la copia, su integridad, el espacio disponible y el destino. El registro conservará fecha, paquete, acción, resultado y método de recuperación.") })
        page.addView(infoCard("Red, batería y rendimiento", "Diagnóstico bajo demanda, sin servicios permanentes ni optimizaciones agresivas.", "Ver alcance") { showInfo("Red y rendimiento", "Se incorporarán datos de señal y red que Android permita consultar, además de batería, temperatura y consumo. La selección manual de celda y algunos datos del módem pueden estar restringidos por el fabricante u operador.") })
        page.addView(label("Versión 0.1.0 · Modo informativo · Sin operaciones root", 12, muted, false))
        setContentView(scroll)
    }

    private fun showInfo(title: String, message: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(22))
            setBackgroundColor(paper)
        }
        root.addView(label("TEMPORARY ROOT MANAGER", 12, accent, true))
        root.addView(label(title, 25, ink, true))
        root.addView(label(message, 16, muted, false))
        val back = Button(this).apply {
            text = "Volver al panel"
            setOnClickListener { showHome() }
        }
        root.addView(back)
        setContentView(root)
    }

    private fun section(text: String) {
        val view = label(text, 19, ink, true)
        view.setPadding(0, dp(22), 0, dp(8))
        (findViewById<View>(android.R.id.content) as? LinearLayout)?.addView(view)
    }

    private fun infoCard(title: String, description: String, action: String, onClick: () -> Unit): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            setBackgroundColor(0xFFFFFFFF.toInt())
            elevation = dp(2).toFloat()
        }
        card.addView(label(title, 18, ink, true))
        card.addView(label(description, 14, muted, false))
        card.addView(Button(this).apply { text = action; setOnClickListener { onClick() } })
        val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
        card.layoutParams = params
        return card
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(5), 0, dp(7))
            gravity = Gravity.START
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
