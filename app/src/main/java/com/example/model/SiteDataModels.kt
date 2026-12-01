package com.example.model

enum class AppPage(val route: String, val label: String) {
    HOME("home", "Home"),
    ABOUT("about", "About"),
    SERVICES("services", "Services"),
    PARTS("parts", "Parts"),
    REVIEWS("reviews", "Reviews"),
    CONTACT("contact", "Contact"),
    ADMIN("admin", "Admin")
}

val SUBARU_MODELS = listOf(
    "Impreza",
    "WRX/STI",
    "Forester",
    "Legacy",
    "Outback",
    "XV/Crosstrek",
    "Levorg",
    "BRZ",
    "Tribeca"
)

val SERVICE_CATEGORIES = listOf(
    "All",
    "Maintenance",
    "Mechanical",
    "Electrical",
    "Performance",
    "Body"
)

val GALLERY_CATEGORIES = listOf(
    "All",
    "Engine",
    "Bodywork",
    "Parts",
    "Workshop"
)

enum class PartsSortOrder(val label: String) {
    NEWEST("Newest"),
    PRICE_LOW_HIGH("Price: Low–High"),
    PRICE_HIGH_LOW("Price: High–Low"),
    NAME_ASC("Name: A–Z")
}

data class SiteData(
    val version: Int = 1,
    val site: SiteConfig = SiteConfig(),
    val about: AboutContent = AboutContent(),
    val slides: List<HeroSlide> = emptyList(),
    val services: List<ServiceItem> = emptyList(),
    val categories: List<PartCategory> = emptyList(),
    val products: List<PartProduct> = emptyList(),
    val reviews: List<ReviewItem> = emptyList(),
    val gallery: List<GalleryItem> = emptyList(),
    val team: List<TeamMember> = emptyList(),
    val faq: List<FaqItem> = emptyList()
)

data class SiteConfig(
    val name: String = "Subaru Mechanics Kenya",
    val tagline: String = "Boxer Engine, AWD & Spare Parts Specialists",
    val logo: String = "",
    val phone: String = "+254 743 216 316",
    val whatsapp: String = "254743216316",
    val email: String = "service@subarumechanics.co.ke",
    val location: String = "Nairobi, Kenya",
    val mapEmbed: String = "https://maps.google.com/?q=Nairobi,+Kenya",
    val greeting: String = "Hello Subaru Mechanics Kenya",
    val allowSundayBooking: Boolean = false,
    val hours: List<OpeningHour> = emptyList(),
    val social: SocialLinks = SocialLinks(),
    val seoTitle: String = "Subaru Mechanics Kenya | Servicing, Repairs & Spare Parts",
    val seoDescription: String = "Trusted Subaru specialists in Nairobi, Kenya for Boxer servicing, diagnostics, CVT repairs, and genuine spare parts.",
    val adminHash: String = "",
    val stats: List<StatItem> = emptyList()
)

data class OpeningHour(
    val day: String,
    val open: String,
    val close: String,
    val closed: Boolean = false
)

data class SocialLinks(
    val facebook: String = "https://facebook.com",
    val instagram: String = "https://instagram.com",
    val tiktok: String = "https://tiktok.com",
    val x: String = "https://x.com",
    val youtube: String = "https://youtube.com"
)

data class StatItem(
    val label: String,
    val value: String,
    val isSample: Boolean = true
)

data class AboutContent(
    val heading: String = "Dedicated to Every Subaru on Kenyan Roads",
    val story: String = "",
    val mission: String = "",
    val vision: String = "",
    val values: List<ValueItem> = emptyList(),
    val models: List<String> = SUBARU_MODELS
)

data class ValueItem(
    val title: String,
    val text: String
)

data class HeroSlide(
    val id: String,
    val image: String,
    val headline: String,
    val text: String,
    val btn1Label: String,
    val btn1Link: String,
    val btn2Label: String = "",
    val btn2Link: String = "",
    val align: String = "start",
    val overlay: Int = 65,
    val published: Boolean = true
)

data class ServiceItem(
    val id: String,
    val slug: String,
    val category: String,
    val title: String,
    val summary: String,
    val included: List<String>,
    val image: String,
    val published: Boolean = true,
    val order: Int = 0
)

data class PartCategory(
    val id: String,
    val slug: String,
    val name: String,
    val order: Int = 0
)

data class PartProduct(
    val id: String,
    val name: String,
    val categoryId: String,
    val price: Int?, // null => "Ask for price"
    val comparePrice: Int? = null,
    val stock: Boolean = true,
    val models: List<String> = emptyList(),
    val partNumber: String = "",
    val summary: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val featured: Boolean = false,
    val published: Boolean = true,
    val created: Long = 0L
)

data class ReviewItem(
    val id: String,
    val name: String,
    val car: String,
    val service: String = "Full Service",
    val rating: Int = 5,
    val text: String,
    val date: String,
    val photo: String = "",
    val published: Boolean = true,
    val isSample: Boolean = true
)

data class GalleryItem(
    val id: String,
    val image: String,
    val caption: String,
    val category: String
)

data class TeamMember(
    val id: String,
    val name: String,
    val role: String,
    val photo: String,
    val link: String = "",
    val isSample: Boolean = true
)

data class FaqItem(
    val q: String,
    val a: String
)

data class PartsFilterState(
    val query: String = "",
    val categoryId: String? = null,
    val selectedModels: Set<String> = emptySet(),
    val maxPriceKes: Int = 120_000,
    val inStockOnly: Boolean = false,
    val sortOrder: PartsSortOrder = PartsSortOrder.NEWEST,
    val page: Int = 1
)

enum class AdminSection(val label: String) {
    DASHBOARD("Dashboard"),
    SLIDES("Hero Slides"),
    SERVICES("Services"),
    CATEGORIES("Categories"),
    PRODUCTS("Products"),
    REVIEWS("Reviews"),
    GALLERY("Gallery"),
    TEAM("Team"),
    ABOUT("About & Stats"),
    SETTINGS("Site Settings"),
    BACKUP("Backup & Export")
}
