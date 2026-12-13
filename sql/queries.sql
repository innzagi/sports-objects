-- Вариант №3: Москва и Московская область считаются одной группой.
WITH normalized AS (
    SELECT CASE
        WHEN r.name IN ('г. Москва', 'Москва', 'Московская область')
            THEN 'Москва и Московская область'
        ELSE r.name
    END AS region
    FROM sport_objects so
    JOIN regions r ON r.id = so.region_id
)
SELECT region, COUNT(*) AS object_count
FROM normalized
GROUP BY region
ORDER BY region;

-- Среднее количество объектов спорта в регионе.
SELECT AVG(object_count) AS average_objects_per_region
FROM sport_object_counts_by_region;

-- Три региона с наибольшим количеством объектов.
SELECT region, object_count
FROM sport_object_counts_by_region
ORDER BY object_count DESC, region
LIMIT 3;
