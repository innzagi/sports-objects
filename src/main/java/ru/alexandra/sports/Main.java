package ru.alexandra.sports;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public final class Main {
    private Main() { }

    public static void main(String[] args) throws Exception {
        Path csv = Paths.get(args.length > 0 ? args[0] : "data/sport_objects.csv");
        String database = args.length > 1 ? args[1] : "data/sport_objects.db";
        Path chart = Paths.get(args.length > 2 ? args[2] : "visualization reports/sport_objects_by_region.png");
        if (!Files.exists(csv)) throw new IllegalArgumentException("CSV-файл не найден: " + csv.toAbsolutePath());

        List<SportObject> objects = CsvSportObjectReader.read(csv);
        try (SportDatabase db = new SportDatabase(database)) {
            db.recreateSchema();
            db.importObjects(objects);
            printReport(db, csv, database, chart);
        }
    }

    private static void printReport(SportDatabase db, Path csv, String database, Path chart) throws SQLException, java.io.IOException {
        List<RegionCount> counts = db.countsByRegion();
        ChartRenderer.render(counts, chart);
        System.out.println("=== Проект: объекты спорта, вариант №3 ===");
        System.out.println("CSV: " + csv.toAbsolutePath());
        System.out.println("SQLite: " + Paths.get(database).toAbsolutePath());
        System.out.println("Загружено объектов: " + db.countObjects());
        System.out.println("\nКоличество объектов по регионам:");
        for (RegionCount count : counts) System.out.printf("- %-32s %d%n", count.getRegion(), count.getCount());
        System.out.printf(Locale.forLanguageTag("ru-RU"), "%nСреднее количество объектов в регионе: %.2f%n", db.averageObjectsPerRegion());
        System.out.println("\nТоп-3 региона по количеству объектов:");
        int place = 1;
        for (RegionCount count : db.topRegions(3)) {
            System.out.printf("%d. %s — %d%n", place++, count.getRegion(), count.getCount());
        }
        System.out.println("\nГистограмма сохранена: " + chart.toAbsolutePath());
    }
}
