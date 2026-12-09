package com.p3rmod.core;

import java.util.*;

/**
 * Complete Persona Roster (32 Personas):
 * - 19 Droppable Shadow Personas (Tier 1-13)
 * - 3 Strega Personas (Hypnos, Moros, Medea - rare drop from Takaya, Jin, Chidori)
 * - 9 S.E.E.S. Personas (Io, Hermes, Polydeuces, Penthesilea, Lucia, Palladion, Cerberus, Nemesis, Castor - rare drop from S.E.E.S.)
 * - 1 Ultimate Secret Persona: Orpheus Telos (オルフェウス改 - All Stats 99, 100% guaranteed drop ONLY from Nyx Avatar)
 */
public enum PersonaSpecies {
    // Tier 1-3 (Lower)
    ORPHEUS("orpheus", "オルフェウス", "愚者", 1, true, 1, 5, 5, 4, 5, 4,
            ElementType.ELEC, ElementType.FIRE, 0x2266FF, 0xFF3344, 0xFFD700,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.AGI, 2, PersonaSkill.BASH, 5, PersonaSkill.DIA, 10, PersonaSkill.AGILAO)),
    PIXIE("pixie", "ピクシー", "恋愛", 1, true, 2, 3, 6, 4, 6, 5,
            ElementType.ICE, ElementType.ELEC, 0xFF88CC, 0x88FFAA, 0xFFFF99,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.ZIO, 3, PersonaSkill.DIA, 6, PersonaSkill.GARU, 12, PersonaSkill.ZIONGA)),
    JACK_FROST("jack_frost", "ジャックフロスト", "魔術師", 2, true, 8, 7, 11, 8, 9, 8,
            ElementType.FIRE, ElementType.ICE, 0x33AAFF, 0xFFFFFF, 0xFFEE33,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.BUFU, 8, PersonaSkill.BUFULA, 16, PersonaSkill.BUFUDYNE, 24, PersonaSkill.MABUFUDYNE)),
    LILIM("lilim", "リリム", "悪魔", 3, true, 14, 10, 16, 11, 15, 13,
            ElementType.LIGHT, ElementType.DARK, 0x9933FF, 0xFF4488, 0x222233,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.EIHA, 14, PersonaSkill.MUDO, 18, PersonaSkill.AGILAO, 25, PersonaSkill.EIGAON)),

    // Tier 4-6 (Middle)
    ORTHRUS("orthrus", "オルトロス", "刑死者", 4, true, 22, 22, 16, 18, 20, 15,
            ElementType.ICE, ElementType.FIRE, 0xCC3311, 0xFF8800, 0x331111,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.AGILAO, 22, PersonaSkill.BASH, 28, PersonaSkill.AGIDYNE, 36, PersonaSkill.VORPAL_BLADE)),
    TAKE_MINAKATA("take_minakata", "タケミナカタ", "刑死者", 5, true, 29, 27, 22, 24, 21, 18,
            ElementType.WIND, ElementType.ELEC, 0x228866, 0xFFCC22, 0x882222,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.ZIONGA, 29, PersonaSkill.ZIODYNE, 35, PersonaSkill.VORPAL_BLADE, 44, PersonaSkill.GODS_HAND)),
    TITANIA("titania", "ティターニア", "女帝", 6, true, 36, 18, 36, 26, 30, 28,
            ElementType.DARK, ElementType.WIND, 0x55EE99, 0xFFEE88, 0xFFFFFF,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.GARUDYNE, 36, PersonaSkill.HAMAON, 42, PersonaSkill.KOUGAON, 48, PersonaSkill.MAGARUDYNE)),

    // Tier 7-9 (Upper)
    CU_CHULAINN("cu_chulainn", "クー・フーリン", "塔", 7, true, 44, 38, 32, 34, 38, 28,
            ElementType.ELEC, ElementType.WIND, 0x22AA55, 0xDDDDDD, 0xCC2222,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.GARUDYNE, 44, PersonaSkill.VORPAL_BLADE, 50, PersonaSkill.ZIODYNE, 56, PersonaSkill.MAGARUDYNE)),
    SIEGFRIED("siegfried", "ジークフリード", "剛毅", 8, true, 52, 48, 26, 44, 38, 30,
            ElementType.DARK, ElementType.SLASH, 0x335599, 0xE5E5E5, 0xFFCC33,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.VORPAL_BLADE, 52, PersonaSkill.AGIDYNE, 58, PersonaSkill.GODS_HAND, 64, PersonaSkill.DIARAHAN)),
    LOKI("loki", "ロキ", "愚者", 9, true, 58, 38, 52, 40, 48, 42,
            ElementType.LIGHT, ElementType.ICE, 0x442266, 0x33CCFF, 0xFF3366,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.BUFUDYNE, 58, PersonaSkill.EIGAON, 64, PersonaSkill.MABUFUDYNE, 70, PersonaSkill.MEGIDOLAON)),

    // Tier 10-12 (Top)
    ODIN("odin", "オーディン", "皇帝", 10, true, 64, 44, 58, 46, 50, 44,
            ElementType.WIND, ElementType.ELEC, 0x223377, 0xFFD700, 0x88EEFF,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.ZIODYNE, 64, PersonaSkill.MAZIODYNE, 70, PersonaSkill.VORPAL_BLADE, 76, PersonaSkill.MEGIDOLAON)),
    SURT("surt", "スルト", "魔術師", 10, true, 66, 56, 54, 52, 42, 38,
            ElementType.ICE, ElementType.FIRE, 0xAA1100, 0xFF6600, 0x221111,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.AGIDYNE, 66, PersonaSkill.MARAGIDYNE, 72, PersonaSkill.GODS_HAND, 78, PersonaSkill.MEGIDOLAON)),
    THOR("thor", "トール", "戦車", 11, true, 72, 62, 52, 58, 48, 44,
            ElementType.WIND, ElementType.ELEC, 0x883322, 0xFFEE44, 0xCCCCCC,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.ZIODYNE, 72, PersonaSkill.MAZIODYNE, 76, PersonaSkill.GODS_HAND, 82, PersonaSkill.MEGIDOLAON)),
    ALICE("alice", "アリス", "死神", 11, true, 74, 42, 68, 48, 62, 60,
            ElementType.LIGHT, ElementType.DARK, 0x3366CC, 0xFFFFFF, 0xFF4477,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MUDOON, 74, PersonaSkill.MAMUDOON, 78, PersonaSkill.MABUFUDYNE, 84, PersonaSkill.MEGIDOLAON)),
    BEELZEBUB("beelzebub", "ベルゼブブ", "悪魔", 12, true, 81, 60, 74, 64, 62, 58,
            ElementType.LIGHT, ElementType.DARK, 0x222222, 0x66AA22, 0xAA33FF,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.EIGAON, 81, PersonaSkill.MAMUDOON, 85, PersonaSkill.MARAGIDYNE, 89, PersonaSkill.MEGIDOLAON)),

    // Tier 13 (Ultimate / Deep Abyss)
    THANATOS("thanatos", "タナトス", "死神", 13, true, 86, 76, 72, 68, 70, 64,
            ElementType.LIGHT, ElementType.DARK, 0x1A1A2E, 0x3399FF, 0xE6E6FA,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MAMUDOON, 86, PersonaSkill.VORPAL_BLADE, 90, PersonaSkill.MEGIDOLAON, 94, PersonaSkill.GODS_HAND)),
    LUCIFER("lucifer", "ルシファー", "審判", 13, true, 90, 78, 82, 74, 76, 72,
            ElementType.LIGHT, ElementType.ALMIGHTY, 0x1E2749, 0xFFD700, 0xFF3355,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MEGIDOLAON, 90, PersonaSkill.MARAGIDYNE, 93, PersonaSkill.MABUFUDYNE, 96, PersonaSkill.GODS_HAND)),
    SATAN("satan", "サタン", "審判", 13, true, 92, 74, 86, 78, 72, 74,
            ElementType.WIND, ElementType.DARK, 0x4A0E0E, 0xAA22FF, 0xFFCC00,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MEGIDOLAON, 92, PersonaSkill.MAMUDOON, 95, PersonaSkill.KOUGAON, 98, PersonaSkill.MAZIODYNE)),
    MESSIAH("messiah", "メサイア", "審判", 13, true, 95, 80, 88, 82, 80, 80,
            ElementType.DARK, ElementType.LIGHT, 0xF5F7FA, 0xFFD700, 0x33CCFF,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MAHAMAON, 95, PersonaSkill.DIARAHAN, 97, PersonaSkill.MEGIDOLAON, 99, PersonaSkill.GODS_HAND)),

    // Ultimate Secret Persona: Orpheus Telos (All Stats 99 - Guaranteed Drop ONLY from Nyx Avatar)
    ORPHEUS_TELOS("orpheus_telos", "オルフェウス改", "愚者", 13, false, 99, 99, 99, 99, 99, 99,
            ElementType.ALMIGHTY, ElementType.ALMIGHTY, 0xF8F9FA, 0xFFD700, 0x2266FF,
            PersonaSkill.ARMAGEDDON,
            Map.of(
                    1, PersonaSkill.MEGIDOLAON,
                    2, PersonaSkill.MARAGIDYNE,
                    3, PersonaSkill.MABUFUDYNE,
                    4, PersonaSkill.MAZIODYNE,
                    5, PersonaSkill.MAGARUDYNE,
                    6, PersonaSkill.GODS_HAND,
                    7, PersonaSkill.VORPAL_BLADE,
                    8, PersonaSkill.DIARAHAN
            )),

    // Strega Exclusive Personas (Low-chance drop when defeating Takaya, Jin, or Chidori)
    HYPNOS("hypnos", "ヒュプノス", "隠者", 10, false, 65, 45, 62, 48, 52, 50,
            ElementType.LIGHT, ElementType.DARK, 0x2B193D, 0xAA44FF, 0xCCCCCC,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.EIGAON, 65, PersonaSkill.MAMUDOON, 72, PersonaSkill.MEGIDOLAON)),
    MOROS("moros", "モロス", "運命", 10, false, 65, 50, 58, 50, 54, 48,
            ElementType.ICE, ElementType.FIRE, 0x3D1919, 0xFF4422, 0xFFAA33,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.MARAGIDYNE, 65, PersonaSkill.EIGAON, 72, PersonaSkill.MEGIDOLAON)),
    MEDEA("medea", "メーデア", "刑死者", 10, false, 62, 40, 64, 52, 50, 54,
            ElementType.ICE, ElementType.FIRE, 0x881122, 0xFF6688, 0xFFD700,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.DIARAHAN, 62, PersonaSkill.AGIDYNE, 68, PersonaSkill.MARAGIDYNE)),

    // S.E.E.S. Member Personas (Low-chance drop when defeating S.E.E.S. members)
    IO("io", "イオ", "恋愛", 7, false, 45, 28, 44, 32, 42, 38,
            ElementType.ELEC, ElementType.WIND, 0xFF88AA, 0xFFFFFF, 0x55EE99,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.GARUDYNE, 45, PersonaSkill.DIARAHAN, 52, PersonaSkill.MAGARUDYNE)),
    HERMES("hermes", "ヘルメス", "魔術師", 7, false, 45, 44, 30, 38, 40, 32,
            ElementType.WIND, ElementType.FIRE, 0xCC2222, 0xFFD700, 0xFFFFFF,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.AGIDYNE, 45, PersonaSkill.VORPAL_BLADE, 52, PersonaSkill.MARAGIDYNE)),
    POLYDEUCES("polydeuces", "ポリデュークス", "皇帝", 8, false, 50, 48, 38, 42, 44, 34,
            ElementType.ICE, ElementType.ELEC, 0xC0C8D8, 0x224488, 0xFFEE33,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.ZIODYNE, 50, PersonaSkill.GODS_HAND, 56, PersonaSkill.MAZIODYNE)),
    PENTHESILEA("penthesilea", "ペンテシレア", "女帝", 8, false, 50, 34, 50, 38, 42, 40,
            ElementType.FIRE, ElementType.ICE, 0x991122, 0x44DDFF, 0xFFFFFF,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.BUFUDYNE, 50, PersonaSkill.DIARAHAN, 56, PersonaSkill.MABUFUDYNE)),
    LUCIA("lucia", "ルキア", "女教皇", 7, false, 46, 20, 48, 44, 38, 48,
            ElementType.DARK, ElementType.LIGHT, 0x22AA88, 0xFFEE99, 0x44FFCC,
            PersonaSkill.CADENZA,
            Map.of(1, PersonaSkill.DIARAHAN, 46, PersonaSkill.KOUGAON, 52, PersonaSkill.MAHAMAON)),
    PALLADION("palladion", "パラディオン", "戦車", 9, false, 56, 54, 36, 50, 46, 40,
            ElementType.ELEC, ElementType.PIERCE, 0xF0F4F8, 0x2266CC, 0xFFD700,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.VORPAL_BLADE, 56, PersonaSkill.GODS_HAND, 62, PersonaSkill.DIARAHAN)),
    CERBERUS("cerberus", "ケルベロス", "剛毅", 8, false, 48, 46, 42, 38, 52, 40,
            ElementType.ICE, ElementType.FIRE, 0xAA2211, 0x222228, 0xFF6600,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.AGIDYNE, 48, PersonaSkill.MAMUDOON, 54, PersonaSkill.MARAGIDYNE)),
    NEMESIS("nemesis", "ネメシス", "正義", 8, false, 48, 40, 44, 38, 44, 42,
            ElementType.DARK, ElementType.LIGHT, 0xDDDDDD, 0xFFCC33, 0xAA2222,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.KOUGAON, 48, PersonaSkill.ZIODYNE, 54, PersonaSkill.MAHAMAON)),
    CASTOR("castor", "カストール", "法王", 9, false, 58, 60, 32, 48, 44, 36,
            ElementType.LIGHT, ElementType.STRIKE, 0x222233, 0xAA2233, 0xCCCCCC,
            PersonaSkill.ARMAGEDDON,
            Map.of(1, PersonaSkill.GODS_HAND, 58, PersonaSkill.VORPAL_BLADE, 64, PersonaSkill.EIGAON));

    private final String id;
    private final String japaneseName;
    private final String arcana;
    private final int tier;
    private final boolean droppable;
    private final int baseLevel;
    private final int baseStr;
    private final int baseMag;
    private final int baseEnd;
    private final int baseAgi;
    private final int baseLuk;
    private final ElementType weakness;
    private final ElementType resistance;
    private final int primaryColor;
    private final int secondaryColor;
    private final int accentColor;
    private final PersonaSkill theurgySkill;
    private final Map<Integer, PersonaSkill> skillLearnMap;

    PersonaSpecies(String id, String japaneseName, String arcana, int tier, boolean droppable,
                   int baseLevel, int baseStr, int baseMag, int baseEnd, int baseAgi, int baseLuk,
                   ElementType weakness, ElementType resistance,
                   int primaryColor, int secondaryColor, int accentColor,
                   PersonaSkill theurgySkill, Map<Integer, PersonaSkill> skillLearnMap) {
        this.id = id;
        this.japaneseName = japaneseName;
        this.arcana = arcana;
        this.tier = tier;
        this.droppable = droppable;
        this.baseLevel = baseLevel;
        this.baseStr = baseStr;
        this.baseMag = baseMag;
        this.baseEnd = baseEnd;
        this.baseAgi = baseAgi;
        this.baseLuk = baseLuk;
        this.weakness = weakness;
        this.resistance = resistance;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.accentColor = accentColor;
        this.theurgySkill = theurgySkill;
        this.skillLearnMap = skillLearnMap;
    }

    public String getId() { return id; }
    public String getJapaneseName() { return japaneseName; }
    public String getArcana() { return arcana; }
    public int getTier() { return tier; }
    public boolean isDroppable() { return droppable; }
    public int getBaseLevel() { return baseLevel; }
    public int getBaseStr() { return baseStr; }
    public int getBaseMag() { return baseMag; }
    public int getBaseEnd() { return baseEnd; }
    public int getBaseAgi() { return baseAgi; }
    public int getBaseLuk() { return baseLuk; }
    public ElementType getWeakness() { return weakness; }
    public ElementType getResistance() { return resistance; }
    public int getPrimaryColor() { return primaryColor; }
    public int getSecondaryColor() { return secondaryColor; }
    public int getAccentColor() { return accentColor; }
    public PersonaSkill getTheurgySkill() { return theurgySkill; }
    public Map<Integer, PersonaSkill> getSkillLearnMap() { return skillLearnMap; }

    public static PersonaSpecies byId(String id) {
        if (id == null || id.isEmpty()) return ORPHEUS;
        for (PersonaSpecies p : values()) {
            if (p.id.equalsIgnoreCase(id)) return p;
        }
        return ORPHEUS;
    }

    public static List<PersonaSpecies> getDroppableByTierRange(int minTier, int maxTier) {
        List<PersonaSpecies> result = new ArrayList<>();
        for (PersonaSpecies p : values()) {
            if (p.droppable && p.tier >= minTier && p.tier <= maxTier) {
                result.add(p);
            }
        }
        if (result.isEmpty()) {
            for (PersonaSpecies p : values()) {
                if (p.droppable) result.add(p);
            }
        }
        return result;
    }
}
