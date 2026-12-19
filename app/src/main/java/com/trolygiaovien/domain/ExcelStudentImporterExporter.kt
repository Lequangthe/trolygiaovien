package com.trolygiaovien.domain

import com.trolygiaovien.data.local.entity.StudentEntity
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFColor
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream

data class ParsedStudent(
    val className: String,
    val studentCode: String = "",
    val fullName: String,
    val dateOfBirth: String = "",
    val gender: String = "Nam",
    val placeOfBirth: String = "",
    val ethnicity: String = "",
    val address: String = "",
    val phone: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val notes: String = ""
)

object ExcelStudentImporterExporter {

    private val HEADER_COLOR = XSSFColor(byteArrayOf(0x1F.toByte(), 0x6A.toByte(), 0x8A.toByte()), null)

    /**
     * Sinh mẫu Excel nhập danh sách học sinh nhiều lớp chuẩn (Mau_import_nhieu_lop_va_hoc_sinh.xlsx)
     */
    fun generateStudentImportTemplateXlsx(outputStream: OutputStream) {
        val workbook = XSSFWorkbook()

        // ------------------ SHEET 1: Danh sách tổng hợp ------------------
        val sheet1 = workbook.createSheet("Danh sách tổng hợp")
        sheet1.createFreezePane(0, 6) // Freeze line 6 (rows 1..6)

        // Styles
        val titleStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 13
            })
            setFillForegroundColor(HEADER_COLOR)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        val headerStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11
            })
            setFillForegroundColor(HEADER_COLOR)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        // Title Row (Row 2 -> index 2)
        val titleRow = sheet1.createRow(2)
        titleRow.heightInPoints = 30f
        val titleCell = titleRow.createCell(0)
        titleCell.setCellValue("DANH SÁCH HỌC SINH NHIỀU LỚP")
        titleCell.cellStyle = titleStyle
        sheet1.addMergedRegion(CellRangeAddress(2, 2, 0, 11))

        // Header Row (Row 5 -> index 5)
        val headers = arrayOf(
            "Lớp *", "Mã học sinh", "Họ và tên *", "Ngày sinh",
            "Giới tính", "Nơi sinh", "Dân tộc", "Chỗ ở hiện tại",
            "Số điện thoại", "Họ tên phụ huynh", "SĐT phụ huynh", "Ghi chú"
        )
        val headerRow = sheet1.createRow(5)
        headerRow.heightInPoints = 25f
        headers.forEachIndexed { col, text ->
            val cell = headerRow.createCell(col)
            cell.setCellValue(text)
            cell.cellStyle = headerStyle
        }

        // Set column widths
        val columnWidths = intArrayOf(14, 18, 28, 15, 13, 24, 15, 32, 18, 28, 18, 28)
        columnWidths.forEachIndexed { index, width ->
            sheet1.setColumnWidth(index, width * 256)
        }

        // Add 2 sample rows
        val sampleRow1 = sheet1.createRow(6)
        sampleRow1.createCell(0).setCellValue("3A6")
        sampleRow1.createCell(1).setCellValue("HS001")
        sampleRow1.createCell(2).setCellValue("Nguyễn Văn An")
        sampleRow1.createCell(3).setCellValue("15/05/2016")
        sampleRow1.createCell(4).setCellValue("Nam")
        sampleRow1.createCell(8).setCellValue("0912345678")

        val sampleRow2 = sheet1.createRow(7)
        sampleRow2.createCell(0).setCellValue("3A6")
        sampleRow2.createCell(1).setCellValue("HS002")
        sampleRow2.createCell(2).setCellValue("Trần Thị Bình")
        sampleRow2.createCell(3).setCellValue("20/10/2016")
        sampleRow2.createCell(4).setCellValue("Nữ")
        sampleRow2.createCell(8).setCellValue("0987654321")

        // ------------------ SHEET 2: Hướng dẫn ------------------
        val sheet2 = workbook.createSheet("Hướng dẫn")
        val guideLines = listOf(
            "HƯỚNG DẪN NHẬP DANH SÁCH HỌC SINH TỪ FILE EXCEL",
            "",
            "1. Quy tắc nhập khuyên dùng:",
            " - Chỉ nhập dữ liệu trong sheet 'Danh sách tổng hợp', mỗi học sinh là một dòng.",
            " - Cột 'Lớp *' và 'Họ và tên *' là BẮT BUỘC, không được đổi tên hoặc xóa 2 cột này.",
            " - Mỗi lớp hãy lặp lại tên lớp cho từng học sinh. Ứng dụng sẽ tự động ghép vào lớp đã có hoặc tạo lớp mới.",
            "",
            "2. Định dạng dữ liệu khuyên dùng:",
            " - Ngày sinh: Nên nhập dạng dd/MM/yyyy (Ví dụ: 15/05/2016).",
            " - Giới tính: Nhập 'Nam' hoặc 'Nữ'.",
            " - Số điện thoại / SĐT phụ huynh: Nên để định dạng văn bản (Text) để không bị mất số 0 ở đầu.",
            "",
            "3. Lưu ý nâng cao:",
            " - Bạn cũng có thể tách mỗi lớp thành 1 Sheet riêng (Tên Sheet = Tên Lớp) nếu không muốn dùng cột Lớp."
        )

        guideLines.forEachIndexed { rowIndex, text ->
            val row = sheet2.createRow(rowIndex)
            val cell = row.createCell(0)
            cell.setCellValue(text)
        }
        sheet2.setColumnWidth(0, 90 * 256)

        workbook.write(outputStream)
        workbook.close()
    }

    /**
     * Xuất danh sách học sinh ra file Excel (.xlsx) (Danh_sach_hoc_sinh_toan_truong.xlsx)
     */
    fun exportStudentsToXlsx(
        outputStream: OutputStream,
        studentsWithClass: List<Pair<StudentEntity, String>>
    ) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Danh sách học sinh")
        sheet.createFreezePane(0, 6)

        val titleStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 13
            })
            setFillForegroundColor(HEADER_COLOR)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        val headerStyle = workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11
            })
            setFillForegroundColor(HEADER_COLOR)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
        }

        // Title
        val titleRow = sheet.createRow(2)
        titleRow.heightInPoints = 30f
        val titleCell = titleRow.createCell(0)
        titleCell.setCellValue("DANH SÁCH HỌC SINH TOÀN TRƯỜNG")
        titleCell.cellStyle = titleStyle
        sheet.addMergedRegion(CellRangeAddress(2, 2, 0, 12))

        // Headers (13 columns: STT + 12 columns)
        val headers = arrayOf(
            "STT", "Lớp", "Mã học sinh", "Họ và tên", "Ngày sinh",
            "Giới tính", "Nơi sinh", "Dân tộc", "Chỗ ở hiện tại",
            "Số điện thoại", "Họ tên phụ huynh", "SĐT phụ huynh", "Ghi chú"
        )
        val headerRow = sheet.createRow(5)
        headerRow.heightInPoints = 25f
        headers.forEachIndexed { col, text ->
            val cell = headerRow.createCell(col)
            cell.setCellValue(text)
            cell.cellStyle = headerStyle
        }

        val columnWidths = intArrayOf(8, 14, 18, 28, 15, 13, 24, 15, 32, 18, 28, 18, 28)
        columnWidths.forEachIndexed { index, width ->
            sheet.setColumnWidth(index, width * 256)
        }

        // Data rows
        studentsWithClass.forEachIndexed { index, (student, className) ->
            val row = sheet.createRow(6 + index)
            row.createCell(0).setCellValue((index + 1).toDouble())
            row.createCell(1).setCellValue(className)
            row.createCell(2).setCellValue(student.studentCode)
            row.createCell(3).setCellValue(student.fullName)
            row.createCell(4).setCellValue(student.dateOfBirth)
            row.createCell(5).setCellValue(student.gender)
            row.createCell(6).setCellValue(student.placeOfBirth)
            row.createCell(7).setCellValue(student.ethnicity)
            row.createCell(8).setCellValue(student.address)
            row.createCell(9).setCellValue(student.phone)
            row.createCell(10).setCellValue(student.parentName)
            row.createCell(11).setCellValue(student.parentPhone)
            row.createCell(12).setCellValue(student.notes)
        }

        workbook.write(outputStream)
        workbook.close()
    }

    /**
     * Đọc tệp Excel (.xlsx) danh sách học sinh
     */
    fun parseStudentsFromXlsx(inputStream: InputStream): List<ParsedStudent> {
        val workbook = XSSFWorkbook(inputStream)
        val result = mutableListOf<ParsedStudent>()

        val sheetCount = workbook.numberOfSheets
        for (i in 0 until sheetCount) {
            val sheet = workbook.getSheetAt(i)
            val sheetName = sheet.sheetName.trim()

            // Skip guide sheet
            if (sheetName.contains("Hướng dẫn", ignoreCase = true)) continue

            val firstRow = sheet.getRow(5) ?: sheet.getRow(0) ?: continue
            var classColIdx = -1
            var codeColIdx = -1
            var nameColIdx = -1
            var dobColIdx = -1
            var genderColIdx = -1
            var placeColIdx = -1
            var ethColIdx = -1
            var addrColIdx = -1
            var phoneColIdx = -1
            var pNameColIdx = -1
            var pPhoneColIdx = -1
            var notesColIdx = -1

            var headerRowIdx = 5
            var foundHeader = false

            // Try header row 5, then fallback row 0
            for (r in listOf(5, 0, 1, 2, 3, 4, 6)) {
                val rRow = sheet.getRow(r) ?: continue
                for (c in 0 until rRow.lastCellNum) {
                    val cellVal = rRow.getCell(c)?.toString()?.trim()?.lowercase() ?: ""
                    if (cellVal.contains("họ và tên") || cellVal.contains("ho va ten")) {
                        headerRowIdx = r
                        foundHeader = true
                        break
                    }
                }
                if (foundHeader) break
            }

            val targetHeaderRow = sheet.getRow(headerRowIdx) ?: continue
            for (c in 0 until targetHeaderRow.lastCellNum.toInt()) {
                val txt = targetHeaderRow.getCell(c)?.toString()?.trim()?.lowercase() ?: ""
                when {
                    txt.contains("lớp") || txt.contains("lop") -> classColIdx = c
                    txt.contains("mã") || txt.contains("ma hs") -> codeColIdx = c
                    txt.contains("họ và tên") || txt.contains("ho va ten") -> nameColIdx = c
                    txt.contains("ngày sinh") || txt.contains("ngay sinh") -> dobColIdx = c
                    txt.contains("giới tính") || txt.contains("gioi tinh") -> genderColIdx = c
                    txt.contains("nơi sinh") || txt.contains("noi sinh") -> placeColIdx = c
                    txt.contains("dân tộc") || txt.contains("dan toc") -> ethColIdx = c
                    txt.contains("chỗ ở") || txt.contains("dia chi") || txt.contains("địa chỉ") -> addrColIdx = c
                    txt.contains("sđt học sinh") || (txt.contains("số điện thoại") && !txt.contains("phụ huynh")) -> phoneColIdx = c
                    txt.contains("họ tên phụ huynh") || txt.contains("phụ huynh") && !txt.contains("sđt") -> pNameColIdx = c
                    txt.contains("sđt phụ huynh") || txt.contains("sđt ph") -> pPhoneColIdx = c
                    txt.contains("ghi chú") || txt.contains("ghi chu") -> notesColIdx = c
                }
            }

            if (nameColIdx == -1) {
                nameColIdx = if (classColIdx == 0) 2 else 1
            }

            val startRow = headerRowIdx + 1
            for (r in startRow..sheet.lastRowNum) {
                val row = sheet.getRow(r) ?: continue
                val fullName = row.getCell(nameColIdx)?.toString()?.trim() ?: ""
                if (fullName.isEmpty()) continue

                val rowClassName = if (classColIdx != -1) {
                    row.getCell(classColIdx)?.toString()?.trim() ?: ""
                } else ""

                val effectiveClass = when {
                    rowClassName.isNotEmpty() -> rowClassName
                    sheetName != "Danh sách tổng hợp" && sheetName.isNotEmpty() -> sheetName
                    else -> "Lớp 3A6"
                }

                val code = if (codeColIdx != -1) row.getCell(codeColIdx)?.toString()?.trim() ?: "" else ""
                val dob = if (dobColIdx != -1) row.getCell(dobColIdx)?.toString()?.trim() ?: "" else ""
                val gender = if (genderColIdx != -1) row.getCell(genderColIdx)?.toString()?.trim() ?: "Nam" else "Nam"
                val place = if (placeColIdx != -1) row.getCell(placeColIdx)?.toString()?.trim() ?: "" else ""
                val eth = if (ethColIdx != -1) row.getCell(ethColIdx)?.toString()?.trim() ?: "" else ""
                val addr = if (addrColIdx != -1) row.getCell(addrColIdx)?.toString()?.trim() ?: "" else ""
                val phone = if (phoneColIdx != -1) row.getCell(phoneColIdx)?.toString()?.trim() ?: "" else ""
                val pName = if (pNameColIdx != -1) row.getCell(pNameColIdx)?.toString()?.trim() ?: "" else ""
                val pPhone = if (pPhoneColIdx != -1) row.getCell(pPhoneColIdx)?.toString()?.trim() ?: "" else ""
                val notes = if (notesColIdx != -1) row.getCell(notesColIdx)?.toString()?.trim() ?: "" else ""

                result.add(
                    ParsedStudent(
                        className = effectiveClass,
                        studentCode = code,
                        fullName = fullName,
                        dateOfBirth = dob,
                        gender = gender,
                        placeOfBirth = place,
                        ethnicity = eth,
                        address = addr,
                        phone = phone,
                        parentName = pName,
                        parentPhone = pPhone,
                        notes = notes
                    )
                )
            }
        }

        workbook.close()
        return result
    }

    /**
     * Đọc tệp CSV danh sách học sinh
     */
    fun parseStudentsFromCsv(inputStream: InputStream): List<ParsedStudent> {
        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
        val lines = reader.readLines()
        if (lines.size <= 1) return emptyList()

        val result = mutableListOf<ParsedStudent>()
        lines.drop(1).forEach { line ->
            val parts = line.split(",")
            if (parts.size >= 3) {
                val className = parts.getOrNull(0)?.trim() ?: "Lớp 3A6"
                val code = parts.getOrNull(1)?.trim() ?: ""
                val name = parts.getOrNull(2)?.trim() ?: ""
                if (name.isNotEmpty()) {
                    result.add(
                        ParsedStudent(
                            className = if (className.startsWith("STT") || className.all { it.isDigit() }) "Lớp 3A6" else className,
                            studentCode = code,
                            fullName = name,
                            gender = parts.getOrNull(3)?.trim() ?: "Nam",
                            dateOfBirth = parts.getOrNull(4)?.trim() ?: "",
                            parentPhone = parts.getOrNull(5)?.trim() ?: ""
                        )
                    )
                }
            }
        }
        return result
    }
}
