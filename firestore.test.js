const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_zafer_1";
const ADMIN_EMAIL = "zaferedis10.com@gmail.com";
const USER_A_UID = "user_alpha_1";
const USER_B_UID = "user_beta_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validChannelCreatePayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    name: "Z9foh Sport",
    nameKu: "زافو وەرزشی",
    category: "SPORTS",
    streamUrl: "https://example.com/live/sport.m3u8",
    qualityBadge: "FHD",
    tagline: "Live Kurdish Sports",
    accentColorHex: 0xFFFF2E4C,
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validVodCreatePayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    title: "Kurdistan Horizon",
    titleKu: "ئاسۆیا کوردستانێ",
    mediaType: "MOVIE",
    genre: "Drama",
    streamUrl: "https://example.com/movies/horizon.m3u8",
    year: "2025",
    durationOrSeasons: "1h 55m",
    description: "A compelling Kurdish feature film.",
    qualityBadge: "FHD",
    accentColorHex: 0xFFE11D48,
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validSlideCreatePayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    titleKu: "یارییا لوتکە",
    subtitleKu: "ڕاستەوخۆ ل بی ئێن سپۆرت",
    imageUrl: "https://example.com/slide.jpg",
    categoryTag: "وەرزشی • Sports",
    targetChannelId: "bein_sports_1",
    sortOrder: 1,
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validEpgCreatePayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    channelId: "rudaw_tv",
    titleKu: "هەواڵێن سەرەکی",
    titleEn: "Prime News",
    startTime: "20:00",
    endTime: "21:00",
    category: "هەواڵ • News",
    liveNow: true,
    descriptionKu: "ڕووماڵا هەواڵێن ڕۆژێ",
    descriptionEn: "Daily news coverage",
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAppConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    announcementText: "ب خێر هاتی بۆ زافو تیڤی!",
    showFeaturedSlides: true,
    showSpotlight: true,
    showCategoryBento: true,
    showMoviesSection: true,
    showKurdishSection: true,
    showInternationalSection: true,
    showSportsSection: true,
    showLocalSection: true,
    kurdishSectionTitle: "",
    internationalSectionTitle: "",
    sportsSectionTitle: "",
    localSectionTitle: "",
    moviesSectionTitle: "",
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
  };
}

function validAppUpdateConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    enabled: true,
    latestVersionCode: 3,
    latestVersionName: "3.0",
    downloadUrl: "https://example.com/z9fohtv-v3.apk",
    titleKu: "وەشانەکا نوو یا زافو تیڤی بەردەستە",
    releaseNotesKu: "دیزاینا نوو و کەناڵێن وەرزشی هاتنە زێدەکرن.",
    forceUpdate: false,
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
  };
}

function validAppNotificationConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    enabled: true,
    notificationId: "notif_1766200000",
    titleKu: "ئاگاداریا زافو تیڤی",
    messageKu: "کەناڵێن نوو یێن وەرزشی و فلم هاتنە زێدەکرن بۆ بەرنامەی.",
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
  };
}

function validSocialAccountsConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    sectionTitleKu: "هەژمارێن سۆشیال میدیا",
    instagram: "@z9foh27",
    telegram: "https://t.me/z9fohtv",
    tiktok: "@z9fohtv",
    youtube: "",
    facebook: "",
    snapchat: "",
    xTwitter: "",
    whatsappOrWebsite: "https://z9fohtv.com",
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
  };
}

function validAppIconsConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    appLogoUrl: "",
    topMenu: "",
    topSearch: "",
    topSettings: "",
    topDownload: "",
    navHome: "icon:home",
    navLiveTv: "icon:live_tv",
    navMovies: "icon:movie",
    navEvents: "icon:trophy",
    navLibrary: "",
    navFavorites: "",
    navAbout: "",
    navAdmin: "",
    catAll: "",
    catFavorites: "",
    catKurdish: "",
    catLocal: "",
    catSports: "https://example.com/sports-icon.png",
    catBeinSports: "",
    catAlwanSport: "",
    catSoloSport: "https://example.com/solo-sport.png",
    catKurdSport: "",
    catKurdMovies: "",
    catBeinEnt: "",
    catMbc: "",
    catMovie: "",
    catQuran: "",
    catKids: "",
    catTurkish: "",
    cat4kUhd: "",
    catOsn: "",
    catInternational: "",
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
  };
}

function validMatchCreatePayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    homeTeam: "Duhok SC",
    awayTeam: "Zaxo SC",
    leagueName: "خولا ئەستێرێن عێراقێ",
    matchTimeText: "20:00",
    dateKey: "2026-12-17",
    matchStatus: "UPCOMING",
    targetChannelId: "duhok_sport",
    channelLabel: "Duhok Sport",
    status: "published",
    accentColorHex: 0xFF10B981,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user can read published channels but cannot read hidden channels or write", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("channels").doc("pub_1").set(validChannelCreatePayload({ status: "published" }));
    await db.collection("channels").doc("hid_1").set(validChannelCreatePayload({ status: "hidden" }));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("channels").where("status", "==", "published").get());
  await assertSucceeds(unauthDb.collection("channels").doc("pub_1").get());
  await assertFails(unauthDb.collection("channels").doc("hid_1").get());
  await assertFails(unauthDb.collection("channels").doc("pub_1").set(validChannelCreatePayload()));
  await assertFails(unauthDb.collection("users").doc(USER_A_UID).collection("favorites").get());
});

test("Regular signed-in user: filtered published query & published get succeed; hidden/unfiltered/writes fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("channels").doc("pub_1").set(validChannelCreatePayload({ status: "published" }));
    await db.collection("channels").doc("hid_1").set(validChannelCreatePayload({ status: "hidden" }));
  });

  const userDb = testEnv
    .authenticatedContext(USER_A_UID, {
      email: "viewer@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(userDb.collection("channels").where("status", "==", "published").get());
  await assertSucceeds(userDb.collection("channels").doc("pub_1").get());

  await assertFails(userDb.collection("channels").doc("hid_1").get());
  await assertFails(userDb.collection("channels").get());
  await assertFails(
    userDb.collection("channels").doc("user_ch").set(validChannelCreatePayload({ createdBy: USER_A_UID }))
  );
  await assertFails(
    userDb.collection("channels").doc("pub_1").update({ name: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(userDb.collection("channels").doc("pub_1").delete());
});

test("Verified admin: create, partial update, unfiltered list (published + hidden), and delete succeed", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(adminDb.collection("channels").doc("ch_1").set(validChannelCreatePayload({ category: "INTERNATIONAL" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_bein").set(validChannelCreatePayload({ category: "BEIN_ENTERTAINMENT" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_mbc").set(validChannelCreatePayload({ category: "MBC" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_movie").set(validChannelCreatePayload({ category: "MOVIE" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_quran").set(validChannelCreatePayload({ category: "QURAN" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_kids").set(validChannelCreatePayload({ category: "KIDS" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_turkish").set(validChannelCreatePayload({ category: "TURKISH" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_4k_uhd").set(validChannelCreatePayload({ category: "UHD_4K" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_osn").set(validChannelCreatePayload({ category: "OSN" })));
  await assertSucceeds(adminDb.collection("channels").doc("ch_solo_sport").set(validChannelCreatePayload({ category: "SOLO_SPORT" })));
  await assertFails(adminDb.collection("channels").doc("ch_bad_cat").set(validChannelCreatePayload({ category: "INVALID_PACKAGE" })));
  await assertSucceeds(
    adminDb
      .collection("channels")
      .doc("ch_2")
      .set(
        validChannelCreatePayload({
          status: "hidden",
          logoUrl: "https://example.com/logo.png",
        })
      )
  );

  const snap = await assertSucceeds(adminDb.collection("channels").get());
  if (snap.size !== 11) {
    throw new Error(`Expected 11 channels for admin list, got ${snap.size}`);
  }

  await assertSucceeds(
    adminDb.collection("channels").doc("ch_1").update({
      name: "Z9foh Sport HD",
      status: "hidden",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(adminDb.collection("channels").doc("ch_2").delete());
});

test("Movies & Series (/vod): public can list/get published only; only verified admin can create/update/delete", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("vod").doc("mov_1").set(validVodCreatePayload({ status: "published" }));
    await db.collection("vod").doc("ser_1").set(validVodCreatePayload({ mediaType: "SERIES", status: "hidden" }));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("vod").where("status", "==", "published").get());
  await assertSucceeds(unauthDb.collection("vod").doc("mov_1").get());
  await assertFails(unauthDb.collection("vod").doc("ser_1").get());
  await assertFails(unauthDb.collection("vod").get());
  await assertFails(unauthDb.collection("vod").doc("mov_2").set(validVodCreatePayload()));

  const userDb = testEnv
    .authenticatedContext(USER_A_UID, { email: "viewer@gmail.com", email_verified: true })
    .firestore();
  await assertSucceeds(userDb.collection("vod").where("status", "==", "published").get());
  await assertFails(userDb.collection("vod").doc("ser_1").get());
  await assertFails(userDb.collection("vod").doc("mov_2").set(validVodCreatePayload({ createdBy: USER_A_UID })));

  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(
    adminDb.collection("vod").doc("ser_2").set(
      validVodCreatePayload({
        mediaType: "SERIES",
        posterUrl: "https://example.com/poster.jpg",
        durationOrSeasons: "Season 1 • 12 Episodes",
      })
    )
  );
  const adminSnap = await assertSucceeds(adminDb.collection("vod").get());
  if (adminSnap.size !== 3) {
    throw new Error(`Expected 3 vod items for admin list, got ${adminSnap.size}`);
  }
  await assertSucceeds(
    adminDb.collection("vod").doc("ser_2").update({
      title: "Kurdistan Series Updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    adminDb.collection("vod").doc("ser_2").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("vod").doc("ser_2").delete());
});

test("Slides, EPG programs, and App Home Config: public read/get; only verified admin can create/update/delete", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("slides").doc("slide_pub").set(validSlideCreatePayload({ status: "published" }));
    await db.collection("slides").doc("slide_hid").set(validSlideCreatePayload({ status: "hidden" }));
    await db.collection("epg_programs").doc("epg_pub").set(validEpgCreatePayload({ status: "published" }));
    await db.collection("epg_programs").doc("epg_hid").set(validEpgCreatePayload({ status: "hidden" }));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("slides").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("slides").doc("slide_hid").get());
  await assertFails(unauthDb.collection("slides").get());
  await assertSucceeds(unauthDb.collection("epg_programs").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("epg_programs").doc("epg_hid").get());
  await assertSucceeds(unauthDb.collection("app_config").doc("global").get());
  await assertFails(unauthDb.collection("app_config").get());
  await assertFails(unauthDb.collection("app_config").doc("global").set(validAppConfigPayload()));

  const userDb = testEnv
    .authenticatedContext(USER_A_UID, { email: "viewer@gmail.com", email_verified: true })
    .firestore();
  await assertFails(userDb.collection("slides").doc("s2").set(validSlideCreatePayload({ createdBy: USER_A_UID })));
  await assertFails(userDb.collection("epg_programs").doc("e2").set(validEpgCreatePayload({ createdBy: USER_A_UID })));
  await assertFails(userDb.collection("app_config").doc("global").set(validAppConfigPayload({ updatedBy: USER_A_UID })));

  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(adminDb.collection("slides").doc("slide_new").set(validSlideCreatePayload()));
  await assertSucceeds(adminDb.collection("slides").doc("slide_new").update({ titleKu: "ناڤێ نوو", updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(adminDb.collection("slides").doc("slide_new").delete());

  await assertSucceeds(adminDb.collection("epg_programs").doc("epg_new").set(validEpgCreatePayload()));
  await assertSucceeds(adminDb.collection("epg_programs").doc("epg_new").update({ liveNow: false, updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(adminDb.collection("epg_programs").doc("epg_new").delete());

  await assertSucceeds(adminDb.collection("app_config").doc("global").set(validAppConfigPayload()));
  await assertSucceeds(adminDb.collection("app_config").doc("global").set(validAppConfigPayload({ announcementText: "Updated!" })));

  await assertSucceeds(unauthDb.collection("app_config").doc("update").get());
  await assertFails(unauthDb.collection("app_config").doc("update").set(validAppUpdateConfigPayload()));
  await assertFails(userDb.collection("app_config").doc("update").set(validAppUpdateConfigPayload({ updatedBy: USER_A_UID })));
  await assertSucceeds(adminDb.collection("app_config").doc("update").set(validAppUpdateConfigPayload()));
  await assertFails(adminDb.collection("app_config").doc("update").set(validAppUpdateConfigPayload({ enabled: true, downloadUrl: "" })));
  await assertSucceeds(adminDb.collection("app_config").doc("update").set(validAppUpdateConfigPayload({ enabled: false, downloadUrl: "" })));

  await assertSucceeds(unauthDb.collection("app_config").doc("social").get());
  await assertFails(unauthDb.collection("app_config").doc("social").set(validSocialAccountsConfigPayload()));
  await assertFails(userDb.collection("app_config").doc("social").set(validSocialAccountsConfigPayload({ updatedBy: USER_A_UID })));
  await assertSucceeds(adminDb.collection("app_config").doc("social").set(validSocialAccountsConfigPayload()));
  await assertSucceeds(adminDb.collection("app_config").doc("social").update({ instagram: "https://instagram.com/z9foh27", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(adminDb.collection("app_config").doc("social").set(validSocialAccountsConfigPayload({ instagram: "javascript:alert(1)" })));
  await assertFails(adminDb.collection("app_config").doc("social").set(validSocialAccountsConfigPayload({ telegram: "ftp://bad.example" })));

  await assertSucceeds(unauthDb.collection("app_config").doc("icons").get());
  await assertFails(unauthDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload()));
  await assertFails(userDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload({ updatedBy: USER_A_UID })));
  await assertSucceeds(adminDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload()));
  await assertSucceeds(adminDb.collection("app_config").doc("icons").update({ appLogoUrl: "https://example.com/logo.png", navHome: "icon:star", catSoloSport: "icon:sports_soccer", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(adminDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload({ appLogoUrl: "javascript:alert(1)" })));
  await assertFails(adminDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload({ navHome: "invalid_scheme" })));
  await assertFails(adminDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload({ catSoloSport: "javascript:alert(1)" })));
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("app_config").doc("icons").set(validAppIconsConfigPayload({ legacyUnusedField: "old" }));
  });
  await assertFails(adminDb.collection("app_config").doc("icons").update({ catSoloSport: "https://example.com/solo.png", updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(adminDb.collection("app_config").doc("icons").set(validAppIconsConfigPayload({ catSoloSport: "https://example.com/solo.png" })));
  await assertSucceeds(adminDb.collection("app_config").doc("icons").delete());

  await assertSucceeds(unauthDb.collection("app_config").doc("notification").get());
  await assertFails(unauthDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload()));
  await assertFails(userDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload({ updatedBy: USER_A_UID })));
  await assertSucceeds(adminDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload()));
  await assertSucceeds(adminDb.collection("app_config").doc("notification").update({ messageKu: "پەیاما نوو هاتە نووکرن", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(adminDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload({ enabled: true, messageKu: "" })));
  await assertFails(adminDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload({ enabled: true, notificationId: "bad id!" })));
  await assertSucceeds(adminDb.collection("app_config").doc("notification").set(validAppNotificationConfigPayload({ enabled: false, notificationId: "", titleKu: "", messageKu: "" })));
  await assertSucceeds(adminDb.collection("app_config").doc("notification").delete());
});

test("Per-user favorites: owner create/list/get/delete succeed; update and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(USER_A_UID).firestore();
  const bobDb = testEnv.authenticatedContext(USER_B_UID).firestore();

  const favRef = aliceDb.collection("users").doc(USER_A_UID).collection("favorites").doc("rudaw_tv");

  await assertSucceeds(
    favRef.set({
      userId: USER_A_UID,
      channelId: "rudaw_tv",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(favRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(USER_A_UID).collection("favorites").get());
  await assertFails(favRef.update({ channelId: "waar_tv" }));

  await assertFails(bobDb.collection("users").doc(USER_A_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(USER_A_UID).collection("favorites").doc("rudaw_tv").delete());
  await assertSucceeds(favRef.delete());
});

test("Match schedule (/matches): public can read published only; only verified admin can create/update/delete", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("matches").doc("m_pub").set(validMatchCreatePayload({ status: "published" }));
    await db.collection("matches").doc("m_hid").set(validMatchCreatePayload({ status: "hidden" }));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("matches").where("status", "==", "published").get());
  await assertSucceeds(unauthDb.collection("matches").doc("m_pub").get());
  await assertFails(unauthDb.collection("matches").doc("m_hid").get());
  await assertFails(unauthDb.collection("matches").get());
  await assertFails(unauthDb.collection("matches").doc("m_new").set(validMatchCreatePayload()));

  const userDb = testEnv
    .authenticatedContext(USER_A_UID, { email: "viewer@gmail.com", email_verified: true })
    .firestore();
  await assertSucceeds(userDb.collection("matches").where("status", "==", "published").get());
  await assertFails(userDb.collection("matches").doc("m_hid").get());
  await assertFails(userDb.collection("matches").doc("m_new").set(validMatchCreatePayload({ createdBy: USER_A_UID })));

  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(
    adminDb.collection("matches").doc("m_live").set(
      validMatchCreatePayload({
        matchStatus: "LIVE",
        homeScore: 2,
        awayScore: 1,
        matchTimeText: "68'",
      })
    )
  );
  await assertFails(
    adminDb.collection("matches").doc("m_bad").set(validMatchCreatePayload({ dateKey: "17-12-2026" }))
  );
  await assertSucceeds(
    adminDb.collection("matches").doc("m_live").update({
      homeScore: 3,
      matchStatus: "FINISHED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("matches").doc("m_live").delete());
});

test("Packages (/packages): admin can get missing built-in package, create/update/hide/reset; non-admins read published only", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const userDb = testEnv
    .authenticatedContext(USER_A_UID, { email: "viewer@gmail.com", email_verified: true })
    .firestore();

  const builtInRef = adminDb.collection("packages").doc("builtin_pkg_kurdish");
  const now = new Date(Date.now() - 2000);
  const builtInPayload = {
    nameKu: "کوردی تایبەت",
    nameEn: "Kurdish Pro",
    accentColorHex: 0xFF10B981,
    sortOrder: 10,
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Admin can get() a built-in package doc before it exists, and non-admin cannot get missing doc
  await assertSucceeds(builtInRef.get());
  await assertFails(userDb.collection("packages").doc("builtin_pkg_kurdish").get());

  // Admin creates built-in override doc
  await assertSucceeds(builtInRef.set(builtInPayload));
  await assertSucceeds(userDb.collection("packages").doc("builtin_pkg_kurdish").get());
  await assertFails(
    userDb.collection("packages").doc("builtin_pkg_kurdish").update({
      nameKu: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin hides built-in package -> non-admin can no longer read it
  await assertSucceeds(
    builtInRef.update({
      status: "hidden",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(userDb.collection("packages").doc("builtin_pkg_kurdish").get());
  await assertSucceeds(builtInRef.get());

  // Admin can reset (delete) override doc
  await assertSucceeds(builtInRef.delete());
});

test("Channels (/channels): admin can get() non-existent built-in channel doc before upsert", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const userDb = testEnv
    .authenticatedContext(USER_A_UID, { email: "viewer@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(adminDb.collection("channels").doc("rudaw_tv").get());
  await assertFails(userDb.collection("channels").doc("rudaw_tv").get());
});

