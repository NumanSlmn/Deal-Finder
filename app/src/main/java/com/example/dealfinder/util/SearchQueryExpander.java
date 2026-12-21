package com.example.dealfinder.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Kullanıcının yazdığı aramayı CheapShark'ın anlayacağı sorgulara genişletir.
 *
 * CheapShark yalnızca başlığın içinde geçen metni arar. Bu yüzden kısaltmalar
 * ("fm", "gta"), eski seri adları ("fifa" -> "EA SPORTS FC") ve kısa yıl
 * yazımları ("fm 24" -> "Football Manager 2024") sonuç vermez. Bu sınıf, özgün
 * sorguyla birlikte denenecek ek sorguları üretir.
 */
public final class SearchQueryExpander {

    /** Tek aramada en fazla kaç sorgu gönderileceği (ağ yükünü sınırlar). */
    public static final int MAX_QUERIES = 4;

    /** Kısaltma veya eski ad -> CheapShark'ta geçen resmi seri adı. */
    private static final Map<String, List<String>> ALIASES = new HashMap<>();

    static {
        alias("fifa", "EA SPORTS FC", "FIFA");
        alias("fc", "EA SPORTS FC");
        alias("eafc", "EA SPORTS FC");
        alias("pes", "eFootball", "Pro Evolution Soccer");
        alias("fm", "Football Manager");
        alias("gta", "Grand Theft Auto");
        alias("cod", "Call of Duty");
        alias("cs", "Counter-Strike");
        alias("csgo", "Counter-Strike");
        alias("cs2", "Counter-Strike 2");
        alias("rdr", "Red Dead Redemption");
        alias("rdr2", "Red Dead Redemption 2");
        alias("nfs", "Need for Speed");
        alias("ac", "Assassin's Creed");
        alias("r6", "Rainbow Six");
        alias("bf", "Battlefield");
        alias("mk", "Mortal Kombat");
        alias("re", "Resident Evil");
        alias("ds", "Dark Souls");
        alias("er", "Elden Ring");
        alias("dbd", "Dead by Daylight");
        alias("hl", "Half-Life");
        alias("tf2", "Team Fortress 2");
        alias("l4d", "Left 4 Dead");
        alias("l4d2", "Left 4 Dead 2");
        alias("fh", "Forza Horizon");
        alias("aoe", "Age of Empires");
        alias("civ", "Sid Meier's Civilization");
        alias("hoi", "Hearts of Iron");
        alias("hoi4", "Hearts of Iron IV");
        alias("ck", "Crusader Kings");
        alias("ck3", "Crusader Kings III");
        alias("eu4", "Europa Universalis IV");
        alias("ets", "Euro Truck Simulator");
        alias("ets2", "Euro Truck Simulator 2");
        alias("ats", "American Truck Simulator");
        alias("mgs", "Metal Gear Solid");
        alias("ff", "Final Fantasy");
        alias("kh", "Kingdom Hearts");
        alias("gow", "God of War");
        alias("tlou", "The Last of Us");
        alias("hzd", "Horizon Zero Dawn");
        alias("bg3", "Baldur's Gate 3");
        alias("sims", "The Sims");
        alias("tw3", "The Witcher 3");
        alias("witcher", "The Witcher");
        alias("cyberpunk", "Cyberpunk 2077");
        alias("pubg", "PUBG");
        alias("lol", "League of Legends");
        alias("wd", "Watch Dogs");
        alias("fc5", "Far Cry 5");
        alias("farcry", "Far Cry");
        alias("ets 2", "Euro Truck Simulator 2");
    }

    private static void alias(String key, String... expansions) {
        ALIASES.put(key, Collections.unmodifiableList(Arrays.asList(expansions)));
    }

    private SearchQueryExpander() {
    }

    /** Küçük harfe çevirir, fazla boşlukları ve uç noktalamayı temizler. */
    @NonNull
    public static String normalize(@Nullable String query) {
        if (query == null) {
            return "";
        }
        return query.toLowerCase(Locale.ROOT)
                .replace("i\u0307", "i") // Türkçe "İ" küçültülünce oluşan noktalı i
                .replace('ı', 'i')
                .replaceAll("[\\s]+", " ")
                .replaceAll("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$", "")
                .trim();
    }

    /**
     * Denenecek sorguları öncelik sırasıyla döndürür. İlk eleman her zaman
     * kullanıcının (temizlenmiş) sorgusudur. Boş sorgu için boş liste döner.
     */
    @NonNull
    public static List<String> expand(@Nullable String rawQuery) {
        String original = rawQuery == null ? "" : rawQuery.trim().replaceAll("\\s+", " ");
        String query = normalize(rawQuery);
        if (query.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> out = new LinkedHashSet<>();
        out.add(original);

        // 1) Sorgunun tamamı bir kısaltma mı? ("ets 2", "fm")
        addAll(out, ALIASES.get(query), "");

        // 2) İlk kelime kısaltma mı? ("fm 24", "gta 5", "fifa 23")
        String[] parts = query.split(" ", 2);
        if (parts.length == 2) {
            String rest = parts[1];
            List<String> expansions = ALIASES.get(parts[0]);
            addAll(out, expansions, " " + withFullYear(rest));
            if (!withFullYear(rest).equals(rest)) {
                addAll(out, expansions, " " + rest);
            }
            // 3) Kısa yıl yazımı: "football manager 24" -> "football manager 2024"
            String fullYear = parts[0] + " " + withFullYear(rest);
            if (!fullYear.equals(query)) {
                out.add(fullYear);
            }
        }

        List<String> list = new ArrayList<>(out);
        return list.size() > MAX_QUERIES ? list.subList(0, MAX_QUERIES) : list;
    }

    /** Sondaki iki basamaklı yılı (10-39) dört basamağa çevirir: "24" -> "2024". */
    @NonNull
    static String withFullYear(@NonNull String text) {
        return text.replaceAll("(^|\\s)([1-3][0-9])$", "$120$2");
    }

    private static void addAll(Set<String> out, @Nullable List<String> expansions, String suffix) {
        if (expansions == null) {
            return;
        }
        for (String e : expansions) {
            out.add(e + suffix);
        }
    }
}
