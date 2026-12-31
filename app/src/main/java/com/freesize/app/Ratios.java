package com.freesize.app;

import java.util.ArrayList;
import java.util.List;

/** Custom aspect ratios: validation, normalisation, duplicate detection and (de)serialisation. Pure Java. */
final class Ratios {
    static final int MAX_TERM = 9999;        // longest accepted number (digits typed by the user)
    static final int MAX_SAVED = 20;
    static final int NAME_MAX = 16;
    /** Widest / tallest allowed shape: 4:1 and 1:4, so the virtual display never becomes unusably thin. */
    static final int MAX_SKEW = 4;
    static final int[][] BUILT_IN = {{0, 0}, {1, 1}, {9, 21}, {9, 18}, {9, 16}, {2, 3}, {3, 4},
            {21, 9}, {18, 9}, {16, 9}, {3, 2}, {4, 3}};

    static final class Entry {
        final int w, h;
        final String name;
        Entry(int w, int h, String name) { this.w = w; this.h = h; this.name = name; }
        String label() { return name.isEmpty() ? w + ":" + h : name + " (" + w + ":" + h + ")"; }
    }

    static int category(int w,int h){return w==0?0:w==h?1:w<h?2:3;}
    // Category IDs remain stable internally; selector order is intentionally independent.
    static final int[] CATEGORY_ORDER={2,3,1,0};
    static String categoryName(int code){return new String[]{"Display","Square","Portrait","Landscape"}[code];}
    static List<Entry> forCategory(int code,List<Entry> saved){
        List<Entry> result=new ArrayList<>();
        int[][] ordered={{0,0},{1,1},{2,3},{3,4},{9,16},{9,18},{9,21},{3,2},{4,3},{16,9},{18,9},{21,9}};
        for(int[] r:ordered)if(category(r[0],r[1])==code)result.add(new Entry(r[0],r[1],""));
        for(Entry e:saved)if(category(e.w,e.h)==code && !isBuiltIn(e.w,e.h))result.add(e);
        return result;
    }
    static int gcd(int a, int b) { while (b != 0) { int t = a % b; a = b; b = t; } return a; }

    /** Error text, or null if w:h is acceptable. Uses long arithmetic so nothing can overflow. */
    static String validate(long w, long h) {
        if (w <= 0 || h <= 0) return "Width and height must be positive whole numbers.";
        if (w > MAX_TERM || h > MAX_TERM) return "Use numbers up to " + MAX_TERM + ".";
        long a = Math.max(w, h), b = Math.min(w, h);
        if (a > b * MAX_SKEW) return "Too narrow or wide. The longer side can be at most " + MAX_SKEW + " times the shorter.";
        return null;
    }

    /** Reduced form (e.g. 32:18 -> 16:9), or null when invalid. */
    static int[] normalize(long w, long h) {
        if (validate(w, h) != null) return null;
        int g = gcd((int) w, (int) h);
        return new int[]{(int) (w / g), (int) (h / g)};
    }

    static boolean isBuiltIn(int w, int h) {
        for (int[] r : BUILT_IN) if (equivalent(w,h,r[0],r[1])) return true;
        return false;
    }
    static boolean equivalent(int w,int h,int rw,int rh){
        if(w==0 || rw==0)return w==0 && h==0 && rw==0 && rh==0;
        return w>0 && h>0 && rw>0 && rh>0 && (long)w*rh==(long)rw*h;
    }
    private static boolean exactBuiltIn(int w,int h){
        for(int[] r:BUILT_IN)if(w==r[0] && h==r[1])return true;
        return false;
    }

    static String cleanName(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) b.append(c == '|' || c == '\n' || c == '\r' || c == '\t' ? ' ' : c);
        String t = b.toString().trim();
        return t.length() > NAME_MAX ? t.substring(0, NAME_MAX).trim() : t;
    }

    static int indexOf(List<Entry> list, int w, int h) {
        for (int i = 0; i < list.size(); i++) if (list.get(i).w == w && list.get(i).h == h) return i;
        return -1;
    }

    /** Saved list, one "w:h|name" per line; bad lines are skipped (count reported through invalid[0]). */
    static List<Entry> parse(String s, int[] invalid) {
        List<Entry> out = new ArrayList<>();
        if (s == null || s.isEmpty()) return out;
        for (String line : s.split("\n")) {
            if (line.isEmpty()) continue;
            try {
                String[] parts = line.split("\\|", -1);
                String[] wh = parts[0].split(":");
                int[] n = normalize(Long.parseLong(wh[0].trim()), Long.parseLong(wh[1].trim()));
                if (n == null || exactBuiltIn(n[0], n[1]) || indexOf(out, n[0], n[1]) >= 0 || out.size() >= MAX_SAVED) throw new IllegalArgumentException();
                out.add(new Entry(n[0], n[1], cleanName(parts.length > 1 ? parts[1] : "")));
            } catch (RuntimeException e) {
                if (invalid != null && invalid.length > 0) invalid[0]++;
            }
        }
        return out;
    }

    static String serialize(List<Entry> list) {
        StringBuilder b = new StringBuilder();
        for (Entry e : list) b.append(e.w).append(':').append(e.h).append('|').append(e.name).append('\n');
        return b.toString();
    }

    /** Result of a save: null = saved, otherwise the reason. Same normalised ratio never appears twice. */
    static String add(List<Entry> list, long w, long h, String name) {
        String err = validate(w, h);
        if (err != null) return err;
        int[] n = normalize(w, h);
        if (isBuiltIn(n[0], n[1])) return n[0] + ":" + n[1] + " is already one of the built-in ratios.";
        if (indexOf(list, n[0], n[1]) >= 0) return n[0] + ":" + n[1] + " is already saved.";
        if (list.size() >= MAX_SAVED) return "You can save up to " + MAX_SAVED + " custom ratios.";
        list.add(new Entry(n[0], n[1], cleanName(name)));
        return null;
    }

    /** Replace entry i with w:h/name (editing). Duplicates of OTHER entries are rejected. */
    static String update(List<Entry> list, int i, long w, long h, String name) {
        if (i < 0 || i >= list.size()) return "Nothing to edit.";
        String err = validate(w, h);
        if (err != null) return err;
        int[] n = normalize(w, h);
        if (isBuiltIn(n[0], n[1])) return n[0] + ":" + n[1] + " is already one of the built-in ratios.";
        int dup = indexOf(list, n[0], n[1]);
        if (dup >= 0 && dup != i) return n[0] + ":" + n[1] + " is already saved.";
        list.set(i, new Entry(n[0], n[1], cleanName(name)));
        return null;
    }

    static void delete(List<Entry> list, int i) { if (i >= 0 && i < list.size()) list.remove(i); }
}
