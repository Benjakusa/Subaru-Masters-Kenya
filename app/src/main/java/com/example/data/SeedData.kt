package com.example.data

import com.example.model.*
import com.example.utils.SmkUtils

object SeedData {
    // SHA-256 digest of the configured workshop admin password
    const val DEFAULT_ADMIN_HASH = "7d3dc80440a2fd2ec4007c0179d871ba41ecd299ded9c2b1aafa0b2497f578b7"

    fun create(): SiteData = SiteData(
        version = 2,
        site = SiteConfig(
            name = "Subaru Master Mechanics Kenya",
            tagline = "Subaru general repair garage: mechanical, electrical, body works. Performance and reliability based on genuine parts and professional workmanship from experienced mechanics.",
            logo = "",
            phone = "+254 743 216 316",
            localPhone = "0743 216 316",
            whatsapp = "254743216316",
            directWhatsappUrl = "https://wa.me/message/VW5URWVLQRQHC1",
            email = "subarumastermechanicskenya@gmail.com",
            location = "Academy Road, Lang'ata (serving Lang'ata & Karen), Nairobi, Kenya",
            plusCode = "MQ73+368, Academy Road, Nairobi",
            priceTier = "$$ (Mid-range / competitive independent specialist)",
            mapEmbed = "https://maps.google.com/?q=MQ73%2B368,+Academy+Road,+Nairobi,+Kenya",
            greeting = "Hello Subaru Master Mechanics Kenya",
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
                facebook = "https://facebook.com/subarumastermechskenya",
                facebookHandle = "@subarumastermechskenya",
                instagram = "https://instagram.com/subaru.master.mechanics.kenya",
                instagramHandle = "@subaru.master.mechanics.kenya"
            ),
            seoTitle = "Subaru Master Mechanics Kenya | Lang'ata & Karen Subaru Garage",
            seoDescription = "Subaru general repair garage on Academy Road, Lang'ata (MQ73+368). Mechanical, electrical, bodywork, genuine parts & ex-Japan engines/gearboxes delivered across Kenya & East Africa.",
            adminHash = "",
            stats = listOf(
                StatItem("Years Experience", "10+", isSample = true),
                StatItem("Subarus Restored", "2,400+", isSample = true),
                StatItem("Service Pillars", "4", isSample = false),
                StatItem("Delivery Reach", "East Africa", isSample = false)
            )
        ),
        about = AboutContent(
            heading = "Lang'ata & Karen's Complete Subaru General Repair Garage",
            story = """Located on Academy Road in Lang'ata (Plus Code MQ73+368) and serving Lang'ata, Karen, and drivers across Nairobi, Subaru Master Mechanics Kenya is a specialist general repair garage covering mechanical, electrical, and bodywork under one roof.

Every Subaru relies on horizontally opposed Boxer architecture, Symmetrical All-Wheel Drive, and precision suspension geometry. From classic Impreza GC8, GG2, GH2, and 22B builds to Forester SF, SG, and SH SUVs and Legacy/Outback BP5, BP9, and BS9 tourers, our experienced mechanics base every repair on genuine parts and clean, methodical workmanship at competitive mid-range ($$) pricing.

Whether your Subaru needs a periodic GH2 full service kit, computerized fault diagnostics, radiator top hose replacement, or a complete engine swap from flat-bed recovery to running restoration, we handle the full job in-house. We also handle complex suspension bush overhauls, brake rotor skimming, electric-to-hydraulic steering conversions, wiring troubleshooting, accident panel beating, and full oven spray painting with buffing and polishing.

For owners and workshops outside Nairobi, our parts desk supplies genuine Subaru parts alongside tested low-mileage ex-Japan engines, gearboxes, and components—delivered reliably across Kenya and East Africa.""",
            mission = "Deliver performance and reliability based on genuine Subaru parts, ex-Japan drivetrains, and professional workmanship from experienced mechanics.",
            vision = "To be East Africa's trusted one-stop Subaru mechanical, electrical, bodywork, and genuine parts specialist.",
            values = listOf(
                ValueItem("Genuine Parts & Ex-Japan Quality", "We supply genuine parts and inspected low-mileage ex-Japan engines and gearboxes built to last."),
                ValueItem("All Four Pillars In-House", "Routine maintenance, engine & transmission, suspension & steering, plus electrical & bodywork without bouncing between garages."),
                ValueItem("Mid-Range Specialist Value ($$)", "Competitive, transparent KES estimates sent on WhatsApp before work begins."),
                ValueItem("Kenya & East Africa Delivery", "Fast parts dispatch from Academy Road, Lang'ata to Mombasa, Nakuru, Eldoret, Kisumu, and across East Africa.")
            ),
            models = SUBARU_MODELS
        ),
        slides = listOf(
            HeroSlide(
                id = "slide_1",
                image = "slot://hero_service",
                headline = "Subaru *Master* Mechanics Kenya",
                text = "Mechanical, electrical & bodywork specialists on Academy Road, Lang'ata (serving Lang'ata & Karen).",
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
                headline = "Genuine & *Ex-Japan* Subaru Parts",
                text = "Service kits, low-mileage engines, gearboxes & components delivered across Kenya and East Africa.",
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
                headline = "From *Recovery* to Running Restoration",
                text = "Engine swaps, CVT & gearbox care, electric-to-hydraulic steering conversions, and full spray painting.",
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
            // Pillar 1: Routine Maintenance & Diagnostics
            ServiceItem(
                id = "srv_1",
                slug = "periodic-servicing-gh2-kits",
                category = "Routine Maintenance & Diagnostics",
                title = "Periodic Servicing & Full Kits",
                summary = "General periodic servicing and complete service kits (including Impreza GH2, Forester SF/SG/SH & Legacy BP5/BP9/BS9 kits).",
                included = listOf(
                    "Genuine engine oil, oil filter & sump crush washer",
                    "Air, cabin & fuel filter kit replacement",
                    "Spark plug check & full safety inspection"
                ),
                image = "slot://hero_service",
                order = 1
            ),
            ServiceItem(
                id = "srv_2",
                slug = "computerized-fault-diagnostics",
                category = "Routine Maintenance & Diagnostics",
                title = "Computerized Fault Diagnostics",
                summary = "Full ECU, TCU/CVT, ABS/VDC, and sensor diagnostics to pinpoint Check Engine lights and misfires fast.",
                included = listOf(
                    "Deep scan of engine, gearbox & ABS modules",
                    "Live fuel trim, knock & O2 telemetry check",
                    "Clear fault summary sent via WhatsApp"
                ),
                image = "slot://hero_engine",
                order = 2
            ),
            ServiceItem(
                id = "srv_3",
                slug = "radiator-hose-cooling-maintenance",
                category = "Routine Maintenance & Diagnostics",
                title = "Radiator Hose & Cooling Care",
                summary = "Radiator top hose replacement, pressure leak testing, thermostat checks, and long-life Subaru coolant bleeding.",
                included = listOf(
                    "Radiator top & bottom hose inspection/replacement",
                    "Cooling system pressure & head-gasket test",
                    "Vacuum coolant bleed & fan relay check"
                ),
                image = "slot://hero_parts",
                order = 3
            ),
            // Pillar 2: Engine & Transmission Specialists
            ServiceItem(
                id = "srv_4",
                slug = "engine-repairs-overhauls",
                category = "Engine & Transmission Specialists",
                title = "Engine Repairs & Overhauls",
                summary = "Complete mechanical Boxer engine repairs, head gaskets, oil leaks, and timing kit replacements.",
                included = listOf(
                    "Compression & leak-down testing",
                    "Multi-layer steel head gaskets & full timing kit",
                    "Precision torque rebuild & road verification"
                ),
                image = "slot://hero_engine",
                order = 4
            ),
            ServiceItem(
                id = "srv_5",
                slug = "engine-swaps-recovery",
                category = "Engine & Transmission Specialists",
                title = "Engine Swaps & Recovery",
                summary = "Low-mileage ex-Japan engine swaps including flat-bed recovery from anywhere in Nairobi to full running restoration.",
                included = listOf(
                    "Flat-bed recovery to Academy Road workshop",
                    "Inspected ex-Japan EJ/FB/FA engine installation",
                    "Fresh fluids, timing belt & road-test sign-off"
                ),
                image = "slot://workshop_bay",
                order = 5
            ),
            ServiceItem(
                id = "srv_6",
                slug = "transmission-cvt-gearbox",
                category = "Engine & Transmission Specialists",
                title = "Transmission, CVT & Exhaust",
                summary = "Transmission & Lineartronic CVT fluid changes, gearbox repairs, and exhaust & mid-pipe gasket replacements.",
                included = listOf(
                    "Spec-correct CVT & ATF fluid exchange",
                    "Ex-Japan manual & automatic gearbox swaps",
                    "Exhaust manifold & mid-pipe gasket sealing"
                ),
                image = "slot://workshop_bay",
                order = 6
            ),
            // Pillar 3: Suspension, Brakes & Steering
            ServiceItem(
                id = "srv_7",
                slug = "subaru-bushes-suspension",
                category = "Suspension, Brakes & Steering",
                title = "Bushes & Full Suspension",
                summary = "Subaru control arm bushes, ball joints, struts, wheel bearings, and full chassis suspension restoration.",
                included = listOf(
                    "Front & rear control arm bush replacement",
                    "Shock absorbers, links & wheel hub bearings",
                    "Symmetrical AWD handling & ride check"
                ),
                image = "slot://workshop_bay",
                order = 7
            ),
            ServiceItem(
                id = "srv_8",
                slug = "brake-pads-rotor-skimming",
                category = "Suspension, Brakes & Steering",
                title = "Brake Pads & Rotor Skimming",
                summary = "Brake pad replacement, precision brake rotor skimming to cure steering judder, and DOT 4 fluid bleed.",
                included = listOf(
                    "Ceramic or OEM brake pad installation",
                    "On-lathe brake disc rotor skimming",
                    "Caliper slide pin service & ABS bleed"
                ),
                image = "slot://hero_parts",
                order = 8
            ),
            ServiceItem(
                id = "srv_9",
                slug = "electric-to-hydraulic-steering",
                category = "Suspension, Brakes & Steering",
                title = "Electric-to-Hydraulic Steering",
                summary = "Proven electric-to-hydraulic power steering rack conversions for crisp, dependable steering feedback.",
                included = listOf(
                    "Hydraulic rack, pump & high-pressure lines",
                    "Belt routing & reservoir bracket mounting",
                    "Full bleed & steering geometry check"
                ),
                image = "slot://hero_service",
                order = 9
            ),
            // Pillar 4: Electrical & Bodywork
            ServiceItem(
                id = "srv_10",
                slug = "auto-electrical-wiring",
                category = "Electrical & Bodywork",
                title = "Auto-Electrical & Wiring",
                summary = "Auto-electrical troubleshooting, alternator/starter repair, sensor wiring harnesses, and lighting fixes.",
                included = listOf(
                    "Parasitic battery drain & charging diagnostics",
                    "ECU, coil & sensor harness loom repairs",
                    "Headlamp, fan & relay box troubleshooting"
                ),
                image = "slot://hero_engine",
                order = 10
            ),
            ServiceItem(
                id = "srv_11",
                slug = "accident-repairs-spray-painting",
                category = "Electrical & Bodywork",
                title = "Bodywork, Paint & Polishing",
                summary = "Accident repairs, panel beating, mechanical restoration, full spray painting, buffing, and polishing.",
                included = listOf(
                    "Panel beating & chassis/bumper alignment",
                    "Colour-matched full spray painting",
                    "Multi-stage machine buffing & gloss polishing"
                ),
                image = "slot://hero_service",
                order = 11
            )
        ),
        categories = listOf(
            PartCategory("cat_engine", "engine-parts", "Engine & Ex-Japan Units", 1),
            PartCategory("cat_suspension", "suspension-steering", "Suspension & Steering", 2),
            PartCategory("cat_brakes", "brakes", "Brakes", 3),
            PartCategory("cat_filters", "filters-fluids", "Service Kits & Fluids", 4),
            PartCategory("cat_electrical", "electrical-lighting", "Electrical & Lighting", 5),
            PartCategory("cat_body", "body-exterior", "Body & Exterior", 6),
            PartCategory("cat_cooling", "cooling-exhaust", "Cooling & Exhaust", 7),
            PartCategory("cat_clutch", "clutch-transmission", "Clutch & Gearboxes", 8)
        ),
        products = listOf(
            PartProduct(
                id = "prod_1",
                name = "Impreza GH2 Complete Service Kit (5W-30 + Filters)",
                categoryId = "cat_filters",
                price = 9800,
                comparePrice = 11200,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)"),
                partNumber = "SMK-GH2-KIT",
                summary = "Complete GH2 periodic service pack: 5L synthetic oil, oil filter, air filter, cabin filter & sump washer.",
                description = "Tailored for Subaru Impreza GH2 periodic servicing. Keeps your EL15/EJ20 engine clean and responsive in Nairobi traffic.",
                images = listOf("slot://hero_parts", "slot://hero_service"),
                featured = true,
                created = 20
            ),
            PartProduct(
                id = "prod_2",
                name = "Low-Mileage Ex-Japan EJ20 / EJ25 Engine Assembly",
                categoryId = "cat_engine",
                price = null,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI"),
                partNumber = "SMK-EXJP-ENG",
                summary = "Compression-tested low-mileage ex-Japan Boxer engine with warranty & delivery across Kenya and East Africa.",
                description = "Clean ex-Japan engines available for Forester SF/SG/SH, Impreza GC8/GG2/GH2, and Legacy/Outback BP5/BP9. Available supply-only or fitted at our Academy Road workshop.",
                images = listOf("slot://hero_engine", "slot://workshop_bay"),
                featured = true,
                created = 19
            ),
            PartProduct(
                id = "prod_3",
                name = "Timing Belt & Tensioner Kit (EJ20 / EJ25)",
                categoryId = "cat_engine",
                price = 28500,
                comparePrice = 32000,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI"),
                partNumber = "SMK-TB-EJ25",
                summary = "Complete reinforced timing belt with toothed idlers, smooth pulley, and hydraulic tensioner.",
                description = "Recommended every 100,000 km on EJ-series Boxer engines to prevent belt skip under load.",
                images = listOf("slot://hero_parts", "slot://hero_engine"),
                featured = true,
                created = 18
            ),
            PartProduct(
                id = "prod_4",
                name = "Radiator Top Hose & Clamp Set (SF / SG / SH / GH2)",
                categoryId = "cat_cooling",
                price = 3800,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)"),
                partNumber = "SMK-RAD-THOSE",
                summary = "Moulded high-temp EPDM radiator top hose with stainless clamps to prevent roadside coolant bursts.",
                description = "Direct-fit upper radiator hose for Forester SF/SG/SH, Impreza GH2/GG2, and Legacy BP5/BP9.",
                images = listOf("slot://hero_parts"),
                featured = true,
                created = 17
            ),
            PartProduct(
                id = "prod_5",
                name = "Exhaust & Mid-Pipe Gasket Replacement Kit",
                categoryId = "cat_cooling",
                price = 4500,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI"),
                partNumber = "SMK-EXH-GSK",
                summary = "Multi-layer exhaust manifold, downpipe, and mid-pipe donut gasket set for leak-free Boxer flow.",
                description = "Eliminates exhaust ticking noises, cabin fumes, and false O2 sensor readings caused by blown mid-pipe gaskets.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 16
            ),
            PartProduct(
                id = "prod_6",
                name = "Electric-to-Hydraulic Steering Conversion Kit",
                categoryId = "cat_suspension",
                price = null,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)"),
                partNumber = "SMK-STR-HYD",
                summary = "Complete hydraulic steering rack, pump, lines & reservoir conversion package.",
                description = "Reliable mechanical conversion replacing troubled electric steering racks on Kenyan Subarus. Call or WhatsApp for chassis-matched pricing.",
                images = listOf("slot://workshop_bay"),
                featured = false,
                created = 15
            ),
            PartProduct(
                id = "prod_7",
                name = "Front Lower Control Arm Bush Set",
                categoryId = "cat_suspension",
                price = 7800,
                comparePrice = 9000,
                stock = true,
                models = listOf("Forester (SF, SG, SH)", "Impreza (GC8, GG2, GH2, 22B)", "Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek"),
                partNumber = "SMK-CAB-FRT",
                summary = "Heavy-duty Subaru lower arm bushes built for Nairobi tarmac and speed bumps.",
                description = "Eliminates steering clunking and uneven inner tyre wear.",
                images = listOf("slot://workshop_bay", "slot://hero_parts"),
                featured = false,
                created = 14
            ),
            PartProduct(
                id = "prod_8",
                name = "Ceramic Front Brake Pads (Set)",
                categoryId = "cat_brakes",
                price = 6500,
                comparePrice = 7500,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek"),
                partNumber = "SMK-BRK-PADF",
                summary = "Low-dust ceramic front brake pads with anti-squeal shims.",
                description = "Consistent pedal feel in heavy Lang'ata and Mombasa Road traffic.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 13
            ),
            PartProduct(
                id = "prod_9",
                name = "Vented Front Brake Disc Rotors (Pair)",
                categoryId = "cat_brakes",
                price = 15800,
                stock = true,
                models = listOf("Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI", "Impreza (GC8, GG2, GH2, 22B)"),
                partNumber = "SMK-BRK-ROT294",
                summary = "High-carbon vented 294mm front brake rotors resistant to warping.",
                description = "Pairs cleanly with rotor skimming or fresh ceramic pads.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 12
            ),
            PartProduct(
                id = "prod_10",
                name = "Iridium Spark Plug Set (4 Pieces)",
                categoryId = "cat_engine",
                price = 9200,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI", "XV / Crosstrek", "Levorg"),
                partNumber = "SMK-SPK-IR4",
                summary = "Long-life iridium laser-tip spark plugs for crisp cold starts and clean Boxer combustion.",
                description = "Pre-gapped fine-wire electrodes preventing cylinder misfires.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 11
            ),
            PartProduct(
                id = "prod_11",
                name = "Ex-Japan Subaru Gearbox / CVT Assembly",
                categoryId = "cat_clutch",
                price = null,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek", "Levorg"),
                partNumber = "SMK-EXJP-GBX",
                summary = "Tested low-mileage ex-Japan 5-speed, 4EAT, 5EAT, and Lineartronic CVT gearboxes.",
                description = "Supplied with clean fluid specs and East Africa courier dispatch.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 10
            ),
            PartProduct(
                id = "prod_12",
                name = "Lineartronic CVTF-II Transmission Fluid (4L)",
                categoryId = "cat_filters",
                price = 11200,
                stock = true,
                models = listOf("Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek", "Levorg"),
                partNumber = "SMK-CVTF-4L",
                summary = "Spec-correct Lineartronic CVT transmission fluid protecting steel chain and pulleys.",
                description = "Prevents CVT shudder and protects valve-body solenoids.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 9
            ),
            PartProduct(
                id = "prod_13",
                name = "Multi-Layer Steel Head Gasket Pair (EJ25)",
                categoryId = "cat_engine",
                price = 16500,
                stock = true,
                models = listOf("Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "Impreza (GC8, GG2, GH2, 22B)"),
                partNumber = "SMK-HG-EJ25",
                summary = "Upgraded MLS head gaskets eliminating external oil and coolant leaks.",
                description = "Standard choice for EJ25 overhauls at our Lang'ata workshop.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 8
            ),
            PartProduct(
                id = "prod_14",
                name = "Ignition Coil Pack (Direct Fit)",
                categoryId = "cat_electrical",
                price = 7500,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI", "XV / Crosstrek"),
                partNumber = "SMK-IGN-COIL",
                summary = "High-output coil-on-plug module curing rough idle and misfire fault codes.",
                description = "Heat-resistant epoxy housing for Boxer cylinder heads.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 7
            ),
            PartProduct(
                id = "prod_15",
                name = "Front Hub & Wheel Bearing Assembly",
                categoryId = "cat_suspension",
                price = 14500,
                stock = true,
                models = listOf("Forester (SF, SG, SH)", "Impreza (GC8, GG2, GH2, 22B)", "Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek"),
                partNumber = "SMK-HUB-5X100",
                summary = "Bolt-in front wheel hub bearing unit with integrated ABS ring.",
                description = "Eliminates wheel hum and play cleanly.",
                images = listOf("slot://hero_parts"),
                featured = false,
                created = 6
            ),
            PartProduct(
                id = "prod_16",
                name = "All-Aluminium Performance Radiator",
                categoryId = "cat_cooling",
                price = 24500,
                comparePrice = 27500,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)", "WRX / STI"),
                partNumber = "SMK-RAD-ALU",
                summary = "TIG-welded twin-core aluminium radiator eliminating plastic end-tank cracking.",
                description = "Ideal upgrade for hot city commutes and turbo builds.",
                images = listOf("slot://hero_engine"),
                featured = false,
                created = 5
            ),
            PartProduct(
                id = "prod_17",
                name = "Front Bumper Lip & Grille Trim (GC8 / GH2 / STI)",
                categoryId = "cat_body",
                price = 18500,
                stock = true,
                models = listOf("Impreza (GC8, GG2, GH2, 22B)", "WRX / STI", "Levorg", "BRZ"),
                partNumber = "SMK-BDY-LIP",
                summary = "Flexible ABS front lip and honeycomb grille trim ready for paint or gloss black install.",
                description = "Fitted and colour-matched in our Lang'ata body shop.",
                images = listOf("slot://hero_service"),
                featured = false,
                created = 4
            ),
            PartProduct(
                id = "prod_18",
                name = "LED Projector Headlight Pair",
                categoryId = "cat_electrical",
                price = 48000,
                stock = false,
                models = listOf("Forester (SF, SG, SH)", "Impreza (GC8, GG2, GH2, 22B)", "WRX / STI"),
                partNumber = "SMK-HDL-LED",
                summary = "Crisp cut-off projector headlights with DRL bar. Ask availability for exact chassis code.",
                description = "Plug-and-play housing replacement for accident or foggy headlamps.",
                images = listOf("slot://hero_service"),
                featured = false,
                created = 3
            )
        ),
        reviews = listOf(
            ReviewItem(
                id = "rev_1",
                name = "Sample Owner — Impreza GH2",
                car = "2010 Subaru Impreza GH2",
                service = "Routine Maintenance & Diagnostics",
                rating = 5,
                text = "Picked up the full GH2 service kit and had a computerized diagnostic plus radiator top hose replacement done at Academy Road. Honest mid-range pricing and smooth running since.",
                date = "Nov 2026",
                photo = "slot://workshop_bay",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_2",
                name = "Sample Owner — Forester SH",
                car = "2011 Subaru Forester SH",
                service = "Engine & Transmission Specialists",
                rating = 5,
                text = "After my engine failed upcountry, they coordinated flat-bed recovery straight to Lang'ata, installed a clean low-mileage ex-Japan engine, and handed it back running like new.",
                date = "Oct 2026",
                photo = "slot://hero_engine",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_3",
                name = "Sample Owner — Legacy BP5",
                car = "2008 Subaru Legacy BP5",
                service = "Suspension, Brakes & Steering",
                rating = 5,
                text = "Had my front lower arm bushes replaced, brake rotors skimmed, and steering converted to hydraulic. Steering feel is tight and zero brake judder on Karen roads.",
                date = "Oct 2026",
                photo = "",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_4",
                name = "Sample Owner — Forester SG",
                car = "2006 Subaru Forester SG",
                service = "Electrical & Bodywork",
                rating = 5,
                text = "Fixed a stubborn wiring fault and handled front panel beating, full spray painting, and buffing. Colour match is spotless.",
                date = "Sep 2026",
                photo = "slot://hero_service",
                published = true,
                isSample = true
            ),
            ReviewItem(
                id = "rev_5",
                name = "Sample Owner — Outback BS9",
                car = "2016 Subaru Outback BS9",
                service = "Engine & Transmission Specialists",
                rating = 5,
                text = "CVT fluid exchange and mid-pipe gasket replacement done cleanly. Zero exhaust rattle and smooth gearbox shifts.",
                date = "Sep 2026",
                photo = "",
                published = true,
                isSample = true
            )
        ),
        gallery = listOf(
            GalleryItem("gal_1", "slot://hero_engine", "Ex-Japan Boxer engine prep & telemetry check", "Engine"),
            GalleryItem("gal_2", "slot://workshop_bay", "Forester suspension bush & rotor skimming bay on Academy Rd", "Workshop"),
            GalleryItem("gal_3", "slot://hero_parts", "GH2 service kits, timing kits, brake pads & radiator hoses", "Parts"),
            GalleryItem("gal_4", "slot://hero_service", "Full spray painting, buffing & polishing finish", "Bodywork")
        ),
        team = listOf(
            TeamMember("team_1", "Sample Lead Mechanic", "Boxer Overhauls & Ex-Japan Engine Swaps", "slot://hero_engine", isSample = true),
            TeamMember("team_2", "Sample Diagnostics & Electrical Tech", "ECU Scans, CVT & Auto-Electrical Wiring", "slot://hero_service", isSample = true),
            TeamMember("team_3", "Sample Chassis & Steering Specialist", "Bushes, Rotor Skimming & Hydraulic Steering", "slot://workshop_bay", isSample = true),
            TeamMember("team_4", "Sample Bodywork & Parts Advisor", "Panel Beating, Paint & East Africa Parts Dispatch", "slot://hero_parts", isSample = true)
        ),
        faq = listOf(
            FaqItem(
                "Where is Subaru Master Mechanics Kenya located?",
                "We are located on Academy Road, Lang'ata (Plus Code: MQ73+368, Academy Road, Nairobi), conveniently serving Subaru owners across Lang'ata, Karen, and greater Nairobi."
            ),
            FaqItem(
                "Do you stock both genuine parts and ex-Japan engines/gearboxes?",
                "Yes. We supply genuine Subaru parts, full periodic service kits (including Impreza GH2 kits), and tested low-mileage ex-Japan engines and gearboxes—with reliable delivery across Kenya and East Africa."
            ),
            FaqItem(
                "Which Subaru models and chassis codes do you specialize in?",
                "We service all Subarus, with deep hands-on experience in Impreza (GC8, GG2, GH2, 22B), Forester (SF, SG, SH), Legacy & Outback (BP5, BP9, BS9), plus WRX/STI, XV/Crosstrek, Levorg, BRZ, and Tribeca."
            ),
            FaqItem(
                "Can you arrange flat-bed recovery for non-running engine swaps?",
                "Yes. We coordinate flat-bed recovery straight to our Academy Road workshop and carry out complete engine swaps through to running restoration."
            ),
            FaqItem(
                "What is your price tier?",
                "We operate in the $$ mid-range independent specialist tier—competitive pricing with genuine parts and clear KES quotes sent on WhatsApp before work begins."
            ),
            FaqItem(
                "Do you handle bodywork, panel beating, and spray painting too?",
                "Yes. Beyond mechanical and electrical work, our garage completes accident repairs, panel beating, full spray painting, buffing, and polishing."
            ),
            FaqItem(
                "How do I book or order parts?",
                "Tap any WhatsApp button to chat directly (+254 743 216 316 / wa.me/message/VW5URWVLQRQHC1), or use the Booking tab to schedule your slot."
            ),
            FaqItem(
                "Do you do electric-to-hydraulic steering conversions and rotor skimming?",
                "Yes. Both electric-to-hydraulic steering conversions and brake rotor skimming are regular in-house services under our Suspension, Brakes & Steering pillar."
            )
        )
    )
}
