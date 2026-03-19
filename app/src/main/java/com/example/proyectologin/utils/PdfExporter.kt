package com.example.proyectologin.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.proyectologin.model.Sale
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val PAGE_WIDTH  = 595   // A4 en puntos
    private const val PAGE_HEIGHT = 842
    private const val MARGIN      = 40f

    fun exportSalesToPdf(context: Context, sales: List<Sale>, username: String): File? {
        return try {
            val document = PdfDocument()
            var pageNumber = 1
            var yPosition  = 0f
            var canvas: Canvas
            var page: PdfDocument.Page

            // ── Funciones internas ───────────────────────────────
            fun newPage(): Pair<PdfDocument.Page, Canvas> {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber++).create()
                val p = document.startPage(pageInfo)
                return Pair(p, p.canvas)
            }

            fun drawHeader(c: Canvas) {
                // Fondo del header
                val bgPaint = Paint().apply { color = Color.parseColor("#6C3FC8") }
                c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 80f, bgPaint)

                // Título
                val titlePaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 22f
                    isFakeBoldText = true
                }
                c.drawText("Historial de Ventas", MARGIN, 45f, titlePaint)

                // Subtítulo
                val subPaint = Paint().apply {
                    color = Color.parseColor("#E0E0E0")
                    textSize = 12f
                }
                val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                c.drawText("Usuario: $username  |  Generado: $date", MARGIN, 65f, subPaint)
            }

            fun drawTableHeader(c: Canvas, y: Float): Float {
                val bgPaint = Paint().apply { color = Color.parseColor("#F3E5F5") }
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f, bgPaint)

                val paint = Paint().apply {
                    color = Color.parseColor("#4A148C")
                    textSize = 11f
                    isFakeBoldText = true
                }
                c.drawText("#",        MARGIN + 5f,      y + 18f, paint)
                c.drawText("Fecha",    MARGIN + 25f,     y + 18f, paint)
                c.drawText("Detalle",  MARGIN + 135f,    y + 18f, paint)
                c.drawText("Total",    PAGE_WIDTH - 90f, y + 18f, paint)
                return y + 32f
            }

            // ── Primera página ───────────────────────────────────
            var (currentPage, currentCanvas) = newPage()
            drawHeader(currentCanvas)
            yPosition = 100f
            yPosition = drawTableHeader(currentCanvas, yPosition)

            val rowPaintAlt  = Paint().apply { color = Color.parseColor("#FAFAFA") }
            val rowPaintNorm = Paint().apply { color = Color.WHITE }
            val textPaint    = Paint().apply { color = Color.parseColor("#212121"); textSize = 10f }
            val totalPaint   = Paint().apply { color = Color.parseColor("#6C3FC8"); textSize = 10f; isFakeBoldText = true }
            val linePaint    = Paint().apply { color = Color.parseColor("#E0E0E0"); strokeWidth = 0.5f }

            sales.forEachIndexed { index, sale ->
                // Nueva página si no hay espacio
                if (yPosition > PAGE_HEIGHT - 80f) {
                    document.finishPage(currentPage)
                    val (np, nc) = newPage()
                    currentPage   = np
                    currentCanvas = nc
                    drawHeader(currentCanvas)
                    yPosition = 100f
                    yPosition = drawTableHeader(currentCanvas, yPosition)
                }

                // Fila alternada
                val bg = if (index % 2 == 0) rowPaintNorm else rowPaintAlt
                currentCanvas.drawRect(MARGIN, yPosition, PAGE_WIDTH - MARGIN, yPosition + 25f, bg)

                // Truncar detalle si es muy largo
                val detalle = if (sale.detail.length > 30) sale.detail.take(30) + "…" else sale.detail

                currentCanvas.drawText("${index + 1}",       MARGIN + 5f,      yPosition + 16f, textPaint)
                currentCanvas.drawText(sale.date,            MARGIN + 25f,     yPosition + 16f, textPaint)
                currentCanvas.drawText(detalle,              MARGIN + 135f,    yPosition + 16f, textPaint)
                currentCanvas.drawText("S/ %.2f".format(sale.total), PAGE_WIDTH - 90f, yPosition + 16f, totalPaint)

                // Línea divisora
                currentCanvas.drawLine(MARGIN, yPosition + 25f, PAGE_WIDTH - MARGIN, yPosition + 25f, linePaint)
                yPosition += 26f
            }

            // ── Total general ────────────────────────────────────
            yPosition += 10f
            val totalGeneral = sales.sumOf { it.total }
            val totalBgPaint = Paint().apply { color = Color.parseColor("#6C3FC8") }
            currentCanvas.drawRect(MARGIN, yPosition, PAGE_WIDTH - MARGIN, yPosition + 30f, totalBgPaint)

            val totalTextPaint = Paint().apply {
                color = Color.WHITE; textSize = 12f; isFakeBoldText = true
            }
            currentCanvas.drawText(
                "TOTAL GENERAL: S/ %.2f  (${sales.size} ventas)".format(totalGeneral),
                MARGIN + 10f, yPosition + 20f, totalTextPaint
            )

            document.finishPage(currentPage)

            // ── Guardar archivo ──────────────────────────────────
            val fileName = "Ventas_${username}_${System.currentTimeMillis()}.pdf"
            val file = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                fileName
            )
            document.writeTo(FileOutputStream(file))
            document.close()
            file

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
