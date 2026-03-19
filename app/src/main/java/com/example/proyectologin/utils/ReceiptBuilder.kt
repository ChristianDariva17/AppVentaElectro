package com.example.proyectologin.utils

import com.example.proyectologin.model.Sale
import com.example.proyectologin.utils.EscPosCommands.ALIGN_CENTER
import com.example.proyectologin.utils.EscPosCommands.ALIGN_LEFT
import com.example.proyectologin.utils.EscPosCommands.ALIGN_RIGHT
import com.example.proyectologin.utils.EscPosCommands.BOLD_OFF
import com.example.proyectologin.utils.EscPosCommands.BOLD_ON
import com.example.proyectologin.utils.EscPosCommands.DOUBLE_SIZE_OFF
import com.example.proyectologin.utils.EscPosCommands.DOUBLE_SIZE_ON
import com.example.proyectologin.utils.EscPosCommands.FEED_AND_CUT
import com.example.proyectologin.utils.EscPosCommands.INIT
import com.example.proyectologin.utils.EscPosCommands.LINE_FEED

object ReceiptBuilder {

    data class BusinessInfo(
        val name: String      = "Mi Tienda",
        val ruc: String       = "20123456789",
        val address: String   = "Av. Principal 123, Lima",
        val phone: String     = "987-654-321"
    )

    /**
     * @param sale      Datos de la venta
     * @param business  Información del negocio
     * @param paperSize 58 o 80 (mm)
     */
    fun build(
        sale: Sale,
        business: BusinessInfo = BusinessInfo(),
        paperSize: Int = 58
    ): ByteArray {

        val cols = if (paperSize == 80) EscPosCommands.COLS_80MM else EscPosCommands.COLS_58MM

        // Parsear detalle: "Mouse x2, Laptop x1"
        val items = parseDetail(sale.detail)

        // Calcular IGV (18%)
        val igvRate    = 0.18
        val baseAmount = sale.total / (1 + igvRate)
        val igv        = sale.total - baseAmount

        // Número de boleta correlativo basado en ID
        val receiptNumber = "B001-%06d".format(sale.id)

        var bytes = byteArrayOf()

        fun add(vararg parts: ByteArray) { parts.forEach { bytes += it } }
        fun text(s: String) = EscPosCommands.text(s)
        fun ln() = LINE_FEED
        fun line() = EscPosCommands.line(cols)
        fun dLine() = EscPosCommands.doubleLine(cols)
        fun row(l: String, r: String) = EscPosCommands.rowLeftRight(l, r, cols)

        // ── Encabezado ────────────────────────────────────────────
        add(INIT)
        add(ALIGN_CENTER, DOUBLE_SIZE_ON, BOLD_ON)
        add(text(business.name.uppercase()), ln())
        add(DOUBLE_SIZE_OFF, BOLD_OFF)
        add(text("RUC: ${business.ruc}"), ln())
        add(text(business.address), ln())
        add(text("Telf: ${business.phone}"), ln())
        add(dLine())

        // ── Datos de la boleta ────────────────────────────────────
        add(BOLD_ON)
        add(text("BOLETA DE VENTA ELECTRÓNICA"), ln())
        add(text(receiptNumber), ln())
        add(BOLD_OFF)
        add(text("Fecha: ${sale.date}"), ln())
        add(text("Cajero: ${sale.username}"), ln())
        add(line())

        // ── Cabecera de productos ─────────────────────────────────
        add(ALIGN_LEFT, BOLD_ON)
        add(text("DESCRIPCIÓN"), ln())
        add(row("CANT  x  P.UNIT", "TOTAL"))
        add(BOLD_OFF)
        add(line())

        // ── Items ─────────────────────────────────────────────────
        items.forEach { (product, qty) ->
            // Si el nombre es muy largo, imprimir en varias líneas
            val name = if (product.length > cols) product.take(cols-3) + "..." else product
            add(text(name), ln())
            
            val unitPrice = getUnitPrice(product, sale.total, items.size)
            val subtotalText = "S/ %.2f".format(qty * unitPrice)
            add(row("$qty  x  S/ %.2f".format(unitPrice), subtotalText))
        }

        add(line())

        // ── Totales ───────────────────────────────────────────────
        add(ALIGN_RIGHT)
        add(row("OP. GRAVADA:", "S/ %.2f".format(baseAmount)))
        add(row("I.G.V. (18%):", "S/ %.2f".format(igv)))
        add(BOLD_ON)
        add(row("TOTAL A PAGAR:", "S/ %.2f".format(sale.total)))
        add(BOLD_OFF)
        add(line())

        // ── Pago ──────────────────────────────────────────────────
        add(ALIGN_LEFT)
        add(row("MÉTODO DE PAGO:", sale.paymentMethod))
        if (sale.paymentMethod == "Efectivo") {
            add(row("EFECTIVO RECIBIDO:", "S/ %.2f".format(sale.amountPaid)))
            add(row("VUELTO:", "S/ %.2f".format(sale.change)))
        }
        add(dLine())

        // ── Pie de página ─────────────────────────────────────────
        add(ALIGN_CENTER)
        add(text("Representación impresa de la"), ln())
        add(text("Boleta de Venta Electrónica"), ln())
        add(ln())
        add(text("¡Gracias por su preferencia!"), ln())
        add(EscPosCommands.emptyLine())
        add(FEED_AND_CUT)

        return bytes
    }

    // ── Helpers privados ──────────────────────────────────────────
    private fun parseDetail(detail: String): List<Pair<String, Int>> {
        return detail.split(",").mapNotNull { item ->
            val trimmed = item.trim()
            val regex = Regex("^(.+)\\s+x(\\d+)$")
            val match = regex.find(trimmed)
            if (match != null) {
                val name = match.groupValues[1].trim()
                val qty  = match.groupValues[2].toIntOrNull() ?: 1
                Pair(name, qty)
            } else {
                Pair(trimmed, 1)
            }
        }
    }

    private fun getUnitPrice(product: String, total: Double, itemCount: Int): Double {
        // Precio unitario aproximado (si no tienes precio por item guardado)
        return if (itemCount > 0) total / itemCount else total
    }
}
