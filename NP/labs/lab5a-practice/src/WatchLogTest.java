import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class Watch {
    private String user;
    private String show;
    private String genre;
    private int minutes;

    public Watch(String user, String show, String genre, int minutes) {
        this.user = user;
        this.show = show;
        this.genre = genre;
        this.minutes = minutes;
    }

    public String getUser() {
        return user;
    }

    public String getShow() {
        return show;
    }

    public String getGenre() {
        return genre;
    }

    public int getMinutes() {
        return minutes;
    }

    public static Watch create(String line) {
        String[] parts = line.trim().split(";");
        String user = parts[0].trim();
        String show = parts[1].trim();
        String genre = parts[2].trim();
        int minutes = Integer.parseInt(parts[3].trim());
        return new Watch(user, show, genre, minutes);
    }

    @Override
    public String toString() {
        return String.format("%s(%d)", show, minutes);
    }
}

class WatchLog {
    private List<Watch> watches = new ArrayList<>();
    private Map<String, String> genreByShow = new TreeMap<>();

    public void readWatches(InputStream is) {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        watches = br.lines().filter(line -> !line.isBlank()).map(Watch::create).collect(Collectors.toList());
        for (Watch watch : watches) {
            genreByShow.putIfAbsent(watch.getShow(), watch.getGenre());
        }
    }

    public Map<String, String> getGenreByShow() {
        return genreByShow;
    }

    public String genreOf(String show) {
        return genreByShow.getOrDefault(show, "unknown");
    }

    public Map<String, List<Watch>> watchesByUser() {
        Map<String, List<Watch>> map = new TreeMap<>();
        for (Watch watch : watches) {
            map.computeIfAbsent(watch.getUser(), k -> new ArrayList<>()).add(watch);
        }
        return map;
//        return watches.stream().collect(Collectors.groupingBy(Watch::getUser, TreeMap::new, Collectors.toList()));
    }

    public Map<String, Set<Watch>> sortedWatchesByUser() {
        Comparator<Watch> cmp = Comparator.comparing(Watch::getMinutes, Comparator.reverseOrder()).thenComparing(Watch::getShow);
        return watches.stream().collect(Collectors.groupingBy(Watch::getUser, TreeMap::new, Collectors.toCollection(() -> new TreeSet<>(cmp))));
    }

    public Map<String, Integer> minutesPerUser() {
//        return watches.stream().collect(Collectors.groupingBy(Watch::getUser, TreeMap::new, Collectors.summingInt(Watch::getMinutes)));
        Map<String, Integer> map = new TreeMap<>();
        for (Watch watch : watches) {
            map.merge(watch.getUser(), watch.getMinutes(), Integer::sum);
        }
        return map;
    }

    public Map<String, Integer> watchCountPerShow() {
        return watches.stream().collect(Collectors.groupingBy(Watch::getShow, TreeMap::new, Collectors.summingInt(Watch::getMinutes)));
    }

    public void printTopUsers(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        Map<String, Integer> minByUser = minutesPerUser();
        minByUser.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                        .forEach(e -> pw.printf("%s: %d min%n", e.getKey(), e.getValue()));
        pw.flush();;
    }

    public Optional<String> mostWatchedShow() {
        Map<String, Integer> map = watchCountPerShow();
        Optional<Map.Entry<String, Integer>> best = map.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        return best.map(Map.Entry::getKey);
    }

    public Map<String, Long> countByGenre() {
        return watches.stream().collect(Collectors.groupingBy(Watch::getGenre, TreeMap::new, Collectors.counting()));
    }

    public Map<String, Double> avgMinutesByGenre() {
        return watches.stream().collect(Collectors.groupingBy(Watch::getGenre, TreeMap::new, Collectors.averagingInt(Watch::getMinutes)));
    }

    public Map<Boolean, List<String>> heavyViewers(int limit) {
        Map<String, Integer> map = minutesPerUser();
        return map.entrySet().stream().collect(Collectors.partitioningBy(e -> e.getValue() >= limit,
                Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
    }
    public Map<String, Set<String>> showsPerUser() {
        Map<String, Set<String>> map = new TreeMap<>();
        for (Watch watch : watches) {
            map.computeIfAbsent(watch.getUser(), k -> new TreeSet<String>()).add(watch.getShow());
        }
        return map;
    }
    public Set<String> commonShows(String u1, String u2) {
        Map<String, Set<String>> watched = showsPerUser();
        Set<String> result = new TreeSet<>(watched.getOrDefault(u1, new TreeSet<>()));
        result.retainAll(watched.getOrDefault(u2, new TreeSet<>()));
        return result;
    }
    public Set<String> onlyFirst(String u1, String u2) {
        Map<String, Set<String>> watched = showsPerUser();
        Set<String> result = new TreeSet<>(watched.getOrDefault(u1, new TreeSet<>()));
        result.removeAll(watched.getOrDefault(u2, new TreeSet<>()));
        return result;
    }
    public Set<String> allShows(String u1, String u2) {
        Map<String, Set<String>> watched = showsPerUser();
        Set<String> result = new TreeSet<>(watched.getOrDefault(u1, new TreeSet<>()));
        result.addAll(watched.getOrDefault(u2, new TreeSet<>()));
        return result;
    }
    public Map<String, Collection<Watch>> printByUsers(OutputStream os, Set<String> users) {
        PrintWriter pw = new PrintWriter(os);
        Comparator<Watch> cmp = Comparator.comparing(Watch::getMinutes, Comparator.reverseOrder())
                .thenComparing(Watch::getShow);

        Map<String, Collection<Watch>> result = new TreeMap<>();
        for (String u : users) {
            List<Watch> list = new ArrayList<>();
            for (Watch w : watches) {
                if (w.getUser().equals(u)) {
                    list.add(w);
                }
            }
            list.sort(cmp);
            result.put(u, list);
        }

        for (Map.Entry<String, Collection<Watch>> e : result.entrySet()) {
            pw.println(e.getKey() + ": " + e.getValue());
        }
        pw.flush();
        return result;
    }
}



public class WatchLogTest {
    public static void main(String[] args) {
        WatchLog log = new WatchLog();
        log.readWatches(System.in);
        System.out.println("=== 1.1 ===");
        System.out.println(log.getGenreByShow());
        // System.out.println(log.genreOf("Dark")); System.out.println(log.genreOf("Lost"));
        // System.out.println("=== 1.2 ==="); System.out.println(log.watchesByUser());
        // System.out.println("=== 1.3 ==="); System.out.println(log.sortedWatchesByUser());
        // System.out.println("=== 1.4 ==="); System.out.println(log.minutesPerUser()); System.out.println(log.watchCountPerShow());
        // System.out.println("=== 1.5 ==="); log.printTopUsers(System.out);
        // System.out.println("=== 1.6 ==="); System.out.println(log.mostWatchedShow().orElse("none"));
        // System.out.println(new WatchLog().mostWatchedShow().orElse("none"));
        // System.out.println("=== 1.7 ==="); System.out.println(log.countByGenre());
        // System.out.println(log.avgMinutesByGenre()); System.out.println(log.heavyViewers(100));
        // System.out.println("=== 1.8 ==="); System.out.println(log.showsPerUser());
        // System.out.println(log.commonShows("ana", "bojan")); System.out.println(log.onlyFirst("ana", "bojan"));
        // System.out.println(log.allShows("mila", "zoran"));
        // System.out.println("=== 1.9 ===");
        // System.out.println(log.printByUsers(System.out, new HashSet<>(Arrays.asList("ana", "zoran", "petar"))).keySet());
    }
}