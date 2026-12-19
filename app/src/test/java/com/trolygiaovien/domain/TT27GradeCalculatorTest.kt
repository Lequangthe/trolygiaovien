package com.trolygiaovien.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TT27GradeCalculatorTest {

    @Test
    fun calculateSubjectLevel_highScore_returnsT() {
        val level = TT27GradeCalculator.calculateSubjectLevel(9.5)
        assertEquals("T", level)
    }

    @Test
    fun calculateSubjectLevel_passingScore_returnsH() {
        val level = TT27GradeCalculator.calculateSubjectLevel(7.0)
        assertEquals("H", level)
    }

    @Test
    fun calculateSubjectLevel_failingScore_returnsC() {
        val level = TT27GradeCalculator.calculateSubjectLevel(4.0)
        assertEquals("C", level)
    }

    @Test
    fun calculateBehaviorLevel_highAverage_returnsT() {
        val level = TT27GradeCalculator.calculateBehaviorLevel(9.0)
        assertEquals("T", level)
    }

    @Test
    fun calculateBehaviorLevel_passingAverage_returnsD() {
        val level = TT27GradeCalculator.calculateBehaviorLevel(6.5)
        assertEquals("Đ", level)
    }
}
