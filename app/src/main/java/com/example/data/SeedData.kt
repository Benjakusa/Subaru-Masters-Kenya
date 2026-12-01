package com.example.data

import com.example.model.*
import com.example.utils.SmkUtils

object SeedData {
    val DEFAULT_ADMIN_HASH = SmkUtils.sha256("subaru254")

    fun create(): SiteData = SiteData(
        version = 1,
        site = SiteConfig(
            name = "Subaru Mechanics Kenya",
            tagline = "Boxer Engine, Symmetrical AWD & Genuine Spare Parts",
            logo = "",
            phone = "+254 743 216 316",
            whatsapp = "254743216316",
            email = "service@subarumechanics.co.ke",
            location = "Nairobi, Kenya",
            mapEmbed = "https://maps.google.com/?q=Nairobi,+Kenya",
            greeting = "Hello Subaru Mechanics Kenya",
            allowSundayBooking = false,
            hours = listOf(
                OpeningHour("Monday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Tuesday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Wednesday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Thursday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Friday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Saturday", "8:00 AM", "6:00 PM", false),
                OpeningHour("Sunday", "Closed", "Closed", true)
            ),
            social = SocialLinks(
                facebook = "https://facebook.com",
                instagram = "https://instagram.com",
                tiktok = "https://tiktok.com",
                x = "https://x.com",
                youtube = "https://youtube.com"
            ),
            seoTitle = "Subaru Mechanics Kenya | Servicing, Diagnostics & Spare Parts",
            seoDescription = "Specialist Subaru garage in Nairobi, Kenya for Boxer servicing, CVT maintenance, suspension, diagnostics, and spare parts.",
            adminHash = DEFAULT_ADMIN_HASH,
            stats = listOf(
                StatItem("Years Experience", "10+", isSample = true),
                StatItem("Subarus Serviced", "2,400+", isSample = true),
                StatItem("Core Models Covered", "9", isSample = true),
                StatItem("Parts Categories", "8", isSample = true)
            )
        ),
        about = AboutContent(
            heading = "Built Around the Engineering Inside Your Subaru",
            story = """Every Subaru drives differently from a standard inline-four saloon. Beneath the bonnet sits a horizontally opposed Boxer engine with low centre of gravity, paired with full-time Symmetrical All-Wheel Drive and, on newer imports, Lineartronic CVT transmissions or twin-scroll turbochargers. Servicing those systems properly takes hands-on familiarity with Subaru tolerances, torque sequences, and Kenyan road conditions.

At Subaru Mechanics Kenya, our bays focus strictly on the Subaru lineup common across Nairobi and upcountry highways—from naturally aspirated Impreza, XV, Legacy, and Forester daily drivers to turbocharged WRX, STI, Levorg, and BRZ performance builds. Dust, heavy traffic on Mombasa Road, steep escarpment climbs, and speed bumps punish bushes, wheel bearings, cooling systems, and CVT fluid faster than factory European schedules assume.

Before recommending a single replacement part, we scan live engine and transmission telemetry, inspect boost and vacuum lines under pressure, and check differential and coolant condition. Every owner receives a clear breakdown of what is urgent today, what can wait for the next service interval, and the exact cost in Kenyan Shillings before work begins. Whether you need a routine 5,000 km oil change or a full EJ25 head-gasket rebuild, our workshop keeps your Subaru reliable, balanced, and ready for the road.""",
            mission = "Deliver honest, specialist Subaru diagnostics, maintenance, and reliable spare parts with clear pricing and fast WhatsApp communication.",
            vision = "To be Kenya's most trusted independent workshop and parts counter for every Subaru generation on the road.",
            values = listOf(
                ValueItem("Honest Inspection First", "We show worn components and diagnostic readings before asking you to approve any repair."),
                ValueItem("Subaru-Specific Fluids", "Boxer engines, Lineartronic CVTs, and LSD differentials require exact fluid specs—never generic substitutes."),
                ValueItem("Clear KES Quotes", "Upfront estimates sent cleanly over WhatsApp so there are zero surprises when you collect your keys."),
                ValueItem("Clean Workshop Standards", "Proper torque wrenches, organised bays, and road-test verification after every mechanical job.")
            ),
            models = SUBARU_MODELS
        ),
        slides = listOf(
            HeroSlide(
                id = "slide_1",
                image = "slot://hero_service",
                headline = "Expert *Subaru* servicing you can trust",
                text = "Dedicated Boxer engine diagnostics, CVT care, and full mechanical repairs in Nairobi.",
                btn1Label = "Book a service",
                btn1Link = "contact",
                btn2Label = "View services",
                btn2Link = "services",
                align = "start",
                overlay = 65,
                published = true
            ),
            HeroSlide(
                id = "slide_2",
                image = "slot://hero_parts",
                headline = "Genuine & quality Subaru *spare parts*",
                text = "Engine, brakes, suspension, cooling, and service kits stocked for Kenyan Subaru models.",
                btn1Label = "Shop spare parts",
                btn1Link = "parts",
                btn2Label = "WhatsApp parts desk",
                btn2Link = "whatsapp",
                align = "start",
                overlay = 68,
                published = true
            ),
            HeroSlide(
                id = "slide_3",
                image = "slot://hero_engine",
                headline = "Fast, honest *repairs* for every model",
                text = "Impreza, Forester, Outback, Legacy, XV, WRX/STI, Levorg, BRZ, and Tribeca.",
                btn1Label = "Chat on WhatsApp",
                btn1Link = "whatsapp",
                btn2Label = "Read reviews",
                btn2Link = "reviews",
                align = "start",
                overlay = 65,
                published = true
            )
        ),
        services = listOf(
            ServiceItem(
                id = "srv_1",
                slug = "full-service",
                category = "Maintenance",
                title = "Full Service",
                summary = "Complete mileage service covering Boxer engine oil, filters, brakes, suspension check, and OBD scan.",
                included = listOf(
                    "Synthetic engine oil & OEM-spec oil filter",
                    "Air, cabin & fuel filter inspection/replacement",
                    "Multi-point AWD, brake & suspension safety check"
                ),
                image = "slot://hero_service",
                order = 1
            ),
            ServiceItem(
                id = "srv_2",
                slug = "oil-filter-change",
                category = "Maintenance",
                title = "Oil & Filter Change",
                summary = "Fast, clean oil service tailored for EJ, FB, and FA Boxer engines using proper crush washers.",
                included = listOf(
                    "Recommended 5W-30 / 5W-40 synthetic Boxer oil",
                    "Genuine-spec oil filter & sump plug washer",
                    "Fluid top-up & service interval sticker"
                ),
                image = "slot://hero_parts",
                order = 2
            ),
            ServiceItem(
                id = "srv_3",
                slug = "engine-repair-rebuild",
                category = "Mechanical",
                title = "Engine Repair & Rebuild",
                summary = "Head gaskets, timing belts/chains, valve clearances, oil leaks, and complete Boxer overhauls.",
                included = listOf(
                    "Compression & cylinder leak-down testing",
                    "Multi-layer steel head gaskets & timing kit",
                    "Precision torque assembly & coolant bleed"
                ),
                image = "slot://hero_engine",
                order = 3
            ),
            ServiceItem(
                id = "srv_4",
                slug = "gearbox-cvt-service",
                category = "Mechanical",
                title = "Gearbox & CVT Service",
                summary = "Lineartronic CVT fluid flush, valve-body solenoid diagnosis, and manual/AWD differential care.",
                included = listOf(
                    "Correct Subaru CVTF-II / High-Torque fluid exchange",
                    "Front & rear differential gear oil service",
                    "Transmission temperature & relearn calibration"
                ),
                image = "slot://workshop_bay",
                order = 4
            ),
            ServiceItem(
                id = "srv_5",
                slug = "suspension-alignment",
                category = "Mechanical",
                title = "Suspension & Alignment",
                summary = "Restore sharp Subaru handling by fixing worn control arm bushes, struts, ball joints, and steering racks.",
                included = listOf(
                    "Lower arm bushes, tie-rods & sway bar links",
                    "Shock absorbers & top mount replacement",
                    "4-wheel camber, caster & toe alignment"
                ),
                image = "slot://workshop_bay",
                order = 5
            ),
            ServiceItem(
                id = "srv_6",
                slug = "brake-service",
                category = "Maintenance",
                title = "Brake Service",
                summary = "Pads, rotors, caliper slide pins, brake fluid bleed, and performance Brembo servicing.",
                included = listOf(
                    "Front & rear brake pad & rotor inspection",
                    "Caliper piston & guide pin lubrication",
                    "DOT 4 brake fluid flush & ABS bleed"
                ),
                image = "slot://hero_parts",
                order = 6
            ),
            ServiceItem(
                id = "srv_7",
                slug = "computer-diagnostics",
                category = "Electrical",
                title = "Computer Diagnostics",
                summary = "Dealer-level fault scanning for Check Engine lights, EyeSight warnings, ABS, and CVT codes.",
                included = listOf(
                    "Full ECU, TCU, VDC/ABS & SRS module scan",
                    "Live fuel trim, knock & O2 sensor analysis",
                    "Written fault report sent via WhatsApp"
                ),
                image = "slot://hero_engine",
                order = 7
            ),
            ServiceItem(
                id = "srv_8",
                slug = "ac-electrical",
                category = "Electrical",
                title = "AC & Electrical",
                summary = "Air-conditioning regas, compressor repair, alternator rebuilds, starter motors, and wiring fixes.",
                included = listOf(
                    "AC pressure leak test & R134a refrigerant regas",
                    "Alternator charging & battery load test",
                    "Sensor, relay & lighting harness diagnostics"
                ),
                image = "slot://hero_service",
                order = 8
            ),
            ServiceItem(
                id = "srv_9",
                slug = "turbo-performance-tuning",
                category = "Performance",
                title = "Turbo & Performance Tuning",
                summary = "Boost leak smoke testing, turbocharger servicing, intercooler upgrades, and reliability prep.",
                included = listOf(
                    "Smoke boost-leak & wastegate actuator test",
                    "Turbo oil feed line & banjo bolt inspection",
                    "Spark plug gapping & fuel pressure checks"
                ),
                image = "slot://hero_engine",
                order = 9
            ),
            ServiceItem(
                id = "srv_10",
                slug = "body-paint-repair",
                category = "Body",
                title = "Body & Paint Repair",
                summary = "Bumper alignment, panel beating, colour-matched spray painting, and headlamp restoration.",
                included = listOf(
                    "Dent removal & bumper bracket restoration",
                    "Oven-baked colour-matched clearcoat finish",
                    "UV headlamp polishing & exterior detailing"
                ),
                image = "slot://workshop_bay",
                order = 10
            )
        ),
        categories = listOf(
            PartCategory("cat_engine", "engine-parts", "Engine Parts", 1),
            PartCategory("cat_suspension", "suspension-steering", "Suspension & Steering", 2),
            PartCategory("cat_brakes", "brakes", "Brakes", 3),
            PartCategory("cat_filters", "filters-fluids", "Filters & Fluids", 4),
            PartCategory("cat_electrical", "electrical-lighting", "Electrical & Lighting", 5),
            PartCategory("cat_body", "body-exterior", "Body & Exterior", 6),
            PartCategory("cat_cooling", "cooling-exhaust", "Cooling & Exhaust", 7),
            PartCategory("cat_clutch", "clutch-transmission", "Clutch & Transmission", 8)
        ),
        products = listOf(
            PartProduct(
                id = "prod_1",
                name = "Timing Belt & Tensioner Kit (EJ20 / EJ25)",
                categoryId = "cat_engine",
                price = 28500,
                comparePrice = 32000,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Forester", "Legacy", "Outback"),
                partNumber = "SMK-TB-EJ25",
                summary = "Complete reinforced timing belt with toothed idlers, smooth pulley, and hydraulic tensioner.",
                description = "Recommended every 100,000 km on SOHC and DOHC EJ-series Boxer engines. Prevents belt jump and valve contact under high RPM or city heat.",
                images = listOf("slot://hero_parts", "slot://hero_engine"),
                featured = true,
                created = 18
            ),
            PartProduct(
                id = "prod_2",
                name = "Multi-Layer Steel Head Gasket Pair (EJ25)",
                categoryId = "cat_engine",
                price = 16500,
                stock = true,
                models = listOf("Forester", "Legacy", "Outback", "Impreza"),
                partNumber = "SMK-HG-EJ25",
                summary = "Upgraded multi-layer steel cylinder head gaskets designed to eliminate external oil and coolant seepage.",
                description = "Essential during EJ25 top-end overhauls. Precision stamped MLS layers handle thermal expansion reliably on Kenyan highway climbs.",
                images = listOf("slot://hero_engine", "slot://hero_parts"),
                featured = false,
                created = 17
            ),
            PartProduct(
                id = "prod_3",
                name = "Iridium Spark Plug Set (4 Pieces)",
                categoryId = "cat_engine",
                price = 9200,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Forester", "XV/Crosstrek", "Legacy", "Levorg"),
                partNumber = "SMK-SPK-IR4",
                summary = "Long-life iridium laser-tip spark plugs engineered for crisp cold starts and clean Boxer combustion.",
                description = "Pre-gapped fine-wire iridium electrodes reduce misfires and improve fuel economy on both naturally aspirated and turbo Subarus.",
                images = listOf("slot://hero_parts"),
                featured = true,
                created = 16
            ),
            PartProduct(
                id = "prod_4",
                name = "Front Lower Control Arm Bush Set",
                categoryId = "cat_suspension",
                price = 7800,
                comparePrice = 9000,
                stock = true,
                models = listOf("Forester", "Impreza", "XV/Crosstrek", "Legacy", "Outback"),
                partNumber = "SMK-CAB-FRT",
                summary = "Heavy-duty rear and front lower arm rubber bushes built for rough tarmac and speed bumps.",
                description = "Eliminates steering clunking, tramlining under braking, and uneven inner tyre wear common on Kenyan roads.",
                images = listOf("slot://workshop_bay", "slot://hero_parts"),
                featured = true,
                created = 15
            ),
            PartProduct(
                id = "prod_5",
                name = "Front Hub & Wheel Bearing Assembly",
                categoryId = "cat_suspension",
                price = 14500,
                stock = true,
                models = listOf("Forester", "Impreza", "XV/Crosstrek", "Legacy", "Outback", "Levorg"),
                partNumber = "SMK-HUB-5X100",
                summary = "Complete bolt-in front wheel hub bearing unit with integrated ABS tone ring.",
                description = "Solves high-speed humming noise and wheel play without pressing bearings manually. Ready to bolt directly onto the knuckle.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 14
            ),
            PartProduct(
                id = "prod_6",
                name = "Front Strut Shock Absorber Pair",
                categoryId = "cat_suspension",
                price = 34000,
                stock = true,
                models = listOf("Forester", "Outback", "XV/Crosstrek"),
                partNumber = "SMK-STR-PAIR",
                summary = "Gas-charged front damper struts tuned for balanced ride comfort and confident body control.",
                description = "Direct-fit replacement pair for leaking or soft front struts. Restores braking stability and ride height.",
                images = listOf("slot://workshop_bay"),
                featured = false,
                created = 13
            ),
            PartProduct(
                id = "prod_7",
                name = "Ceramic Front Brake Pads (Set)",
                categoryId = "cat_brakes",
                price = 6500,
                comparePrice = 7500,
                stock = true,
                models = listOf("Impreza", "Forester", "Legacy", "Outback", "XV/Crosstrek", "Levorg"),
                partNumber = "SMK-BRK-PADF",
                summary = "Low-dust ceramic compound front brake pads with anti-squeal shims for quiet city stopping.",
                description = "Consistent pedal feel in heavy Nairobi traffic and steep descents without blackening your alloy wheels.",
                images = listOf("slot://hero_parts"),
                featured = true,
                created = 12
            ),
            PartProduct(
                id = "prod_8",
                name = "Vented Front Brake Disc Rotors (Pair)",
                categoryId = "cat_brakes",
                price = 15800,
                stock = true,
                models = listOf("Forester", "Legacy", "Outback", "WRX/STI", "Impreza"),
                partNumber = "SMK-BRK-ROT294",
                summary = "High-carbon vented 294mm front brake rotors resistant to warping and heat fade.",
                description = "Precision-balanced rotors that eliminate steering wheel judder when braking from highway speeds.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 11
            ),
            PartProduct(
                id = "prod_9",
                name = "Complete Service Filter & 5W-30 Oil Pack",
                categoryId = "cat_filters",
                price = 9800,
                stock = true,
                models = listOf("Impreza", "Forester", "XV/Crosstrek", "Legacy", "Outback", "Levorg"),
                partNumber = "SMK-SVC-PACK",
                summary = "5L full synthetic 5W-30 oil, oil filter, engine air filter, and sump crush washer.",
                description = "Everything needed for a clean 5,000–7,500 km scheduled oil service tailored for FB20, FB25, and EJ20 Boxer engines.",
                images = listOf("slot://hero_parts", "slot://hero_service"),
                featured = false,
                created = 10
            ),
            PartProduct(
                id = "prod_10",
                name = "Lineartronic CVTF-II Transmission Fluid (4L)",
                categoryId = "cat_filters",
                price = 11200,
                stock = true,
                models = listOf("Forester", "Outback", "XV/Crosstrek", "Legacy", "Impreza", "Levorg"),
                partNumber = "SMK-CVTF-4L",
                summary = "Spec-correct Lineartronic CVT transmission fluid formulated to protect steel chain and pulleys.",
                description = "Never mix universal ATF into a Subaru CVT. Correct friction modifiers prevent shudder and preserve valve-body solenoids.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 9
            ),
            PartProduct(
                id = "prod_11",
                name = "Ignition Coil Pack (Direct Fit)",
                categoryId = "cat_electrical",
                price = 7500,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Forester", "Legacy", "Outback", "XV/Crosstrek"),
                partNumber = "SMK-IGN-COIL",
                summary = "High-output coil-on-plug ignition module curing rough idle and cylinder misfire codes.",
                description = "Heat-resistant epoxy housing designed for tight Boxer cylinder head clearances.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 8
            ),
            PartProduct(
                id = "prod_12",
                name = "LED Projector Headlight Assembly (Pair)",
                categoryId = "cat_electrical",
                price = 48000,
                stock = false,
                models = listOf("Forester", "Impreza", "WRX/STI", "XV/Crosstrek"),
                partNumber = "SMK-HDL-LED",
                summary = "Crisp cut-off projector headlights with daytime running light bar for improved night visibility.",
                description = "Direct plug-and-play housing replacement for foggy or accident-damaged lamps. Ask availability for exact chassis code.",
                images = listOf("slot://hero_service"),
                featured = false,
                created = 7
            ),
            PartProduct(
                id = "prod_13",
                name = "Front Bumper Lip & Grille Trim Set",
                categoryId = "cat_body",
                price = 18500,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Levorg", "BRZ"),
                partNumber = "SMK-BDY-LIP",
                summary = "Flexible ABS front lower lip spoiler and honeycomb upper grille surround in gloss black.",
                description = "Adds aggressive front-end stance while resisting minor kerb scrapes.",
                images = listOf("slot://hero_service"),
                featured = false,
                created = 6
            ),
            PartProduct(
                id = "prod_14",
                name = "Side Wing Mirror Assembly (Power Fold)",
                categoryId = "cat_body",
                price = 13500,
                stock = true,
                models = listOf("Forester", "XV/Crosstrek", "Impreza", "Outback"),
                partNumber = "SMK-MIR-PWR",
                summary = "Complete electric folding wing mirror with integrated LED indicator lens.",
                description = "Supplied ready to mount or colour-code in our Nairobi body shop.",
                images = listOf("slot://workshop_bay"),
                featured = false,
                created = 5
            ),
            PartProduct(
                id = "prod_15",
                name = "All-Aluminium Performance Radiator",
                categoryId = "cat_cooling",
                price = 24500,
                comparePrice = 27500,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Forester", "Legacy", "Outback"),
                partNumber = "SMK-RAD-ALU",
                summary = "TIG-welded twin-core aluminium radiator eliminating plastic end-tank cracking leaks.",
                description = "Essential cooling upgrade for Nairobi traffic jams and turbocharged builds.",
                images = listOf("slot://hero_engine", "slot://hero_parts"),
                featured = false,
                created = 4
            ),
            PartProduct(
                id = "prod_16",
                name = "Thermostat & Housing Gasket Kit (78°C)",
                categoryId = "cat_cooling",
                price = 4200,
                stock = true,
                models = listOf("Impreza", "Forester", "Legacy", "Outback", "XV/Crosstrek", "Tribeca"),
                partNumber = "SMK-THM-78",
                summary = "Precision wax-pellet thermostat with moulded rubber seal for stable engine operating temps.",
                description = "Fixes slow warm-up or overheating caused by a sticking factory thermostat.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 3
            ),
            PartProduct(
                id = "prod_17",
                name = "5-Speed / 6-Speed Heavy-Duty Clutch Kit",
                categoryId = "cat_clutch",
                price = 36500,
                stock = true,
                models = listOf("Impreza", "WRX/STI", "Forester", "Legacy", "BRZ"),
                partNumber = "SMK-CLT-HD",
                summary = "Pressure plate, organic friction disc, release bearing, and pilot bearing.",
                description = "Smooth engagement with increased clamping force for spirited street and upcountry driving.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 2
            ),
            PartProduct(
                id = "prod_18",
                name = "CVT Valve Body & Lock-Up Solenoid Assembly",
                categoryId = "cat_clutch",
                price = null,
                stock = true,
                models = listOf("Forester", "Outback", "Legacy", "XV/Crosstrek", "Levorg"),
                partNumber = "SMK-CVT-VB",
                summary = "Tested Lineartronic TR580/TR690 valve body or individual lock-up solenoid replacement.",
                description = "Cures AT Oil Temp flashing warning lights and torque converter stall. Price depends on TR580 vs TR690 transmission code—tap Ask for price.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 1
            )
        ),
        reviews = listOf(
            ReviewItem(
                id = "rev_1",
                name = "Sample Owner — Forester SJ",
                car = "2015 Subaru Forester XT",
                service = "Gearbox & CVT Service",
                rating = 5,
                text = "Brought in my Forester XT with a flashing AT Oil Temp light. They diagnosed the TR690 lock-up solenoid on the spot, shared the scan report on WhatsApp, and had the car back the next afternoon driving smoothly.",
                date = "Nov 2026",
                photo = "slot://workshop_bay",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_2",
                name = "Sample Owner — Outback BS9",
                car = "2017 Subaru Outback 2.5i",
                service = "Full Service",
                rating = 5,
                text = "Clear communication from booking to collection. They used the right 0W-20/5W-30 synthetic oil, replaced worn lower arm bushes, and gave a tidy alignment printout without pushing unnecessary extras.",
                date = "Oct 2026",
                photo = "",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_3",
                name = "Sample Owner — Impreza GJ",
                car = "2014 Subaru Impreza",
                service = "Suspension & Alignment",
                rating = 5,
                text = "Ordered front control arm bushes and brake pads via WhatsApp and booked fitting the same morning. Fair KES pricing and the steering clunk is completely gone.",
                date = "Oct 2026",
                photo = "",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_4",
                name = "Sample Owner — WRX STI",
                car = "2012 Subaru WRX STI",
                service = "Turbo & Performance Tuning",
                rating = 5,
                text = "Proper smoke test found a tiny intercooler coupler boost leak two other garages missed. Swapped the silicone coupler and upgraded the radiator—pulls cleanly now.",
                date = "Sep 2026",
                photo = "slot://hero_engine",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_5",
                name = "Sample Owner — XV Crosstrek",
                car = "2016 Subaru XV",
                service = "AC & Electrical",
                rating = 4,
                text = "Quick AC compressor relay fix and full regas before a Mombasa road trip. Ice cold cabin even in midday traffic.",
                date = "Sep 2026",
                photo = "",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_6",
                name = "Sample Owner — Legacy BM9",
                car = "2011 Subaru Legacy GT",
                service = "Engine Repair & Rebuild",
                rating = 5,
                text = "Full timing belt, tensioner, and valve cover gasket job done cleanly with photo updates sent throughout the day.",
                date = "Aug 2026",
                photo = "",
                published = true,
                isSample = true
            )
        ),
        gallery = listOf(
            GalleryItem("gal_1", "slot://hero_engine", "EJ25 turbo intake & OBD telemetry check", "Engine"),
            GalleryItem("gal_2", "slot://workshop_bay", "Forester suspension & lower arm bush overhaul on lift", "Workshop"),
            GalleryItem("gal_3", "slot://hero_parts", "Timing belt, ceramic brake pads & service kit counter", "Parts"),
            GalleryItem("gal_4", "slot://hero_service", "WRX STI post-service inspection bay", "Bodywork"),
            GalleryItem("gal_5", "slot://hero_engine", "Lineartronic CVT & cooling system pressure test", "Engine"),
            GalleryItem("gal_6", "slot://workshop_bay", "Clean Nairobi workshop bay ready for morning bookings", "Workshop")
        ),
        team = listOf(
            TeamMember("team_1", "Sample Lead Technician", "Master Boxer & Turbo Specialist", "slot://hero_engine", isSample = true),
            TeamMember("team_2", "Sample Diagnostics Tech", "ECU, CVT & EyeSight Diagnostics", "slot://hero_service", isSample = true),
            TeamMember("team_3", "Sample Chassis Specialist", "Symmetrical AWD & Suspension", "slot://workshop_bay", isSample = true),
            TeamMember("team_4", "Sample Parts Advisor", "Subaru Spare Parts & WhatsApp Desk", "slot://hero_parts", isSample = true)
        ),
        faq = listOf(
            FaqItem(
                "How often should I service my Subaru in Kenya?",
                "For Kenyan driving conditions (stop-start Nairobi traffic, dust, and highway climbs), we recommend engine oil and filter changes every 5,000–7,500 km, air/cabin filters every 10,000–15,000 km, and Lineartronic CVT + differential fluid every 40,000–50,000 km."
            ),
            FaqItem(
                "Do you stock genuine and OEM-quality aftermarket parts?",
                "Yes. We stock genuine Subaru parts alongside vetted Japanese OEM suppliers (such as Denso, Aisin, KYB, and NGK). Before fitting, we explain the price and durability difference so you choose what fits your budget."
            ),
            FaqItem(
                "How long does a typical service or repair take?",
                "Routine oil services, brake pads, and computer diagnostics usually finish within 1 to 3 hours. Larger jobs such as timing belt kits, CVT valve bodies, or suspension rebuilds are normally same-day or 24-hour turnarounds once parts are confirmed."
            ),
            FaqItem(
                "Do your repairs come with a workmanship guarantee?",
                "Yes. Every repair performed at our workshop carries a clear workmanship warranty on the labour completed, and supplied parts carry standard manufacturer defect coverage. Exact terms are stated on your job card."
            ),
            FaqItem(
                "How do I book a service slot?",
                "Use the Contact & Booking tab right inside this app or tap any WhatsApp button. Pick your Subaru model, preferred date, and service—your details open directly in WhatsApp (+254 743 216 316) for instant confirmation."
            ),
            FaqItem(
                "What payment methods do you accept?",
                "We accept M-Pesa (Till/Paybill), bank transfer, debit/credit cards, and cash at the workshop upon completion or for spare parts dispatch."
            ),
            FaqItem(
                "Can you arrange towing or spare-parts delivery outside Nairobi?",
                "Yes. We can coordinate flatbed recovery within Nairobi for non-runners and dispatch spare parts countrywide (Mombasa, Nakuru, Eldoret, Kisumu, Nyeri, Thika) via trusted courier and G4S/matatu parcel desks."
            ),
            FaqItem(
                "What does a full Subaru computer diagnostic cover?",
                "We scan Engine (ECU), Transmission (TCU/CVT), Vehicle Dynamics Control (VDC/ABS), Airbags (SRS), and EyeSight modules, plus inspect live fuel trims, knock learning, and battery/alternator ripple."
            )
        )
    )
}
