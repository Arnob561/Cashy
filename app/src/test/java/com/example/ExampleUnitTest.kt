package com.example

import com.example.util.CurrencyFormatter
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun bdtCurrencyFormatsCorrectly() {
    assertEquals("৳", CurrencyFormatter.symbolFor("BDT"))
    assertEquals("৳1,250.50", CurrencyFormatter.format(1250.5, "BDT"))
    assertEquals("৳ 1,250.50", CurrencyFormatter.format(1250.5, "BDT", withSpaceAfterSymbol = true))
  }
}
