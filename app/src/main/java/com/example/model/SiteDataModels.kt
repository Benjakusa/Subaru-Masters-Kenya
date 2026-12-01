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
    "Impreza (GC8, GG2, GH2, 22B)",
    "Forester (SF, SG, SH)",
    "Legacy & Outback (BP5, BP9, BS9)",
    "WRX / STI",
    "XV / Crosstrek",
    "Levorg",
    "BRZ",
    "Tribeca"
)

val SERVICE_CATEGORIES = listOf(
    "All",
    "Routine Maintenance & Diagnostics",
    "Engine & Transmission Specialists",
    "Suspension, Brakes & Steering",
    "Electrical & Bodywork"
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
    val version: Int = 2,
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
    val name: String = "Subaru Master Mechanics Kenya",
    val tagline: String = "Subaru general repair garage: mechanical, electrical, body works. Performance and reliability based on genuine parts and professional workmanship from experienced mechanics.",
    val logo: String = "",
    val phone: String = "+254 743 216 316",
    val localPhone: String = "0743 216 316",
    val whatsapp: String = "254743216316",
    val directWhatsappUrl: String = "https://wa.me/message/VW5URWVLQRQHC1",
    val email: String = "subarumastermechanicskenya@gmail.com",
    val location: String = "Academy Road, Lang'ata (serving Lang'ata & Karen), Nairobi, Kenya",
    val plusCode: String = "MQ73+368, Academy Road, Nairobi",
    val priceTier: String = "$$ (Mid-range / competitive independent specialist)",
    val mapEmbed: String = "https://maps.google.com/?q=MQ73%2B368,+Academy+Road,+Nairobi,+Kenya",
    val greeting: String = "Hello Subaru Master Mechanics Kenya",
    val allowSundayBooking: Boolean = false,
    val hours: List<OpeningHour> = emptyList(),
    val social: SocialLinks = SocialLinks(),
    val seoTitle: String = "Subaru Master Mechanics Kenya | Mechanical, Electrical, Bodywork & Genuine Parts",
    val seoDescription: String = "Lang'ata & Karen Subaru general repair garage in Nairobi. Genuine parts, ex-Japan engines & gearboxes, Boxer servicing, electrical & bodywork.",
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
    val facebook: String = "https://facebook.com/subarumastermechskenya",
    val facebookHandle: String = "@subarumastermechskenya",
    val instagram: String = "https://instagram.com/subaru.master.mechanics.kenya",
    val instagramHandle: String = "@subaru.master.mechanics.kenya",
    val tiktok: String = "",
    val x: String = "",
    val youtube: String = ""
)

data class StatItem(
    val label: String,
    val value: String,
    val isSample: Boolean = true
)

data class AboutContent(
    val heading: String = "Lang'ata & Karen's Dedicated Subaru General Repair Garage",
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
    val id: String = "",
    val image: String = "slot://hero_service",
    val headline: String = "",
    val text: String = "",
    val btn1Label: String = "",
    val btn1Link: String = "contact",
    val btn2Label: String = "",
    val btn2Link: String = "",
    val align: String = "start",
    val overlay: Int = 65,
    val published: Boolean = true,
    val createdBy: String = ""
)

data class ServiceItem(
    val id: String = "",
    val slug: String = "",
    val category: String = "",
    val title: String = "",
    val summary: String = "",
    val included: List<String> = emptyList(),
    val image: String = "slot://hero_service",
    val published: Boolean = true,
    val order: Int = 0,
    val createdBy: String = ""
)

data class PartCategory(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    val order: Int = 0,
    val published: Boolean = true,
    val createdBy: String = ""
)

data class PartProduct(
    val id: String = "",
    val name: String = "",
    val categoryId: String = "",
    val price: Int? = null,
    val comparePrice: Int? = null,
    val stock: Boolean = true,
    val models: List<String> = emptyList(),
    val partNumber: String = "",
    val summary: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val featured: Boolean = false,
    val published: Boolean = true,
    val created: Long = 0L,
    val createdBy: String = ""
)

data class ReviewItem(
    val id: String = "",
    val name: String = "",
    val car: String = "",
    val service: String = "General Periodic Servicing",
    val rating: Int = 5,
    val text: String = "",
    val date: String = "",
    val photo: String = "",
    val published: Boolean = true,
    val isSample: Boolean = true,
    val createdBy: String = ""
)

data class GalleryItem(
    val id: String = "",
    val image: String = "slot://workshop_bay",
    val caption: String = "",
    val category: String = "Workshop",
    val published: Boolean = true,
    val createdBy: String = ""
)

data class TeamMember(
    val id: String = "",
    val name: String = "",
    val role: String = "",
    val photo: String = "slot://hero_engine",
    val link: String = "",
    val isSample: Boolean = true,
    val published: Boolean = true,
    val createdBy: String = ""
)

data class FaqItem(
    val q: String = "",
    val a: String = ""
)

data class BookingRecord(
    val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val carModel: String = "",
    val carYear: String = "",
    val plate: String = "",
    val service: String = "",
    val preferredDate: String = "",
    val timeSlot: String = "",
    val notes: String = ""
)

data class PartsFilterState(
    val query: String = "",
    val categoryId: String? = null,
    val selectedModels: Set<String> = emptySet(),
    val maxPriceKes: Int = 250_000,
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
