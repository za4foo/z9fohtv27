(function () {
  "use strict";

  const FIRESTORE_BASE =
    "https://firestore.googleapis.com/v1/projects/gen-lang-client-0845318495/databases/ai-studio-android-z9fohtv-d9027daf-db16-4f46-b436-1fd296110509/documents";

  const STORAGE_FAVS = "z9fohtv_ios_favs";
  const STORAGE_RECENT = "z9fohtv_ios_recent";
  const STORAGE_LANG = "z9fohtv_ios_lang";
  const STORAGE_BANNER_DISMISSED = "z9fohtv_ios_banner_dismissed";
  const STORAGE_TG_HIDDEN = "z9fohtv_hide_telegram_prompt";
  const STORAGE_SETTINGS = "z9fohtv_ios_settings_v1";
  const STORAGE_CLOUD_CACHE = "z9fohtv_cloud_cache_v1";
  const STORAGE_CUSTOM_ORDER = "z9fohtv_custom_channel_order_v1";
  const TV_UA_REGEX =
    /web0s|webos|lg browser|netcast|tizen|smart-tv|smarttv|bravia|android tv|googletv|aft[a-z0-9]|hbbtv|viera|hisense|tcl|general/i;
  const IS_SMART_TV =
    TV_UA_REGEX.test(navigator.userAgent || "") ||
    (window.innerWidth >= 960 &&
      (!("ontouchstart" in window) || navigator.maxTouchPoints === 0) &&
      /linux|android|tv/i.test(navigator.userAgent || ""));
  if (IS_SMART_TV) {
    try {
      document.documentElement.classList.add("tv-mode");
    } catch {}
  }
  const IS_ANDROID = /android/i.test(navigator.userAgent || "");
  const DEFAULT_TELEGRAM_URL = "https://t.me/z9fohtv";
  const DEFAULT_WEBSITE_URL = "https://z9tvplus.carrd.co/";
  const DOWNLOADER_CODE_PHONE = "1947668";
  const DOWNLOADER_CODE_TV = "7137206";
  const APP_VERSION_LABEL = "Version 2.19 (21)";
  const APP_VERSION_CODE = 21;

  const CAT_LABELS = {
    ALL: { BADINI: "هەمی", SORANI: "هەموو", ARABIC: "الكل", ENGLISH: "All" },
    FAVORITES: { BADINI: "دڵخواز", SORANI: "دڵخواز", ARABIC: "المفضلة", ENGLISH: "Favorites" },
    KURDISH: { BADINI: "کوردی", SORANI: "کوردی", ARABIC: "كردية", ENGLISH: "Kurdish" },
    LOCAL: { BADINI: "کوردی نافخۆیی", SORANI: "کوردی ناوخۆیی", ARABIC: "كردية محلية", ENGLISH: "Kurdish Local" },
    TURKISH: { BADINI: "تورکی", SORANI: "تورکی", ARABIC: "تركية", ENGLISH: "Turkish" },
    UHD_4K: { BADINI: "4K UHD", SORANI: "4K UHD", ARABIC: "4K UHD", ENGLISH: "4K UHD" },
    OSN: { BADINI: "OSN", SORANI: "OSN", ARABIC: "OSN", ENGLISH: "OSN" },
    SPORTS: { BADINI: "وەرزشی", SORANI: "وەرزشی", ARABIC: "رياضة", ENGLISH: "Sports" },
    BEIN_SPORTS: { BADINI: "beIN Sports", SORANI: "beIN Sports", ARABIC: "beIN Sports", ENGLISH: "beIN Sports" },
    ALWAN_SPORT: { BADINI: "Alwan Sport", SORANI: "Alwan Sport", ARABIC: "Alwan Sport", ENGLISH: "Alwan Sport" },
    SOLO_SPORT: { BADINI: "Solo Sport", SORANI: "Solo Sport", ARABIC: "Solo Sport", ENGLISH: "Solo Sport" },
    KURD_SPORT: { BADINI: "Kurd Sport", SORANI: "Kurd Sport", ARABIC: "Kurd Sport", ENGLISH: "Kurd Sport" },
    KURD_MOVIES: { BADINI: "Kurd Movies", SORANI: "Kurd Movies", ARABIC: "Kurd Movies", ENGLISH: "Kurd Movies" },
    BEIN_ENTERTAINMENT: { BADINI: "beIN Ent", SORANI: "beIN Ent", ARABIC: "beIN Ent", ENGLISH: "beIN Ent" },
    MBC: { BADINI: "MBC", SORANI: "MBC", ARABIC: "MBC", ENGLISH: "MBC" },
    MOVIE: { BADINI: "فلم", SORANI: "فیلم", ARABIC: "أفلام", ENGLISH: "Movie" },
    QURAN: { BADINI: "قورئان", SORANI: "قورئان", ARABIC: "القرآن الكريم", ENGLISH: "Quran" },
    KIDS: { BADINI: "زارۆکان", SORANI: "منداڵان", ARABIC: "أطفال", ENGLISH: "Kids" },
    INTERNATIONAL: { BADINI: "جیهانی", SORANI: "جیهانی", ARABIC: "عالمية", ENGLISH: "World" },
  };

  const I18N = {
    BADINI: {
      dir: "rtl",
      langAttr: "ku",
      navHome: "سەرەکی",
      navLive: "Live TV",
      navMovies: "فلم",
      navMatches: "یاری",
      navFavorites: "دڵخواز",
      navSettings: "ڕێکخستن",
      langLabel: "زمان / Language",
      quickLinksLabel: "بەشێن بەرنامەی",
      addToHome: "زێدەکرن ل سەر شاشا تەلەفۆنێ",
      liveHeader: "Live TV • دواترین کەناڵێن لێدایی",
      moviesHeader: "فلم و زنجیرێن نوو",
      seeAll: "هەمی ببینە",
      searchHint: "گەڕیان ل دووڤ کەناڵان و فلمان...",
      emptyFavs: "هێشتا چ کەناڵ د لیستا دڵخواز دا نینن",
      emptySearch: "چ کەناڵ نەهاتە دیتن",
      buffering: "ل سەرەدا بارکرنێ...",
      streamErrTitle: "ئەڤ کەناڵە نوکە بەردەست نینە",
      streamErrSub: "تکایە دووبارە هەول بدە یان کەناڵەکا دی هەلبژێرە.",
      retry: "دووبارە هەول بدە",
      nextChannel: "کەناڵا دی",
      back: "زڤڕین",
      playingNow: "پەخش",
      watchMatch: "بەخشا یاریێ",
      allChannels: "هەمی کەناڵ",
      reorderChannels: "گوهۆڕینا ڕیزبەندیا کەناڵان",
      doneReordering: "تەمام",
      vodAll: "هەمی",
      vodMovies: "فلم",
      vodSeries: "زنجیرە",
      dayAll: "هەمی",
      dayYesterday: "دووهی",
      dayToday: "ئەڤرۆ",
      dayTomorrow: "سباهی",
      statusLive: "ڕاستەوخۆ",
      statusUpcoming: "نێزیکە",
      statusFt: "تەمام",
      serverLabel: "سێرڤەر",
      installAction: "زێدەکرن نوکە",
      drawerBadge: "هەمی تەلەفۆن و وێب • v2.44",
    },
    SORANI: {
      dir: "rtl",
      langAttr: "ku",
      navHome: "سەرەکی",
      navLive: "Live TV",
      navMovies: "فیلم",
      navMatches: "یاری",
      navFavorites: "دڵخواز",
      navSettings: "ڕێکخستنەکان",
      langLabel: "زمان / Language",
      quickLinksLabel: "بەشەکانی بەرنامە",
      addToHome: "زیادکردن بۆ سەر شاشەی مۆبایل",
      liveHeader: "Live TV • دوایین کەناڵە بینراوەکان",
      moviesHeader: "فیلم و زنجیرە نوێیەکان",
      seeAll: "هەمووی ببینە",
      searchHint: "گەڕان بەدوای کەناڵ و فیلمەکاندا...",
      emptyFavs: "هێشتا هیچ کەناڵێک لە دڵخوازەکاندا نییە",
      emptySearch: "هیچ کەناڵێک نەدۆزرایەوە",
      buffering: "چاوەڕوانبە...",
      streamErrTitle: "ئەم کەناڵە ئێستا بەردەست نییە",
      streamErrSub: "تکایە دووبارە هەوڵ بدەرەوە یان کەناڵێکی تر هەڵبژێرە.",
      retry: "دووبارە هەوڵ بدە",
      nextChannel: "کەناڵی تر",
      back: "گەڕانەوە",
      playingNow: "پەخش",
      watchMatch: "پەخشی یاری",
      allChannels: "هەموو کەناڵەکان",
      reorderChannels: "گۆڕینی ڕیزبەندی کەناڵەکان",
      doneReordering: "تەواو",
      vodAll: "هەموو",
      vodMovies: "فیلم",
      vodSeries: "زنجیرە",
      dayAll: "هەموو",
      dayYesterday: "دوێنێ",
      dayToday: "ئەمڕۆ",
      dayTomorrow: "سبەینێ",
      statusLive: "ڕاستەوخۆ",
      statusUpcoming: "داهاتوو",
      statusFt: "کۆتایی",
      serverLabel: "سێرڤەر",
      installAction: "دابەزاندن ئێستا",
      drawerBadge: "هەموو مۆبایل و وێب • v2.44",
    },
    ARABIC: {
      dir: "rtl",
      langAttr: "ar",
      navHome: "الرئيسية",
      navLive: "Live TV",
      navMovies: "أفلام",
      navMatches: "مباريات",
      navFavorites: "المفضلة",
      navSettings: "الإعدادات",
      langLabel: "اللغة / Language",
      quickLinksLabel: "أقسام التطبيق",
      addToHome: "إضافة للشاشة الرئيسية",
      liveHeader: "Live TV • آخر القنوات المشاهدة",
      moviesHeader: "أفلام ومسلسلات",
      seeAll: "عرض الكل",
      searchHint: "ابحث عن القنوات والأفلام...",
      emptyFavs: "لا توجد قنوات مفضلة حتى الآن",
      emptySearch: "لم يتم العثور على قنوات",
      buffering: "جاري التحميل...",
      streamErrTitle: "هذه القناة غير متوفرة حالياً",
      streamErrSub: "يرجى المحاولة مرة أخرى أو اختيار قناة أخرى.",
      retry: "إعادة المحاولة",
      nextChannel: "القناة التالية",
      back: "رجوع",
      playingNow: "مباشر",
      watchMatch: "مشاهدة المباراة",
      allChannels: "كل القنوات",
      reorderChannels: "ترتيب القنوات",
      doneReordering: "تم",
      vodAll: "الكل",
      vodMovies: "أفلام",
      vodSeries: "مسلسلات",
      dayAll: "الكل",
      dayYesterday: "أمس",
      dayToday: "اليوم",
      dayTomorrow: "غداً",
      statusLive: "مباشر",
      statusUpcoming: "قادم",
      statusFt: "انتهت",
      serverLabel: "السيرفر",
      installAction: "تثبيت الآن",
      drawerBadge: "جميع الهواتف والويب • v2.44",
    },
    ENGLISH: {
      dir: "ltr",
      langAttr: "en",
      navHome: "Home",
      navLive: "Live TV",
      navMovies: "Movies",
      navMatches: "Events",
      navFavorites: "Favorites",
      navSettings: "Settings",
      langLabel: "Language",
      quickLinksLabel: "Sections",
      addToHome: "Install Web App",
      liveHeader: "Live TV • Recently Watched",
      moviesHeader: "Movies & Series",
      seeAll: "See All",
      searchHint: "Search channels & movies...",
      emptyFavs: "No favorite channels saved yet",
      emptySearch: "No channels found",
      buffering: "Loading stream...",
      streamErrTitle: "Stream currently unavailable",
      streamErrSub: "Please retry or pick another channel.",
      retry: "Retry",
      nextChannel: "Next Channel",
      back: "Back",
      playingNow: "LIVE",
      watchMatch: "Watch Live",
      allChannels: "All Channels",
      reorderChannels: "Reorder Channels",
      doneReordering: "Done",
      vodAll: "All",
      vodMovies: "Movies",
      vodSeries: "Series",
      dayAll: "All",
      dayYesterday: "Yesterday",
      dayToday: "Today",
      dayTomorrow: "Tomorrow",
      statusLive: "LIVE",
      statusUpcoming: "UPCOMING",
      statusFt: "FT",
      serverLabel: "Server",
      installAction: "Install App",
      drawerBadge: "All Phones & Web • v2.44",
    },
  };

  const CATEGORY_ORDER = [
    "ALL",
    "KURDISH",
    "LOCAL",
    "TURKISH",
    "UHD_4K",
    "OSN",
    "INTERNATIONAL",
    "SPORTS",
    "BEIN_SPORTS",
    "ALWAN_SPORT",
    "SOLO_SPORT",
    "KURD_SPORT",
    "KURD_MOVIES",
    "BEIN_ENTERTAINMENT",
    "MBC",
    "MOVIE",
    "QURAN",
    "KIDS",
    "FAVORITES",
  ];

  const DEFAULT_SETTINGS = {
    liveEventNotifications: true,
    parentalEnabled: false,
    parentalPin: "",
    themeMode: "DARK", // LIGHT | DARK | SYSTEM
    preferredAudio: "SYSTEM_DEFAULT",
    preferredSubtitle: "SYSTEM_DEFAULT",
    streamProxyUrl: "",
    maxSimultaneousDownloads: 2,
    downloadWifiOnly: true,
    subtitleStyle: {
      fontFamily: "DEFAULT",
      textSizePercent: 100,
      textColorHex: "#FFFFFF",
      textOpacityPercent: 100,
      edgeType: "NONE",
      backgroundOpacityPercent: 0,
      verticalPositionPercent: 15,
    },
  };

  function loadSettings() {
    const saved = loadJson(STORAGE_SETTINGS, null);
    if (!saved || typeof saved !== "object") {
      return { ...DEFAULT_SETTINGS, subtitleStyle: { ...DEFAULT_SETTINGS.subtitleStyle } };
    }
    return {
      ...DEFAULT_SETTINGS,
      ...saved,
      subtitleStyle: {
        ...DEFAULT_SETTINGS.subtitleStyle,
        ...(saved.subtitleStyle || {}),
      },
    };
  }

  const baseCatalog = window.Z9FOH_CATALOG || { channels: [], vod: [], slides: [], matches: [] };
  const cachedCloud = loadJson(STORAGE_CLOUD_CACHE, null);
  const state = {
    lang: loadJson(STORAGE_LANG, "BADINI"),
    tab: "HOME",
    category: "ALL",
    playerCategory: "ALL",
    search: "",
    channels:
      cachedCloud && Array.isArray(cachedCloud.channels) && cachedCloud.channels.length
        ? cachedCloud.channels
        : [...(baseCatalog.channels || [])],
    vod:
      cachedCloud && Array.isArray(cachedCloud.vod) && cachedCloud.vod.length
        ? cachedCloud.vod
        : [...(baseCatalog.vod || [])],
    slides:
      cachedCloud && Array.isArray(cachedCloud.slides) && cachedCloud.slides.length
        ? cachedCloud.slides
        : [...(baseCatalog.slides || [])],
    matches:
      cachedCloud && Array.isArray(cachedCloud.matches) && cachedCloud.matches.length
        ? cachedCloud.matches
        : [...(baseCatalog.matches || [])],
    favorites: new Set(loadJson(STORAGE_FAVS, [])),
    recent: loadJson(STORAGE_RECENT, []),
    customChannelOrder: loadJson(STORAGE_CUSTOM_ORDER, []),
    isReorderingChannels: false,
    webPlayableOnly: false,
    categoryOrder:
      cachedCloud && Array.isArray(cachedCloud.categoryOrder) && cachedCloud.categoryOrder.length
        ? cachedCloud.categoryOrder
        : [],
    vodFilter: "ALL",
    vodGenre: "ALL",
    matchDayFilter: "ALL",
    activeChannel: null,
    activeVod: null,
    hlsInstance: null,
    isMuted: false,
    heroTimer: null,
    telegramUrl: (cachedCloud && cachedCloud.telegramUrl) || DEFAULT_TELEGRAM_URL,
    websiteUrl: (cachedCloud && cachedCloud.websiteUrl) || DEFAULT_WEBSITE_URL,
    updateConfig: null,
    tgPromptShown: false,
    settings: loadSettings(),
    parentalUnlocked: false,
    cacheSizeText: "—",
    deferredInstallPrompt: null,
  };

  function getOrderedCategories() {
    const cloud = Array.isArray(state.categoryOrder) ? state.categoryOrder : [];
    if (!cloud.length) return CATEGORY_ORDER;
    const known = new Set(CATEGORY_ORDER);
    const cleaned = cloud.filter((c) => c && c !== "ALL" && c !== "FAVORITES" && known.has(c));
    const missing = CATEGORY_ORDER.filter(
      (c) => c !== "ALL" && c !== "FAVORITES" && !cleaned.includes(c)
    );
    return ["ALL", ...cleaned, ...missing, "FAVORITES"];
  }

  function saveSettings() {
    saveJson(STORAGE_SETTINGS, state.settings);
  }

  // Safe DOM helpers (avoid XSS from remote strings)
  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function normalizePlayableUrl(raw) {
    if (typeof raw !== "string") return "";
    let trimmed = raw.trim();
    if (!trimmed) return "";
    if (trimmed.includes(" ")) trimmed = trimmed.replace(/ /g, "%20");
    if (/drive\.google\.com/i.test(trimmed)) {
      const m = trimmed.match(/\/file\/d\/([a-zA-Z0-9_-]+)/) || trimmed.match(/[?&]id=([a-zA-Z0-9_-]+)/);
      if (m && m[1]) {
        return `https://drive.usercontent.google.com/download?id=${m[1]}&export=download&confirm=t`;
      }
    }
    return trimmed;
  }

  function safeUrl(url) {
    if (typeof url !== "string") return "";
    const trimmed = url.trim();
    if (/^https?:\/\//i.test(trimmed)) return trimmed;
    if (/^(\.|)\/(assets|icons)\/[a-zA-Z0-9_.\-/]+$/.test(trimmed)) return trimmed;
    return "";
  }

  function resolveTelegramUrl(raw) {
    if (typeof raw !== "string") return DEFAULT_TELEGRAM_URL;
    const trimmed = raw.trim();
    if (!trimmed) return DEFAULT_TELEGRAM_URL;
    if (/^https?:\/\//i.test(trimmed)) return trimmed;
    if (trimmed.includes("://") || /^javascript:/i.test(trimmed)) return DEFAULT_TELEGRAM_URL;
    const handle = trimmed.replace(/^[@/]+/, "");
    return handle ? `https://t.me/${handle}` : DEFAULT_TELEGRAM_URL;
  }

  function loadJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveJson(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {}
  }

  function t(key) {
    const pack = I18N[state.lang] || I18N.BADINI;
    return pack[key] || I18N.ENGLISH[key] || key;
  }

  function catLabel(cat) {
    const entry = CAT_LABELS[cat];
    return entry ? entry[state.lang] || entry.ENGLISH : cat;
  }

  function channelTitle(ch) {
    if (!ch) return "";
    return state.lang === "ENGLISH" ? ch.name || ch.nameKu : ch.nameKu || ch.name;
  }

  function vodTitle(item) {
    if (!item) return "";
    return state.lang === "ENGLISH" || state.lang === "ARABIC"
      ? item.title || item.titleKu
      : item.titleKu || item.title;
  }

  function makeLogoBox(ch, square) {
    const box = el("div", square ? "channel-logo-box sq" : "channel-logo-box");
    const safeLogo =
      safeUrl(ch.logoUrl) ||
      (ch.category === "UHD_4K"
        ? "./assets/aistudio/IMG_20261219_233213_361_72fdb299.jpg"
        : ch.category === "OSN"
        ? "./assets/aistudio/IMG_20261219_235802_076_6d500490.jpg"
        : "");
    const makeFallback = () => {
      box.textContent = "";
      const fb = el("div", "logo-fallback", (ch.name || "TV").slice(0, 2).toUpperCase());
      fb.style.background = ch.accentColorHex || "#7C4DFF";
      box.appendChild(fb);
    };
    if (safeLogo) {
      if ((ch.category === "UHD_4K" || ch.category === "OSN") && !safeUrl(ch.logoUrl)) {
        box.style.background = ch.category === "OSN" ? "#09090E" : "#0A0B10";
      }
      const img = el("img");
      img.src = safeLogo;
      img.alt = ch.name || "";
      img.loading = "lazy";
      img.decoding = "async";
      img.referrerPolicy = "no-referrer";
      img.onerror = makeFallback;
      box.appendChild(img);
    } else {
      makeFallback();
    }
    return box;
  }

  function makeCategoryBadge(cat) {
    const pickLogo = (preferredId, fallbackUrl) => {
      const preferred = state.channels.find((c) => c.id === preferredId && safeUrl(c.logoUrl));
      if (preferred) return safeUrl(preferred.logoUrl);
      const firstCat = state.channels.find((c) => c.category === cat && safeUrl(c.logoUrl));
      if (firstCat) return safeUrl(firstCat.logoUrl);
      return fallbackUrl || "";
    };
    const presets = {
      ALL: { url: "./icons/z9foh-logo.png", bg: "#121426", fit: "contain", icon: "📺", grad: "linear-gradient(135deg,#7C4DFF,#4F46E5)" },
      FAVORITES: { url: "", bg: "#9F1239", fit: "contain", icon: "♥", grad: "linear-gradient(135deg,#E11D48,#9F1239)" },
      KURDISH: { url: pickLogo("rudaw_tv", "https://i.imgur.com/Zo3IWOn.png"), bg: "#FFFFFF", fit: "contain", icon: "TV", grad: "linear-gradient(135deg,#10B981,#047857)" },
      LOCAL: { url: pickLogo("avar_tv", "https://i.imgur.com/JazFBkW.jpeg"), bg: "#FFFFFF", fit: "contain", icon: "HD", grad: "linear-gradient(135deg,#06B6D4,#0E7490)" },
      TURKISH: { url: pickLogo("trt_1", "https://i.imgur.com/OSTOQNw.png"), bg: "#FFFFFF", fit: "contain", icon: "TR", grad: "linear-gradient(135deg,#EF4444,#B91C1C)" },
      UHD_4K: { url: "./assets/aistudio/IMG_20261219_233213_361_72fdb299.jpg", bg: "#0A0B10", fit: "cover", icon: "4K", grad: "linear-gradient(135deg,#F59E0B,#92400E)" },
      OSN: { url: "./assets/aistudio/IMG_20261219_235802_076_6d500490.jpg", bg: "#09090E", fit: "cover", icon: "OSN", grad: "linear-gradient(135deg,#E11D8C,#831843)" },
      SPORTS: { url: pickLogo("ssc_sports_1", "https://i.imgur.com/Vtk2cGI.png"), bg: "#FFFFFF", fit: "contain", icon: "⚽", grad: "linear-gradient(135deg,#7C3AED,#4C1D95)" },
      BEIN_SPORTS: { url: pickLogo("bein_sports_1", "https://i.imgur.com/Vtk2cGI.png"), bg: "#FFFFFF", fit: "contain", icon: "bS", grad: "linear-gradient(135deg,#6B21A8,#4C1D95)" },
      ALWAN_SPORT: { url: pickLogo("alwan_sport", "https://i.imgur.com/8Qp41yJ.png"), bg: "#FFFFFF", fit: "contain", icon: "AS", grad: "linear-gradient(135deg,#10B981,#065F46)" },
      SOLO_SPORT: { url: pickLogo("", ""), bg: "#FFFFFF", fit: "contain", icon: "SS", grad: "linear-gradient(135deg,#F59E0B,#DC2626)" },
      KURD_SPORT: { url: pickLogo("", ""), bg: "#FFFFFF", fit: "contain", icon: "⚽", grad: "linear-gradient(135deg,#059669,#DC2626)" },
      KURD_MOVIES: { url: pickLogo("", ""), bg: "#FFFFFF", fit: "contain", icon: "🎬", grad: "linear-gradient(135deg,#E11D48,#4C1D95)" },
      BEIN_ENTERTAINMENT: { url: pickLogo("bein_entertainment", "https://i.imgur.com/F3XRwkt.png"), bg: "#FFFFFF", fit: "contain", icon: "★", grad: "linear-gradient(135deg,#8B5CF6,#5B21B6)" },
      MBC: { url: pickLogo("mbc_iraq", "https://i.imgur.com/D0LxiPE.png"), bg: "#FFFFFF", fit: "contain", icon: "MBC", grad: "linear-gradient(135deg,#D946EF,#86198F)" },
      MOVIE: { url: pickLogo("mbc_2", "https://i.imgur.com/KXuzL1u.png"), bg: "#FFFFFF", fit: "contain", icon: "🎬", grad: "linear-gradient(135deg,#F59E0B,#B45309)" },
      QURAN: { url: pickLogo("", ""), bg: "#FFFFFF", fit: "contain", icon: "📖", grad: "linear-gradient(135deg,#10B981,#065F46)" },
      KIDS: { url: pickLogo("zarok_tv", "https://i.imgur.com/o0eevnb.png"), bg: "#FFFFFF", fit: "contain", icon: "★", grad: "linear-gradient(135deg,#FBBF24,#D97706)" },
      INTERNATIONAL: { url: pickLogo("al_jazeera_en", "https://i.imgur.com/K1Lg5sY.png"), bg: "#FFFFFF", fit: "contain", icon: "🌐", grad: "linear-gradient(135deg,#3B82F6,#1D4ED8)" },
    };
    const cfg = presets[cat] || presets.ALL;
    const badge = el("span", "chip-logo-badge");
    const showFallback = () => {
      badge.textContent = cfg.icon;
      badge.style.background = cfg.grad;
      badge.style.color = "#fff";
      badge.style.fontWeight = "800";
      badge.style.fontSize = cfg.icon.length > 2 ? "8px" : "10px";
    };
    if (cfg.url) {
      badge.style.background = cfg.bg;
      if (cat === "UHD_4K") badge.style.borderColor = "rgba(245, 158, 11, 0.75)";
      if (cat === "OSN") badge.style.borderColor = "rgba(225, 29, 140, 0.75)";
      const img = el("img");
      img.src = cfg.url;
      img.alt = "";
      img.loading = "lazy";
      img.referrerPolicy = "no-referrer";
      img.style.objectFit = cfg.fit;
      if (cfg.bg === "#FFFFFF") img.style.padding = "1.5px";
      img.onerror = showFallback;
      badge.appendChild(img);
    } else {
      showFallback();
    }
    return badge;
  }

  function makeCategoryChip(cat, isActive, onClick) {
    const chip = el("button", "chip" + (isActive ? " active" : ""));
    chip.type = "button";
    chip.appendChild(makeCategoryBadge(cat));
    chip.appendChild(el("span", "", catLabel(cat)));
    chip.onclick = onClick;
    return chip;
  }

  function isChannelFav(id) {
    return state.favorites.has(id);
  }

  function toggleFavorite(id) {
    if (state.favorites.has(id)) state.favorites.delete(id);
    else state.favorites.add(id);
    saveJson(STORAGE_FAVS, [...state.favorites]);
    if (state.activeChannel && state.activeChannel.id === id) {
      updatePlayerFavBtn();
    }
    renderMain();
    if (!document.getElementById("playerView").classList.contains("hidden")) {
      renderPlayerList();
    }
  }

  function pushRecent(id) {
    state.recent = [id, ...state.recent.filter((x) => x !== id)].slice(0, 12);
    saveJson(STORAGE_RECENT, state.recent);
  }

  function applyCustomChannelOrder(list) {
    const order = state.customChannelOrder;
    if (!Array.isArray(order) || !order.length) return list;
    const rank = new Map();
    order.forEach((id, idx) => rank.set(id, idx));
    return list
      .map((ch, originalIdx) => ({ ch, originalIdx }))
      .sort((a, b) => {
        const ra = rank.has(a.ch.id) ? rank.get(a.ch.id) : 100000 + a.originalIdx;
        const rb = rank.has(b.ch.id) ? rank.get(b.ch.id) : 100000 + b.originalIdx;
        return ra - rb;
      })
      .map((entry) => entry.ch);
  }

  function moveCustomChannel(channelId, direction, visibleIds) {
    const baseIds =
      Array.isArray(state.customChannelOrder) && state.customChannelOrder.length
        ? [...state.customChannelOrder]
        : state.channels.map((c) => c.id);
    // Ensure all current channel IDs are present
    state.channels.forEach((c) => {
      if (!baseIds.includes(c.id)) baseIds.push(c.id);
    });
    const listIds = Array.isArray(visibleIds) && visibleIds.length ? visibleIds : baseIds;
    const visPos = listIds.indexOf(channelId);
    const neighborPos = visPos + direction;
    if (visPos < 0 || neighborPos < 0 || neighborPos >= listIds.length) return;
    const neighborId = listIds[neighborPos];
    const idxA = baseIds.indexOf(channelId);
    const idxB = baseIds.indexOf(neighborId);
    if (idxA < 0 || idxB < 0) return;
    baseIds.splice(idxA, 1);
    baseIds.splice(idxB, 0, channelId);
    state.customChannelOrder = baseIds;
    saveJson(STORAGE_CUSTOM_ORDER, baseIds);
    renderMain();
    const pv = document.getElementById("playerView");
    if (pv && !pv.classList.contains("hidden")) renderPlayerList();
  }

  function normalizeChannelNameKey(name) {
    return String(name || "")
      .toLowerCase()
      .replace(/[^a-z0-9]/g, "");
  }

  // Verified HTTP hosts that also serve valid TLS on port 443 with CORS headers
  const KNOWN_HTTPS_HOSTS = new Set(["eaglevnew.top"]);

  const DEFAULT_HTTPS_BY_ID = new Map();
  const DEFAULT_HTTPS_BY_NAME = new Map();
  (baseCatalog.channels || []).forEach((c) => {
    if (c && /^https:\/\//i.test(c.streamUrl || "")) {
      if (c.id) DEFAULT_HTTPS_BY_ID.set(c.id, c.streamUrl);
      const nk = normalizeChannelNameKey(c.name);
      if (nk && !DEFAULT_HTTPS_BY_NAME.has(nk)) DEFAULT_HTTPS_BY_NAME.set(nk, c.streamUrl);
    }
  });

  function getStreamProxyBase() {
    const raw = (state.settings && state.settings.streamProxyUrl) || "";
    const trimmed = String(raw).trim();
    if (!trimmed || !/^https:\/\//i.test(trimmed)) return "";
    return trimmed;
  }

  function applyProxyToUrl(url) {
    if (!url || !/^http:\/\//i.test(url)) return "";
    const base = getStreamProxyBase();
    if (!base) return "";
    if (base.includes("{url}")) {
      return base.replace("{url}", encodeURIComponent(url));
    }
    if (base.endsWith("=") || base.endsWith("?") || base.endsWith("&")) {
      return base + encodeURIComponent(url);
    }
    const sep = base.includes("?") ? "&url=" : "?url=";
    return base + sep + encodeURIComponent(url);
  }

  function isHttpsPage() {
    return window.location.protocol === "https:";
  }

  function isMixedHttpBlocked(url) {
    return isHttpsPage() && /^http:\/\//i.test(url || "") && !getStreamProxyBase();
  }

  function getHttpsUpgradeCandidate(url) {
    if (!url || !/^http:\/\//i.test(url)) return "";
    try {
      const parsed = new URL(url);
      if (parsed.port && parsed.port !== "80") return "";
      parsed.protocol = "https:";
      parsed.port = "";
      return parsed.toString();
    } catch {
      return "";
    }
  }

  function isKnownHttpsUpgradeHost(url) {
    try {
      const parsed = new URL(url);
      return KNOWN_HTTPS_HOSTS.has(parsed.hostname.toLowerCase());
    } catch {
      return false;
    }
  }

  function isChannelWebPlayable(ch) {
    if (!ch || !ch.streamUrl) return false;
    if (!isHttpsPage() || getStreamProxyBase()) return true;
    const rawList = [ch.streamUrl];
    if (Array.isArray(ch.backupServers)) {
      ch.backupServers.forEach((s) => {
        if (s && s.streamUrl) rawList.push(s.streamUrl);
      });
    }
    if (rawList.some((u) => /^https:\/\//i.test(String(u || "").trim()))) return true;
    if (rawList.some((u) => isKnownHttpsUpgradeHost(String(u || "").trim()))) return true;
    if (ch.id && DEFAULT_HTTPS_BY_ID.has(ch.id)) return true;
    const nk = normalizeChannelNameKey(ch.name);
    if (nk && DEFAULT_HTTPS_BY_NAME.has(nk)) return true;
    return false;
  }

  function getFilteredChannels(cat, query, respectWebFilter) {
    const q = (query || "").trim().toLowerCase();
    const filtered = state.channels.filter((ch) => {
      if (ch.status === "hidden") return false;
      const catOk =
        cat === "ALL" ||
        (cat === "FAVORITES" ? state.favorites.has(ch.id) : ch.category === cat);
      if (!catOk) return false;
      if (respectWebFilter && state.webPlayableOnly && !isChannelWebPlayable(ch)) return false;
      if (!q) return true;
      return (
        (ch.name || "").toLowerCase().includes(q) ||
        (ch.nameKu || "").toLowerCase().includes(q) ||
        (ch.tagline || "").toLowerCase().includes(q)
      );
    });
    return applyCustomChannelOrder(filtered);
  }

  // ── Firestore Public Read Sync (merges live Admin Panel updates automatically) ──
  let isSyncingCloud = false;
  let lastCloudSignature = "";

  function parseFsDoc(doc) {
    if (!doc || !doc.name) return null;
    const f = doc.fields || {};
    const out = { id: doc.name.split("/").pop() };
    Object.keys(f).forEach((k) => {
      const v = f[k];
      if (!v) return;
      if (v.stringValue !== undefined) out[k] = v.stringValue;
      else if (v.integerValue !== undefined) out[k] = parseInt(v.integerValue, 10);
      else if (v.doubleValue !== undefined) out[k] = Number(v.doubleValue);
      else if (v.booleanValue !== undefined) out[k] = Boolean(v.booleanValue);
    });
    if (typeof out.accentColorHex === "number" && Number.isFinite(out.accentColorHex)) {
      const hex = (out.accentColorHex & 0xffffff).toString(16).padStart(6, "0");
      out.accentColorHex = "#" + hex;
    }
    if (typeof out.serversJson === "string" && out.serversJson.trim()) {
      try {
        const parsed = JSON.parse(out.serversJson);
        if (Array.isArray(parsed)) {
          out.backupServers = parsed
            .filter((s) => s && safeUrl(normalizePlayableUrl(s.streamUrl || "")))
            .map((s, idx) => ({
              id: s.id || `srv_${idx + 1}`,
              name: s.name || `${t("serverLabel")} ${idx + 2}`,
              streamUrl: normalizePlayableUrl(s.streamUrl),
            }));
        }
      } catch {}
    }
    return out;
  }

  async function fetchCollection(name) {
    // Matches firestore.rules: allow list: if resource.data.status == 'published' || isAdmin();
    // Rules are NOT filters, so we MUST query with status == 'published' via :runQuery.
    const res = await fetch(`${FIRESTORE_BASE}:runQuery`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        structuredQuery: {
          from: [{ collectionId: name }],
          where: {
            fieldFilter: {
              field: { fieldPath: "status" },
              op: "EQUAL",
              value: { stringValue: "published" },
            },
          },
          limit: 500,
        },
      }),
    });
    if (!res.ok) throw new Error(`Sync failed (${res.status})`);
    const rows = await res.json();
    if (!Array.isArray(rows)) return [];
    return rows
      .filter((row) => row && row.document)
      .map((row) => parseFsDoc(row.document))
      .filter((d) => d && d.status === "published");
  }

  function mergePublishedWithDefaults(defaults, cloudList, requireStreamUrl) {
    const validCloud = requireStreamUrl
      ? cloudList.filter((item) => Boolean(safeUrl(item.streamUrl)))
      : cloudList;
    const defaultIds = new Set((defaults || []).map((item) => item.id));
    const cloudMap = new Map(validCloud.map((item) => [item.id, item]));
    // Newly added Admin Panel items appear FIRST (matches Android Phone & TV!)
    const extraPublished = validCloud.filter((item) => !defaultIds.has(item.id));
    const resolvedDefaults = (defaults || []).map((def) => {
      const override = cloudMap.get(def.id);
      return override ? { ...def, ...override } : def;
    });
    return [...extraPublished, ...resolvedDefaults];
  }

  async function fetchGlobalConfig() {
    const res = await fetch(`${FIRESTORE_BASE}/app_config/global`);
    if (!res.ok) return null;
    const doc = await res.json();
    return doc && doc.fields ? parseFsDoc(doc) : null;
  }

  async function fetchSocialConfig() {
    const res = await fetch(`${FIRESTORE_BASE}/app_config/social`);
    if (!res.ok) return null;
    const doc = await res.json();
    return doc && doc.fields ? parseFsDoc(doc) : null;
  }

  async function fetchUpdateConfig() {
    const res = await fetch(`${FIRESTORE_BASE}/app_config/update`);
    if (!res.ok) return null;
    const doc = await res.json();
    return doc && doc.fields ? parseFsDoc(doc) : null;
  }

  async function fetchNotificationConfig() {
    const res = await fetch(`${FIRESTORE_BASE}/app_config/notification`);
    if (!res.ok) return null;
    const doc = await res.json();
    return doc && doc.fields ? parseFsDoc(doc) : null;
  }

  function handleIncomingNotification(notifDoc) {
    if (!notifDoc || !notifDoc.enabled || !notifDoc.notificationId || !notifDoc.messageKu) return;
    let seenId = "";
    try {
      seenId = localStorage.getItem("z9fohtv_last_broadcast_id") || "";
    } catch {}
    if (seenId === notifDoc.notificationId) return;
    if (window.__z9_shown_broadcast_id === notifDoc.notificationId) return;
    window.__z9_shown_broadcast_id = notifDoc.notificationId;

    if (state.settings.liveEventNotifications && "Notification" in window && Notification.permission === "granted") {
      try {
        new Notification(notifDoc.titleKu || "z9fohTV", {
          body: notifDoc.messageKu,
          icon: "/icons/icon-192.png",
        });
      } catch {}
    }

    openSettingsModal(notifDoc.titleKu || "ئاگاداریا زافو تیڤی", (card) => {
      const msgBox = el("p", "modal-sub", notifDoc.messageKu);
      msgBox.style.whiteSpace = "pre-wrap";
      msgBox.style.lineHeight = "1.55";
      card.appendChild(msgBox);
      const row = el("div", "dialog-actions-row");
      const okBtn = el(
        "button",
        "pill-btn primary",
        state.lang === "ENGLISH" ? "OK, Got It" : state.lang === "ARABIC" ? "حسناً، فهمت" : "باشە • تێگەهشتم"
      );
      okBtn.type = "button";
      okBtn.onclick = () => {
        try {
          localStorage.setItem("z9fohtv_last_broadcast_id", notifDoc.notificationId);
        } catch {}
        closeSettingsModal();
      };
      row.appendChild(okBtn);
      card.appendChild(row);
    });
  }

  async function syncFromCloud(showSyncIndicator) {
    if (isSyncingCloud) return;
    isSyncingCloud = true;
    const syncText = document.getElementById("syncText");
    if (showSyncIndicator && syncText) syncText.textContent = "SYNC...";
    try {
      const [
        cloudChannels,
        cloudVod,
        cloudSlides,
        cloudMatches,
        globalDoc,
        socialDoc,
        updateDoc,
        notifDoc,
      ] = await Promise.all([
        fetchCollection("channels"),
        fetchCollection("vod").catch(() => null),
        fetchCollection("slides").catch(() => null),
        fetchCollection("matches").catch(() => null),
        fetchGlobalConfig().catch(() => null),
        fetchSocialConfig().catch(() => null),
        fetchUpdateConfig().catch(() => null),
        fetchNotificationConfig().catch(() => null),
      ]);
      if (globalDoc && typeof globalDoc.categoryOrderCsv === "string" && globalDoc.categoryOrderCsv.trim()) {
        state.categoryOrder = globalDoc.categoryOrderCsv
          .split(",")
          .map((s) => s.trim())
          .filter(Boolean);
      }
      if (socialDoc && socialDoc.telegram) {
        state.telegramUrl = resolveTelegramUrl(socialDoc.telegram);
      }
      if (socialDoc && socialDoc.website && safeUrl(socialDoc.website)) {
        state.websiteUrl = safeUrl(socialDoc.website);
      }
      if (updateDoc) {
        state.updateConfig = updateDoc;
      }
      if (notifDoc) {
        handleIncomingNotification(notifDoc);
      }

      const nextChannels = mergePublishedWithDefaults(baseCatalog.channels || [], cloudChannels, true);
      const nextVod = Array.isArray(cloudVod)
        ? mergePublishedWithDefaults(baseCatalog.vod || [], cloudVod, true)
        : state.vod;
      const nextSlides = Array.isArray(cloudSlides)
        ? mergePublishedWithDefaults(baseCatalog.slides || [], cloudSlides, false).sort(
            (a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0)
          )
        : state.slides;
      const nextMatches = Array.isArray(cloudMatches)
        ? mergePublishedWithDefaults(baseCatalog.matches || [], cloudMatches, false)
        : state.matches;

      const sig = JSON.stringify([
        state.categoryOrder,
        nextChannels.map(
          (c) => `${c.id}|${c.name}|${c.nameKu}|${c.streamUrl}|${c.category}|${c.logoUrl || ""}|${c.serversJson || ""}`
        ),
        nextVod.map((v) => `${v.id}|${v.streamUrl}|${v.titleKu || v.title}`),
        nextSlides.map((s) => `${s.id}|${s.imageUrl}|${s.sortOrder}`),
        nextMatches.map((m) => `${m.id}|${m.homeScore}|${m.awayScore}|${m.matchStatus}|${m.dateKey || ""}`),
      ]);

      state.channels = nextChannels;
      state.vod = nextVod;
      state.slides = nextSlides;
      state.matches = nextMatches;

      // Refresh active channel metadata if Admin updated it
      if (state.activeChannel) {
        const refreshed = state.channels.find((c) => c.id === state.activeChannel.id);
        if (refreshed) state.activeChannel = refreshed;
      }

      if (syncText) syncText.textContent = `${state.channels.length} LIVE`;

      if (sig !== lastCloudSignature || showSyncIndicator) {
        lastCloudSignature = sig;
        saveJson(STORAGE_CLOUD_CACHE, {
          channels: nextChannels,
          vod: nextVod,
          slides: nextSlides,
          matches: nextMatches,
          categoryOrder: state.categoryOrder,
          telegramUrl: state.telegramUrl,
          websiteUrl: state.websiteUrl,
        });
        renderMain();
        const playerView = document.getElementById("playerView");
        if (playerView && !playerView.classList.contains("hidden")) {
          renderNowPlaying();
          renderPlayerList();
        }
      }
    } catch {
      if (syncText) syncText.textContent = `${state.channels.length || ""} LIVE`.trim();
    } finally {
      isSyncingCloud = false;
    }
  }

  function updateInstallUi() {
    const setTxt = (id, val) => {
      const node = document.getElementById(id);
      if (node) node.textContent = val;
    };
    const isEn = state.lang === "ENGLISH";
    const isAr = state.lang === "ARABIC";
    const isSo = state.lang === "SORANI";

    const installStrings = {
      BADINI: {
        bannerTitle: "بەرنامێ z9fohtv ل سەر تەلەفۆنا خۆ دابەزینە",
        bannerSub: IS_IOS
          ? "ل Safari پەنجێ ل Share ⬆️ بدە و «Add to Home Screen» هەلبژێرە"
          : state.deferredInstallPrompt
          ? "پەنجێ ل «زێدەکرن نوکە» بدە دا وەک ئەپ لسەر تەلەفۆنا تە کار کەت"
          : "د منیویا مرورگەری (⋮) دا «Add to Home screen» یان «Install app» هەلبژێرە",
        modalTitle: "زێدەکرنا z9fohtv ل سەر تەلەفۆنێ",
        modalSub: "دەستپێکرنا وێب ئەپا z9fohtv ل سەر هەمی تەلەفۆنان (Android و iPhone) ب ئێک پەنجە:",
        s1: IS_IOS
          ? "ل مرورگەرا Safari پەنجێ ل سەر Share (⬆️) بدە"
          : "ل Android Chrome یان Samsung Internet پەنجێ ل (⋮) بدە",
        s2: IS_IOS
          ? "«Add to Home Screen» یان «زێدەکرن بۆ شاشا سەرەکی» هەلبژێرە"
          : "«Install app» یان «Add to Home screen» هەلبژێرە",
        s3: "پەنجێ ل Add بدە — ئایکنێ z9fohtv دێ هێتە سەر شاشا تەلەفۆنا تە!",
        done: "تێگەهشتم ✓",
      },
      SORANI: {
        bannerTitle: "z9fohtv بخەرە سەر شاشەی مۆبایلەکەت",
        bannerSub: IS_IOS
          ? "لە Safari پەنجە بنێ بە Share ⬆️ و «Add to Home Screen» هەڵبژێرە"
          : state.deferredInstallPrompt
          ? "پەنجە بنێ بە «دابەزاندن ئێستا» بۆ کردنەوەی وەک بەرنامە"
          : "لە مێنیوی وێبگەڕ (⋮) «Add to Home screen» یان «Install app» هەڵبژێرە",
        modalTitle: "زیادکردنی z9fohtv بۆ سەر مۆبایل",
        modalSub: "کردنەوەی خێرای z9fohtv لەسەر هەموو مۆبایلەکان (Android و iPhone):",
        s1: IS_IOS
          ? "لە وێبگەڕی Safari پەنجە بنێ بە دوگمەی Share (⬆️)"
          : "لە Android Chrome یان Samsung Internet پەنجە بنێ بە (⋮)",
        s2: IS_IOS
          ? "«Add to Home Screen» هەڵبژێرە"
          : "«Install app» یان «Add to Home screen» هەڵبژێرە",
        s3: "پەنجە بنێ بە Add — ئایکۆنی z9fohtv دێتە سەر شاشەی مۆبایلەکەت!",
        done: "تێگەیشتم ✓",
      },
      ARABIC: {
        bannerTitle: "ثبّت z9fohtv على شاشة هاتفك",
        bannerSub: IS_IOS
          ? "في Safari اضغط على المشاركة ⬆️ ثم اختر «إضافة إلى الشاشة الرئيسية»"
          : state.deferredInstallPrompt
          ? "اضغط «تثبيت الآن» لتشغيل الموقع كتطبيق على هاتفك"
          : "من قائمة المتصفح (⋮) اختر «تثبيت التطبيق» أو «إضافة إلى الشاشة الرئيسية»",
        modalTitle: "إضافة z9fohtv إلى شاشة الهاتف",
        modalSub: "افتح z9fohtv بملء الشاشة وبضغطة واحدة على جميع هواتف أندرويد وآيفون:",
        s1: IS_IOS
          ? "في متصفح Safari اضغط على أيقونة المشاركة (⬆️)"
          : "في Chrome على أندرويد اضغط على القائمة (⋮)",
        s2: IS_IOS
          ? "مرر واختر «إضافة إلى الشاشة الرئيسية» (Add to Home Screen)"
          : "اختر «تثبيت التطبيق» (Install app) أو «إضافة إلى الشاشة الرئيسية»",
        s3: "اضغط إضافة — وسيعمل z9fohtv كتطبيق كامل على هاتفك!",
        done: "فهمت ✓",
      },
      ENGLISH: {
        bannerTitle: "Install z9fohtv Web App",
        bannerSub: IS_IOS
          ? "In Safari tap Share ⬆️ then «Add to Home Screen»"
          : state.deferredInstallPrompt
          ? "Tap «Install App» to launch z9fohtv full-screen on your phone"
          : "Tap browser menu (⋮) → «Install app» or «Add to Home screen»",
        modalTitle: "Install z9fohtv on Any Phone",
        modalSub: "Run z9fohtv full-screen like a native app on Android & iPhone:",
        s1: IS_IOS ? "In Safari tap the Share icon (⬆️)" : "In Chrome on Android tap the Menu icon (⋮)",
        s2: IS_IOS ? "Scroll and tap «Add to Home Screen»" : "Tap «Install app» or «Add to Home screen»",
        s3: "Confirm Add — z9fohtv launches full-screen from your home screen!",
        done: "Got It ✓",
      },
    };
    const cp = isEn
      ? installStrings.ENGLISH
      : isAr
      ? installStrings.ARABIC
      : isSo
      ? installStrings.SORANI
      : installStrings.BADINI;

    setTxt("installBannerTitle", cp.bannerTitle);
    setTxt("installBannerSub", cp.bannerSub);
    setTxt("bannerInstallActionBtn", t("installAction"));
    setTxt("installModalTitle", cp.modalTitle);
    setTxt("installModalSub", cp.modalSub);
    setTxt("installStep1", cp.s1);
    setTxt("installStep2", cp.s2);
    setTxt("installStep3", cp.s3);
    setTxt("modalInstallActionBtn", t("installAction"));
    setTxt("doneInstallModal", cp.done);
    setTxt("drawerPlatformSubtitle", t("drawerBadge"));

    const showPromptBtn = Boolean(state.deferredInstallPrompt);
    const bBtn = document.getElementById("bannerInstallActionBtn");
    const mBtn = document.getElementById("modalInstallActionBtn");
    if (bBtn) bBtn.classList.toggle("hidden", !showPromptBtn);
    if (mBtn) mBtn.classList.toggle("hidden", !showPromptBtn);
  }

  // ── Rendering ──
  function applyLanguage() {
    const pack = I18N[state.lang] || I18N.BADINI;
    document.documentElement.dir = pack.dir;
    document.documentElement.lang = pack.langAttr || "ku";
    document.querySelectorAll("[data-i18n]").forEach((node) => {
      node.textContent = t(node.getAttribute("data-i18n"));
    });
    const sIn = document.getElementById("searchInput");
    if (sIn) sIn.placeholder = t("searchHint");
    const psIn = document.getElementById("playerSearchInput");
    if (psIn) psIn.placeholder = t("searchHint");
    const setTxt = (id, val) => {
      const node = document.getElementById(id);
      if (node) node.textContent = val;
    };
    const isEn = state.lang === "ENGLISH";
    const isAr = state.lang === "ARABIC";
    setTxt("playerChannelsPillLabel", isEn ? "Channels" : isAr ? "القنوات" : "کەناڵ");
    setTxt("playerBufferingText", t("buffering"));
    setTxt("playerErrorTitle", t("streamErrTitle"));
    setTxt("playerErrorDetail", t("streamErrSub"));
    setTxt("playerRetryBtn", t("retry"));
    setTxt("playerNextOnErrorBtn", t("nextChannel"));
    setTxt("playerCopyUrlBtn", isEn ? "Copy Link" : isAr ? "نسخ الرابط" : "کۆپیکرنا لینکی");
    setTxt("playerVlcBtn", isEn ? "Open in VLC" : isAr ? "فتح في VLC" : "ل VLC ڤەکە");
    setTxt("playerDirectOpenBtn", isEn ? "Open Direct" : isAr ? "فتح مباشر" : "ڕاستەوخۆ ڤەکە");
    setTxt("playerApkBtn", isEn ? "z9fohtv App (All Channels)" : isAr ? "تطبيق z9fohtv (كل القنوات)" : "بەرنامێ z9fohtv (هەمی کەناڵ)");
    setTxt("playerUnlockLabel", isEn ? "Unlock" : isAr ? "فتح القفل" : "ڤەکرنا قفلێ");
    const tgCopy = {
      BADINI: {
        title: "بەشداری کەنالێ مە ببە",
        body: "بۆ زانینا نوترین پێشهاتان، کەناڵێن نوو، و تایبەتمەندییێن جیاواز، بەشداری کەنالێ مە یێ تلگرامی ببە!",
        dontShow: "جارەکا دی نیشان نەدە",
        join: "Join Telegram",
        later: "پاشتر • Maybe Later",
      },
      SORANI: {
        title: "بەشداری کەناڵەکەمان ببە",
        body: "بۆ ئاگاداربوون لە نوێترین گۆڕانکاری، کەناڵە نوێکان و تایبەتمەندییەکان، جۆینی کەناڵی تێلێگراممان ببە!",
        dontShow: "جارێکی تر پیشانی مەدە",
        join: "Join Telegram",
        later: "دواتر • Maybe Later",
      },
      ARABIC: {
        title: "انضم إلى قناتنا على تيليجرام",
        body: "للمتابعة المستمرة لآخر التحديثات والقنوات الجديدة والمميزات الحصرية، انضم إلى قناتنا على تيليجرام!",
        dontShow: "عدم الإظهار مجدداً",
        join: "انضمام لتيليجرام",
        later: "لاحقاً",
      },
      ENGLISH: {
        title: "Join Our Community",
        body: "Stay connected with the latest updates, new channels, and exclusive features. Join our Telegram channel for instant news and support!",
        dontShow: "Don't Show Again",
        join: "Join Telegram",
        later: "Maybe Later",
      },
    }[state.lang] || {
      title: "Join Our Community",
      body: "Stay connected with the latest updates, new channels, and exclusive features. Join our Telegram channel for instant news and support!",
      dontShow: "Don't Show Again",
      join: "Join Telegram",
      later: "Maybe Later",
    };
    setTxt("tgModalTitle", tgCopy.title);
    setTxt("tgModalBody", tgCopy.body);
    setTxt("tgDontShowLabel", tgCopy.dontShow);
    setTxt("tgJoinBtn", tgCopy.join);
    setTxt("tgLaterBtn", tgCopy.later);

    updateInstallUi();

    document.querySelectorAll(".lang-pill").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-lang") === state.lang);
    });
  }

  function updateHeader() {
    const brandBtn = document.getElementById("brandBtn");
    const title = document.getElementById("headerTitle");
    if (state.tab === "HOME") {
      brandBtn.classList.remove("hidden");
      title.classList.add("hidden");
    } else {
      brandBtn.classList.add("hidden");
      title.classList.remove("hidden");
      const titles = {
        LIVE: "Live TV",
        MOVIES: t("navMovies"),
        MATCHES: t("navMatches"),
        FAVORITES: t("navFavorites"),
        SETTINGS: t("navSettings"),
      };
      title.textContent = titles[state.tab] || "z9fohtv";
    }
    document.querySelectorAll(".dock-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === state.tab);
    });
    const setBtn = document.getElementById("settingsBtn");
    if (setBtn) setBtn.classList.toggle("active", state.tab === "SETTINGS");
  }

  function buildChannelRow(ch, activeId, onSelect, reorderCtx) {
    const row = el("div", "channel-row" + (activeId === ch.id ? " active" : ""));
    row.setAttribute("role", "button");
    row.tabIndex = 0;
    row.appendChild(makeLogoBox(ch, true));

    const info = el("div", "channel-row-info");
    info.appendChild(el("div", "channel-row-title", channelTitle(ch)));
    const subParts = [ch.name || "", catLabel(ch.category)].filter(Boolean);
    info.appendChild(el("div", "channel-row-sub", subParts.join(" • ")));
    row.appendChild(info);

    if (reorderCtx && Array.isArray(reorderCtx.visibleIds)) {
      const grp = el("div", "reorder-btn-group");
      const visIdx = reorderCtx.visibleIds.indexOf(ch.id);
      const upBtn = el("button", "reorder-btn", "↑");
      upBtn.type = "button";
      upBtn.disabled = visIdx <= 0;
      upBtn.setAttribute("aria-label", "Move channel up");
      upBtn.onclick = (e) => {
        e.stopPropagation();
        moveCustomChannel(ch.id, -1, reorderCtx.visibleIds);
      };
      const downBtn = el("button", "reorder-btn", "↓");
      downBtn.type = "button";
      downBtn.disabled = visIdx < 0 || visIdx >= reorderCtx.visibleIds.length - 1;
      downBtn.setAttribute("aria-label", "Move channel down");
      downBtn.onclick = (e) => {
        e.stopPropagation();
        moveCustomChannel(ch.id, 1, reorderCtx.visibleIds);
      };
      grp.appendChild(upBtn);
      grp.appendChild(downBtn);
      row.appendChild(grp);
    } else if (activeId === ch.id) {
      const live = el("span", "live-tag");
      live.appendChild(el("span", "pulse-dot"));
      live.appendChild(document.createTextNode(t("playingNow")));
      row.appendChild(live);
    } else if (!isChannelWebPlayable(ch)) {
      const httpTag = el("span", "quality-tag is-http", "HTTP");
      httpTag.title = "HTTP stream — plays in VLC or z9fohtv APK";
      row.appendChild(httpTag);
    } else {
      row.appendChild(el("span", "quality-tag", ch.qualityBadge || "HD"));
    }

    const favBtn = el("button", "fav-btn" + (isChannelFav(ch.id) ? " is-fav" : ""), isChannelFav(ch.id) ? "♥" : "♡");
    favBtn.type = "button";
    favBtn.setAttribute("aria-label", "Favorite");
    favBtn.onclick = (e) => {
      e.stopPropagation();
      toggleFavorite(ch.id);
    };
    row.appendChild(favBtn);

    row.onclick = () => onSelect(ch);
    return row;
  }

  function buildVodCard(item) {
    const card = el("div", "vod-card");
    card.setAttribute("role", "button");
    card.tabIndex = 0;
    const wrap = el("div", "vod-poster-wrap");
    const imgSrc = safeUrl(item.posterUrl || item.backdropUrl);
    if (imgSrc) {
      const img = el("img");
      img.src = imgSrc;
      img.alt = vodTitle(item);
      img.loading = "lazy";
      img.decoding = "async";
      wrap.appendChild(img);
    }
    wrap.appendChild(el("span", "vod-badge-top", "★ " + Math.round(item.rating || 6)));
    wrap.appendChild(el("span", "vod-badge-bottom", item.year || "2026"));
    card.appendChild(wrap);
    card.appendChild(el("div", "vod-title", vodTitle(item)));
    card.onclick = () => openVodPlayer(item);
    return card;
  }

  function renderHome(root) {
    // Hero Carousel (auto-slides smoothly sideways)
    if (state.heroTimer) {
      clearInterval(state.heroTimer);
      state.heroTimer = null;
    }
    if (state.slides.length) {
      const carousel = el("div", "hero-carousel");
      const cards = [];
      const dots = [];
      let currentIdx = 0;
      let isPaused = false;

      const updateDots = (idx) => {
        dots.forEach((dot, i) => dot.classList.toggle("active", i === idx));
      };

      const scrollToSlide = (idx) => {
        const targetCard = cards[idx];
        if (!targetCard || !carousel.isConnected) return;
        currentIdx = idx;
        updateDots(idx);
        const containerRect = carousel.getBoundingClientRect();
        const cardRect = targetCard.getBoundingClientRect();
        const delta =
          cardRect.left + cardRect.width / 2 - (containerRect.left + containerRect.width / 2);
        carousel.scrollBy({ left: delta, behavior: "smooth" });
      };

      state.slides.forEach((slide) => {
        const card = el("div", "hero-card");
        const bgUrl = safeUrl(slide.imageUrl);
        if (bgUrl) {
          const img = el("img", "hero-bg");
          img.src = bgUrl;
          img.alt = slide.titleKu || "";
          img.decoding = "async";
          card.appendChild(img);
        }
        card.appendChild(el("div", "hero-gradient"));
        const content = el("div", "hero-content");
        if (bgUrl) {
          const poster = el("img", "hero-poster");
          poster.src = bgUrl;
          poster.alt = "";
          poster.decoding = "async";
          content.appendChild(poster);
        }
        const info = el("div", "hero-info");
        info.appendChild(el("h2", "hero-title", slide.titleKu || "z9fohtv"));
        info.appendChild(el("div", "hero-meta", `${slide.categoryTag || "Live"} • 2026`));
        const playBtn = el("button", "hero-play-btn", "▶ PLAY");
        playBtn.type = "button";
        content.appendChild(info);
        info.appendChild(playBtn);
        card.appendChild(content);

        card.onclick = () => {
          const target =
            state.channels.find((c) => c.id === slide.targetChannelId) ||
            state.channels[0];
          if (target) openChannelPlayer(target);
        };
        cards.push(card);
        carousel.appendChild(card);
      });
      root.appendChild(carousel);

      if (cards.length > 1) {
        const dotsRow = el("div", "hero-dots");
        cards.forEach((_, idx) => {
          const dot = el("button", "hero-dot" + (idx === 0 ? " active" : ""));
          dot.type = "button";
          dot.setAttribute("aria-label", `Slide ${idx + 1}`);
          dot.onclick = () => scrollToSlide(idx);
          dots.push(dot);
          dotsRow.appendChild(dot);
        });
        root.appendChild(dotsRow);

        carousel.addEventListener("touchstart", () => { isPaused = true; }, { passive: true });
        carousel.addEventListener("touchend", () => { isPaused = false; }, { passive: true });
        carousel.addEventListener("pointerenter", () => { isPaused = true; });
        carousel.addEventListener("pointerleave", () => { isPaused = false; });

        let scrollDebounce = null;
        carousel.addEventListener("scroll", () => {
          clearTimeout(scrollDebounce);
          scrollDebounce = setTimeout(() => {
            const cRect = carousel.getBoundingClientRect();
            const cCenter = cRect.left + cRect.width / 2;
            let bestIdx = currentIdx;
            let bestDist = Infinity;
            cards.forEach((c, i) => {
              const r = c.getBoundingClientRect();
              const d = Math.abs(r.left + r.width / 2 - cCenter);
              if (d < bestDist) {
                bestDist = d;
                bestIdx = i;
              }
            });
            currentIdx = bestIdx;
            updateDots(bestIdx);
          }, 90);
        }, { passive: true });

        state.heroTimer = setInterval(() => {
          if (!carousel.isConnected) {
            clearInterval(state.heroTimer);
            state.heroTimer = null;
            return;
          }
          if (isPaused || state.tab !== "HOME" || document.hidden) return;
          scrollToSlide((currentIdx + 1) % cards.length);
        }, 3800);
      }
    }

    // Category Chips
    const chips = el("div", "chip-row");
    getOrderedCategories().forEach((cat) => {
      chips.appendChild(
        makeCategoryChip(cat, cat === "ALL", () => {
          state.category = cat;
          const first = getFilteredChannels(cat, "")[0] || state.channels[0];
          state.playerCategory = cat;
          if (first) openChannelPlayer(first);
        })
      );
    });
    root.appendChild(chips);

    // Live TV Strip
    const liveSection = el("section");
    const liveHead = el("div", "section-head");
    const liveTitle = el("h3", "section-title");
    liveTitle.appendChild(el("span", "pulse-dot"));
    liveTitle.appendChild(document.createTextNode(t("liveHeader")));
    liveHead.appendChild(liveTitle);
    const seeAllLive = el("button", "section-link", t("seeAll"));
    seeAllLive.type = "button";
    seeAllLive.onclick = () => {
      const target =
        state.channels.find((c) => c.id === state.recent[0]) ||
        state.channels.find((c) => c.id === "kurdistan_24") ||
        state.channels[0];
      if (target) openChannelPlayer(target);
    };
    liveHead.appendChild(seeAllLive);
    liveSection.appendChild(liveHead);

    const recentObjs = state.recent
      .map((id) => state.channels.find((c) => c.id === id))
      .filter(Boolean);
    const stripList = [...recentObjs, ...applyCustomChannelOrder(state.channels)]
      .filter((c, i, arr) => arr.findIndex((x) => x.id === c.id) === i)
      .slice(0, 14);
    const strip = el("div", "strip-row");
    stripList.forEach((ch) => {
      const card = el("div", "circle-card");
      card.setAttribute("role", "button");
      card.tabIndex = 0;
      card.appendChild(makeLogoBox(ch, false));
      card.appendChild(el("div", "circle-name", channelTitle(ch)));
      card.onclick = () => openChannelPlayer(ch);
      strip.appendChild(card);
    });
    liveSection.appendChild(strip);
    root.appendChild(liveSection);

    // Movies & Series Strip
    if (state.vod.length) {
      const vodSection = el("section");
      const vodHead = el("div", "section-head");
      vodHead.appendChild(el("h3", "section-title", t("moviesHeader")));
      const seeAllVod = el("button", "section-link", t("seeAll"));
      seeAllVod.type = "button";
      seeAllVod.onclick = () => switchTab("MOVIES");
      vodHead.appendChild(seeAllVod);
      vodSection.appendChild(vodHead);

      const vodStrip = el("div", "strip-row");
      state.vod.forEach((item) => vodStrip.appendChild(buildVodCard(item)));
      vodSection.appendChild(vodStrip);
      root.appendChild(vodSection);
    }

    // Quick Kurdish Channels preview list
    const kurdishList = getFilteredChannels("KURDISH", state.search).slice(0, 12);
    if (kurdishList.length) {
      const kSection = el("section");
      const kHead = el("div", "section-head");
      kHead.appendChild(el("h3", "section-title", catLabel("KURDISH")));
      const moreK = el("button", "section-link", t("seeAll"));
      moreK.type = "button";
      moreK.onclick = () => {
        state.playerCategory = "KURDISH";
        openChannelPlayer(kurdishList[0]);
      };
      kHead.appendChild(moreK);
      kSection.appendChild(kHead);

      const listEl = el("div", "channel-list");
      kurdishList.forEach((ch) =>
        listEl.appendChild(buildChannelRow(ch, null, openChannelPlayer))
      );
      kSection.appendChild(listEl);
      root.appendChild(kSection);
    }
  }

  function renderMovies(root) {
    const q = state.search.trim().toLowerCase();

    // Type filter chips (All / Movies / Series)
    const typeRow = el("div", "vod-filter-row");
    [
      { key: "ALL", label: t("vodAll") },
      { key: "MOVIES", label: t("vodMovies") },
      { key: "SERIES", label: t("vodSeries") },
    ].forEach((f) => {
      const chip = el("button", "chip" + (state.vodFilter === f.key ? " active" : ""), f.label);
      chip.type = "button";
      chip.onclick = () => {
        state.vodFilter = f.key;
        renderMain();
      };
      typeRow.appendChild(chip);
    });
    root.appendChild(typeRow);

    // Optional Genre filter chips derived from catalog
    const genres = [
      ...new Set(
        state.vod
          .flatMap((v) => String(v.genre || "").split(/[•,/|]/))
          .map((g) => g.trim())
          .filter(Boolean)
      ),
    ].slice(0, 10);
    if (genres.length > 1) {
      const gRow = el("div", "vod-filter-row");
      const allG = el("button", "chip" + (state.vodGenre === "ALL" ? " active" : ""), t("vodAll"));
      allG.type = "button";
      allG.onclick = () => {
        state.vodGenre = "ALL";
        renderMain();
      };
      gRow.appendChild(allG);
      genres.forEach((g) => {
        const chip = el("button", "chip" + (state.vodGenre === g ? " active" : ""), g);
        chip.type = "button";
        chip.onclick = () => {
          state.vodGenre = g;
          renderMain();
        };
        gRow.appendChild(chip);
      });
      root.appendChild(gRow);
    }

    const list = state.vod.filter((item) => {
      const mType = String(item.mediaType || "MOVIE").toUpperCase();
      if (state.vodFilter === "MOVIES" && mType === "SERIES") return false;
      if (state.vodFilter === "SERIES" && mType !== "SERIES") return false;
      if (state.vodGenre !== "ALL" && !String(item.genre || "").toLowerCase().includes(state.vodGenre.toLowerCase())) {
        return false;
      }
      if (!q) return true;
      return (
        (item.title || "").toLowerCase().includes(q) ||
        (item.titleKu || "").toLowerCase().includes(q) ||
        (item.genre || "").toLowerCase().includes(q)
      );
    });
    if (!list.length) {
      root.appendChild(el("div", "empty-state", t("emptySearch")));
      return;
    }
    const grid = el("div", "vod-grid");
    list.forEach((item) => grid.appendChild(buildVodCard(item)));
    root.appendChild(grid);
  }

  function renderMatches(root) {
    const dayRow = el("div", "vod-filter-row");
    [
      { key: "ALL", label: t("dayAll") },
      { key: "yesterday", label: t("dayYesterday") },
      { key: "today", label: t("dayToday") },
      { key: "tomorrow", label: t("dayTomorrow") },
    ].forEach((d) => {
      const chip = el("button", "chip" + (state.matchDayFilter === d.key ? " active" : ""), d.label);
      chip.type = "button";
      chip.onclick = () => {
        state.matchDayFilter = d.key;
        renderMain();
      };
      dayRow.appendChild(chip);
    });
    root.appendChild(dayRow);

    const q = state.search.trim().toLowerCase();
    const matches = state.matches.filter((m) => {
      if (state.matchDayFilter !== "ALL" && String(m.dateKey || "today").toLowerCase() !== state.matchDayFilter) {
        return false;
      }
      if (!q) return true;
      return (
        (m.homeTeam || "").toLowerCase().includes(q) ||
        (m.awayTeam || "").toLowerCase().includes(q) ||
        (m.leagueName || "").toLowerCase().includes(q) ||
        (m.channelLabel || "").toLowerCase().includes(q)
      );
    });

    if (!matches.length) {
      root.appendChild(el("div", "empty-state", t("emptySearch")));
      return;
    }
    const listEl = el("div", "channel-list");
    matches.forEach((m) => {
      const card = el("div", "match-card");
      const head = el("div", "match-head");
      head.appendChild(el("span", "", m.leagueName || "Match"));

      const rightHead = el("span", "match-head-right");
      const statusUpper = String(m.matchStatus || "UPCOMING").toUpperCase();
      const statusLabel =
        statusUpper === "LIVE" ? t("statusLive") : statusUpper === "FT" ? t("statusFt") : t("statusUpcoming");
      const statusPill = el(
        "span",
        "match-status-pill" + (statusUpper === "LIVE" ? " is-live" : statusUpper === "FT" ? " is-ft" : ""),
        statusLabel
      );
      rightHead.appendChild(statusPill);
      rightHead.appendChild(el("span", "", m.channelLabel || "Live Sports"));
      head.appendChild(rightHead);
      card.appendChild(head);

      const makeTeamCol = (name, logoUrl) => {
        const col = el("div", "team-col match-team-inner");
        const safeLogo = safeUrl(logoUrl);
        if (safeLogo) {
          const img = el("img", "match-team-logo");
          img.src = safeLogo;
          img.alt = name || "";
          img.loading = "lazy";
          img.referrerPolicy = "no-referrer";
          img.onerror = () => img.remove();
          col.appendChild(img);
        }
        col.appendChild(el("span", "", name || ""));
        return col;
      };

      const teams = el("div", "match-teams");
      teams.appendChild(makeTeamCol(m.homeTeam || "Home", m.homeLogoUrl));
      const score =
        m.homeScore !== undefined && m.homeScore !== null
          ? `${m.homeScore} - ${m.awayScore}`
          : m.matchTimeText || "VS";
      teams.appendChild(el("div", "match-vs", score));
      teams.appendChild(makeTeamCol(m.awayTeam || "Away", m.awayLogoUrl));
      card.appendChild(teams);

      if (m.commentator && m.commentator !== "Unknown") {
        const comm = el("div", "match-commentator", `🎙 ${m.commentator}`);
        card.appendChild(comm);
      }

      card.onclick = () => {
        const target =
          state.channels.find((c) => c.id === m.targetChannelId) ||
          state.channels.find((c) => c.category === "BEIN_SPORTS" || c.category === "SPORTS") ||
          state.channels[0];
        if (target) openChannelPlayer(target);
      };
      listEl.appendChild(card);
    });
    root.appendChild(listEl);
  }

  function renderFavorites(root) {
    const favs = getFilteredChannels("FAVORITES", state.search);
    if (!favs.length) {
      root.appendChild(el("div", "empty-state", t("emptyFavs")));
      return;
    }
    const listEl = el("div", "channel-list");
    favs.forEach((ch) => listEl.appendChild(buildChannelRow(ch, null, openChannelPlayer)));
    root.appendChild(listEl);
  }

  const MEDIA_AUDIO_OPTIONS = [
    { key: "SYSTEM_DEFAULT", code: "", label: "System Default" },
    { key: "ENGLISH", code: "en", label: "English" },
    { key: "ARABIC", code: "ar", label: "Arabic" },
    { key: "FRENCH", code: "fr", label: "French" },
    { key: "SPANISH", code: "es", label: "Spanish" },
    { key: "PORTUGUESE", code: "pt", label: "Portuguese" },
    { key: "TURKISH", code: "tr", label: "Turkish" },
    { key: "GERMAN", code: "de", label: "German" },
    { key: "ITALIAN", code: "it", label: "Italian" },
    { key: "RUSSIAN", code: "ru", label: "Russian" },
    { key: "CHINESE", code: "zh", label: "Chinese" },
    { key: "KURDISH", code: "ku", label: "Kurdish" },
  ];

  const MEDIA_SUBTITLE_OPTIONS = [
    { key: "SYSTEM_DEFAULT", code: "", label: "System Default" },
    { key: "DISABLED", code: "off", label: "Disabled (Off)" },
    { key: "ENGLISH", code: "en", label: "English" },
    { key: "ARABIC", code: "ar", label: "Arabic" },
    { key: "FRENCH", code: "fr", label: "French" },
    { key: "SPANISH", code: "es", label: "Spanish" },
    { key: "PORTUGUESE", code: "pt", label: "Portuguese" },
    { key: "TURKISH", code: "tr", label: "Turkish" },
    { key: "GERMAN", code: "de", label: "German" },
    { key: "ITALIAN", code: "it", label: "Italian" },
    { key: "RUSSIAN", code: "ru", label: "Russian" },
    { key: "CHINESE", code: "zh", label: "Chinese" },
    { key: "HINDI", code: "hi", label: "Hindi" },
    { key: "KURDISH", code: "ku", label: "Kurdish" },
  ];

  const SUBTITLE_COLORS = ["#FFFFFF", "#FFE066", "#39D98A", "#38BDF8", "#FB7185", "#E879F9"];

  function showAppToast(msg) {
    let toast = document.getElementById("appToast");
    if (!toast) {
      toast = el("div", "app-toast");
      toast.id = "appToast";
      document.body.appendChild(toast);
    }
    toast.textContent = msg;
    toast.classList.remove("hidden");
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.add("hidden"), 2400);
  }

  function hexToRgba(hex, opacityPercent) {
    const clean = (hex || "#FFFFFF").replace("#", "");
    const r = parseInt(clean.slice(0, 2), 16) || 255;
    const g = parseInt(clean.slice(2, 4), 16) || 255;
    const b = parseInt(clean.slice(4, 6), 16) || 255;
    const a = Math.max(0, Math.min(1, (opacityPercent ?? 100) / 100));
    return `rgba(${r}, ${g}, ${b}, ${a.toFixed(2)})`;
  }

  function applyThemeMode() {
    const mode = state.settings.themeMode || "DARK";
    const sysLight =
      window.matchMedia && window.matchMedia("(prefers-color-scheme: light)").matches;
    const isLight = mode === "LIGHT" || (mode === "SYSTEM" && sysLight);
    document.body.classList.toggle("light-theme", isLight);
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    if (metaTheme) metaTheme.setAttribute("content", isLight ? "#f4f5fa" : "#08090e");
  }

  function applySubtitleStyleCss() {
    const st = state.settings.subtitleStyle || DEFAULT_SETTINGS.subtitleStyle;
    const fontMap = {
      DEFAULT: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
      SANS: '"Helvetica Neue", Arial, sans-serif',
      SERIF: 'Georgia, "Times New Roman", serif',
      MONO: 'ui-monospace, SFMono-Regular, Menlo, monospace',
    };
    const rootStyle = document.documentElement.style;
    rootStyle.setProperty("--sub-font", fontMap[st.fontFamily] || fontMap.DEFAULT);
    rootStyle.setProperty("--sub-size", `${st.textSizePercent || 100}%`);
    rootStyle.setProperty("--sub-color", hexToRgba(st.textColorHex, st.textOpacityPercent));
    rootStyle.setProperty("--sub-bg", `rgba(0, 0, 0, ${(st.backgroundOpacityPercent || 0) / 100})`);
    const shadow =
      st.edgeType === "OUTLINE"
        ? "-1px -1px 0 #000, 1px -1px 0 #000, -1px 1px 0 #000, 1px 1px 0 #000"
        : st.edgeType === "SHADOW"
        ? "0 2px 6px rgba(0,0,0,0.95)"
        : "none";
    rootStyle.setProperty("--sub-shadow", shadow);

    const video = document.getElementById("videoPlayer");
    if (video && video.textTracks) {
      const bottomPct = Math.max(5, Math.min(85, 92 - (st.verticalPositionPercent || 15)));
      for (let i = 0; i < video.textTracks.length; i++) {
        const cues = video.textTracks[i].cues;
        if (cues) {
          for (let j = 0; j < cues.length; j++) {
            try {
              cues[j].line = bottomPct;
            } catch {}
          }
        }
      }
    }
  }

  function applyMediaTrackPreferences() {
    const audioOpt = MEDIA_AUDIO_OPTIONS.find((x) => x.key === state.settings.preferredAudio);
    const subOpt = MEDIA_SUBTITLE_OPTIONS.find((x) => x.key === state.settings.preferredSubtitle);
    const video = document.getElementById("videoPlayer");

    if (state.hlsInstance) {
      const hls = state.hlsInstance;
      if (audioOpt && audioOpt.code && Array.isArray(hls.audioTracks) && hls.audioTracks.length) {
        const idx = hls.audioTracks.findIndex(
          (t) =>
            (t.lang || "").toLowerCase().startsWith(audioOpt.code) ||
            (t.name || "").toLowerCase().includes(audioOpt.label.toLowerCase())
        );
        if (idx >= 0) hls.audioTrack = idx;
      }
      if (subOpt) {
        if (subOpt.key === "DISABLED") {
          hls.subtitleDisplay = false;
          hls.subtitleTrack = -1;
        } else if (subOpt.code && Array.isArray(hls.subtitleTracks) && hls.subtitleTracks.length) {
          const sIdx = hls.subtitleTracks.findIndex(
            (t) =>
              (t.lang || "").toLowerCase().startsWith(subOpt.code) ||
              (t.name || "").toLowerCase().includes(subOpt.label.toLowerCase())
          );
          if (sIdx >= 0) {
            hls.subtitleTrack = sIdx;
            hls.subtitleDisplay = true;
          }
        }
      }
    }

    if (video && video.textTracks && subOpt) {
      for (let i = 0; i < video.textTracks.length; i++) {
        const track = video.textTracks[i];
        if (subOpt.key === "DISABLED") {
          track.mode = "disabled";
        } else if (
          subOpt.code &&
          ((track.language || "").toLowerCase().startsWith(subOpt.code) ||
            (track.label || "").toLowerCase().includes(subOpt.label.toLowerCase()))
        ) {
          track.mode = "showing";
        }
      }
    }
    applySubtitleStyleCss();
  }

  async function refreshCacheSize() {
    let bytes = 0;
    try {
      if (navigator.storage && navigator.storage.estimate) {
        const est = await navigator.storage.estimate();
        bytes = est.usage || 0;
      }
    } catch {}
    if (!bytes) {
      state.cacheSizeText = "0 KB";
    } else if (bytes < 1024 * 1024) {
      state.cacheSizeText = `${Math.max(1, Math.round(bytes / 1024))} KB`;
    } else {
      state.cacheSizeText = `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
    }
    const badge = document.getElementById("settingsCacheBadge");
    if (badge) badge.textContent = state.cacheSizeText;
  }

  async function clearBrowserCache() {
    try {
      if ("caches" in window) {
        const keys = await caches.keys();
        await Promise.all(keys.map((k) => caches.delete(k)));
      }
    } catch {}
    try {
      sessionStorage.clear();
    } catch {}
    state.cacheSizeText = "0 KB";
    const badge = document.getElementById("settingsCacheBadge");
    if (badge) badge.textContent = "0 KB";
    showAppToast("Cache cleared");
  }

  function closeSettingsModal() {
    const backdrop = document.getElementById("settingsModal");
    if (backdrop) backdrop.classList.add("hidden");
  }

  function openSettingsModal(title, renderBody) {
    let backdrop = document.getElementById("settingsModal");
    if (!backdrop) {
      backdrop = el("div", "modal-backdrop hidden");
      backdrop.id = "settingsModal";
      backdrop.setAttribute("role", "dialog");
      backdrop.setAttribute("aria-modal", "true");
      backdrop.onclick = (e) => {
        if (e.target === backdrop) closeSettingsModal();
      };
      document.body.appendChild(backdrop);
    }
    backdrop.textContent = "";
    const card = el("div", "settings-dialog-card");
    card.appendChild(el("h3", "settings-dialog-title", title));
    renderBody(card);
    backdrop.appendChild(card);
    backdrop.classList.remove("hidden");
  }

  function openRadioPickerModal(title, options, currentVal, onSelect) {
    openSettingsModal(title, (card) => {
      const list = el("div", "settings-opt-list");
      options.forEach((opt) => {
        const active = opt.value === currentVal;
        const btn = el("button", "settings-opt-btn" + (active ? " active" : ""));
        btn.type = "button";
        btn.appendChild(el("span", "", active ? "◉" : "○"));
        btn.appendChild(el("span", "", opt.label));
        btn.onclick = () => {
          onSelect(opt.value);
          closeSettingsModal();
          renderMain();
        };
        list.appendChild(btn);
      });
      card.appendChild(list);
    });
  }

  function openParentalPinDialog(mode, onVerified) {
    const titles = {
      SET: "Set Parental PIN",
      DISABLE: "Disable Parental Controls",
      UNLOCK: "Parental Control",
    };
    const prompts = {
      SET: "Enter a 4-digit PIN to lock VOD playback.",
      DISABLE: "Enter your 4-digit PIN to turn off Parental Controls.",
      UNLOCK: "Enter your 4-digit Parental PIN to watch this content.",
    };
    openSettingsModal(titles[mode] || "Parental Control", (card) => {
      card.appendChild(el("p", "modal-sub", prompts[mode]));
      const input = el("input", "pin-input");
      input.type = "password";
      input.inputMode = "numeric";
      input.maxLength = 4;
      input.placeholder = "••••";
      card.appendChild(input);

      const err = el("div", "");
      err.style.color = "#f87171";
      err.style.fontSize = "12.5px";
      err.style.minHeight = "18px";
      card.appendChild(err);

      const row = el("div", "dialog-actions-row");
      const cancelBtn = el("button", "pill-btn", "Cancel");
      cancelBtn.type = "button";
      cancelBtn.onclick = closeSettingsModal;

      const confirmBtn = el("button", "pill-btn primary", mode === "SET" ? "Save PIN" : "Confirm");
      confirmBtn.type = "button";
      confirmBtn.onclick = () => {
        const val = input.value.replace(/\D/g, "").slice(0, 4);
        if (val.length !== 4) {
          err.textContent = "PIN must be 4 digits";
          return;
        }
        if (mode === "SET") {
          state.settings.parentalPin = val;
          state.settings.parentalEnabled = true;
          state.parentalUnlocked = false;
          saveSettings();
          closeSettingsModal();
          showAppToast("Parental Controls enabled");
          renderMain();
        } else if (val === state.settings.parentalPin) {
          closeSettingsModal();
          if (mode === "DISABLE") {
            state.settings.parentalEnabled = false;
            state.settings.parentalPin = "";
            state.parentalUnlocked = true;
            saveSettings();
            showAppToast("Parental Controls disabled");
            renderMain();
          } else {
            state.parentalUnlocked = true;
            if (onVerified) onVerified();
          }
        } else {
          err.textContent = "Incorrect PIN";
        }
      };
      row.appendChild(cancelBtn);
      row.appendChild(confirmBtn);
      card.appendChild(row);
      setTimeout(() => input.focus(), 50);
    });
  }

  function openSubtitleStylingModal() {
    let draft = { ...(state.settings.subtitleStyle || DEFAULT_SETTINGS.subtitleStyle) };
    openSettingsModal("Advanced Subtitle Settings", (card) => {
      const preview = el("div", "sub-preview-box");
      const previewText = el("span", "", "Sample Subtitle Preview • ژێرنووس");
      preview.appendChild(previewText);
      card.appendChild(preview);

      const syncPreview = () => {
        const fonts = {
          DEFAULT: "sans-serif",
          SANS: '"Helvetica Neue", Arial, sans-serif',
          SERIF: "Georgia, serif",
          MONO: "monospace",
        };
        previewText.style.fontFamily = fonts[draft.fontFamily] || "sans-serif";
        previewText.style.fontSize = `${Math.max(11, Math.min(26, 16 * ((draft.textSizePercent || 100) / 100)))}px`;
        previewText.style.color = hexToRgba(draft.textColorHex, draft.textOpacityPercent);
        previewText.style.background = `rgba(0,0,0,${(draft.backgroundOpacityPercent || 0) / 100})`;
        previewText.style.padding = draft.backgroundOpacityPercent > 0 ? "4px 10px" : "0";
        previewText.style.borderRadius = "6px";
        previewText.style.textShadow =
          draft.edgeType === "OUTLINE"
            ? "-1px -1px 0 #000, 1px -1px 0 #000, -1px 1px 0 #000, 1px 1px 0 #000"
            : draft.edgeType === "SHADOW"
            ? "0 2px 6px #000"
            : "none";
      };

      const makeSegGroup = (labelText, items, activeKey, onPick) => {
        const lbl = el("div", "sub-field-label");
        lbl.appendChild(el("span", "", labelText));
        card.appendChild(lbl);
        const row = el("div", "sub-seg-row");
        items.forEach((it) => {
          const b = el("button", "sub-seg-btn" + (activeKey === it.key ? " active" : ""), it.label);
          b.type = "button";
          b.onclick = () => {
            row.querySelectorAll(".sub-seg-btn").forEach((x) => x.classList.remove("active"));
            b.classList.add("active");
            onPick(it.key);
            syncPreview();
          };
          row.appendChild(b);
        });
        card.appendChild(row);
      };

      const makeSlider = (labelText, min, max, value, suffix, onChange) => {
        const lbl = el("div", "sub-field-label");
        lbl.appendChild(el("span", "", labelText));
        const valSpan = el("span", "", `${value}${suffix}`);
        valSpan.style.color = "#a78bfa";
        lbl.appendChild(valSpan);
        card.appendChild(lbl);
        const range = el("input", "sub-range");
        range.type = "range";
        range.min = String(min);
        range.max = String(max);
        range.value = String(value);
        range.oninput = () => {
          const num = parseInt(range.value, 10);
          valSpan.textContent = `${num}${suffix}`;
          onChange(num);
          syncPreview();
        };
        card.appendChild(range);
      };

      makeSegGroup(
        "FONT FAMILY",
        [
          { key: "DEFAULT", label: "Default" },
          { key: "SANS", label: "Sans" },
          { key: "SERIF", label: "Serif" },
          { key: "MONO", label: "Mono" },
        ],
        draft.fontFamily,
        (k) => {
          draft.fontFamily = k;
        }
      );

      makeSlider("TEXT SIZE", 50, 200, draft.textSizePercent, "%", (v) => {
        draft.textSizePercent = v;
      });

      const cLbl = el("div", "sub-field-label");
      cLbl.appendChild(el("span", "", "TEXT COLOR"));
      card.appendChild(cLbl);
      const swatchRow = el("div", "sub-swatch-row");
      SUBTITLE_COLORS.forEach((hex) => {
        const sw = el("button", "sub-swatch-btn" + (draft.textColorHex === hex ? " active" : ""));
        sw.type = "button";
        sw.style.background = hex;
        sw.setAttribute("aria-label", hex);
        sw.onclick = () => {
          swatchRow.querySelectorAll(".sub-swatch-btn").forEach((x) => x.classList.remove("active"));
          sw.classList.add("active");
          draft.textColorHex = hex;
          syncPreview();
        };
        swatchRow.appendChild(sw);
      });
      card.appendChild(swatchRow);

      makeSlider("TEXT OPACITY", 10, 100, draft.textOpacityPercent, "%", (v) => {
        draft.textOpacityPercent = v;
      });

      makeSegGroup(
        "EDGE TYPE",
        [
          { key: "NONE", label: "None" },
          { key: "OUTLINE", label: "Outline" },
          { key: "SHADOW", label: "Shadow" },
        ],
        draft.edgeType,
        (k) => {
          draft.edgeType = k;
        }
      );

      makeSlider("BACKGROUND OPACITY", 0, 100, draft.backgroundOpacityPercent, "%", (v) => {
        draft.backgroundOpacityPercent = v;
      });

      makeSlider("VERTICAL POSITION", 0, 60, draft.verticalPositionPercent, "%", (v) => {
        draft.verticalPositionPercent = v;
      });

      syncPreview();

      const actions = el("div", "dialog-actions-row");
      const resetBtn = el("button", "pill-btn", "Reset");
      resetBtn.type = "button";
      resetBtn.onclick = () => {
        state.settings.subtitleStyle = { ...DEFAULT_SETTINGS.subtitleStyle };
        saveSettings();
        applySubtitleStyleCss();
        closeSettingsModal();
        showAppToast("Subtitle style reset");
      };
      const doneBtn = el("button", "pill-btn primary", "Done");
      doneBtn.type = "button";
      doneBtn.onclick = () => {
        state.settings.subtitleStyle = draft;
        saveSettings();
        applySubtitleStyleCss();
        closeSettingsModal();
        showAppToast("Subtitle styling saved");
      };
      actions.appendChild(resetBtn);
      actions.appendChild(doneBtn);
      card.appendChild(actions);
    });
  }

  function openExternalWithWifiGuard(url, isDownload) {
    const target = safeUrl(url);
    if (!target) return;
    const conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
    const onCellular = conn && conn.type === "cellular";
    if (isDownload && state.settings.downloadWifiOnly && onCellular) {
      showAppToast("Download on Wi-Fi Only is enabled");
      return;
    }
    window.open(target, "_blank", "noopener,noreferrer");
  }

  function renderSettings(root) {
    refreshCacheSize();
    const wrap = el("div", "settings-wrap");
    wrap.appendChild(el("h2", "settings-heading", t("navSettings")));

    const makeCard = (titleText) => {
      const card = el("div", "settings-card");
      card.appendChild(el("div", "settings-card-title", titleText));
      return card;
    };

    const makeRow = (icon, titleText, rightNode, onClick, isDanger) => {
      const btn = el("button", "settings-row" + (isDanger ? " settings-row-danger" : ""));
      btn.type = "button";
      const left = el("div", "settings-row-left");
      left.appendChild(el("span", "settings-row-icon", icon));
      left.appendChild(el("span", "settings-row-title", titleText));
      btn.appendChild(left);
      const right = el("div", "settings-row-right");
      if (rightNode) right.appendChild(rightNode);
      btn.appendChild(right);
      btn.onclick = onClick;
      return btn;
    };

    const makeSwitchNode = (checked) => el("span", "ios-switch" + (checked ? " on" : ""));
    const makeArrowText = (val, id) => {
      const span = el("span", "");
      if (val) {
        const txt = el("span", "", val + " ›");
        if (id) txt.id = id;
        span.appendChild(txt);
      } else {
        span.textContent = "›";
      }
      return span;
    };

    // 1. General
    const genCard = makeCard("General");
    genCard.appendChild(
      makeRow(
        "🔔",
        "Live Event Notifications",
        makeSwitchNode(state.settings.liveEventNotifications),
        async () => {
          const next = !state.settings.liveEventNotifications;
          state.settings.liveEventNotifications = next;
          saveSettings();
          if (next && "Notification" in window && Notification.permission === "default") {
            try {
              await Notification.requestPermission();
            } catch {}
          }
          if (next && "Notification" in window && Notification.permission === "granted") {
            try {
              new Notification("z9fohtv Live Events", {
                body: `${state.matches.length} live matches ready to watch.`,
              });
            } catch {}
          }
          showAppToast(next ? "Live Event Notifications enabled" : "Live Event Notifications muted");
          renderMain();
        }
      )
    );
    genCard.appendChild(
      makeRow("🛡️", "Parental Controls", makeSwitchNode(state.settings.parentalEnabled), () => {
        if (state.settings.parentalEnabled) {
          openParentalPinDialog("DISABLE");
        } else {
          openParentalPinDialog("SET");
        }
      })
    );
    const langLabel =
      state.lang === "ENGLISH"
        ? "English"
        : state.lang === "ARABIC"
        ? "العربية"
        : state.lang === "SORANI"
        ? "Sorani"
        : "Badini";
    genCard.appendChild(
      makeRow("🌐", "Select Language", makeArrowText(langLabel), () => {
        openRadioPickerModal(
          "Select Language",
          [
            { value: "BADINI", label: "Badini (بادینی)" },
            { value: "SORANI", label: "Sorani (سۆرانی)" },
            { value: "ARABIC", label: "Arabic (العربية)" },
            { value: "ENGLISH", label: "English" },
          ],
          state.lang,
          (picked) => {
            state.lang = picked;
            saveJson(STORAGE_LANG, picked);
            applyLanguage();
          }
        );
      })
    );
    const themeNames = { LIGHT: "Light", DARK: "Dark", SYSTEM: "System Default" };
    genCard.appendChild(
      makeRow(
        "🌗",
        "Select Theme",
        makeArrowText(themeNames[state.settings.themeMode] || "Dark"),
        () => {
          openRadioPickerModal(
            "Select Theme",
            [
              { value: "LIGHT", label: "Light" },
              { value: "DARK", label: "Dark" },
              { value: "SYSTEM", label: "System Default" },
            ],
            state.settings.themeMode,
            (picked) => {
              state.settings.themeMode = picked;
              saveSettings();
              applyThemeMode();
            }
          );
        }
      )
    );
    genCard.appendChild(
      makeRow("↻", "Check for Update", makeArrowText(APP_VERSION_LABEL), async () => {
        showAppToast("Checking for updates...");
        const cfg = (await fetchUpdateConfig().catch(() => null)) || state.updateConfig;
        if (cfg && Number(cfg.latestVersionCode || 0) > APP_VERSION_CODE && safeUrl(cfg.downloadUrl)) {
          openSettingsModal(`Update v${cfg.latestVersionName || "New"}`, (card) => {
            card.appendChild(
              el(
                "p",
                "modal-sub",
                cfg.releaseNotesKu || cfg.changelog || "A newer version of z9fohtv is available."
              )
            );
            const row = el("div", "dialog-actions-row");
            const closeBtn = el("button", "pill-btn", "Later");
            closeBtn.type = "button";
            closeBtn.onclick = closeSettingsModal;
            const dlBtn = el("button", "pill-btn primary", "Download");
            dlBtn.type = "button";
            dlBtn.onclick = () => {
              closeSettingsModal();
              openExternalWithWifiGuard(cfg.downloadUrl, true);
            };
            row.appendChild(closeBtn);
            row.appendChild(dlBtn);
            card.appendChild(row);
          });
        } else {
          showAppToast("No update available. You have the latest version.");
        }
      })
    );
    wrap.appendChild(genCard);

    // 2. VOD Settings
    const vodCard = makeCard("VOD Settings");
    const audioObj =
      MEDIA_AUDIO_OPTIONS.find((x) => x.key === state.settings.preferredAudio) ||
      MEDIA_AUDIO_OPTIONS[0];
    vodCard.appendChild(
      makeRow("🎧", "Preferred Audio", makeArrowText(audioObj.label), () => {
        openRadioPickerModal(
          "Preferred Audio",
          MEDIA_AUDIO_OPTIONS.map((x) => ({ value: x.key, label: x.label })),
          state.settings.preferredAudio,
          (picked) => {
            state.settings.preferredAudio = picked;
            saveSettings();
            applyMediaTrackPreferences();
          }
        );
      })
    );
    const subObj =
      MEDIA_SUBTITLE_OPTIONS.find((x) => x.key === state.settings.preferredSubtitle) ||
      MEDIA_SUBTITLE_OPTIONS[0];
    vodCard.appendChild(
      makeRow("💬", "Preferred Subtitle", makeArrowText(subObj.label), () => {
        openRadioPickerModal(
          "Preferred Subtitle",
          MEDIA_SUBTITLE_OPTIONS.map((x) => ({ value: x.key, label: x.label })),
          state.settings.preferredSubtitle,
          (picked) => {
            state.settings.preferredSubtitle = picked;
            saveSettings();
            applyMediaTrackPreferences();
          }
        );
      })
    );
    vodCard.appendChild(makeRow("🎨", "Subtitle Styling", makeArrowText(""), openSubtitleStylingModal));
    wrap.appendChild(vodCard);

    // 2b. Web Playback (optional HTTPS proxy for HTTP-only IPTV streams)
    const webCard = makeCard("Web Playback");
    const proxyLabel = getStreamProxyBase() ? "Enabled" : "Off";
    webCard.appendChild(
      makeRow("🔒", "HTTPS Stream Proxy", makeArrowText(proxyLabel), () => {
        openSettingsModal("HTTPS Stream Proxy", (card) => {
          card.appendChild(
            el(
              "p",
              "modal-sub",
              "Optional: Enter your own HTTPS proxy URL (e.g. Cloudflare Worker: https://your-worker.workers.dev/?url=) to play HTTP-only IPTV channels directly inside HTTPS browsers."
            )
          );
          const input = el("input", "pin-input");
          input.type = "url";
          input.inputMode = "url";
          input.style.letterSpacing = "0";
          input.style.fontSize = "13px";
          input.style.textAlign = "left";
          input.dir = "ltr";
          input.placeholder = "https://your-proxy.example.com/?url=";
          input.value = state.settings.streamProxyUrl || "";
          card.appendChild(input);

          const err = el("div", "");
          err.style.color = "#f87171";
          err.style.fontSize = "12.5px";
          err.style.minHeight = "18px";
          card.appendChild(err);

          const row = el("div", "dialog-actions-row");
          const clearBtn = el("button", "pill-btn", "Disable");
          clearBtn.type = "button";
          clearBtn.onclick = () => {
            state.settings.streamProxyUrl = "";
            saveSettings();
            closeSettingsModal();
            showAppToast("HTTPS proxy disabled");
            renderMain();
          };
          const saveBtn = el("button", "pill-btn primary", "Save");
          saveBtn.type = "button";
          saveBtn.onclick = () => {
            const val = input.value.trim();
            if (val && (!/^https:\/\//i.test(val) || !safeUrl(val))) {
              err.textContent = "Proxy URL must start with https://";
              return;
            }
            state.settings.streamProxyUrl = val;
            saveSettings();
            closeSettingsModal();
            showAppToast(val ? "HTTPS proxy saved" : "HTTPS proxy disabled");
            renderMain();
          };
          row.appendChild(clearBtn);
          row.appendChild(saveBtn);
          card.appendChild(row);
          setTimeout(() => input.focus(), 50);
        });
      })
    );
    wrap.appendChild(webCard);

    // 3. Storage & Data
    const storeCard = makeCard("Storage & Data");
    storeCard.appendChild(
      makeRow("📡", "Refresh Channel List", makeArrowText(""), async () => {
        await syncFromCloud(true);
        showAppToast("Channel list refreshed");
      })
    );
    const cacheBadge = el("span", "", `${state.cacheSizeText} ›`);
    cacheBadge.id = "settingsCacheBadge";
    storeCard.appendChild(
      makeRow("🗑️", "Clear Cache", cacheBadge, () => clearBrowserCache())
    );
    storeCard.appendChild(
      makeRow(
        "⌫",
        "Clear All Data",
        makeArrowText(""),
        () => {
          openSettingsModal("Clear All Data", (card) => {
            card.appendChild(
              el(
                "p",
                "modal-sub",
                "This resets your saved favorites, watch history, parental PIN, and preferences."
              )
            );
            const row = el("div", "dialog-actions-row");
            const cancelBtn = el("button", "pill-btn", "Cancel");
            cancelBtn.type = "button";
            cancelBtn.onclick = closeSettingsModal;
            const okBtn = el("button", "pill-btn primary", "Clear Everything");
            okBtn.type = "button";
            okBtn.style.background = "#dc2626";
            okBtn.onclick = async () => {
              closeSettingsModal();
              try {
                localStorage.removeItem(STORAGE_FAVS);
                localStorage.removeItem(STORAGE_RECENT);
                localStorage.removeItem(STORAGE_LANG);
                localStorage.removeItem(STORAGE_BANNER_DISMISSED);
                localStorage.removeItem(STORAGE_TG_HIDDEN);
                localStorage.removeItem(STORAGE_SETTINGS);
              } catch {}
              state.favorites = new Set();
              state.recent = [];
              state.lang = "BADINI";
              state.parentalUnlocked = false;
              state.settings = {
                ...DEFAULT_SETTINGS,
                subtitleStyle: { ...DEFAULT_SETTINGS.subtitleStyle },
              };
              await clearBrowserCache();
              applyThemeMode();
              applyLanguage();
              applySubtitleStyleCss();
              renderMain();
              showAppToast("All app data cleared");
            };
            row.appendChild(cancelBtn);
            row.appendChild(okBtn);
            card.appendChild(row);
          });
        },
        true
      )
    );
    wrap.appendChild(storeCard);

    // 4. Downloads
    const dlCard = makeCard("Downloads");
    dlCard.appendChild(
      makeRow(
        "⬇",
        "Max Simultaneous Downloads",
        makeArrowText(String(state.settings.maxSimultaneousDownloads || 2)),
        () => {
          openRadioPickerModal(
            "Max Simultaneous Downloads",
            [1, 2, 3, 4].map((n) => ({
              value: n,
              label: `${n} simultaneous download${n > 1 ? "s" : ""}`,
            })),
            state.settings.maxSimultaneousDownloads || 2,
            (picked) => {
              state.settings.maxSimultaneousDownloads = picked;
              saveSettings();
            }
          );
        }
      )
    );
    dlCard.appendChild(
      makeRow(
        "📶",
        "Download on Wi-Fi Only",
        makeSwitchNode(state.settings.downloadWifiOnly),
        () => {
          state.settings.downloadWifiOnly = !state.settings.downloadWifiOnly;
          saveSettings();
          showAppToast(
            state.settings.downloadWifiOnly ? "Wi-Fi only enabled" : "Mobile data downloads allowed"
          );
          renderMain();
        }
      )
    );
    wrap.appendChild(dlCard);

    // 5. Support & Community
    const supCard = makeCard("Support & Community");
    supCard.appendChild(
      makeRow("🌍", "Website", el("span", "", "↗"), () =>
        openExternalWithWifiGuard(state.websiteUrl || DEFAULT_WEBSITE_URL, false)
      )
    );
    supCard.appendChild(
      makeRow("✈", "Telegram", el("span", "", "›"), () =>
        openExternalWithWifiGuard(state.telegramUrl || DEFAULT_TELEGRAM_URL, false)
      )
    );
    const phoneCodeSpan = el("span", "settings-code-pill", DOWNLOADER_CODE_PHONE);
    supCard.appendChild(
      makeRow("📱", "Downloader code (Phone)", phoneCodeSpan, async () => {
        try {
          await navigator.clipboard.writeText(DOWNLOADER_CODE_PHONE);
        } catch {}
        showAppToast(`Phone code ${DOWNLOADER_CODE_PHONE} copied`);
      })
    );
    const tvCodeSpan = el("span", "settings-code-pill", DOWNLOADER_CODE_TV);
    supCard.appendChild(
      makeRow("📺", "Downloader code (TV)", tvCodeSpan, async () => {
        try {
          await navigator.clipboard.writeText(DOWNLOADER_CODE_TV);
        } catch {}
        showAppToast(`TV code ${DOWNLOADER_CODE_TV} copied`);
      })
    );
    wrap.appendChild(supCard);

    root.appendChild(wrap);
  }

  function renderMain() {
    if (state.heroTimer) {
      clearInterval(state.heroTimer);
      state.heroTimer = null;
    }
    updateHeader();
    const root = document.getElementById("mainContent");
    root.textContent = "";
    if (state.tab === "HOME") renderHome(root);
    else if (state.tab === "MOVIES") renderMovies(root);
    else if (state.tab === "MATCHES") renderMatches(root);
    else if (state.tab === "FAVORITES") renderFavorites(root);
    else if (state.tab === "SETTINGS") renderSettings(root);
    else if (state.tab === "LIVE") {
      // Live TV directly opens unified player experience (matches Android app!)
      const target =
        state.activeChannel ||
        state.channels.find((c) => c.id === state.recent[0]) ||
        state.channels.find((c) => c.id === "kurdistan_24") ||
        state.channels[0];
      if (target) openChannelPlayer(target);
    }
  }

  function switchTab(tab) {
    if (tab === "LIVE") {
      const target =
        state.activeChannel ||
        state.channels.find((c) => c.id === state.recent[0]) ||
        state.channels.find((c) => c.id === "kurdistan_24") ||
        state.channels[0];
      if (target) openChannelPlayer(target);
      return;
    }
    state.tab = tab;
    closePlayer(false);
    renderMain();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  // ── Smart Multi-Engine Live Player (Matches Android Mobile App) ──
  // Plays HLS (.m3u8), raw MPEG-TS (.ts via mpegts.js), and .php redirects with auto-recovery!
  const playerState = {
    mpegtsInstance: null,
    controlsTimer: null,
    toastTimer: null,
    isLocked: false,
    isDimmed: false,
    fitMode: "contain", // contain | cover | fill
    selectedLevel: -1, // -1 = Auto
    hlsLevels: [],
    currentUrl: "",
    originalUrl: "",
    activeEngine: "",
    streamToken: 0,
    engineQueue: [],
    engineIndex: 0,
    playerSearch: "",
    detectedRes: "",
    netRetries: 0,
    mediaRetries: 0,
    stallTimer: null,
    videoWatchTimer: null,
    codecUnsupported: false,
    triedVideoLevels: [],
    hasHadVideoFrame: false,
    videoCheckAttempts: 0,
    triedM3u8Fallback: false,
    rawOriginalUrl: "",
    serverPool: [],
    activeServerIndex: 0,
  };

  const IS_IOS = /iphone|ipad|ipod/i.test(navigator.userAgent || "") ||
    (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);

  function rewriteTsToM3u8(url) {
    if (!url) return "";
    if (/\.ts(\?|$)/i.test(url)) return url.replace(/\.ts(\?|$)/i, ".m3u8$1");
    if (/([?&](?:extension|output|type|format)=)ts(&|$)/i.test(url)) {
      return url.replace(/([?&](?:extension|output|type|format)=)ts(&|$)/i, "$1m3u8$2");
    }
    return "";
  }

  function clearStallTimer() {
    if (playerState.stallTimer) {
      clearTimeout(playerState.stallTimer);
      playerState.stallTimer = null;
    }
  }

  function clearVideoWatchTimer() {
    if (playerState.videoWatchTimer) {
      clearTimeout(playerState.videoWatchTimer);
      playerState.videoWatchTimer = null;
    }
  }

  function getLevelVideoCodec(lvl) {
    if (!lvl) return "";
    if (lvl.videoCodec) return String(lvl.videoCodec).trim();
    const attrs = lvl.attrs || {};
    const codecs = attrs.CODECS ? String(attrs.CODECS) : "";
    if (!codecs) return "";
    const parts = codecs.split(",").map((s) => s.trim()).filter(Boolean);
    return (
      parts.find((c) => /^(avc1|avc3|hvc1|hev1|hevc|av01|vp09|vp9|vp8|mp4v|mp2v|mpeg2)/i.test(c)) ||
      ""
    );
  }

  function isVideoCodecSupportedByBrowser(videoCodec) {
    if (!videoCodec) return true;
    const c = String(videoCodec).trim().toLowerCase();
    // Allow non-standard decimal H.264 tags like avc1.100.41 used by some Kurdish streams
    if (/^avc[13]/i.test(c)) {
      return true;
    }
    const isHevcOrAlt = /^(hvc1|hev1|hevc|h265|av01|vp09|vp9|mp4v|mp2v|mpeg2)/.test(c);
    if (!isHevcOrAlt) return true;
    const ms = window.MediaSource || window.ManagedMediaSource || window.WebKitMediaSource;
    if (ms && typeof ms.isTypeSupported === "function") {
      try {
        return Boolean(ms.isTypeSupported(`video/mp4; codecs="${videoCodec}"`));
      } catch {}
    }
    return !/^(hvc1|hev1|hevc|h265|mp2v|mpeg2)/.test(c);
  }

  function getPreferredHlsLevelIndex(levels, triedIndices) {
    if (!Array.isArray(levels) || !levels.length) return -1;
    const tried = new Set(Array.isArray(triedIndices) ? triedIndices : []);
    const supported = levels
      .map((lvl, idx) => ({
        idx,
        h: lvl.height || 0,
        br: lvl.bitrate || 0,
        vc: getLevelVideoCodec(lvl),
        ok: isVideoCodecSupportedByBrowser(getLevelVideoCodec(lvl)),
      }))
      .filter((x) => x.ok && !tried.has(x.idx));
    if (!supported.length) return -1;
    // Prefer 720p or lower first on retries so weak mobile GPUs decode smoothly
    const preferLower = tried.size > 0;
    supported.sort((a, b) => {
      if (preferLower) return (a.h || 9999) - (b.h || 9999) || a.br - b.br;
      return (b.h || 0) - (a.h || 0) || b.br - a.br;
    });
    return supported[0].idx;
  }

  function destroyAllEngines() {
    clearStallTimer();
    clearVideoWatchTimer();
    if (state.hlsInstance) {
      try {
        state.hlsInstance.destroy();
      } catch {}
      state.hlsInstance = null;
    }
    if (playerState.mpegtsInstance) {
      try {
        playerState.mpegtsInstance.pause();
        playerState.mpegtsInstance.unload();
        playerState.mpegtsInstance.detachMediaElement();
        playerState.mpegtsInstance.destroy();
      } catch {}
      playerState.mpegtsInstance = null;
    }
    playerState.hlsLevels = [];
    playerState.selectedLevel = -1;
    playerState.detectedRes = "";
    updateQualityButton();
  }

  function showPlayerToast(text) {
    const toast = document.getElementById("playerToast");
    if (!toast) return;
    toast.textContent = text;
    toast.classList.remove("hidden");
    clearTimeout(playerState.toastTimer);
    playerState.toastTimer = setTimeout(() => toast.classList.add("hidden"), 1800);
  }

  function showControlsTemporarily(forceShow) {
    const controls = document.getElementById("playerControls");
    const unlockBtn = document.getElementById("playerUnlockBtn");
    if (!controls) return;
    if (playerState.isLocked) {
      controls.classList.add("controls-hidden");
      if (unlockBtn) {
        unlockBtn.classList.remove("hidden");
        clearTimeout(playerState.controlsTimer);
        playerState.controlsTimer = setTimeout(() => unlockBtn.classList.add("hidden"), 3000);
      }
      return;
    }
    if (unlockBtn) unlockBtn.classList.add("hidden");
    if (forceShow === false) {
      controls.classList.add("controls-hidden");
      closeQualityMenu();
      clearTimeout(playerState.controlsTimer);
      return;
    }
    controls.classList.remove("controls-hidden");
    clearTimeout(playerState.controlsTimer);
    const video = document.getElementById("videoPlayer");
    if (video && !video.paused) {
      playerState.controlsTimer = setTimeout(() => {
        controls.classList.add("controls-hidden");
        closeQualityMenu();
      }, 4000);
    }
  }

  function updatePlayPauseIcon() {
    const video = document.getElementById("videoPlayer");
    const playSvg = document.getElementById("ctrlPlaySvg");
    const pauseSvg = document.getElementById("ctrlPauseSvg");
    if (!video || !playSvg || !pauseSvg) return;
    const isPaused = video.paused;
    playSvg.classList.toggle("hidden", !isPaused);
    pauseSvg.classList.toggle("hidden", isPaused);
  }

  function updateQualityButton() {
    const label = document.getElementById("playerQualityLabel");
    if (!label) return;
    if (playerState.selectedLevel >= 0 && playerState.hlsLevels[playerState.selectedLevel]) {
      const h = playerState.hlsLevels[playerState.selectedLevel].height;
      label.textContent = h ? `${h}p` : `L${playerState.selectedLevel + 1}`;
    } else if (playerState.detectedRes) {
      label.textContent = playerState.detectedRes;
    } else {
      label.textContent = "Auto";
    }
    renderNowPlayingBadge();
  }

  function closeQualityMenu() {
    const menu = document.getElementById("playerQualityMenu");
    if (menu) menu.classList.add("hidden");
  }

  function renderQualityMenu() {
    const menu = document.getElementById("playerQualityMenu");
    if (!menu) return;
    menu.textContent = "";

    const addOpt = (text, active, onClick) => {
      const btn = el("button", "quality-opt" + (active ? " active" : ""));
      btn.type = "button";
      btn.appendChild(document.createTextNode(text));
      if (active) btn.appendChild(el("span", "", "✓"));
      btn.onclick = (e) => {
        e.stopPropagation();
        onClick();
        closeQualityMenu();
      };
      menu.appendChild(btn);
    };

    addOpt("Auto (HD)", playerState.selectedLevel === -1, () => {
      playerState.selectedLevel = -1;
      if (state.hlsInstance) state.hlsInstance.currentLevel = -1;
      updateQualityButton();
      showPlayerToast("Auto");
    });

    if (playerState.hlsLevels.length > 0) {
      const sorted = playerState.hlsLevels
        .map((lvl, idx) => ({ idx, h: lvl.height || 0, br: lvl.bitrate || 0 }))
        .sort((a, b) => b.h - a.h || b.br - a.br);
      sorted.forEach((item) => {
        const name = item.h
          ? `${item.h}p${item.h >= 1080 ? " FHD" : item.h >= 720 ? " HD" : ""}`
          : `${Math.round(item.br / 1000)}k`;
        addOpt(name, playerState.selectedLevel === item.idx, () => {
          playerState.selectedLevel = item.idx;
          if (state.hlsInstance) state.hlsInstance.currentLevel = item.idx;
          updateQualityButton();
          showPlayerToast(item.h ? `${item.h}p` : name);
        });
      });
    } else if (playerState.detectedRes) {
      addOpt(`Current (${playerState.detectedRes})`, true, () => {});
    }
  }

  function renderNowPlayingBadge() {
    const badge = document.getElementById("nowPlayingResBadge");
    if (!badge) return;
    const ch = state.activeChannel;
    const vod = state.activeVod;
    const txt = playerState.detectedRes || (ch ? ch.qualityBadge : vod ? vod.qualityBadge : "") || "LIVE";
    badge.textContent = "";
    badge.appendChild(el("span", "dot"));
    badge.appendChild(document.createTextNode(txt));
    badge.classList.toggle("is-live", Boolean(playerState.detectedRes));
  }

  function updateEngineTag() {
    const tag = document.getElementById("playerEngineTag");
    if (!tag) return;
    tag.textContent = playerState.activeEngine || "";
    tag.classList.toggle("hidden", !playerState.activeEngine);
  }

  function formatTime(sec) {
    if (!isFinite(sec) || sec < 0) return "0:00";
    const s = Math.floor(sec);
    const hrs = Math.floor(s / 3600);
    const mins = Math.floor((s % 3600) / 60);
    const secs = s % 60;
    const pad = (n) => (n < 10 ? "0" + n : String(n));
    return hrs > 0 ? `${hrs}:${pad(mins)}:${pad(secs)}` : `${mins}:${pad(secs)}`;
  }

  function buildServerPool(item) {
    if (!item) return [];
    const baseCandidates = [item.streamUrl];
    if (Array.isArray(item.backupServers)) {
      item.backupServers.forEach((srv) => {
        if (srv && srv.streamUrl) baseCandidates.push(srv.streamUrl);
      });
    }
    const httpsFirst = [];
    const httpOnly = [];
    const seen = new Set();
    const pushUnique = (targetArr, raw) => {
      const normalized = safeUrl(normalizePlayableUrl(raw));
      if (!normalized || seen.has(normalized)) return;
      seen.add(normalized);
      targetArr.push(normalized);
    };

    const onHttps = isHttpsPage();
    const proxyEnabled = Boolean(getStreamProxyBase());

    baseCandidates.forEach((raw) => {
      const normalized = safeUrl(normalizePlayableUrl(raw));
      if (!normalized) return;
      if (/^https:\/\//i.test(normalized)) {
        pushUnique(httpsFirst, normalized);
      } else if (/^http:\/\//i.test(normalized)) {
        if (proxyEnabled) {
          pushUnique(httpsFirst, applyProxyToUrl(normalized));
        }
        if (onHttps) {
          const upgraded = getHttpsUpgradeCandidate(normalized);
          if (upgraded && isKnownHttpsUpgradeHost(normalized)) {
            const m3u8Upgraded = rewriteTsToM3u8(upgraded);
            if (m3u8Upgraded) pushUnique(httpsFirst, m3u8Upgraded);
            pushUnique(httpsFirst, upgraded);
          }
        }
        pushUnique(httpOnly, normalized);
      }
    });

    // If a Firestore channel is HTTP-only, check catalog.js for an HTTPS mirror of the same channel
    if (item.id && DEFAULT_HTTPS_BY_ID.has(item.id)) {
      pushUnique(httpsFirst, DEFAULT_HTTPS_BY_ID.get(item.id));
    }
    const nk = normalizeChannelNameKey(item.name);
    if (nk && DEFAULT_HTTPS_BY_NAME.has(nk)) {
      pushUnique(httpsFirst, DEFAULT_HTTPS_BY_NAME.get(nk));
    }

    // Also probe default-port HTTP hosts over HTTPS only if no better HTTPS candidate exists
    if (onHttps && !proxyEnabled && httpsFirst.length === 0) {
      httpOnly.forEach((httpUrl) => {
        const upgraded = getHttpsUpgradeCandidate(httpUrl);
        if (upgraded) pushUnique(httpsFirst, upgraded);
      });
    }

    // On HTTPS pages without a proxy, only keep playable HTTPS candidates in the active pool
    // (the raw HTTP URL stays saved in playerState.rawOriginalUrl for VLC / Direct Open / Copy Link)
    if (onHttps && !proxyEnabled) {
      return httpsFirst.length ? httpsFirst : [];
    }
    return [...httpsFirst, ...httpOnly];
  }

  function updateVodSeekUi(isVod) {
    const prevBtn = document.getElementById("ctrlPrevBtn");
    const nextBtn = document.getElementById("ctrlNextBtn");
    const back10Btn = document.getElementById("ctrlSkipBack10Btn");
    const fwd10Btn = document.getElementById("ctrlSkipFwd10Btn");
    const vodBar = document.getElementById("playerVodBar");
    const seekRange = document.getElementById("playerSeekRange");
    const timeCur = document.getElementById("playerTimeCur");
    const timeDur = document.getElementById("playerTimeDur");

    if (prevBtn) prevBtn.classList.toggle("hidden", isVod);
    if (nextBtn) nextBtn.classList.toggle("hidden", isVod);
    if (back10Btn) back10Btn.classList.toggle("hidden", !isVod);
    if (fwd10Btn) fwd10Btn.classList.toggle("hidden", !isVod);
    if (vodBar) vodBar.classList.toggle("hidden", !isVod);
    if (seekRange) seekRange.value = "0";
    if (timeCur) timeCur.textContent = "0:00";
    if (timeDur) timeDur.textContent = "0:00";
  }

  function showStreamError(url, reasonText, opts) {
    const options = opts || {};
    const isCodecError = Boolean(options.isCodecError);
    const buffering = document.getElementById("playerBuffering");
    const errBox = document.getElementById("playerError");
    const titleEl = document.getElementById("playerErrorTitle");
    const detail = document.getElementById("playerErrorDetail");
    const vlcBtn = document.getElementById("playerVlcBtn");
    const directBtn = document.getElementById("playerDirectOpenBtn");
    const apkBtn = document.getElementById("playerApkBtn");

    clearVideoWatchTimer();
    buffering.classList.add("hidden");
    errBox.classList.remove("hidden");

    const openUrl = playerState.rawOriginalUrl || url || playerState.originalUrl || playerState.currentUrl;
    const isMixedHttp =
      window.location.protocol === "https:" && /^http:\/\//i.test(openUrl || "") && !getStreamProxyBase();
    if (titleEl) {
      if (isCodecError) {
        if (state.lang === "ENGLISH") titleEl.textContent = "Audio only — video not supported";
        else if (state.lang === "ARABIC") titleEl.textContent = "صوت فقط — الصورة غير مدعومة";
        else if (state.lang === "SORANI") titleEl.textContent = "تەنها دەنگ — ڕەنگ کارناکات";
        else titleEl.textContent = "تەنێ دەنگ — ڕەنگ نینە";
      } else {
        titleEl.textContent = t("streamErrTitle");
      }
    }
    if (detail) {
      if (isCodecError) {
        if (state.lang === "ENGLISH") {
          detail.textContent =
            "This channel uses a video format (H.265/HEVC or MPEG-2) that this browser cannot display. Open it in the z9fohtv app or VLC to watch with full video and audio.";
        } else if (state.lang === "ARABIC") {
          detail.textContent =
            "هذه القناة تبث بصيغة فيديو (H.265/HEVC) لا يدعمها المتصفح، لذلك يظهر الصوت فقط بدون صورة. افتحها في تطبيق z9fohtv أو VLC لتشغيلها بالصوت والصورة.";
        } else if (state.lang === "SORANI") {
          detail.textContent =
            "ئەم کەناڵە بە فۆرماتی ڤیدیۆی (H.265/HEVC) کاردەکات کە وێبگەڕ پشتیوانی ناکات و تەنها دەنگ دێت. بە بەرنامەی z9fohtv یان VLC بیکەرەوە بۆ بینینی ڕەنگ و دەنگ.";
        } else {
          detail.textContent =
            "ئەڤ کەناڵە ب سیستەمێ ڤیدیۆیا (H.265/HEVC) یە و ئەڤ مرورگەرە (browser) پشتەڤانییا وێ ناکەت لەوما تەنێ دەنگ دهێت. ب بەرنامێ z9fohtv یان VLC ڤەکە دا ب دەنگ و ڕەنگ کار کەت.";
        }
      } else if (isMixedHttp) {
        if (state.lang === "ENGLISH") {
          detail.textContent =
            "This channel uses plain HTTP (no SSL) so mobile browsers block it on HTTPS websites. Open it in the z9fohtv Android app or VLC to play instantly, or set an HTTPS Proxy in Settings.";
        } else if (state.lang === "ARABIC") {
          detail.textContent =
            "هذه القناة تعمل ببروتوكول HTTP بدون شهادة SSL لذلك يحظرها المتصفح على HTTPS. افتحها في تطبيق z9fohtv أو VLC للتشغيل فوراً، أو أضف بروكسي HTTPS من الإعدادات.";
        } else if (state.lang === "SORANI") {
          detail.textContent =
            "ئەم کەناڵە بە لینکی HTTP بێ SSL کاردەکات و وێبگەڕ ڕێگری لێدەکات لەسەر HTTPS. بە بەرنامەی z9fohtv یان VLC بیکەرەوە یان پڕۆکسی HTTPS لە ڕێکخستنەکان دابنێ.";
        } else {
          detail.textContent =
            "ئەڤ کەناڵە ب لینکا HTTP یا بێ SSL یە و مرورگەر (browser) ل سەر HTTPS ڕێگرە. ب بەرنامێ z9fohtv یان VLC ڤەکە دا ئێکسەر کار کەت، یان Proxy یا HTTPS د ڕێکخستنان دا زێدە بکە.";
        }
      } else {
        detail.textContent = reasonText || t("streamErrSub");
      }
    }
    if (vlcBtn) {
      if (openUrl) {
        if (IS_ANDROID) {
          const scheme = /^https:/i.test(openUrl) ? "https" : "http";
          const stripped = openUrl.replace(/^https?:\/\//i, "");
          vlcBtn.href = `intent://${stripped}#Intent;package=org.videolan.vlc;scheme=${scheme};end`;
        } else {
          vlcBtn.href = `vlc://${openUrl}`;
        }
        vlcBtn.classList.remove("hidden");
      } else {
        vlcBtn.classList.add("hidden");
      }
    }
    if (directBtn) {
      if (openUrl) {
        directBtn.href = openUrl;
        directBtn.classList.remove("hidden");
      } else {
        directBtn.classList.add("hidden");
      }
    }
    if (apkBtn) {
      if (IS_ANDROID && (isMixedHttp || isCodecError)) {
        apkBtn.href = "./z9fohtv-v2.apk";
        apkBtn.classList.remove("hidden");
      } else {
        apkBtn.classList.add("hidden");
      }
    }
    showControlsTemporarily(true);
  }

  function buildEngineQueue(url) {
    const path = url.split("?")[0].toLowerCase();
    if (
      /\.(mp4|mkv|webm|mov|m4v)(\?|$)/i.test(path) ||
      /drive\.usercontent\.google\.com|drive\.google\.com/i.test(url)
    ) {
      return ["native"];
    }
    const isTs = /\.ts$/.test(path) || /extension=ts|output=ts|type=ts|format=ts|mpegts/i.test(url);
    const isM3u8 = /\.m3u8$/.test(path);
    const video = document.getElementById("videoPlayer");
    const canNativeHls = Boolean(video && video.canPlayType("application/vnd.apple.mpegurl"));
    const canHlsJs = Boolean(window.Hls && window.Hls.isSupported());
    const canMpegTs = Boolean(window.mpegts && window.mpegts.isSupported());
    const queue = [];

    if (isTs) {
      if (IS_IOS && canNativeHls) {
        // On iOS Safari, try HLS/native first after rewriting .ts -> .m3u8 if available
        queue.push("native");
        if (canMpegTs) queue.push("mpegts");
        if (canHlsJs) queue.push("hls");
      } else {
        if (canMpegTs) queue.push("mpegts");
        if (canHlsJs) queue.push("hls");
        queue.push("native");
      }
    } else if (isM3u8) {
      if (IS_IOS && canNativeHls) {
        // iOS Safari native HLS bypasses CORS, supports AirPlay, low battery, and all phones
        queue.push("native");
        if (canHlsJs) queue.push("hls");
      } else if (canNativeHls && !canHlsJs) {
        queue.push("native");
      } else {
        if (canHlsJs) queue.push("hls");
        if (canNativeHls) queue.push("native");
      }
    } else {
      // .php or extensionless IPTV URLs (often 302 redirect without CORS headers)
      if (IS_IOS && canNativeHls) {
        queue.push("native");
        if (canHlsJs) queue.push("hls");
        if (canMpegTs) queue.push("mpegts");
      } else {
        if (canHlsJs) queue.push("hls");
        if (canMpegTs) queue.push("mpegts");
        queue.push("native");
      }
    }
    return [...new Set(queue)];
  }

  function switchToServer(idx) {
    if (idx < 0 || idx >= playerState.serverPool.length) return;
    playerState.activeServerIndex = idx;
    renderNowPlaying();
    startStream(
      playerState.serverPool[idx],
      state.activeChannel || state.activeVod,
      true
    );
  }

  function tryNextEngine(token) {
    if (token !== playerState.streamToken) return;
    clearStallTimer();
    playerState.engineIndex += 1;
    if (playerState.engineIndex < playerState.engineQueue.length) {
      runEngine(playerState.engineQueue[playerState.engineIndex], playerState.currentUrl, token);
      return;
    }
    // Try automatic .ts -> .m3u8 sibling stream fallback (mirrors Android v2.19!)
    if (!playerState.triedM3u8Fallback) {
      const m3u8Alt = rewriteTsToM3u8(playerState.currentUrl);
      if (m3u8Alt && m3u8Alt !== playerState.currentUrl) {
        playerState.triedM3u8Fallback = true;
        playerState.currentUrl = m3u8Alt;
        playerState.engineQueue = buildEngineQueue(m3u8Alt);
        playerState.engineIndex = 0;
        runEngine(playerState.engineQueue[0], m3u8Alt, token);
        return;
      }
    }
    // Try next backup server from serverPool automatically
    if (playerState.activeServerIndex + 1 < playerState.serverPool.length) {
      const nextIdx = playerState.activeServerIndex + 1;
      showPlayerToast(`${t("serverLabel")} ${nextIdx + 1}/${playerState.serverPool.length}`);
      switchToServer(nextIdx);
      return;
    }
    showStreamError(playerState.rawOriginalUrl || playerState.originalUrl || playerState.currentUrl);
  }

  function armStallTimer(token) {
    clearStallTimer();
    playerState.stallTimer = setTimeout(() => {
      if (token !== playerState.streamToken) return;
      const video = document.getElementById("videoPlayer");
      if (!video || video.readyState === 0) {
        tryNextEngine(token);
      }
    }, IS_SMART_TV ? 6500 : 9000);
  }

  function armVideoWatchTimer(token, urgent) {
    clearVideoWatchTimer();
    if (playerState.hasHadVideoFrame) return;
    const delay = urgent ? 1100 : 2400;
    playerState.videoWatchTimer = setTimeout(() => {
      if (token !== playerState.streamToken) return;
      const video = document.getElementById("videoPlayer");
      if (!video || !(state.activeChannel || state.activeVod)) return;
      if (video.videoWidth > 0 && video.videoHeight > 0) {
        playerState.hasHadVideoFrame = true;
        playerState.detectedRes = `${video.videoHeight}p`;
        updateQualityButton();
        const errBox = document.getElementById("playerError");
        const buffering = document.getElementById("playerBuffering");
        if (errBox) errBox.classList.add("hidden");
        if (buffering) buffering.classList.add("hidden");
        return;
      }
      if (video.paused && !playerState.codecUnsupported) return;
      // Still no decoded picture while stream/audio is running
      playerState.videoCheckAttempts += 1;

      // 1) If HLS has another supported level we haven't tried yet (e.g. H.264 or lower res), try it first
      if (state.hlsInstance && Array.isArray(playerState.hlsLevels) && playerState.hlsLevels.length > 1) {
        const nextLvl = getPreferredHlsLevelIndex(playerState.hlsLevels, playerState.triedVideoLevels);
        if (nextLvl >= 0) {
          playerState.triedVideoLevels.push(nextLvl);
          playerState.selectedLevel = nextLvl;
          try {
            state.hlsInstance.currentLevel = nextLvl;
            state.hlsInstance.loadLevel = nextLvl;
          } catch {}
          updateQualityButton();
          armVideoWatchTimer(token, false);
          return;
        }
      }

      // Give one short grace re-check unless the codec is explicitly known unsupported
      if (!playerState.codecUnsupported && playerState.videoCheckAttempts < 2 && (video.currentTime || 0) < 3.5) {
        armVideoWatchTimer(token, false);
        return;
      }

      // 2) Try another playback engine or backup server if available
      if (
        playerState.engineIndex + 1 < playerState.engineQueue.length ||
        playerState.activeServerIndex + 1 < playerState.serverPool.length
      ) {
        tryNextEngine(token);
        return;
      }

      // 3) No engine or server produced video frames (e.g., HEVC/H.265 on browser without decoder)
      showStreamError(
        playerState.rawOriginalUrl || playerState.originalUrl || playerState.currentUrl,
        undefined,
        { isCodecError: true }
      );
    }, delay);
  }

  function runEngine(engine, url, token) {
    if (token !== playerState.streamToken) return;
    const video = document.getElementById("videoPlayer");
    const buffering = document.getElementById("playerBuffering");
    const errBox = document.getElementById("playerError");
    const titleEl = document.getElementById("playerErrorTitle");

    destroyAllEngines();
    video.pause();
    video.removeAttribute("src");
    video.load();

    playerState.activeEngine = engine === "hls" ? "HLS" : engine === "mpegts" ? "TS" : "NATIVE";
    playerState.netRetries = 0;
    playerState.mediaRetries = 0;
    playerState.codecUnsupported = false;
    playerState.triedVideoLevels = [];
    playerState.hasHadVideoFrame = false;
    playerState.videoCheckAttempts = 0;
    updateEngineTag();
    if (titleEl) titleEl.textContent = t("streamErrTitle");
    errBox.classList.add("hidden");
    buffering.classList.remove("hidden");
    armStallTimer(token);

    video.muted = state.isMuted;

    if (engine === "hls" && window.Hls && window.Hls.isSupported()) {
      const hls = new window.Hls({
        enableWorker: true,
        enableSoftwareAES: true,
        forceKeyFrameOnDiscontinuity: true,
        lowLatencyMode: false,
        startFragPrefetch: true,
        maxBufferLength: IS_SMART_TV ? 14 : 26,
        maxMaxBufferLength: IS_SMART_TV ? 24 : 48,
        backBufferLength: IS_SMART_TV ? 8 : 20,
        manifestLoadingTimeOut: IS_SMART_TV ? 9000 : 12000,
        manifestLoadingMaxRetry: 2,
        levelLoadingTimeOut: IS_SMART_TV ? 9000 : 12000,
        levelLoadingMaxRetry: 3,
        fragLoadingTimeOut: IS_SMART_TV ? 10000 : 15000,
        fragLoadingMaxRetry: 3,
      });
      state.hlsInstance = hls;
      hls.loadSource(url);
      hls.attachMedia(video);
      hls.on(window.Hls.Events.MANIFEST_PARSED, (_, data) => {
        if (token !== playerState.streamToken) return;
        const levels = data.levels || [];
        playerState.hlsLevels = levels;
        if (levels.length) {
          const supportedLevels = levels.filter((l) => isVideoCodecSupportedByBrowser(getLevelVideoCodec(l)));
          if (supportedLevels.length === 0) {
            playerState.codecUnsupported = true;
          } else if (supportedLevels.length < levels.length) {
            const pick = getPreferredHlsLevelIndex(levels, []);
            if (pick >= 0) {
              playerState.triedVideoLevels = [pick];
              hls.startLevel = pick;
              hls.currentLevel = pick;
              hls.loadLevel = pick;
            }
          }
        }
        updateQualityButton();
        applyMediaTrackPreferences();
        video.play().catch(() => {});
        armVideoWatchTimer(token, playerState.codecUnsupported);
      });
      hls.on(window.Hls.Events.LEVEL_SWITCHED, (_, data) => {
        if (token !== playerState.streamToken) return;
        const lvl = playerState.hlsLevels[data.level];
        if (lvl && !isVideoCodecSupportedByBrowser(getLevelVideoCodec(lvl))) {
          playerState.codecUnsupported = true;
          armVideoWatchTimer(token, true);
        } else if (lvl && lvl.height && playerState.hasHadVideoFrame) {
          playerState.detectedRes = `${lvl.height}p`;
          updateQualityButton();
        }
      });
      hls.on(window.Hls.Events.ERROR, (_, data) => {
        if (token !== playerState.streamToken) return;
        const details = data && data.details ? String(data.details) : "";
        const reason = data && data.reason ? String(data.reason) : "";
        const isCodecIssue =
          details === "bufferAddCodecError" ||
          details === "bufferIncompatibleCodecsError" ||
          /hvc1|hev1|hevc|codec/i.test(reason);
        if (isCodecIssue && !playerState.hasHadVideoFrame) {
          const altIdx = getPreferredHlsLevelIndex(playerState.hlsLevels, playerState.triedVideoLevels);
          if (altIdx >= 0) {
            playerState.triedVideoLevels.push(altIdx);
            try {
              hls.currentLevel = altIdx;
              hls.loadLevel = altIdx;
            } catch {}
          } else {
            playerState.codecUnsupported = true;
            armVideoWatchTimer(token, true);
          }
        }
        if (!data.fatal) return;
        if (data.type === window.Hls.ErrorTypes.NETWORK_ERROR && playerState.netRetries < 1) {
          playerState.netRetries += 1;
          try {
            hls.startLoad();
            return;
          } catch {}
        }
        if (data.type === window.Hls.ErrorTypes.MEDIA_ERROR && playerState.mediaRetries < 2) {
          playerState.mediaRetries += 1;
          try {
            hls.recoverMediaError();
            return;
          } catch {}
        }
        tryNextEngine(token);
      });
      return;
    }

    if (engine === "mpegts" && window.mpegts && window.mpegts.isSupported()) {
      try {
        const player = window.mpegts.createPlayer(
          { type: "mpegts", isLive: true, url, cors: true },
          {
            enableWorker: false,
            lazyLoad: false,
            stashInitialSize: 128 * 1024,
            liveBufferLatencyChasing: false,
          }
        );
        playerState.mpegtsInstance = player;
        player.attachMediaElement(video);
        player.on(window.mpegts.Events.ERROR, () => {
          if (token !== playerState.streamToken) return;
          tryNextEngine(token);
        });
        player.load();
        const p = player.play();
        if (p && typeof p.catch === "function") p.catch(() => {});
        return;
      } catch {
        tryNextEngine(token);
        return;
      }
    }

    // Native HTML5 / iOS Safari HLS engine (bypasses CORS and follows 302 redirects)
    video.src = url;
    video.load();
    const p = video.play();
    if (p && typeof p.catch === "function") {
      p.catch(() => {
        // Ignore autoplay policy rejection if video is actually ready
        setTimeout(() => {
          if (token !== playerState.streamToken) return;
          if (video.readyState === 0 && video.error) tryNextEngine(token);
          else if (video.paused && video.readyState >= 2) {
            clearStallTimer();
            buffering.classList.add("hidden");
            updatePlayPauseIcon();
            showControlsTemporarily(true);
          }
        }, 400);
      });
    }
  }

  function startStream(rawUrl, activeItem, keepPool) {
    const normalized = safeUrl(normalizePlayableUrl(rawUrl));
    const item = activeItem || state.activeChannel || state.activeVod;
    if (!keepPool) {
      playerState.rawOriginalUrl = safeUrl(normalizePlayableUrl((item && item.streamUrl) || rawUrl)) || normalized;
      const pool = item ? buildServerPool(item) : (normalized ? (isMixedHttpBlocked(normalized) ? [] : [normalized]) : []);
      playerState.serverPool = pool;
      const foundIdx = normalized ? playerState.serverPool.indexOf(normalized) : -1;
      playerState.activeServerIndex = foundIdx >= 0 ? foundIdx : 0;
    } else if (!playerState.rawOriginalUrl) {
      playerState.rawOriginalUrl = normalized || safeUrl(normalizePlayableUrl(item && item.streamUrl));
    }

    let url = playerState.serverPool[playerState.activeServerIndex] || "";
    if (!url && normalized && !isMixedHttpBlocked(normalized)) {
      url = normalized;
    }

    playerState.streamToken += 1;
    const token = playerState.streamToken;
    playerState.originalUrl = url || playerState.rawOriginalUrl || "";
    playerState.currentUrl = url || playerState.rawOriginalUrl || "";
    playerState.triedM3u8Fallback = false;

    if (!url) {
      destroyAllEngines();
      const errUrl = playerState.rawOriginalUrl || normalized || "";
      showStreamError(errUrl, errUrl ? undefined : t("streamErrSub"));
      return;
    }

    // Prefer HLS .m3u8 sibling over raw .ts on all mobile & Smart TV browsers when available
    const isTsUrl = /\.ts(\?|$)/i.test(url.split("?")[0]) || /extension=ts|output=ts|type=ts|format=ts|mpegts/i.test(url);
    const m3u8Alt = isTsUrl ? rewriteTsToM3u8(url) : "";
    const startUrl = (IS_IOS || isKnownHttpsUpgradeHost(url)) && m3u8Alt ? m3u8Alt : url;
    if (startUrl !== url) {
      playerState.currentUrl = startUrl;
    }
    playerState.engineQueue = buildEngineQueue(startUrl);
    playerState.engineIndex = 0;
    runEngine(playerState.engineQueue[0], startUrl, token);
    showControlsTemporarily(true);
  }

  function updatePlayerFavBtn() {
    const btn = document.getElementById("playerFavBtn");
    if (!btn) return;
    if (state.activeChannel) {
      btn.classList.remove("hidden");
      const fav = isChannelFav(state.activeChannel.id);
      btn.textContent = fav ? "♥" : "♡";
      btn.style.color = fav ? "#ff2448" : "#fff";
    } else {
      btn.classList.add("hidden");
    }
  }

  function updatePlayerTopInfo() {
    const titleEl = document.getElementById("playerTopTitle");
    const logoWrap = document.getElementById("playerMiniLogo");
    if (!titleEl || !logoWrap) return;
    logoWrap.textContent = "";
    if (state.activeChannel) {
      const ch = state.activeChannel;
      titleEl.textContent = channelTitle(ch);
      const safeLogo = safeUrl(ch.logoUrl);
      if (safeLogo) {
        const img = el("img");
        img.src = safeLogo;
        img.alt = "";
        img.referrerPolicy = "no-referrer";
        img.onerror = () => {
          logoWrap.textContent = (ch.name || "TV").slice(0, 2).toUpperCase();
        };
        logoWrap.appendChild(img);
      } else {
        logoWrap.textContent = (ch.name || "TV").slice(0, 2).toUpperCase();
      }
    } else if (state.activeVod) {
      titleEl.textContent = vodTitle(state.activeVod);
      logoWrap.textContent = "▶";
    }
  }

  function renderNowPlaying() {
    updatePlayerTopInfo();
    const card = document.getElementById("nowPlayingCard");
    card.textContent = "";
    if (state.activeChannel) {
      const ch = state.activeChannel;
      const left = el("div");
      left.style.display = "flex";
      left.style.alignItems = "center";
      left.style.gap = "12px";
      left.style.minWidth = "0";
      left.style.flex = "1";
      left.appendChild(makeLogoBox(ch, true));

      const info = el("div", "channel-row-info");
      info.appendChild(el("div", "channel-row-title", channelTitle(ch)));
      info.appendChild(el("div", "channel-row-sub", `${ch.name || ""} • ${ch.tagline || catLabel(ch.category)}`));
      left.appendChild(info);
      card.appendChild(left);

      const badge = el("span", "res-badge-pill");
      badge.id = "nowPlayingResBadge";
      card.appendChild(badge);
      renderNowPlayingBadge();
    } else if (state.activeVod) {
      const item = state.activeVod;
      const info = el("div", "channel-row-info");
      info.appendChild(el("div", "channel-row-title", vodTitle(item)));
      info.appendChild(el("div", "channel-row-sub", `${item.year || "2026"} • ${item.genre || ""}`));
      card.appendChild(info);

      const badge = el("span", "res-badge-pill");
      badge.id = "nowPlayingResBadge";
      card.appendChild(badge);
      renderNowPlayingBadge();
    }

    if (playerState.serverPool.length > 1) {
      const srvRow = el("div", "server-pills-row");
      playerState.serverPool.forEach((_, idx) => {
        const active = idx === playerState.activeServerIndex;
        const btn = el(
          "button",
          "server-pill" + (active ? " active" : ""),
          `${t("serverLabel")} ${idx + 1}`
        );
        btn.type = "button";
        btn.onclick = () => {
          if (idx !== playerState.activeServerIndex) switchToServer(idx);
        };
        srvRow.appendChild(btn);
      });
      card.appendChild(srvRow);
    }
  }

  function renderPlayerList() {
    const catsWrap = document.getElementById("playerCategories");
    const listWrap = document.getElementById("playerChannelList");
    const searchWrap = document.getElementById("playerSearchWrap");
    catsWrap.textContent = "";
    listWrap.textContent = "";

    if (state.activeVod) {
      catsWrap.classList.add("hidden");
      if (searchWrap) searchWrap.classList.add("hidden");
      state.vod.forEach((v) => {
        const row = el("div", "channel-row" + (state.activeVod.id === v.id ? " active" : ""));
        const info = el("div", "channel-row-info");
        info.appendChild(el("div", "channel-row-title", vodTitle(v)));
        info.appendChild(el("div", "channel-row-sub", `${v.year || ""} • ${v.genre || ""}`));
        row.appendChild(info);
        row.appendChild(el("span", "quality-tag", v.qualityBadge || "FHD"));
        row.onclick = () => openVodPlayer(v);
        listWrap.appendChild(row);
      });
      return;
    }

    catsWrap.classList.remove("hidden");
    getOrderedCategories().forEach((cat) => {
      catsWrap.appendChild(
        makeCategoryChip(cat, state.playerCategory === cat, () => {
          state.playerCategory = cat;
          renderPlayerList();
        })
      );
    });

    const q = playerState.playerSearch || state.search;
    const list = getFilteredChannels(state.playerCategory, q, true);

    const toolbar = el("div", "player-list-toolbar");
    toolbar.appendChild(el("span", "player-list-count", `${catLabel(state.playerCategory)} (${list.length})`));
    const toolBtns = el("div", "player-toolbar-actions");
    if (isHttpsPage() && !getStreamProxyBase()) {
      const webLabel =
        state.lang === "ENGLISH" ? "Web Ready" : state.lang === "ARABIC" ? "تعمل على الويب" : "کارا ل سەر وێبی";
      const webBtn = el(
        "button",
        "reorder-toggle-btn web-only-btn" + (state.webPlayableOnly ? " active" : ""),
        state.webPlayableOnly ? `✓ ${webLabel}` : `🌐 ${webLabel}`
      );
      webBtn.type = "button";
      webBtn.onclick = () => {
        state.webPlayableOnly = !state.webPlayableOnly;
        renderPlayerList();
      };
      toolBtns.appendChild(webBtn);
    }
    const reorderBtn = el(
      "button",
      "reorder-toggle-btn" + (state.isReorderingChannels ? " active" : ""),
      state.isReorderingChannels ? `✓ ${t("doneReordering")}` : `⇅ ${t("reorderChannels")}`
    );
    reorderBtn.type = "button";
    reorderBtn.onclick = () => {
      state.isReorderingChannels = !state.isReorderingChannels;
      renderPlayerList();
    };
    toolBtns.appendChild(reorderBtn);
    toolbar.appendChild(toolBtns);
    listWrap.appendChild(toolbar);

    if (!list.length) {
      listWrap.appendChild(el("div", "empty-state", t("emptySearch")));
      return;
    }

    const reorderCtx = state.isReorderingChannels
      ? { visibleIds: list.map((c) => c.id) }
      : null;
    list.forEach((ch) =>
      listWrap.appendChild(
        buildChannelRow(
          ch,
          state.activeChannel ? state.activeChannel.id : null,
          openChannelPlayer,
          reorderCtx
        )
      )
    );
  }

  function openChannelPlayer(ch) {
    state.activeVod = null;
    state.activeChannel = ch;
    pushRecent(ch.id);
    document.getElementById("playerView").classList.remove("hidden");
    document.body.style.overflow = "hidden";
    updateVodSeekUi(false);
    updatePlayerFavBtn();
    renderPlayerList();
    startStream(ch.streamUrl, ch);
    renderNowPlaying();
  }

  function openVodPlayer(item) {
    if (state.settings.parentalEnabled && !state.parentalUnlocked && state.settings.parentalPin) {
      openParentalPinDialog("UNLOCK", () => openVodPlayer(item));
      return;
    }
    state.activeChannel = null;
    state.activeVod = item;
    document.getElementById("playerView").classList.remove("hidden");
    document.body.style.overflow = "hidden";
    updateVodSeekUi(true);
    updatePlayerFavBtn();
    renderPlayerList();
    applySubtitleStyleCss();
    startStream(item.streamUrl, item);
    renderNowPlaying();
  }

  function closePlayer(resetToHome = true) {
    const view = document.getElementById("playerView");
    if (view.classList.contains("hidden")) return;
    playerState.streamToken += 1;
    playerState.isLocked = false;
    playerState.serverPool = [];
    playerState.activeServerIndex = 0;
    state.isReorderingChannels = false;
    closeQualityMenu();
    updateVodSeekUi(false);
    const video = document.getElementById("videoPlayer");
    destroyAllEngines();
    video.pause();
    video.removeAttribute("src");
    video.load();
    view.classList.add("hidden");
    document.body.style.overflow = "";
    state.activeChannel = null;
    state.activeVod = null;
    if (resetToHome) {
      state.tab = "HOME";
      renderMain();
    }
  }

  function playOffsetChannel(delta) {
    const list = getFilteredChannels(state.playerCategory, "");
    const pool = list.length ? list : state.channels;
    if (!pool.length) return;
    const idx = state.activeChannel
      ? pool.findIndex((c) => c.id === state.activeChannel.id)
      : -1;
    const nextIdx = (idx + delta + pool.length) % pool.length;
    openChannelPlayer(pool[nextIdx]);
  }

  function playNextChannel() {
    playOffsetChannel(1);
  }

  function playPrevChannel() {
    playOffsetChannel(-1);
  }

  // ── UI Wiring ──
  function initEvents() {
    const video = document.getElementById("videoPlayer");
    const videoWrap = document.getElementById("playerVideoWrap");
    const buffering = document.getElementById("playerBuffering");
    const errBox = document.getElementById("playerError");
    const controls = document.getElementById("playerControls");

    const markVideoFrameReady = () => {
      if (video.videoWidth > 0 && video.videoHeight > 0) {
        playerState.hasHadVideoFrame = true;
        playerState.codecUnsupported = false;
        clearVideoWatchTimer();
        clearStallTimer();
        buffering.classList.add("hidden");
        errBox.classList.add("hidden");
        playerState.detectedRes = `${video.videoHeight}p`;
        updateQualityButton();
      }
    };

    video.addEventListener("waiting", () => {
      if (state.activeChannel || state.activeVod) buffering.classList.remove("hidden");
    });
    video.addEventListener("playing", () => {
      clearStallTimer();
      buffering.classList.add("hidden");
      if (!playerState.codecUnsupported) errBox.classList.add("hidden");
      updatePlayPauseIcon();
      if (video.videoWidth > 0 && video.videoHeight > 0) {
        markVideoFrameReady();
      } else {
        armVideoWatchTimer(playerState.streamToken, playerState.codecUnsupported);
      }
      showControlsTemporarily(true);
    });
    video.addEventListener("loadeddata", () => {
      clearStallTimer();
      buffering.classList.add("hidden");
      markVideoFrameReady();
    });
    video.addEventListener("resize", markVideoFrameReady);
    const syncVodProgress = () => {
      if (!state.activeVod) return;
      const curEl = document.getElementById("playerTimeCur");
      const durEl = document.getElementById("playerTimeDur");
      const seekRange = document.getElementById("playerSeekRange");
      const dur = video.duration;
      const cur = video.currentTime || 0;
      if (curEl) curEl.textContent = formatTime(cur);
      if (isFinite(dur) && dur > 0) {
        if (durEl) durEl.textContent = formatTime(dur);
        if (seekRange) seekRange.value = String(Math.round((cur / dur) * 1000));
      }
    };
    video.addEventListener("loadedmetadata", () => {
      clearStallTimer();
      applyMediaTrackPreferences();
      syncVodProgress();
      markVideoFrameReady();
    });
    video.addEventListener("timeupdate", () => {
      syncVodProgress();
      if (!video.paused && video.readyState >= 2) {
        clearStallTimer();
        buffering.classList.add("hidden");
        if (video.videoWidth > 0 && video.videoHeight > 0) {
          markVideoFrameReady();
        } else if (!playerState.videoWatchTimer && (video.currentTime || 0) > 0.3) {
          armVideoWatchTimer(playerState.streamToken, playerState.codecUnsupported);
        }
      }
    });
    video.addEventListener("pause", () => {
      updatePlayPauseIcon();
      if (state.activeChannel || state.activeVod) showControlsTemporarily(true);
    });
    video.addEventListener("canplay", () => {
      clearStallTimer();
      buffering.classList.add("hidden");
      if (video.videoWidth > 0 && video.videoHeight > 0) {
        markVideoFrameReady();
      } else if (!playerState.videoWatchTimer && !video.paused) {
        armVideoWatchTimer(playerState.streamToken, playerState.codecUnsupported);
      }
    });
    video.addEventListener("error", () => {
      if (!(state.activeChannel || state.activeVod)) return;
      if (playerState.activeEngine === "NATIVE") {
        tryNextEngine(playerState.streamToken);
      }
    });

    // Tap video area to toggle controls
    if (videoWrap) {
      videoWrap.addEventListener("click", (e) => {
        if (e.target.closest("button, a, input, .quality-menu, .error-box, .player-vod-bar")) return;
        if (playerState.isLocked) {
          showControlsTemporarily(true);
          return;
        }
        const hidden = controls && controls.classList.contains("controls-hidden");
        showControlsTemporarily(hidden);
      });
    }

    // Center Play / Pause / Prev / Next / -10s / +10s
    const playPauseBtn = document.getElementById("ctrlPlayPauseBtn");
    if (playPauseBtn) {
      playPauseBtn.onclick = (e) => {
        e.stopPropagation();
        if (video.paused) video.play().catch(() => {});
        else video.pause();
        updatePlayPauseIcon();
        showControlsTemporarily(true);
      };
    }
    const prevBtn = document.getElementById("ctrlPrevBtn");
    if (prevBtn) prevBtn.onclick = (e) => { e.stopPropagation(); playPrevChannel(); };
    const nextBtn = document.getElementById("ctrlNextBtn");
    if (nextBtn) nextBtn.onclick = (e) => { e.stopPropagation(); playNextChannel(); };
    const back10Btn = document.getElementById("ctrlSkipBack10Btn");
    if (back10Btn) {
      back10Btn.onclick = (e) => {
        e.stopPropagation();
        video.currentTime = Math.max(0, (video.currentTime || 0) - 10);
        syncVodProgress();
        showPlayerToast("-10s");
        showControlsTemporarily(true);
      };
    }
    const fwd10Btn = document.getElementById("ctrlSkipFwd10Btn");
    if (fwd10Btn) {
      fwd10Btn.onclick = (e) => {
        e.stopPropagation();
        const dur = isFinite(video.duration) && video.duration > 0 ? video.duration : Infinity;
        video.currentTime = Math.min(dur, (video.currentTime || 0) + 10);
        syncVodProgress();
        showPlayerToast("+10s");
        showControlsTemporarily(true);
      };
    }
    const seekRange = document.getElementById("playerSeekRange");
    if (seekRange) {
      const handleSeek = (e) => {
        e.stopPropagation();
        if (isFinite(video.duration) && video.duration > 0) {
          video.currentTime = (Number(seekRange.value) / 1000) * video.duration;
          syncVodProgress();
        }
        showControlsTemporarily(true);
      };
      seekRange.addEventListener("input", handleSeek);
      seekRange.addEventListener("change", handleSeek);
    }

    // Top bar pills: Channels Search Toggle & Quality Picker
    const channelsPill = document.getElementById("playerChannelsPillBtn");
    if (channelsPill) {
      channelsPill.onclick = (e) => {
        e.stopPropagation();
        const searchWrap = document.getElementById("playerSearchWrap");
        const input = document.getElementById("playerSearchInput");
        if (searchWrap) {
          const willShow = searchWrap.classList.contains("hidden");
          searchWrap.classList.toggle("hidden", !willShow);
          if (willShow && input) input.focus();
        }
      };
    }
    const playerSearchInput = document.getElementById("playerSearchInput");
    if (playerSearchInput) {
      let playerSearchTimer = null;
      playerSearchInput.addEventListener("input", () => {
        playerState.playerSearch = playerSearchInput.value;
        clearTimeout(playerSearchTimer);
        playerSearchTimer = setTimeout(() => renderPlayerList(), playerSearchInput.value ? 130 : 0);
      });
    }
    const qualityBtn = document.getElementById("playerQualityBtn");
    if (qualityBtn) {
      qualityBtn.onclick = (e) => {
        e.stopPropagation();
        const menu = document.getElementById("playerQualityMenu");
        if (!menu) return;
        const willOpen = menu.classList.contains("hidden");
        if (willOpen) {
          renderQualityMenu();
          menu.classList.remove("hidden");
          clearTimeout(playerState.controlsTimer);
        } else {
          menu.classList.add("hidden");
        }
      };
    }

    // Bottom bar controls: Aspect Fit / Dim / Lock / Fullscreen
    const fitBtn = document.getElementById("playerFitBtn");
    if (fitBtn) {
      fitBtn.onclick = (e) => {
        e.stopPropagation();
        const modes = ["contain", "cover", "fill"];
        const labels = { contain: "Fit", cover: "Zoom", fill: "Fill" };
        const next = modes[(modes.indexOf(playerState.fitMode) + 1) % modes.length];
        playerState.fitMode = next;
        video.classList.remove("fit-cover", "fit-fill");
        if (next === "cover") video.classList.add("fit-cover");
        if (next === "fill") video.classList.add("fit-fill");
        showPlayerToast(labels[next]);
        showControlsTemporarily(true);
      };
    }

    const dimBtn = document.getElementById("playerDimBtn");
    if (dimBtn) {
      dimBtn.onclick = (e) => {
        e.stopPropagation();
        playerState.isDimmed = !playerState.isDimmed;
        if (videoWrap) videoWrap.classList.toggle("dimmed", playerState.isDimmed);
        dimBtn.classList.toggle("active", playerState.isDimmed);
        showPlayerToast(playerState.isDimmed ? "Night Dim ON" : "Night Dim OFF");
        showControlsTemporarily(true);
      };
    }

    const lockBtn = document.getElementById("playerLockBtn");
    if (lockBtn) {
      lockBtn.onclick = (e) => {
        e.stopPropagation();
        playerState.isLocked = true;
        closeQualityMenu();
        showControlsTemporarily(true);
        showPlayerToast(state.lang === "ENGLISH" ? "Locked" : "قفل کرا");
      };
    }
    const unlockBtn = document.getElementById("playerUnlockBtn");
    if (unlockBtn) {
      unlockBtn.onclick = (e) => {
        e.stopPropagation();
        playerState.isLocked = false;
        showControlsTemporarily(true);
      };
    }

    const fsBtn = document.getElementById("playerFullscreenBtn");
    if (fsBtn) {
      fsBtn.onclick = (e) => {
        e.stopPropagation();
        try {
          if (document.fullscreenElement || document.webkitFullscreenElement) {
            if (document.exitFullscreen) document.exitFullscreen();
            else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
          } else if (video.webkitEnterFullscreen && /iphone|ipad|ipod/i.test(navigator.userAgent)) {
            video.webkitEnterFullscreen();
          } else if (videoWrap && videoWrap.requestFullscreen) {
            videoWrap.requestFullscreen();
          } else if (videoWrap && videoWrap.webkitRequestFullscreen) {
            videoWrap.webkitRequestFullscreen();
          } else if (video.webkitEnterFullscreen) {
            video.webkitEnterFullscreen();
          }
        } catch {}
      };
    }

    // AirPlay support on iOS Safari
    if (window.WebKitPlaybackTargetAvailabilityEvent) {
      const airBtn = document.getElementById("playerAirplayBtn");
      video.addEventListener("webkitplaybacktargetavailabilitychanged", (e) => {
        if (airBtn) airBtn.classList.toggle("hidden", e.availability !== "available");
      });
      if (airBtn) {
        airBtn.onclick = (e) => {
          e.stopPropagation();
          try {
            video.webkitShowPlaybackTargetPicker();
          } catch {}
        };
      }
    }

    // Picture-in-Picture
    if (document.pictureInPictureEnabled) {
      const pipBtn = document.getElementById("playerPipBtn");
      if (pipBtn) {
        pipBtn.classList.remove("hidden");
        pipBtn.onclick = async (e) => {
          e.stopPropagation();
          try {
            if (document.pictureInPictureElement) await document.exitPictureInPicture();
            else await video.requestPictureInPicture();
          } catch {}
        };
      }
    }

    document.getElementById("playerBackBtn").onclick = (e) => {
      e.stopPropagation();
      closePlayer(true);
    };
    document.getElementById("playerRetryBtn").onclick = (e) => {
      e.stopPropagation();
      const target = state.activeChannel || state.activeVod;
      if (target) {
        const curUrl = playerState.serverPool[playerState.activeServerIndex] || target.streamUrl;
        startStream(curUrl, target, true);
      }
    };
    document.getElementById("playerNextOnErrorBtn").onclick = (e) => {
      e.stopPropagation();
      playNextChannel();
    };
    const copyBtn = document.getElementById("playerCopyUrlBtn");
    if (copyBtn) {
      copyBtn.onclick = async (e) => {
        e.stopPropagation();
        const urlToCopy = playerState.rawOriginalUrl || playerState.currentUrl;
        if (!urlToCopy) return;
        try {
          await navigator.clipboard.writeText(urlToCopy);
          showPlayerToast(state.lang === "ENGLISH" ? "Link copied" : "لینک کۆپی کرا ✓");
        } catch {
          showPlayerToast(urlToCopy);
        }
      };
    }
    document.getElementById("playerFavBtn").onclick = (e) => {
      e.stopPropagation();
      if (state.activeChannel) toggleFavorite(state.activeChannel.id);
    };
    document.getElementById("playerMuteBtn").onclick = (e) => {
      e.stopPropagation();
      state.isMuted = !state.isMuted;
      video.muted = state.isMuted;
      e.currentTarget.textContent = state.isMuted ? "🔇" : "🔊";
      showControlsTemporarily(true);
    };

    // Smart TV Remote (LG webOS, General Smart TV) & keyboard navigation
    document.addEventListener("keydown", (e) => {
      const code = e.keyCode || e.which || 0;
      const key = e.key || "";
      const inInput = e.target && /input|textarea/i.test(e.target.tagName);
      const playerView = document.getElementById("playerView");
      const isPlayerOpen = playerView && !playerView.classList.contains("hidden");
      const isBackKey =
        key === "Escape" ||
        key === "GoBack" ||
        key === "BrowserBack" ||
        code === 461 || // LG webOS Magic Remote Back
        code === 10009 || // Tizen / Smart TV Return
        (!inInput && key === "Backspace");

      if (!isPlayerOpen) {
        if (isBackKey) {
          const drawerEl = document.getElementById("sideDrawer");
          const modalEl = document.getElementById("installModal");
          const tgEl = document.getElementById("tgJoinModal");
          if (drawerEl && !drawerEl.classList.contains("hidden")) {
            e.preventDefault();
            drawerEl.classList.add("hidden");
            document.getElementById("drawerBackdrop")?.classList.add("hidden");
          } else if (modalEl && !modalEl.classList.contains("hidden")) {
            e.preventDefault();
            modalEl.classList.add("hidden");
          } else if (tgEl && !tgEl.classList.contains("hidden")) {
            e.preventDefault();
            tgEl.classList.add("hidden");
          } else if (state.tab !== "HOME") {
            e.preventDefault();
            switchTab("HOME");
          }
          return;
        }
        if (!inInput && (key === "Enter" || code === 13) && document.activeElement) {
          const focused = document.activeElement;
          if (
            focused.classList &&
            (focused.classList.contains("channel-row") ||
              focused.classList.contains("vod-card") ||
              focused.classList.contains("circle-card"))
          ) {
            e.preventDefault();
            focused.click();
          }
        }
        return;
      }

      if (inInput) return;
      if (key === " " || code === 179 || code === 415 || code === 19) {
        e.preventDefault();
        if (code === 415) video.play().catch(() => {});
        else if (code === 19) video.pause();
        else if (video.paused) video.play().catch(() => {});
        else video.pause();
      } else if (key === "ArrowDown" || key === "PageDown" || code === 428) {
        e.preventDefault();
        playNextChannel();
      } else if (key === "ArrowUp" || key === "PageUp" || code === 427) {
        e.preventDefault();
        playPrevChannel();
      } else if (key.toLowerCase() === "m") {
        state.isMuted = !state.isMuted;
        video.muted = state.isMuted;
        const mBtn = document.getElementById("playerMuteBtn");
        if (mBtn) mBtn.textContent = state.isMuted ? "🔇" : "🔊";
      } else if (isBackKey) {
        e.preventDefault();
        closePlayer(true);
      }
    });

    document.querySelectorAll(".dock-btn").forEach((btn) => {
      btn.onclick = () => switchTab(btn.getAttribute("data-tab"));
    });

    document.getElementById("brandBtn").onclick = () => switchTab("HOME");

    const settingsBtn = document.getElementById("settingsBtn");
    if (settingsBtn) {
      settingsBtn.onclick = () => {
        switchTab(state.tab === "SETTINGS" ? "HOME" : "SETTINGS");
      };
    }

    if (window.matchMedia) {
      try {
        window
          .matchMedia("(prefers-color-scheme: light)")
          .addEventListener("change", () => applyThemeMode());
      } catch {}
    }

    // Search
    const searchWrap = document.getElementById("searchBarWrap");
    const searchInput = document.getElementById("searchInput");
    const clearBtn = document.getElementById("clearSearchBtn");
    let mainSearchTimer = null;
    document.getElementById("searchToggleBtn").onclick = () => {
      searchWrap.classList.toggle("hidden");
      if (!searchWrap.classList.contains("hidden")) searchInput.focus();
    };
    searchInput.addEventListener("input", () => {
      state.search = searchInput.value;
      clearBtn.classList.toggle("hidden", !state.search);
      clearTimeout(mainSearchTimer);
      mainSearchTimer = setTimeout(() => renderMain(), state.search ? 140 : 0);
    });
    clearBtn.onclick = () => {
      state.search = "";
      searchInput.value = "";
      clearBtn.classList.add("hidden");
      clearTimeout(mainSearchTimer);
      renderMain();
    };

    // Drawer
    const drawer = document.getElementById("sideDrawer");
    const backdrop = document.getElementById("drawerBackdrop");
    const openDrawer = () => {
      drawer.classList.remove("hidden");
      backdrop.classList.remove("hidden");
    };
    const closeDrawer = () => {
      drawer.classList.add("hidden");
      backdrop.classList.add("hidden");
    };
    document.getElementById("menuBtn").onclick = openDrawer;
    document.getElementById("closeDrawerBtn").onclick = closeDrawer;
    backdrop.onclick = closeDrawer;

    document.querySelectorAll("[data-drawer-tab]").forEach((btn) => {
      btn.onclick = () => {
        closeDrawer();
        switchTab(btn.getAttribute("data-drawer-tab"));
      };
    });

    document.querySelectorAll(".lang-pill").forEach((btn) => {
      btn.onclick = () => {
        state.lang = btn.getAttribute("data-lang");
        saveJson(STORAGE_LANG, state.lang);
        applyLanguage();
        renderMain();
      };
    });

    // Install modal & Universal All-Phones PWA install prompt (Android Chrome, iOS Safari, etc.)
    const modal = document.getElementById("installModal");
    const showModal = () => {
      updateInstallUi();
      modal.classList.remove("hidden");
    };
    const hideModal = () => modal.classList.add("hidden");
    document.getElementById("installHelpBtn").onclick = showModal;
    document.getElementById("drawerInstallBtn").onclick = () => {
      closeDrawer();
      if (state.deferredInstallPrompt) {
        triggerInstallAction();
      } else {
        showModal();
      }
    };
    document.getElementById("closeInstallModal").onclick = hideModal;
    document.getElementById("doneInstallModal").onclick = hideModal;
    modal.onclick = (e) => {
      if (e.target === modal) hideModal();
    };

    const banner = document.getElementById("iosInstallBanner");
    const triggerInstallAction = async () => {
      if (!state.deferredInstallPrompt) {
        showModal();
        return;
      }
      try {
        state.deferredInstallPrompt.prompt();
        const choice = await state.deferredInstallPrompt.userChoice;
        if (choice && choice.outcome === "accepted") {
          state.deferredInstallPrompt = null;
          if (banner) banner.classList.add("hidden");
          hideModal();
          showAppToast("z9fohtv ✓");
        }
      } catch {}
      updateInstallUi();
    };

    const bannerActionBtn = document.getElementById("bannerInstallActionBtn");
    if (bannerActionBtn) bannerActionBtn.onclick = triggerInstallAction;
    const modalActionBtn = document.getElementById("modalInstallActionBtn");
    if (modalActionBtn) modalActionBtn.onclick = triggerInstallAction;

    window.addEventListener("beforeinstallprompt", (e) => {
      e.preventDefault();
      state.deferredInstallPrompt = e;
      updateInstallUi();
      if (banner && !loadJson(STORAGE_BANNER_DISMISSED, false)) {
        banner.classList.remove("hidden");
      }
    });
    window.addEventListener("appinstalled", () => {
      state.deferredInstallPrompt = null;
      if (banner) banner.classList.add("hidden");
      hideModal();
      updateInstallUi();
    });

    // Sync button
    document.getElementById("syncStatusBtn").onclick = () => syncFromCloud(true);
    document.getElementById("refreshCloudBtn").onclick = () => {
      closeDrawer();
      syncFromCloud(true);
    };

    // Universal Phone Install Banner
    let isStandalone = false;
    try {
      isStandalone =
        Boolean(window.matchMedia && window.matchMedia("(display-mode: standalone)").matches) ||
        window.navigator.standalone === true;
    } catch {}
    if (banner && !isStandalone && !loadJson(STORAGE_BANNER_DISMISSED, false)) {
      banner.classList.remove("hidden");
    }
    const dismissBtn = document.getElementById("dismissInstallBanner");
    if (dismissBtn) {
      dismissBtn.onclick = () => {
        if (banner) banner.classList.add("hidden");
        saveJson(STORAGE_BANNER_DISMISSED, true);
      };
    }

    // Telegram community startup popup
    const tgModal = document.getElementById("tgJoinModal");
    if (tgModal) {
      const tgCheck = document.getElementById("tgDontShowCheck");
      const closeTgModal = () => {
        tgModal.classList.add("hidden");
        if (tgCheck && tgCheck.checked) saveJson(STORAGE_TG_HIDDEN, true);
      };
      const joinBtn = document.getElementById("tgJoinBtn");
      const laterBtn = document.getElementById("tgLaterBtn");
      if (joinBtn) {
        joinBtn.onclick = () => {
          closeTgModal();
          window.open(state.telegramUrl || DEFAULT_TELEGRAM_URL, "_blank", "noopener,noreferrer");
        };
      }
      if (laterBtn) laterBtn.onclick = closeTgModal;
      tgModal.onclick = (e) => {
        if (e.target === tgModal) closeTgModal();
      };
      if (!state.tgPromptShown && !loadJson(STORAGE_TG_HIDDEN, false)) {
        state.tgPromptShown = true;
        setTimeout(() => {
          if (modal.classList.contains("hidden")) {
            tgModal.classList.remove("hidden");
          }
        }, 350);
      }
    }
  }

  // Register Service Worker for offline shell caching (only on HTTP/HTTPS origins)
  if ("serviceWorker" in navigator && /^https?:$/i.test(window.location.protocol)) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  try {
    applyThemeMode();
  } catch {}
  try {
    applySubtitleStyleCss();
  } catch {}
  try {
    applyLanguage();
  } catch {}
  try {
    initEvents();
  } catch {}
  try {
    renderMain();
  } catch {}
  try {
    syncFromCloud(true);
  } catch {}

  // Auto-sync live Admin Panel updates without disrupting active Smart TV playback
  setInterval(() => {
    const pv = document.getElementById("playerView");
    const isPlayingVideo = pv && !pv.classList.contains("hidden");
    if (!document.hidden && (!IS_SMART_TV || !isPlayingVideo)) syncFromCloud(false);
  }, IS_SMART_TV ? 60000 : 30000);
  document.addEventListener("visibilitychange", () => {
    if (!document.hidden) syncFromCloud(false);
  });
  window.addEventListener("focus", () => syncFromCloud(false));
})();
