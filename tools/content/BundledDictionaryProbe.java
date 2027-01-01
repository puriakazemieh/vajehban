import com.kazemieh.vajehban.feature.dictionary.ui.BundledDictionaryKt;
import com.kazemieh.vajehban.linguistics.DictEntryModel;
import com.kazemieh.vajehban.linguistics.DictionarySearchHit;
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine;
import com.kazemieh.vajehban.linguistics.OfflineDictionaryIndex;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Predicate;

/** Times the installed catalogue representation without starting the app or its database. */
class BundledDictionaryProbe {
    private static final String RESOURCE =
        "/composeResources/com.kazemieh.vajehban.feature.dictionary.generated.resources/files/german-persian.tsv";

    record Query(String value, Predicate<DictEntryModel> matches) {}
    record Score(int first, int topFive, int missing, double p50Us, double p95Us) {
        String json(int samples) {
            return String.format(Locale.ROOT,
                "{\"queries\":%d,\"top1\":%d,\"top5\":%d,\"missing\":%d,\"p50_us\":%.2f,\"p95_us\":%.2f}",
                samples, first, topFive, missing, p50Us, p95Us);
        }
    }

    public static void main(String[] args) throws Exception {
        List<DictEntryModel> seed = OfflineDictionaryEngine.INSTANCE.getEntries();
        List<DictEntryModel> imports;
        int size;
        try (var resource = BundledDictionaryProbe.class.getResourceAsStream(RESOURCE)) {
            if (resource == null) throw new IllegalStateException("Packaged dictionary resource missing");
            byte[] bytes = resource.readAllBytes();
            size = bytes.length;
            imports = BundledDictionaryKt.parseDictionaryRows(new String(bytes, StandardCharsets.UTF_8));
        }
        // The stable ID ordering yields nested, alphabetically distributed subsets.
        imports = imports.stream().sorted(Comparator.comparingLong(DictEntryModel::getId)).toList();
        int seedHeadwords = (int) seed.stream().map(entry -> entry.getLemma().toLowerCase(Locale.ROOT)).distinct().count();
        int total = seedHeadwords + imports.size();
        var groups = new LinkedHashMap<String, List<Query>>();
        for (String line : Files.readAllLines(Path.of(args[0]))) {
            String[] parts = line.split("\t");
            if (parts.length != 3) throw new IllegalArgumentException(line);
            groups.computeIfAbsent(parts[0], key -> new ArrayList<>())
                .add(new Query(parts[1], entry -> entry.getLemma().equalsIgnoreCase(parts[2])));
        }

        var suites = new ArrayList<String>();
        for (int headwords : new int[] {5_000, 15_000, 25_000, total}) {
            var rows = new ArrayList<>(seed);
            rows.addAll(imports.subList(0, headwords - seedHeadwords));
            var index = new OfflineDictionaryIndex(rows);
            var sampledEntries = new ArrayList<>(rows);
            Collections.shuffle(sampledEntries, new Random(42));
            var queries = new ArrayList<Query>();
            for (var entry : sampledEntries.subList(0, 250)) {
                queries.add(new Query(entry.getLemma(), hit -> hit.getId() == entry.getId()));
                queries.add(new Query(entry.getMeaningsFa().get(0), hit -> hit.getId() == entry.getId()));
            }
            Score score = measure(index, queries);
            suites.add("\"" + headwords + "\":" + score.json(queries.size()));
            if (score.missing() != 0) throw new AssertionError("Missing packaged row at " + headwords);
        }
        var fullRows = new ArrayList<>(seed);
        fullRows.addAll(imports);
        var full = new OfflineDictionaryIndex(fullRows);
        var exactQueries = fullRows.stream().map(DictEntryModel::getLemma).distinct()
            .map(lemma -> new Query(lemma, hit -> hit.getLemma().equalsIgnoreCase(lemma)))
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        Collections.shuffle(exactQueries, new Random(42));
        var exactSample = exactQueries.subList(0, 500);
        var handAuthored = new ArrayList<String>();
        for (var group : groups.entrySet()) {
            var queries = group.getValue();
            handAuthored.add("\"" + group.getKey() + "\":" + measure(full, queries).json(queries.size()));
        }
        System.out.println("{\"tsv_bytes\":" + size + ",\"generated\":{" + String.join(",", suites)
            + "},\"exact_headword_sample\":" + measure(full, exactSample).json(exactSample.size())
            + ",\"hand_authored\":{" + String.join(",", handAuthored) + "}}");
    }

    private static Score measure(OfflineDictionaryIndex index, List<Query> queries) {
        for (var query : queries) index.search(query.value(), null);
        long[] elapsed = new long[queries.size()];
        int first = 0;
        int missing = 0;
        int topFive = 0;
        for (int position = 0; position < queries.size(); position++) {
            var query = queries.get(position);
            long start = System.nanoTime();
            List<DictionarySearchHit> hits = index.search(query.value(), null);
            elapsed[position] = System.nanoTime() - start;
            int rank = -1;
            for (int i = 0; i < hits.size(); i++) {
                if (query.matches().test(hits.get(i).getEntry())) {
                    rank = i;
                    break;
                }
            }
            if (rank == 0) first++;
            if (rank >= 0 && rank < 5) topFive++;
            if (rank < 0) {
                missing++;
                if (queries.size() < 500) System.err.println("No expected match: " + query.value());
            }
        }
        Arrays.sort(elapsed);
        int median = (int) Math.ceil(0.50 * elapsed.length) - 1;
        int p95 = (int) Math.ceil(0.95 * elapsed.length) - 1;
        return new Score(first, topFive, missing, elapsed[median] / 1000.0, elapsed[p95] / 1000.0);
    }
}
