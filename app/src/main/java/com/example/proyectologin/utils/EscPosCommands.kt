package com.example.proyectologin.utils

object EscPosCommands {

    // ── Comandos básicos ──────────────────────────────────────────
    val INIT             = byteArrayOf(0x1B, 0x40)           // Inicializar
    val LINE_FEED        = byteArrayOf(0x0A)                  // Salto de línea
    val CUT_PAPER        = byteArrayOf(0x1D, 0x56, 0x41, 0x00) // Cortar papel
    val FEED_AND_CUT     = byteArrayOf(0x1D, 0x56, 0x42, 0x03) // Avanzar y cortar

    // ── Alineación ────────────────────────────────────────────────
    val ALIGN_LEFT       = byteArrayOf(0x1B, 0x61, 0x00)
    val ALIGN_CENTER     = byteArrayOf(0x1B, 0x61, 0x01)
    val ALIGN_RIGHT      = byteArrayOf(0x1B, 0x61, 0x02)

    // ── Estilo de texto ───────────────────────────────────────────
    val BOLD_ON          = byteArrayOf(0x1B, 0x45, 0x01)
    val BOLD_OFF         = byteArrayOf(0x1B, 0x45, 0x00)
    val DOUBLE_SIZE_ON   = byteArrayOf(0x1D, 0x21, 0x11)     // Doble ancho y alto
    val DOUBLE_SIZE_OFF  = byteArrayOf(0x1D, 0x21, 0x00)
    val UNDERLINE_ON     = byteArrayOf(0x1B, 0x2D, 0x01)
    val UNDERLINE_OFF    = byteArrayOf(0x1B, 0x2D, 0x00)

    // ── Ancho de papel (columnas de caracteres) ───────────────────
    const val COLS_58MM  = 32   // ~32 caracteres por línea en 58mm
    const val COLS_80MM  = 48   // ~48 caracteres por línea en 80mm

    // ── Helpers ───────────────────────────────────────────────────
    fun text(content: String): ByteArray = content.toByteArray(Charsets.UTF_8)

    fun line(cols: Int = COLS_58MM): ByteArray =
        text("-".repeat(cols)) + LINE_FEED

    fun doubleLine(cols: Int = COLS_58MM): ByteArray =
        text("=".repeat(cols)) + LINE_FEED

    /**
     * Línea con texto izquierdo y derecho justificados
     * Ej: "Producto A         S/ 10.00"
     */
    fun rowLeftRight(left: String, right: String, cols: Int = COLS_58MM): ByteArray {
        val spaces = cols - left.length - right.length
        val padding = if (spaces > 0) " ".repeat(spaces) else " "
        return text("$left$padding$right") + LINE_FEED
    }

    fun emptyLine(): ByteArray = LINE_FEED
}
