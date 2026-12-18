package cl.temporaryrootmanager

data class RootResult(val granted: Boolean, val exitCode: Int, val output: String)

object RootShell {
    fun run(command: String): RootResult = try {
        val process = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }.take(12000)
        val exit = process.waitFor()
        RootResult(exit == 0, exit, output.ifBlank { "Sin salida del comando." })
    } catch (e: Exception) {
        RootResult(false, -1, e.message ?: e.javaClass.simpleName)
    }
}
