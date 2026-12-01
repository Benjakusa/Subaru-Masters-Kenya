package com.example

import com.example.data.SeedData
import com.example.utils.SmkUtils
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun kenyanPhoneNormalization_acceptsExpectedFormats() {
    assertEquals("254743216316", SmkUtils.normalizeKenyanPhone("0743216316"))
    assertEquals("254743216316", SmkUtils.normalizeKenyanPhone("+254 743 216 316"))
    assertEquals("254112345678", SmkUtils.normalizeKenyanPhone("0112345678"))
    assertNull(SmkUtils.normalizeKenyanPhone("12345"))
  }

  @Test
  fun kesFormatting_andSeedIntegrity_areValid() {
    assertEquals("KES 6,500", SmkUtils.formatKes(6500))
    assertEquals("Ask for price", SmkUtils.formatKes(null))

    val seed = SeedData.create()
    assertEquals(18, seed.products.size)
    assertEquals(8, seed.categories.size)
    assertEquals(10, seed.services.size)
    assertEquals(8, seed.faq.size)
    assertEquals(SmkUtils.sha256("subaru254"), seed.site.adminHash)
  }
}
