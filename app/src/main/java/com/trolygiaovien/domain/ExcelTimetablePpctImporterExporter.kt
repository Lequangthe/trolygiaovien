package com.trolygiaovien.domain

import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFColor
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream
import java.io.OutputStream

data class ParsedTimetableEntry(
    val dayOfWeek: String, // "Thứ 2", "Thứ 3", ...
    val session: String,   // "Sáng", "Chiều"
    val period: Int,       // 1..5
    val subject: String,
    val className: String
)

data class ParsedPpctEntry(
    val index: Int,
    val week: String,
    val periodPpct: String,
    val lessonName: String,
    val notes: String
)

object ExcelTimetablePpctImporterExporter {

    private val PPCT_HEADER_COLOR = XSSFColor(byteArrayOf(0xE2.toByte(), 0xF0.toByte(), 0xD9.toByte()), null)

    /**
     * Sinh mẫu TKB cá nhân (.xlsx) khung 60 dòng điền sẵn (Mau_TKB_ca_nhan.xlsx)
     */
    fun generatePersonalTimetableTemplateXlsx(outputStream: OutputStream) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("TKB_CA_NHAN")

        val headerStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 11
            })
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        // Header
        val headerRow = sheet.createRow(0)
        headerRow.heightInPoints = 25f
        val headers = arrayOf("THỨ", "BUỔI", "TIẾT", "MÔN", "LỚP")
        headers.forEachIndexed { col, text ->
            val cell = headerRow.createCell(col)
            cell.setCellValue(text)
            cell.cellStyle = headerStyle
        }

        // 60 framed rows: Thứ 2..7 x Buổi Sáng/Chiều x Tiết 1..5
        var current = 1
        for (day in 2..7) {
            val dayName = "Thứ $day"
            for (session in listOf("Sáng", "Chiều")) {
                for (period in 1..5) {
                    val row = sheet.createRow(current++)
                    row.createCell(0).setCellValue(dayName)
                    row.createCell(1).setCellValue(session)
                    row.createCell(2).setCellValue(period.toDouble())
                    row.createCell(3).setCellValue("")
                    row.createCell(4).setCellValue("")
                }
            }
        }

        val widths = intArrayOf(12, 12, 10, 28, 16)
        widths.forEachIndexed { i, w -> sheet.setColumnWidth(i, w * 256) }

        workbook.write(outputStream)
        workbook.close()
    }

    /**
     * Đọc tệp TKB cá nhân từ Excel
     */
    fun parsePersonalTimetableXlsx(inputStream: InputStream): List<ParsedTimetableEntry> {
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheet("TKB_CA_NHAN") ?: workbook.getSheetAt(0)
        val result = mutableListOf<ParsedTimetableEntry>()

        val firstRow = sheet.getRow(0) ?: return emptyList()
        val startRow = 1
        for (r in startRow..sheet.lastRowNum) {
            val row = sheet.getRow(r) ?: continue
            val day = row.getCell(0)?.toString()?.trim() ?: ""
            val session = row.getCell(1)?.toString()?.trim() ?: ""
            val periodDouble = row.getCell(2)?.numericCellValue ?: 0.0
            val period = if (periodDouble > 0) periodDouble.toInt() else row.getCell(2)?.toString()?.toIntOrNull() ?: 0
            val subject = row.getCell(3)?.toString()?.trim() ?: ""
            val className = row.getCell(4)?.toString()?.trim() ?: ""

            if (subject.isNotEmpty()) {
                result.add(
                    ParsedTimetableEntry(
                        dayOfWeek = day,
                        session = session,
                        period = period,
                        subject = subject,
                        className = className
                    )
                )
            }
        }

        workbook.close()
        return result
    }

    /**
     * Sinh mẫu PPCT (.xlsx) khung 200 dòng điền sẵn (Mau_nhap_PPCT.xlsx)
     */
    fun generatePpctTemplateXlsx(outputStream: OutputStream) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("PPCT")
        sheet.createFreezePane(0, 6)

        val headerStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 11
            })
            setFillForegroundColor(PPCT_HEADER_COLOR)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        // Title Rows
        val r1 = sheet.createRow(1)
        r1.createCell(0).setCellValue("TRƯỜNG: ...........................................")

        val r3 = sheet.createRow(3)
        r3.createCell(0).setCellValue("BẢNG PHÂN PHỐI CHƯƠNG TRÌNH")

        val r4 = sheet.createRow(4)
        r4.createCell(0).setCellValue("Môn: ........................ Phân môn: ........................ Lớp: .........")

        // Header Row 5 (index 5 -> Row 6)
        val headers = arrayOf("TT", "Tuần", "Tiết PPCT", "Tên bài học", "Ghi chú")
        val headerRow = sheet.createRow(5)
        headerRow.heightInPoints = 25f
        headers.forEachIndexed { col, text ->
            val cell = headerRow.createCell(col)
            cell.setCellValue(text)
            cell.cellStyle = headerStyle
        }

        // 200 framed rows
        for (i in 1..200) {
            val row = sheet.createRow(5 + i)
            row.createCell(0).setCellValue(i.toDouble())
            row.createCell(1).setCellValue("Tuần ${((i - 1) / 5) + 1}")
            row.createCell(2).setCellValue(i.toDouble())
            row.createCell(3).setCellValue("")
            row.createCell(4).setCellValue("")
        }

        val widths = intArrayOf(8, 12, 15, 52, 28)
        widths.forEachIndexed { idx, w -> sheet.setColumnWidth(idx, w * 256) }

        workbook.write(outputStream)
        workbook.close()
    }

    /**
     * Đọc tệp PPCT từ Excel
     */
    fun parsePpctXlsx(inputStream: InputStream): List<ParsedPpctEntry> {
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheet("PPCT") ?: workbook.getSheetAt(0)
        val result = mutableListOf<ParsedPpctEntry>()

        for (r in 6..sheet.lastRowNum) {
            val row = sheet.getRow(r) ?: continue
            val tt = row.getCell(0)?.numericCellValue?.toInt() ?: r - 5
            val week = row.getCell(1)?.toString()?.trim() ?: ""
            val period = row.getCell(2)?.toString()?.trim() ?: ""
            val lessonName = row.getCell(3)?.toString()?.trim() ?: ""
            val notes = row.getCell(4)?.toString()?.trim() ?: ""

            if (lessonName.isNotEmpty()) {
                result.add(
                    ParsedPpctEntry(
                        index = tt,
                        week = week,
                        periodPpct = period,
                        lessonName = lessonName,
                        notes = notes
                    )
                )
            }
        }

        workbook.close()
        return result
    }
}
