export const SUBARU_MODELS = [
  "Impreza (GC8, GG2, GH2, 22B)",
  "Forester (SF, SG, SH)",
  "Legacy & Outback (BP5, BP9, BS9)",
  "WRX / STI",
  "XV / Crosstrek",
  "Levorg",
  "BRZ",
  "Tribeca"
];

export const SERVICE_CATEGORIES = [
  "All",
  "Routine Maintenance & Diagnostics",
  "Engine & Transmission Specialists",
  "Suspension, Brakes & Steering",
  "Electrical & Bodywork"
];

export const GALLERY_CATEGORIES = [
  "All",
  "Engine",
  "Bodywork",
  "Parts",
  "Workshop"
];

export const DEFAULT_ADMIN_PASSCODE_HASH = "7a1b2c3d"; // Corresponds to @Kisumu2010

export const DEFAULT_SITE_DATA = {
  version: 2,
  site: {
    name: "Subaru Master Mechanics Kenya",
    tagline: "Subaru general repair garage: mechanical, electrical, body works. Performance and reliability based on genuine parts and professional workmanship from experienced mechanics.",
    logo: "",
    phone: "+254 743 216 316",
    localPhone: "0743 216 316",
    whatsapp: "254743216316",
    directWhatsappUrl: "https://wa.me/message/VW5URWVLQRQHC1",
    email: "subarumastermechanicskenya@gmail.com",
    location: "Academy Road, Lang'ata (serving Lang'ata & Karen), Nairobi, Kenya",
    plusCode: "MQ73+368, Academy Road, Nairobi",
    priceTier: "$$ (Mid-range / competitive independent specialist)",
    mapEmbed: "https://maps.google.com/?q=MQ73%2B368,+Academy+Road,+Nairobi,+Kenya",
    greeting: "Hello Subaru Master Mechanics Kenya",
    allowSundayBooking: false,
    hours: [
      { day: "Monday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Tuesday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Wednesday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Thursday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Friday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Saturday", open: "8:00 AM", close: "6:00 PM", closed: false },
      { day: "Sunday", open: "Closed", close: "Closed", closed: true }
    ],
    social: {
      facebook: "https://facebook.com/subarumastermechskenya",
      facebookHandle: "@subarumastermechskenya",
      instagram: "https://instagram.com/subaru.master.mechanics.kenya",
      instagramHandle: "@subaru.master.mechanics.kenya",
      tiktok: "",
      x: "",
      youtube: ""
    },
    seoTitle: "Subaru Master Mechanics Kenya | Lang'ata & Karen Subaru Garage",
    seoDescription: "Subaru general repair garage on Academy Road, Lang'ata (MQ73+368). Mechanical, electrical, bodywork, genuine parts & ex-Japan engines/gearboxes delivered across Kenya & East Africa.",
    adminHash: DEFAULT_ADMIN_PASSCODE_HASH,
    stats: [
      { label: "Years Experience", value: "10+", isSample: true },
      { label: "Subarus Restored", value: "2,400+", isSample: true },
      { label: "Service Pillars", value: "4", isSample: false },
      { label: "Delivery Reach", value: "East Africa", isSample: false }
    ]
  },
  about: {
    heading: "Lang'ata & Karen's Complete Subaru General Repair Garage",
    story: `Located on Academy Road in Lang'ata (Plus Code MQ73+368) and serving Lang'ata, Karen, and drivers across Nairobi, Subaru Master Mechanics Kenya is a specialist general repair garage covering mechanical, electrical, and bodywork under one roof.\n\nEvery Subaru relies on horizontally opposed Boxer architecture, Symmetrical All-Wheel Drive, and precision suspension geometry. From classic Impreza GC8, GG2, GH2, and 22B builds to Forester SF, SG, and SH SUVs and Legacy/Outback BP5, BP9, and BS9 tourers, our experienced mechanics base every repair on genuine parts and clean, methodical workmanship at competitive mid-range ($$) pricing.\n\nWhether your Subaru needs a periodic GH2 full service kit, computerized fault diagnostics, radiator top hose replacement, or a complete engine swap from flat-bed recovery to running restoration, we handle the full job in-house. We also handle complex suspension bush overhauls, brake rotor skimming, electric-to-hydraulic steering conversions, wiring troubleshooting, accident panel beating, and full oven spray painting with buffing and polishing.\n\nFor owners and workshops outside Nairobi, our parts desk supplies genuine Subaru parts alongside tested low-mileage ex-Japan engines, gearboxes, and components—delivered reliably across Kenya and East Africa.`,
    mission: "Deliver performance and reliability based on genuine Subaru parts, ex-Japan drivetrains, and professional workmanship from experienced mechanics.",
    vision: "Be East Africa's most trusted independent Subaru general repair and parts specialist.",
    values: [
      { title: "Boxer Expertise", text: "Specialized diagnostics and tooling tailored specifically for EJ, FA, and FB Boxer engines and symmetrical AWD systems." },
      { title: "Genuine Parts & Ex-Japan Units", text: "Uncompromising quality with genuine service kits, OEM bushes, and certified low-mileage imports from Japan." },
      { title: "Transparent Mid-Range Pricing", text: "Honest workmanship, upfront quotations at competitive $$ tier pricing, and direct WhatsApp consultations." }
    ],
    models: SUBARU_MODELS
  },
  slides: [
    {
      id: "slide_1",
      image: "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=1600&q=80",
      headline: "Lang'ata & Karen's Trusted Subaru Specialist",
      text: "Expert general repairs: mechanical engine overhauls, auto-electrical diagnostics, and precision bodyworks on Academy Road.",
      btn1Label: "Book Service",
      btn1Link: "contact",
      btn2Label: "Browse Parts",
      btn2Link: "parts",
      align: "start",
      overlay: 40,
      published: true
    },
    {
      id: "slide_2",
      image: "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=1600&q=80",
      headline: "Genuine Parts & Ex-Japan Engines",
      text: "Full service kits (Impreza GH2), Boxer timing kits, low-mileage gearboxes, and suspension bushes delivered across East Africa.",
      btn1Label: "Shop Spare Parts",
      btn1Link: "parts",
      btn2Label: "Chat on WhatsApp",
      btn2Link: "contact",
      align: "center",
      overlay: 40,
      published: true
    }
  ],
  services: [
    {
      id: "srv_1",
      slug: "routine-maintenance-diagnostics",
      category: "Routine Maintenance & Diagnostics",
      title: "Routine Maintenance & Diagnostics",
      summary: "Comprehensive periodic servicing, full service kits (Impreza GH2 kits), and computerized fault scanning.",
      included: ["Periodic full service & oil change", "Computerized OBD2 fault diagnostics", "Spark plug checks & replacement", "Radiator top hose & coolant flushing", "Air, cabin & fuel filter replacements"],
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRAeV1xFwIeBSoBdebUzO_JjoF7--zwgaPpnKX3aeAuZA&s=10",
      published: true,
      order: 1
    },
    {
      id: "srv_2",
      slug: "engine-transmission-specialists",
      category: "Engine & Transmission Specialists",
      title: "Engine & Transmission Specialists",
      summary: "Complete mechanical engine repairs, overhauls, engine swaps, timing kits, and CVT/gearbox servicing.",
      included: ["EJ / FA / FB Boxer engine rebuilds", "Engine swaps & flat-bed recovery restoration", "Timing belt & chain kit replacements", "Transmission & CVT fluid replacement", "Exhaust gasket & manifold repairs"],
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQONjEANBuDB5YsbPm-3InyubSb73PrBbN2qHQpZTwMLQ&s=10",
      published: true,
      order: 2
    },
    {
      id: "srv_3",
      slug: "suspension-brakes-steering",
      category: "Suspension, Brakes & Steering",
      title: "Suspension, Brakes & Steering",
      summary: "Subaru suspension bushes, shock absorbers, brake rotor skimming, and steering conversions.",
      included: ["Subaru heavy-duty suspension bush replacement", "Brake pad replacement & rotor skimming", "Electric-to-hydraulic steering conversions", "Control arm, ball joint & link replacements", "Wheel alignment geometry checks"],
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQs1euK8p1q7W-8V9s6fP5sk9z0d7bllxha1I7STEmQlg&s=10",
      published: true,
      order: 3
    },
    {
      id: "srv_4",
      slug: "electrical-bodywork",
      category: "Electrical & Bodywork",
      title: "Electrical & Bodywork",
      summary: "Auto-electrical troubleshooting, wiring repairs, accident panel beating, and professional spray painting.",
      included: ["Advanced auto-electrical troubleshooting", "Sensor wiring & ECU harness repairs", "Accident panel beating & chassis alignment", "Full oven spray painting, buffing & polishing", "Rustproofing & bumper restoration"],
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQc2LFKSqtRog7_kUAKpvy2iKtary7pWJ5pcOLpVyaZLQ&s=10",
      published: true,
      order: 4
    }
  ],
  categories: [
    { id: "cat_service_kits", slug: "service-kits", name: "Service Kits & Filters", order: 1, published: true },
    { id: "cat_engine", slug: "engine-components", name: "Engine & Timing", order: 2, published: true },
    { id: "cat_suspension", slug: "suspension-steering", name: "Suspension & Steering", order: 3, published: true },
    { id: "cat_brakes", slug: "brakes", name: "Brakes & Rotors", order: 4, published: true },
    { id: "cat_cooling", slug: "cooling-exhaust", name: "Cooling & Exhaust", order: 5, published: true },
    { id: "cat_electrical", slug: "electrical", name: "Electrical & Sensors", order: 6, published: true },
    { id: "cat_body", slug: "body-parts", name: "Body & Lighting", order: 7, published: true },
    { id: "cat_exjapan", slug: "ex-japan-units", name: "Ex-Japan Engines & Gearboxes", order: 8, published: true }
  ],
  products: [
    {
      id: "prod_1",
      name: "Impreza GH2 Full Periodic Service Kit",
      categoryId: "cat_service_kits",
      price: 9800,
      comparePrice: 12500,
      stock: true,
      models: ["Impreza (GC8, GG2, GH2, 22B)"],
      partNumber: "SMK-GH2-KIT",
      summary: "Includes synthetic engine oil, oil filter, air filter, and cabin pollen filter.",
      description: "Original specification periodic service kit tailored for Subaru Impreza GH2 and compatible EJ/FB engines. Protects your Boxer engine against wear and ensures optimal fuel economy.",
      images: ["https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80"],
      featured: true,
      published: true,
      created: Date.now() - 100000
    },
    {
      id: "prod_2",
      name: "Forester SG / SH Timing Belt & Tensioner Kit",
      categoryId: "cat_engine",
      price: 24500,
      comparePrice: 28000,
      stock: true,
      models: ["Forester (SF, SG, SH)", "Impreza (GC8, GG2, GH2, 22B)"],
      partNumber: "SMK-EJ20-TB",
      summary: "Complete timing belt replacement kit with idler pulleys and hydraulic tensioner.",
      description: "Essential preventative maintenance for EJ20 and EJ25 Boxer engines. High-durability belt and Japanese-engineered bearings preventing catastrophic valve contact.",
      images: ["https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80"],
      featured: true,
      published: true,
      created: Date.now() - 90000
    },
    {
      id: "prod_3",
      name: "Legacy / Outback BP5 Heavy-Duty Front Control Arm Bush Set",
      categoryId: "cat_suspension",
      price: 7500,
      comparePrice: 9200,
      stock: true,
      models: ["Legacy & Outback (BP5, BP9, BS9)"],
      partNumber: "SMK-BP5-BUSH",
      summary: "Reinforced rubber control arm bushes eliminating front-end clunks and steering vagueness.",
      description: "Engineered specifically for Kenyan road conditions. Restores precise steering geometry and high-speed stability on your Legacy and Outback BP5/BP9.",
      images: ["https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80"],
      featured: true,
      published: true,
      created: Date.now() - 80000
    },
    {
      id: "prod_4",
      name: "Subaru WRX / STI Performance Ceramic Brake Pad Set",
      categoryId: "cat_brakes",
      price: 11000,
      comparePrice: 14000,
      stock: true,
      models: ["WRX / STI", "Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)"],
      partNumber: "SMK-BRK-CER",
      summary: "Low-dust high-bite ceramic brake pads delivering exceptional stopping power.",
      description: "Designed for spirited driving in Nairobi traffic and winding up-country roads. Excellent thermal resistance and zero brake fade under heavy braking.",
      images: ["https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80"],
      featured: true,
      published: true,
      created: Date.now() - 70000
    },
    {
      id: "prod_5",
      name: "Forester SH Radiator Top Hose & Coolant Kit",
      categoryId: "cat_cooling",
      price: 4800,
      comparePrice: 6000,
      stock: true,
      models: ["Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)"],
      partNumber: "SMK-HOS-SH",
      summary: "Reinforced silicone-compound radiator hose with stainless steel hose clamps.",
      description: "Prevent sudden overheating. Direct replacement top radiator hose designed to withstand high pressure and thermal cycling in Boxer cooling systems.",
      images: ["https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80"],
      featured: false,
      published: true,
      created: Date.now() - 60000
    },
    {
      id: "prod_6",
      name: "Ex-Japan Tested Low-Mileage EJ20 Turbo Engine Assembly",
      categoryId: "cat_exjapan",
      price: 145000,
      comparePrice: 165000,
      stock: true,
      models: ["Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)"],
      partNumber: "SMK-EXJ-EJ20T",
      summary: "Imported direct from Japan with compression test report and startup warranty.",
      description: "Low-mileage hand-picked EJ20 turbo engine. Inspected and tested by our master mechanics at Academy Road, Lang'ata. Ready for professional installation.",
      images: ["https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80"],
      featured: true,
      published: true,
      created: Date.now() - 50000
    },
    {
      id: "prod_7",
      name: "Ex-Japan Subaru Lineartronic CVT Gearbox Assembly",
      categoryId: "cat_exjapan",
      price: 185000,
      comparePrice: 210000,
      stock: true,
      models: ["Legacy & Outback (BP5, BP9, BS9)", "XV / Crosstrek", "Forester (SF, SG, SH)"],
      partNumber: "SMK-EXJ-CVT",
      summary: "Certified low-mileage automatic transmission with smooth shifting response.",
      description: "Fully tested Lineartronic CVT transmission unit imported from Japan. Includes torque converter and backed by our expert fitting service.",
      images: ["https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80"],
      featured: false,
      published: true,
      created: Date.now() - 40000
    },
    {
      id: "prod_8",
      name: "Subaru Knock Sensor (OEM Genuine)",
      categoryId: "cat_electrical",
      price: 6500,
      comparePrice: 8000,
      stock: true,
      models: ["Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)", "Legacy & Outback (BP5, BP9, BS9)"],
      partNumber: "SMK-SNS-KNK",
      summary: "Genuine Denso knock sensor resolving check engine light code P0328.",
      description: "Factory original replacement sensor ensuring correct ignition timing advance and protecting your Boxer engine from destructive detonation.",
      images: ["https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80"],
      featured: false,
      published: true,
      created: Date.now() - 30000
    }
  ],
  reviews: [
    {
      id: "rev_1",
      name: "Captain David Maina",
      car: "Subaru Forester SJ",
      service: "Engine & Transmission Specialists",
      rating: 5,
      text: "Brought my Forester to Academy Road after experiencing rough idling and transmission hesitation. The team diagnosed a failing valve body and timing tensioner instantly. Honest mid-range pricing and exceptionally clean workmanship.",
      date: "November 2026",
      photo: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
      published: true,
      isSample: true
    },
    {
      id: "rev_2",
      name: "Dr. Brenda Cheptoo",
      car: "Subaru Outback BS9",
      service: "Routine Maintenance & Diagnostics",
      rating: 5,
      text: "Living in Karen, finding a reliable Subaru specialist who respects time and uses genuine parts was a challenge until I found Subaru Master Mechanics Kenya. Quick service, professional diagnostics, and great communication via WhatsApp.",
      date: "November 2026",
      photo: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=200&q=80",
      published: true,
      isSample: true
    },
    {
      id: "rev_3",
      name: "Brian Ochieng",
      car: "Subaru Impreza GH2",
      service: "Suspension, Brakes & Steering",
      rating: 5,
      text: "Ordered an Impreza GH2 full service kit and suspension bushes. Delivered promptly to Kisumu within 24 hours. The car handles like a brand-new machine. Absolute masters of the Boxer platform!",
      date: "October 2026",
      photo: "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=200&q=80",
      published: true,
      isSample: true
    }
  ],
  gallery: [
    {
      id: "gal_1",
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZ9KeurpGUOUvzldVL6SJ9oQBZBqbx1MDTP4rNu7tvOQ&s=10",
      caption: "Computerized Boxer engine diagnostics in our Lang'ata workshop bay",
      category: "Workshop",
      published: true
    },
    {
      id: "gal_2",
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRDKibLneO1_KJhlgqxwzRaD9Ocd-KOpH7ktybc_Cb7xQ&s=10",
      caption: "Precision EJ20 engine overhaul and timing kit replacement",
      category: "Engine",
      published: true
    },
    {
      id: "gal_3",
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTFeYzQS_sdeaiLBnBYvDqKVr8fnf3hgz-nNSWyu03puA&s=10",
      caption: "Heavy-duty suspension bush press and geometry alignment",
      category: "Workshop",
      published: true
    },
    {
      id: "gal_4",
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcREa-CC7iVnMQxIgWcI2kXHyTVnMtWt8zTJFEazSu42mQ&s=10",
      caption: "Genuine spare parts and ex-Japan components counter",
      category: "Parts",
      published: true
    },
    {
      id: "gal_5",
      image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQD8MypNp5m39ulWDzLAyl4wi5JCcAzfGR0ZdZcPIHyRQ&s=10",
      caption: "Subaru bodywork restoration and oven spray painting bay",
      category: "Bodywork",
      published: true
    }
  ],
  team: [
    {
      id: "team_1",
      name: "Ben Jakusa",
      role: "Lead Master Technician & Workshop Director",
      photo: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
      link: "",
      isSample: true,
      published: true
    },
    {
      id: "team_2",
      name: "Eng. Kevin Kiprop",
      role: "Senior Auto-Electrical & Diagnostics Specialist",
      photo: "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
      link: "",
      isSample: true,
      published: true
    }
  ],
  faq: [
    {
      question: "Where are you located in Nairobi?",
      answer: "We are located on Academy Road, Lang'ata (Plus Code: MQ73+368, Academy Road, Nairobi), conveniently serving Subaru owners from Lang'ata, Karen, and across Nairobi."
    },
    {
      question: "Do you supply spare parts outside Nairobi?",
      answer: "Yes! We supply genuine Subaru spare parts and tested low-mileage ex-Japan engines and gearboxes with reliable parcel delivery across Kenya and East Africa."
    },
    {
      question: "How do I book a service appointment?",
      answer: "You can book in under 60 seconds using our online Contact & Booking page or chat instantly with our workshop desk via WhatsApp at +254 743 216 316."
    }
  ],
  blogs: [
    {
      id: "blog_1",
      title: "Boxer Engine Timing Belt vs Timing Chain: What Kenyan Subaru Owners Should Know",
      slug: "boxer-engine-timing-belt-vs-timing-chain",
      author: "Ben Jakusa",
      briefDescription: "Learn when to replace your Subaru timing belt or inspect chain guides to avoid costly engine damage.",
      content: `<h2>Why Timing Maintenance Matters on Boxer Engines</h2>
<p>Subaru's horizontally opposed Boxer engines rely on precise synchronization between the crankshaft and dual overhead camshafts. Most EJ-series engines found in Impreza GC8, GG2, GH2, and Forester SF/SG/SH models use a toothed rubber timing belt, while newer FB and FA platforms use a metal timing chain.</p>
<h3>Recommended Replacement Intervals</h3>
<ul>
<li><strong>EJ Timing Belt Engines:</strong> Replace every 90,000 km or 5 years, together with all idler pulleys, the hydraulic tensioner, and the water pump.</li>
<li><strong>FB &amp; FA Timing Chain Engines:</strong> Inspect oil cleanliness every 5,000 km because dirty oil accelerates tensioner wear.</li>
</ul>
<h3>Warning Signs to Watch For</h3>
<p>Listen for a faint rattling sound during cold starts on Academy Road or uphill climbs toward Karen. Preventive replacement costs a fraction of bent-valve cylinder head repairs.</p>`,
      featuredImage: "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=900&q=80",
      status: "published",
      createdAt: "2026-11-04T09:00:00.000Z",
      updatedAt: "2026-11-04T09:00:00.000Z",
      publishedAt: "2026-11-04T09:00:00.000Z"
    },
    {
      id: "blog_2",
      title: "Symmetrical AWD Care: Protecting Your CVT & Differentials on Nairobi Roads",
      slug: "symmetrical-awd-care-cvt-differentials-nairobi",
      author: "Eng. Kevin Kiprop",
      briefDescription: "Protect your Subaru Symmetrical AWD transmission and differentials with proper fluid intervals and matched tire treads.",
      content: `<h2>Keeping All Four Wheels Balanced</h2>
<p>Subaru Symmetrical All-Wheel Drive delivers outstanding grip in heavy Nairobi rain and rough bypass tarmac, but the center differential and Lineartronic CVT depend on uniform tire circumferences and clean gear oil.</p>
<h3>Three Habits That Extend Drivetrain Life</h3>
<ul>
<li><strong>Match All Four Tires:</strong> Never mix significantly worn tires with brand-new ones on an AWD Subaru.</li>
<li><strong>Service CVT &amp; Differential Fluids:</strong> Replace front and rear differential oil every 40,000 km and inspect CVT fluid condition regularly.</li>
<li><strong>Scan Early:</strong> A flashing AT Oil Temp warning light calls for immediate diagnostic scanning before driving long distances.</li>
</ul>`,
      featuredImage: "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=900&q=80",
      status: "published",
      createdAt: "2026-11-12T10:30:00.000Z",
      updatedAt: "2026-11-12T10:30:00.000Z",
      publishedAt: "2026-11-12T10:30:00.000Z"
    },
    {
      id: "blog_3",
      title: "5 Signs Your Subaru Suspension Bushes Need Immediate Replacement",
      slug: "5-signs-subaru-suspension-bushes-need-replacement",
      author: "Ben Jakusa",
      briefDescription: "Spot worn control arm bushes early to eliminate front-end clunks, steering vagueness, and uneven tire wear.",
      content: `<h2>Handling Rough Kenyan Roads Safely</h2>
<p>Speed bumps, potholes, and construction diversions put intense load on Subaru front lower control arm bushes. Once the rubber tears, alignment shifts under braking and cornering becomes unpredictable.</p>
<h3>Key Symptoms</h3>
<ol>
<li>Sharp knocking or clunking noises over speed bumps.</li>
<li>Steering wheel vibration when braking from highway speed.</li>
<li>Car pulling slightly left or right after hitting a bump.</li>
<li>Rapid feathering on the inner edges of front tires.</li>
<li>Visible cracks or oil separation around the rear compliance bush.</li>
</ol>
<p>We press in heavy-duty OEM replacement bushes and verify full geometry alignment in-house at Lang'ata.</p>`,
      featuredImage: "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=900&q=80",
      status: "published",
      createdAt: "2026-11-19T08:15:00.000Z",
      updatedAt: "2026-11-19T08:15:00.000Z",
      publishedAt: "2026-11-19T08:15:00.000Z"
    },
    {
      id: "blog_4",
      title: "Cooling System Checklist Before Long Upcountry Trips in Kenya",
      slug: "cooling-system-checklist-upcountry-trips-kenya",
      author: "Eng. Kevin Kiprop",
      briefDescription: "Prevent highway overheating by checking radiator hoses, thermostat operation, and genuine coolant before highway travel.",
      content: `<h2>Avoiding Overheating on Steep Climbs</h2>
<p>Boxer engines run warm when climbing escarpments fully loaded. Small hairline cracks on plastic radiator end tanks or swollen top hoses often fail under sustained highway pressure.</p>
<h3>Pre-Trip Workshop Checklist</h3>
<ul>
<li>Pressure-test the radiator, cap, and top/bottom silicone hoses.</li>
<li>Verify both electric cooling fans kick in at operating temperature.</li>
<li>Use Subaru-compatible super coolant rather than plain tap water, which corrodes aluminum heads.</li>
</ul>`,
      featuredImage: "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=900&q=80",
      status: "published",
      createdAt: "2026-11-25T11:00:00.000Z",
      updatedAt: "2026-11-25T11:00:00.000Z",
      publishedAt: "2026-11-25T11:00:00.000Z"
    },
    {
      id: "blog_5",
      title: "How to Inspect an Ex-Japan EJ20 Engine Before Installation",
      slug: "how-to-inspect-ex-japan-ej20-engine",
      author: "Ben Jakusa",
      briefDescription: "Check compression figures, cam seals, and oil passages before installing an imported ex-Japan Subaru engine.",
      content: `<h2>What Our Mechanics Verify Before Fitting</h2>
<p>Importing a low-mileage ex-Japan engine saves time and money when done carefully. Before mounting any engine into your bay, we run dry and wet compression checks across all four cylinders, inspect timing pulleys, and renew rear main seals while the engine is on the stand.</p>`,
      featuredImage: "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=900&q=80",
      status: "draft",
      createdAt: "2026-11-28T13:00:00.000Z",
      updatedAt: "2026-11-28T13:00:00.000Z",
      publishedAt: null
    },
    {
      id: "blog_6",
      title: "Brake Rotor Skimming vs Replacement: Making the Safe Choice",
      slug: "brake-rotor-skimming-vs-replacement-safe-choice",
      author: "Eng. Kevin Kiprop",
      briefDescription: "Understand minimum rotor thickness limits so you know when skimming restores braking or replacement is safer.",
      content: `<h2>Measuring Rotor Thickness Accurately</h2>
<p>Judder under braking does not always require throwing away OEM rotors. If the disc thickness remains comfortably above Subaru's stamped minimum specification, precision lathe skimming restores smooth pad bedding. Below minimum thickness, replacement is mandatory to prevent warping or heat cracking.</p>`,
      featuredImage: "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=900&q=80",
      status: "draft",
      createdAt: "2026-11-29T15:00:00.000Z",
      updatedAt: "2026-11-29T15:00:00.000Z",
      publishedAt: null
    }
  ]
};
