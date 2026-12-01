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
      overlay: 60,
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
      overlay: 65,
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
      image: "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80",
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
      image: "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80",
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
      image: "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80",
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
      image: "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80",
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
      image: "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80",
      caption: "Computerized Boxer engine diagnostics in our Lang'ata workshop bay",
      category: "Workshop",
      published: true
    },
    {
      id: "gal_2",
      image: "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80",
      caption: "Precision EJ20 engine overhaul and timing kit replacement",
      category: "Engine",
      published: true
    },
    {
      id: "gal_3",
      image: "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80",
      caption: "Heavy-duty suspension bush press and geometry alignment",
      category: "Workshop",
      published: true
    },
    {
      id: "gal_4",
      image: "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80",
      caption: "Genuine spare parts and ex-Japan components counter",
      category: "Parts",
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
    },
    {
      question: "What is your admin passcode?",
      answer: "The admin panel is protected by password `@Kisumu2010`. Authorized workshop admins can manage products, pricing, and site configuration."
    }
  ]
};
