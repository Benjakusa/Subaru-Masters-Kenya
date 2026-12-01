package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

object SmkUtils {
    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().take(8)}"

    fun slugify(input: String): String =
        input.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "item" }

    fun formatKes(price: Int?): String {
        if (price == null || price <= 0) return "Ask for price"
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(price)
        return "KES $formatted"
    }

    fun normalizeKenyanPhone(raw: String): String? {
        val cleaned = raw.replace(Regex("[\\s\\-()]"), "")
        return when {
            Regex("^\\+254[71]\\d{8}$").matches(cleaned) -> cleaned.removePrefix("+")
            Regex("^254[71]\\d{8}$").matches(cleaned) -> cleaned
            Regex("^0[71]\\d{8}$").matches(cleaned) -> "254" + cleaned.drop(1)
            else -> null
        }
    }

    fun isValidWhatsAppDigits(raw: String): Boolean =
        Regex("^254[71]\\d{8}$").matches(raw.trim())

    fun isSafeUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.isEmpty() ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("slot://", ignoreCase = true) ||
            trimmed.startsWith("local://", ignoreCase = true) ||
            trimmed.startsWith("data:image/", ignoreCase = true)
    }

    fun buildWhatsAppUrl(whatsappDigits: String, message: String): String {
        val cleanDigits = whatsappDigits.filter { it.isDigit() }.ifEmpty { "254743216316" }
        return "https://wa.me/$cleanDigits?text=${Uri.encode(message)}"
    }

    fun openDirectWhatsAppLink(context: Context, directUrl: String, fallbackDigits: String, message: String) {
        val trimmed = directUrl.trim()
        if (trimmed.startsWith("https://wa.me/", ignoreCase = true) && message.isBlank()) {
            openExternalUrl(context, trimmed)
        } else if (message.isNotBlank()) {
            openWhatsApp(context, fallbackDigits, message)
        } else {
            openWhatsApp(context, fallbackDigits, "Hello Subaru Master Mechanics Kenya")
        }
    }

    fun openWhatsApp(context: Context, whatsappDigits: String, message: String) {
        val url = buildWhatsAppUrl(whatsappDigits, message)
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            copyToClipboard(context, "WhatsApp Message", message)
            Toast.makeText(
                context,
                "Could not open WhatsApp. Message copied to clipboard.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun dialPhone(context: Context, phone: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
        }.onFailure {
            copyToClipboard(context, "Phone", phone)
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            Toast.makeText(context, "Invalid link URL.", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
        }.onFailure {
            Toast.makeText(context, "No browser available to open link.", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }

    fun buildProductWhatsAppMessage(product: PartProduct, categoryName: String): String {
        val priceText = formatKes(product.price)
        val deepLink = "https://subarumechanics.co.ke/#/parts?product=${product.id}"
        return buildString {
            appendLine("Hello Subaru Master Mechanics Kenya, I'm interested in this part:")
            appendLine("• Part: ${product.name}")
            appendLine("• Category: $categoryName")
            appendLine("• Price: $priceText")
            appendLine("• Link: $deepLink")
            append("Is it available? Please advise on delivery.")
        }
    }

    fun buildBookingWhatsAppMessage(
        name: String,
        phoneNormalized: String,
        model: String,
        year: String,
        plate: String,
        service: String,
        date: String,
        slot: String,
        notes: String
    ): String {
        val carLine = listOf(model, year, plate.trim()).filter { it.isNotEmpty() }.joinToString(" ")
        return buildString {
            appendLine("Hello Subaru Master Mechanics Kenya, I'd like to book a service.")
            appendLine("Name: $name")
            appendLine("Phone: +$phoneNormalized")
            appendLine("Car: $carLine")
            appendLine("Service: $service")
            appendLine("Preferred: $date, $slot")
            append("Notes: ${notes.ifBlank { "None" }}")
        }
    }
}

object SiteJsonCodec {
    fun encode(data: SiteData): String {
        val root = JSONObject()
        root.put("version", data.version)

        val siteObj = JSONObject().apply {
            put("name", data.site.name)
            put("tagline", data.site.tagline)
            put("logo", data.site.logo)
            put("phone", data.site.phone)
            put("localPhone", data.site.localPhone)
            put("whatsapp", data.site.whatsapp)
            put("directWhatsappUrl", data.site.directWhatsappUrl)
            put("email", data.site.email)
            put("location", data.site.location)
            put("plusCode", data.site.plusCode)
            put("priceTier", data.site.priceTier)
            put("mapEmbed", data.site.mapEmbed)
            put("greeting", data.site.greeting)
            put("allowSundayBooking", data.site.allowSundayBooking)
            put("seoTitle", data.site.seoTitle)
            put("seoDescription", data.site.seoDescription)
            put("hours", JSONArray().apply {
                data.site.hours.forEach { h ->
                    put(JSONObject().apply {
                        put("day", h.day)
                        put("open", h.open)
                        put("close", h.close)
                        put("closed", h.closed)
                    })
                }
            })
            put("social", JSONObject().apply {
                put("facebook", data.site.social.facebook)
                put("facebookHandle", data.site.social.facebookHandle)
                put("instagram", data.site.social.instagram)
                put("instagramHandle", data.site.social.instagramHandle)
                put("tiktok", data.site.social.tiktok)
                put("x", data.site.social.x)
                put("youtube", data.site.social.youtube)
            })
            put("stats", JSONArray().apply {
                data.site.stats.forEach { s ->
                    put(JSONObject().apply {
                        put("label", s.label)
                        put("value", s.value)
                        put("isSample", s.isSample)
                    })
                }
            })
        }
        root.put("site", siteObj)

        val aboutObj = JSONObject().apply {
            put("heading", data.about.heading)
            put("story", data.about.story)
            put("mission", data.about.mission)
            put("vision", data.about.vision)
            put("values", JSONArray().apply {
                data.about.values.forEach { v ->
                    put(JSONObject().apply {
                        put("title", v.title)
                        put("text", v.text)
                    })
                }
            })
            put("models", JSONArray(data.about.models))
        }
        root.put("about", aboutObj)

        root.put("slides", JSONArray().apply {
            data.slides.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("image", s.image)
                    put("headline", s.headline)
                    put("text", s.text)
                    put("btn1Label", s.btn1Label)
                    put("btn1Link", s.btn1Link)
                    put("btn2Label", s.btn2Label)
                    put("btn2Link", s.btn2Link)
                    put("align", s.align)
                    put("overlay", s.overlay)
                    put("published", s.published)
                })
            }
        })

        root.put("services", JSONArray().apply {
            data.services.forEach { sv ->
                put(JSONObject().apply {
                    put("id", sv.id)
                    put("slug", sv.slug)
                    put("category", sv.category)
                    put("title", sv.title)
                    put("summary", sv.summary)
                    put("included", JSONArray(sv.included))
                    put("image", sv.image)
                    put("published", sv.published)
                    put("order", sv.order)
                })
            }
        })

        root.put("categories", JSONArray().apply {
            data.categories.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("slug", c.slug)
                    put("name", c.name)
                    put("order", c.order)
                })
            }
        })

        root.put("products", JSONArray().apply {
            data.products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("categoryId", p.categoryId)
                    if (p.price != null) put("price", p.price) else put("price", JSONObject.NULL)
                    if (p.comparePrice != null) put("comparePrice", p.comparePrice) else put("comparePrice", JSONObject.NULL)
                    put("stock", p.stock)
                    put("models", JSONArray(p.models))
                    put("partNumber", p.partNumber)
                    put("summary", p.summary)
                    put("description", p.description)
                    put("images", JSONArray(p.images))
                    put("featured", p.featured)
                    put("published", p.published)
                    put("created", p.created)
                })
            }
        })

        root.put("reviews", JSONArray().apply {
            data.reviews.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("name", r.name)
                    put("car", r.car)
                    put("service", r.service)
                    put("rating", r.rating)
                    put("text", r.text)
                    put("date", r.date)
                    put("photo", r.photo)
                    put("published", r.published)
                    put("isSample", r.isSample)
                })
            }
        })

        root.put("gallery", JSONArray().apply {
            data.gallery.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("image", g.image)
                    put("caption", g.caption)
                    put("category", g.category)
                })
            }
        })

        root.put("team", JSONArray().apply {
            data.team.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("role", t.role)
                    put("photo", t.photo)
                    put("link", t.link)
                    put("isSample", t.isSample)
                })
            }
        })

        root.put("faq", JSONArray().apply {
            data.faq.forEach { f ->
                put(JSONObject().apply {
                    put("q", f.q)
                    put("a", f.a)
                })
            }
        })

        return root.toString(2)
    }

    fun decodeAndValidate(jsonText: String): Result<SiteData> = runCatching {
        val root = JSONObject(jsonText)
        require(root.has("site") && root.has("products") && root.has("categories")) {
            "Missing required keys (site, categories, products)"
        }

        val siteJson = root.getJSONObject("site")
        val hoursArr = siteJson.optJSONArray("hours") ?: JSONArray()
        val hours = (0 until hoursArr.length()).map { i ->
            val o = hoursArr.getJSONObject(i)
            OpeningHour(
                day = o.optString("day", "Mon"),
                open = o.optString("open", "8:00 AM"),
                close = o.optString("close", "6:00 PM"),
                closed = o.optBoolean("closed", false)
            )
        }
        val socialJson = siteJson.optJSONObject("social") ?: JSONObject()
        val statsArr = siteJson.optJSONArray("stats") ?: JSONArray()
        val stats = (0 until statsArr.length()).map { i ->
            val o = statsArr.getJSONObject(i)
            StatItem(
                label = o.optString("label"),
                value = o.optString("value"),
                isSample = o.optBoolean("isSample", true)
            )
        }

        val site = SiteConfig(
            name = siteJson.optString("name", "Subaru Master Mechanics Kenya"),
            tagline = siteJson.optString("tagline"),
            logo = safeUrlOrBlank(siteJson.optString("logo")),
            phone = siteJson.optString("phone", "+254 743 216 316"),
            localPhone = siteJson.optString("localPhone", "0743 216 316"),
            whatsapp = siteJson.optString("whatsapp", "254743216316"),
            directWhatsappUrl = safeUrlOrBlank(siteJson.optString("directWhatsappUrl", "https://wa.me/message/VW5URWVLQRQHC1")),
            email = siteJson.optString("email", "subarumastermechanicskenya@gmail.com"),
            location = siteJson.optString("location", "Academy Road, Lang'ata, Nairobi, Kenya"),
            plusCode = siteJson.optString("plusCode", "MQ73+368, Academy Road, Nairobi"),
            priceTier = siteJson.optString("priceTier", "$$ (Mid-range / competitive independent specialist)"),
            mapEmbed = safeUrlOrBlank(siteJson.optString("mapEmbed")),
            greeting = siteJson.optString("greeting", "Hello Subaru Master Mechanics Kenya"),
            allowSundayBooking = siteJson.optBoolean("allowSundayBooking", false),
            seoTitle = siteJson.optString("seoTitle"),
            seoDescription = siteJson.optString("seoDescription"),
            adminHash = "",
            hours = hours,
            social = SocialLinks(
                facebook = safeUrlOrBlank(socialJson.optString("facebook")),
                facebookHandle = socialJson.optString("facebookHandle", "@subarumastermechskenya"),
                instagram = safeUrlOrBlank(socialJson.optString("instagram")),
                instagramHandle = socialJson.optString("instagramHandle", "@subaru.master.mechanics.kenya"),
                tiktok = safeUrlOrBlank(socialJson.optString("tiktok")),
                x = safeUrlOrBlank(socialJson.optString("x")),
                youtube = safeUrlOrBlank(socialJson.optString("youtube"))
            ),
            stats = stats
        )

        val aboutJson = root.optJSONObject("about") ?: JSONObject()
        val valArr = aboutJson.optJSONArray("values") ?: JSONArray()
        val values = (0 until valArr.length()).map { i ->
            val o = valArr.getJSONObject(i)
            ValueItem(o.optString("title"), o.optString("text"))
        }
        val modelsArr = aboutJson.optJSONArray("models")
        val models = if (modelsArr != null) {
            (0 until modelsArr.length()).map { modelsArr.getString(it) }
        } else SUBARU_MODELS

        val about = AboutContent(
            heading = aboutJson.optString("heading", "Lang'ata & Karen's Complete Subaru General Repair Garage"),
            story = aboutJson.optString("story"),
            mission = aboutJson.optString("mission"),
            vision = aboutJson.optString("vision"),
            values = values,
            models = models
        )

        val slidesArr = root.optJSONArray("slides") ?: JSONArray()
        val slides = (0 until slidesArr.length()).map { i ->
            val o = slidesArr.getJSONObject(i)
            HeroSlide(
                id = o.optString("id", SmkUtils.newId("slide")),
                image = safeUrlOrBlank(o.optString("image")),
                headline = o.optString("headline"),
                text = o.optString("text"),
                btn1Label = o.optString("btn1Label"),
                btn1Link = o.optString("btn1Link", "contact"),
                btn2Label = o.optString("btn2Label"),
                btn2Link = o.optString("btn2Link"),
                align = o.optString("align", "start"),
                overlay = o.optInt("overlay", 65).coerceIn(0, 90),
                published = o.optBoolean("published", true)
            )
        }

        val servicesArr = root.optJSONArray("services") ?: JSONArray()
        val services = (0 until servicesArr.length()).map { i ->
            val o = servicesArr.getJSONObject(i)
            val incArr = o.optJSONArray("included") ?: JSONArray()
            ServiceItem(
                id = o.optString("id", SmkUtils.newId("srv")),
                slug = o.optString("slug"),
                category = o.optString("category", "Routine Maintenance & Diagnostics"),
                title = o.optString("title"),
                summary = o.optString("summary"),
                included = (0 until incArr.length()).map { incArr.getString(it) },
                image = safeUrlOrBlank(o.optString("image")),
                published = o.optBoolean("published", true),
                order = o.optInt("order", i)
            )
        }

        val catArr = root.getJSONArray("categories")
        val categories = (0 until catArr.length()).map { i ->
            val o = catArr.getJSONObject(i)
            PartCategory(
                id = o.optString("id", SmkUtils.newId("cat")),
                slug = o.optString("slug"),
                name = o.optString("name"),
                order = o.optInt("order", i)
            )
        }

        val prodArr = root.getJSONArray("products")
        val products = (0 until prodArr.length()).map { i ->
            val o = prodArr.getJSONObject(i)
            val modArr = o.optJSONArray("models") ?: JSONArray()
            val imgArr = o.optJSONArray("images") ?: JSONArray()
            PartProduct(
                id = o.optString("id", SmkUtils.newId("prod")),
                name = o.optString("name"),
                categoryId = o.optString("categoryId"),
                price = if (o.isNull("price")) null else o.optInt("price"),
                comparePrice = if (o.isNull("comparePrice")) null else o.optInt("comparePrice"),
                stock = o.optBoolean("stock", true),
                models = (0 until modArr.length()).map { modArr.getString(it) },
                partNumber = o.optString("partNumber"),
                summary = o.optString("summary"),
                description = o.optString("description"),
                images = (0 until imgArr.length()).mapNotNull { idx ->
                    safeUrlOrBlank(imgArr.optString(idx)).takeIf { it.isNotEmpty() }
                },
                featured = o.optBoolean("featured", false),
                published = o.optBoolean("published", true),
                created = o.optLong("created", i.toLong())
            )
        }

        val revArr = root.optJSONArray("reviews") ?: JSONArray()
        val reviews = (0 until revArr.length()).map { i ->
            val o = revArr.getJSONObject(i)
            ReviewItem(
                id = o.optString("id", SmkUtils.newId("rev")),
                name = o.optString("name"),
                car = o.optString("car"),
                service = o.optString("service", "Routine Maintenance & Diagnostics"),
                rating = o.optInt("rating", 5).coerceIn(1, 5),
                text = o.optString("text"),
                date = o.optString("date"),
                photo = safeUrlOrBlank(o.optString("photo")),
                published = o.optBoolean("published", true),
                isSample = o.optBoolean("isSample", true)
            )
        }

        val galArr = root.optJSONArray("gallery") ?: JSONArray()
        val gallery = (0 until galArr.length()).map { i ->
            val o = galArr.getJSONObject(i)
            GalleryItem(
                id = o.optString("id", SmkUtils.newId("gal")),
                image = safeUrlOrBlank(o.optString("image")),
                caption = o.optString("caption"),
                category = o.optString("category", "Workshop")
            )
        }

        val teamArr = root.optJSONArray("team") ?: JSONArray()
        val team = (0 until teamArr.length()).map { i ->
            val o = teamArr.getJSONObject(i)
            TeamMember(
                id = o.optString("id", SmkUtils.newId("team")),
                name = o.optString("name"),
                role = o.optString("role"),
                photo = safeUrlOrBlank(o.optString("photo")),
                link = safeUrlOrBlank(o.optString("link")),
                isSample = o.optBoolean("isSample", true)
            )
        }

        val faqArr = root.optJSONArray("faq") ?: JSONArray()
        val faq = (0 until faqArr.length()).map { i ->
            val o = faqArr.getJSONObject(i)
            FaqItem(o.optString("q"), o.optString("a"))
        }

        SiteData(
            version = root.optInt("version", 2),
            site = site,
            about = about,
            slides = slides,
            services = services,
            categories = categories,
            products = products,
            reviews = reviews,
            gallery = gallery,
            team = team,
            faq = faq
        )
    }

    private fun safeUrlOrBlank(url: String): String =
        if (SmkUtils.isSafeUrl(url)) url.trim() else ""
}
