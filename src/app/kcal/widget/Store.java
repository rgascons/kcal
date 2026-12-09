package app.kcal.widget;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Today's food log, kept in SharedPreferences under one key per day. */
final class Store {
    static final int DEFAULT_LIMIT = 2000;
    static final int MIN_LIMIT = 500;
    static final int MAX_LIMIT = 10000;
    /** Colors switch at these percentages of the limit: 1,500 / 1,900 / 2,000 for a 2,000 limit. */
    static final int YELLOW_PCT = 75;
    static final int ORANGE_PCT = 95;

    private static final String KEY_LIMIT = "limit";

    private static final String PREFS = "kcal";
    private static final String DAY_PREFIX = "d_";
    private static final int KEEP_DAYS = 30;

    static final class Entry {
        final long time;
        final String name;
        final int cal;

        Entry(long time, String name, int cal) {
            this.time = time;
            this.name = name;
            this.cal = cal;
        }
    }

    /** Colors for a total: background drawable for widget, header drawable, text color, dark progress bar. */
    static final class Look {
        final int widgetBg;
        final int pillBg;
        final int text;
        final boolean darkBar;

        Look(int widgetBg, int pillBg, int text, boolean darkBar) {
            this.widgetBg = widgetBg;
            this.pillBg = pillBg;
            this.text = text;
            this.darkBar = darkBar;
        }
    }

    static Look lookFor(int total, int limit) {
        if (total >= limit) return new Look(R.drawable.bg_red, R.drawable.pill_red, 0xFFFFFFFF, false);
        if (total * 100L >= limit * (long) ORANGE_PCT) return new Look(R.drawable.bg_orange, R.drawable.pill_orange, 0xFF1A1A1A, true);
        if (total * 100L >= limit * (long) YELLOW_PCT) return new Look(R.drawable.bg_yellow, R.drawable.pill_yellow, 0xFF1A1A1A, true);
        return new Look(R.drawable.bg_green, R.drawable.pill_green, 0xFFFFFFFF, false);
    }

    static String fmt(int n) {
        return String.format(Locale.getDefault(), "%,d", n);
    }

    static String remainingText(int total, int limit) {
        int left = limit - total;
        if (left > 0) return fmt(left) + " left";
        if (left == 0) return "Limit reached";
        return fmt(-left) + " over";
    }

    /** The user's daily limit, 2,000 unless they changed it. */
    static int limit(Context c) {
        return prefs(c).getInt(KEY_LIMIT, DEFAULT_LIMIT);
    }

    /** Saves a new daily limit. Returns false, saving nothing, if it is outside MIN_LIMIT..MAX_LIMIT. */
    static boolean setLimit(Context c, int limit) {
        if (limit < MIN_LIMIT || limit > MAX_LIMIT) return false;
        prefs(c).edit().putInt(KEY_LIMIT, limit).apply();
        return true;
    }

    private static String todayKey() {
        return DAY_PREFIX + new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static List<Entry> today(Context c) {
        List<Entry> out = new ArrayList<Entry>();
        String raw = prefs(c).getString(todayKey(), "");
        for (String line : raw.split("\n")) {
            String[] p = line.split("\t");
            if (p.length != 3) continue;
            try {
                out.add(new Entry(Long.parseLong(p[0]), p[1], Integer.parseInt(p[2])));
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    static int total(List<Entry> entries) {
        int t = 0;
        for (Entry e : entries) t += e.cal;
        return t;
    }

    private static void save(Context c, List<Entry> entries) {
        StringBuilder sb = new StringBuilder();
        for (Entry e : entries) {
            sb.append(e.time).append('\t').append(e.name).append('\t').append(e.cal).append('\n');
        }
        prefs(c).edit().putString(todayKey(), sb.toString()).apply();
    }

    static void add(Context c, Entry e) {
        List<Entry> list = today(c);
        list.add(e);
        save(c, list);
        prune(c);
    }

    static void remove(Context c, int index) {
        List<Entry> list = today(c);
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            save(c, list);
        }
    }

    /** Drops days older than KEEP_DAYS so storage doesn't grow forever. */
    private static void prune(Context c) {
        Calendar cut = Calendar.getInstance();
        cut.add(Calendar.DAY_OF_YEAR, -KEEP_DAYS);
        String cutKey = DAY_PREFIX + new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cut.getTime());
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor ed = p.edit();
        for (Map.Entry<String, ?> kv : p.getAll().entrySet()) {
            String k = kv.getKey();
            if (k.startsWith(DAY_PREFIX) && k.compareTo(cutKey) < 0) ed.remove(k);
        }
        ed.apply();
    }

    private static final Pattern NUM_END =
            Pattern.compile("^(.*?)[\\s,:=\\-]*(\\d{1,5})\\s*(?:k?cals?|kcal|calories)?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern NUM_START =
            Pattern.compile("^(\\d{1,5})\\s*(?:k?cals?|kcal|calories)?[\\s,:=\\-]+(.+)$", Pattern.CASE_INSENSITIVE);

    /** Parses "banana 105", "chicken wrap - 450 kcal" or "450 chicken wrap". Returns null if no number. */
    static Entry parse(String input) {
        String s = input.trim().replace('\t', ' ').replace('\n', ' ');
        if (s.isEmpty()) return null;
        String name;
        String num;
        Matcher m = NUM_END.matcher(s);
        if (m.matches()) {
            name = m.group(1);
            num = m.group(2);
        } else {
            m = NUM_START.matcher(s);
            if (!m.matches()) return null;
            num = m.group(1);
            name = m.group(2);
        }
        name = name.trim();
        if (name.isEmpty()) name = "Food";
        if (name.length() > 60) name = name.substring(0, 60);
        int cal = Integer.parseInt(num);
        if (cal <= 0) return null;
        return new Entry(System.currentTimeMillis(), name, cal);
    }
}
