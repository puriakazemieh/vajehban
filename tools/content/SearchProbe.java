import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine;
import java.util.*;

/** Synthetic regression sample, independent of the user database. */
class SearchProbe {
    private static final OfflineDictionaryEngine engine = OfflineDictionaryEngine.INSTANCE;
    private static final Map<String, Set<Long>> cases = new LinkedHashMap<>();

    static void add(String query, long id) {
        cases.computeIfAbsent(query, k -> new LinkedHashSet<>()).add(id);
    }

    public static void main(String[] args) {
        for (var entry : engine.getEntries()) {
            add(entry.getLemma(), entry.getId());
            for (String fa : entry.getMeaningsFa()) add(fa, entry.getId());
            for (String form : entry.getInflections().keySet()) add(form, entry.getId());
        }
        for (int length = 3; length <= 12; length++) {
            for (var entry : engine.getEntries()) {
                String word = entry.getLemma();
                if (word.length() > length) add(word.substring(0, length), entry.getId());
            }
        }
        if (cases.size() < 500) throw new AssertionError(cases.size());
        List<String> queries = new ArrayList<>(cases.keySet());
        Collections.shuffle(queries, new Random(42));
        queries = queries.subList(0, 500);
        for (String q : queries) engine.search(q, null);
        long[] elapsed = new long[queries.size()];
        int i = 0, misses = 0, topFive = 0;
        for (String q : queries) {
            long start = System.nanoTime();
            var hits = engine.search(q, null);
            elapsed[i++] = System.nanoTime() - start;
            var wanted = cases.get(q);
            var seen = new HashSet<Long>();
            for (var h : hits) seen.add((long)h.getEntry().getId());
            if (!seen.containsAll(wanted)) {
                System.err.println("Missing expected entry for " + q);
                misses++;
            }
            if (hits.stream().limit(5).anyMatch(h -> wanted.contains((long)h.getEntry().getId()))) topFive++;
        }
        Arrays.sort(elapsed);
        System.out.printf(Locale.ROOT,
            "{\"entries\":%d,\"synthetic_queries\":500,\"missing\":%d,\"any_expected_top5\":%d,\"p50_us\":%.2f,\"p95_us\":%.2f}%n",
            engine.getEntries().size(), misses, topFive, elapsed[249]/1000.0, elapsed[474]/1000.0);
        if (misses != 0) throw new AssertionError(misses);
    }
}
