package com.p3rmod.world;

public class TartarusTowerManager {
    public static final int MAX_FLOOR = 263;

    public enum Block {
        TEBERU(1, 44, "テベル", "苔石レンガ"),
        ARQA(45, 68, "アルカ", "赤いネザーレンガ"),
        YABBASHAH(69, 118, "ヤバザ", "深層岩タイル・アメジスト"),
        TZIAH(119, 144, "ツィア", "滑らかな砂岩・ダークプリズマリン"),
        HARABA(145, 198, "ハラバ", "クォーツレンガ・海晶レンガ"),
        ADAMAH(199, 263, "アダマ", "エンドストーンレンガ・黒曜石");

        public final int start;
        public final int end;
        public final String name;
        public final String design;

        Block(int start, int end, String name, String design) {
            this.start = start;
            this.end = end;
            this.name = name;
            this.design = design;
        }

        public static Block ofFloor(int floor) {
            floor = clamp(floor);
            for (Block block : values()) {
                if (floor >= block.start && floor <= block.end) return block;
            }
            return TEBERU;
        }
    }

    public static int clamp(int floor) {
        return Math.max(1, Math.min(MAX_FLOOR, floor));
    }

    public static boolean isBossFloor(int floor) {
        return floor % 10 == 0 || floor == 263;
    }

    public static boolean isNyxFloor(int floor) {
        return floor == 263;
    }

    public static boolean isClockFloor(int floor) {
        return floor > 0 && floor <= 260 && floor % 10 == 0;
    }

    public static int getVerticalBand(int floor) {
        return ((clamp(floor) - 1) / 44) + 1;
    }

    public static String getManifest(int floor) {
        Block block = Block.ofFloor(floor);
        return "{" +
                "\"floor\":" + clamp(floor) + "," +
                "\"block\":\"" + block.name + "\"," +
                "\"arena\":" + (isBossFloor(floor) ? "\"33x33\"" : "\"45x45\"") + "," +
                "\"clock\":" + isClockFloor(floor) +
                "}";
    }
}
