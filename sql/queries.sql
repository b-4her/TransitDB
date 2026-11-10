/*
 * TransitDB - Project Queries (Reference)
 *
 * Contains the SQL queries planned for the TransitDB project, based on
 * the Stage 4 query proposal. Each query includes a brief explanation
 * of its usefulness to a transit analyst.
 *
 * This file serves as a reference only. The application will execute
 * queries through its Java code; it will not read SQL from this file.
 *
 * Queries have been adapted for Microsoft SQL Server and the
 * alabbarb schema (explicit JOINs instead of NATURAL JOINs).
 *
 * Author: Sheikh Adeeb 
 * Date: November 10, 2026
 */


-- 1. Daily Route Activity
-- Compares scheduled service across routes by counting trips on a chosen
-- weekday. Input: @day_no (1 = Monday, ..., 7 = Sunday).
-- In Java, use parameterized input instead of this example declaration.

DECLARE @day_no INT = 1;

SELECT R.route_id, R.route_short_name, R.route_long_name,
       (SELECT COUNT(*)
        FROM alabbarb.Trip T
        JOIN alabbarb.Schedule S ON T.service_id = S.service_id
        WHERE T.route_id = R.route_id
          AND ((@day_no = 1 AND S.is_monday = 1)
            OR (@day_no = 2 AND S.is_tuesday = 1)
            OR (@day_no = 3 AND S.is_wednesday = 1)
            OR (@day_no = 4 AND S.is_thursday = 1)
            OR (@day_no = 5 AND S.is_friday = 1)
            OR (@day_no = 6 AND S.is_saturday = 1)
            OR (@day_no = 7 AND S.is_sunday = 1))) AS trip_count
FROM alabbarb.Route R
ORDER BY trip_count;


-- 2. Stop Frequency
-- Counts the distinct routes serving each stop. A LEFT JOIN also shows
-- stops with no routes, helping analysts identify under-served locations.

SELECT S.stop_id, S.stop_name,
       COUNT(DISTINCT T.route_id) AS route_count
FROM alabbarb.Stop S
LEFT JOIN alabbarb.StopVisit SV ON S.stop_id = SV.stop_id
LEFT JOIN alabbarb.Trip T ON SV.trip_id = T.trip_id
GROUP BY S.stop_id, S.stop_name;


-- 3. Accessibility
-- Counts trips by wheelchair-accessibility status to highlight gaps or
-- unknown values that may deserve closer examination.
-- GTFS: 1 = accessible, 2 = not accessible, 0 = unknown.

SELECT wheelchair_accessible, COUNT(*) AS trip_count
FROM alabbarb.Trip
GROUP BY wheelchair_accessible
ORDER BY wheelchair_accessible;


-- 4. Ghost Stops
-- Finds stops with no scheduled visits, which could indicate unused
-- infrastructure or changes in transit routes.

SELECT S.stop_id, S.stop_code, S.stop_name, S.stop_lat, S.stop_lon
FROM alabbarb.Stop S
WHERE NOT EXISTS (
    SELECT 1
    FROM alabbarb.StopVisit SV
    WHERE SV.stop_id = S.stop_id
);


-- 5. Fare Display
-- Combines route details with their fares for easier comparison and
-- inspection of fare rules across routes.

SELECT R.route_id, R.route_short_name, R.route_long_name,
       F.fare_id, F.price, F.currency_type, F.payment_method,
       F.transfers, F.transfer_duration
FROM alabbarb.Route R
JOIN alabbarb.Fare F ON R.fare_id = F.fare_id
ORDER BY F.currency_type, F.price, R.route_id;


-- 6. Busy Stop
-- Identifies any stop visited by every route in the database;
-- such a stop would be a potentially important network hub.

SELECT S.stop_id, S.stop_name
FROM alabbarb.Stop S
WHERE NOT EXISTS (
    SELECT R.route_id
    FROM alabbarb.Route R
    EXCEPT
    SELECT T.route_id
    FROM alabbarb.Trip T
    JOIN alabbarb.StopVisit SV ON T.trip_id = SV.trip_id
    WHERE SV.stop_id = S.stop_id
);


-- 7. Everything: Browse All Tables
-- Provides ordered access to every table, ensuring analysts can explore
-- all stored data. Each SELECT is a separate interface option.

SELECT * FROM alabbarb.Route
ORDER BY route_id;


SELECT * FROM alabbarb.Trip
ORDER BY trip_id;


SELECT * FROM alabbarb.Stop
ORDER BY stop_id;


SELECT * FROM alabbarb.Schedule
ORDER BY service_id;


SELECT * FROM alabbarb.Fare
ORDER BY fare_id;


SELECT * FROM alabbarb.StopVisit
ORDER BY trip_id, stop_sequence;


SELECT * FROM alabbarb.Shape
ORDER BY shape_id;


SELECT * FROM alabbarb.CoordinatePoint
ORDER BY shape_id, shape_pt_sequence;
