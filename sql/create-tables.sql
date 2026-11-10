
/*
 * TransitDB - Database Schema
 *
 * Creates the eight relational tables used to store Winnipeg Transit
 * GTFS data on the University of Manitoba SQL Server (uranium).
 *
 * Defines the attributes, data types, primary keys, foreign keys,
 * and integrity constraints for each table. Tables are created in
 * dependency order to satisfy foreign key relationships.
 *
 * Author: Baher Alabbar
 * Date: November 9, 2026
 */


CREATE TABLE alabbarb.Shape (
    shape_id INT,

    PRIMARY KEY (shape_id)
);


CREATE TABLE alabbarb.Fare (
    fare_id INT,
    price DECIMAL(10, 2) NOT NULL,
    currency_type CHAR(3) NOT NULL,
    payment_method TINYINT NOT NULL,
    transfers TINYINT,
    transfer_duration INT,

    PRIMARY KEY (fare_id)
);


CREATE TABLE alabbarb.Schedule (
    service_id INT, 
    is_sunday TINYINT NOT NULL check (is_sunday IN (0, 1)),
    is_monday TINYINT NOT NULL check (is_monday IN (0, 1)),
    is_tuesday TINYINT NOT NULL check (is_tuesday IN (0, 1)),
    is_wednesday TINYINT NOT NULL check (is_wednesday IN (0, 1)),
    is_thursday TINYINT NOT NULL check (is_thursday IN (0, 1)),
    is_friday TINYINT NOT NULL check (is_friday IN (0, 1)),
    is_saturday TINYINT NOT NULL check (is_saturday IN (0, 1)),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    
    PRIMARY KEY (service_id)
);


CREATE TABLE alabbarb.Stop (
    stop_id INT,
    stop_code INT NOT NULL,
    stop_name VARCHAR(256) NOT NULL,
    stop_lat FLOAT NOT NULL,
    stop_lon FLOAT NOT NULL,
    stop_url VARCHAR(256) NOT NULL,

    PRIMARY KEY (stop_id)
);


CREATE TABLE alabbarb.CoordinatePoint (
    shape_id INT,
    shape_pt_sequence INT, 
    shape_pt_lat FLOAT NOT NULL,
    shape_pt_lon FLOAT NOT NULL,

    PRIMARY KEY (shape_id, shape_pt_sequence),
    FOREIGN KEY (shape_id) 
            REFERENCES alabbarb.Shape(shape_id) 
            ON DELETE CASCADE
);


CREATE TABLE alabbarb.Route (
    route_id VARCHAR(50),
    route_short_name VARCHAR(50),
    route_long_name VARCHAR(255),
    route_type INT NOT NULL,
    route_url VARCHAR(256) NOT NULL,
    route_color CHAR(6) NOT NULL,
    route_text_color CHAR(6) NOT NULL,
    route_sort_order INT NOT NULL,
    fare_id INT NOT NULL,

    PRIMARY KEY (route_id),
    FOREIGN KEY (fare_id) 
            REFERENCES alabbarb.Fare(fare_id)
);


CREATE TABLE alabbarb.Trip (
    trip_id INT,
    trip_headsign VARCHAR(256) NOT NULL,
    direction_id TINYINT CHECK (direction_id IN (0, 1)) NOT NULL,
    block_id VARCHAR(50) NOT NULL,
    wheelchair_accessible TINYINT NOT NULL,
    route_id VARCHAR(50) NOT NULL,
    shape_id INT NOT NULL,
    service_id INT NOT NULL,

    PRIMARY KEY (trip_id),
    FOREIGN KEY (route_id) 
            REFERENCES alabbarb.Route(route_id),
    FOREIGN KEY (shape_id) 
            REFERENCES alabbarb.Shape(shape_id),
    FOREIGN KEY (service_id) 
            REFERENCES alabbarb.Schedule(service_id)
);


CREATE TABLE alabbarb.StopVisit (
    trip_id INT,
    stop_sequence INT,
    arrival_time VARCHAR(8) NOT NULL,
    departure_time VARCHAR(8) NOT NULL,
    stop_id INT NOT NULL,

    PRIMARY KEY (trip_id, stop_sequence),
    FOREIGN KEY (trip_id)
            REFERENCES alabbarb.Trip(trip_id)
            ON DELETE CASCADE,
    FOREIGN KEY (stop_id)
            REFERENCES alabbarb.Stop(stop_id)
);