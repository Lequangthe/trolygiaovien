package com.trolygiaovien.domain

object ReportSignatureHelper {
    const val SIGNATURE_WIDTH = 240
    const val SIGNATURE_HEIGHT = 160
    const val DEFAULT_SIGNATURE_NAME = "Chữ ký Thầy Thế (GVCN Lớp 3A6)"

    fun getSignatureSpecInfo(): String {
        return "Định dạng: PNG 240x160 px • Nền trong suốt (Transparent PNG) • Chèn tự động vào PDF/JPG báo cáo"
    }
}
