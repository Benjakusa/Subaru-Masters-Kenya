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
    assertEquals(11, seed.services.size)
    assertEquals(8, seed.faq.size)
    assertEquals("Subaru Master Mechanics Kenya", seed.site.name)
    assertEquals("MQ73+368, Academy Road, Nairobi", seed.site.plusCode)
    assertEquals("https://wa.me/message/VW5URWVLQRQHC1", seed.site.directWhatsappUrl)
    assertEquals(SmkUtils.sha256("@Kisumu2010"), SeedData.DEFAULT_ADMIN_HASH)
    assertEquals("", seed.site.adminHash)

    val firstProduct = seed.products.first()
    val whatsappMsg = SmkUtils.buildProductWhatsAppMessage(firstProduct, "Engine & Cooling")
    assertTrue(whatsappMsg.contains(firstProduct.name))
  }
}
