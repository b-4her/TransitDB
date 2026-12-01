# TransitDB

**COMP 3380 - Databases: Concepts and Usage**  
University of Manitoba | Fall 2026

## 1. Project Overview

TransitDB is a Java command-line interface (CLI) application developed as part of COMP 3380 at the University of Manitoba.

The application uses Winnipeg Transit data stored in a relational database hosted on the university's Microsoft SQL Server (`uranium.cs.umanitoba.ca`).

TransitDB allows users to explore and analyze Winnipeg's public transit network through interactive SQL queries, including information about routes, trips, stops, schedules, accessibility, and fares.

**Technologies Used:**
- Java
- Microsoft SQL Server
- JDBC (for database connectivity)
- Make (for compilation and execution)

## 2. How to Run and Use TransitDB

The database has already been created and populated on the university server. Follow these instructions to run the application without recreating the database.

### Prerequisites

- A compatible Java Development Kit.
- (Make) installed.
- Access to the University of Manitoba network.
- The provided JDBC driver and authentication configuration.

**Network:** Connect to the University of Manitoba network using Ivanti VPN when working remotely. Use your own university credentials to connect to the VPN.

**Database Connection:**
- Server: `uranium.cs.umanitoba.ca`
- Database: `cs3380`
- Schema: `alabbarb`
- Authentication configuration: `config/auth.cfg`

The credentials for accessing uranium are provided in `config/auth.cfg`. **Do not modify these credentials**, as the application is configured to use Baher Alabbar's database account and schema.

### Running the Application

Open a terminal in the root `TransitDB` directory and execute:

```bash
make run
```

This command automatically compiles the required Java files when necessary and launches the application.

**Note:** You can also use `make clean` to Remove compiled `.class` files

### Using the Application

1. Maximize the terminal window for the best display experience.
2. Follow the welcome-screen instructions.
3. Select an option from the main menu by entering its number.
4. Provide any additional inputs requested by the selected functionality.
5. Review the query results and return to the main menu.
6. Select `0` to exit.

### Available Functionalities

| Option | Functionality        | Description                                                                                             |
| ------ | -------------------- | ------------------------------------------------------------------------------------------------------- |
| 1      | Daily Route Activity | Displays the number of scheduled trips for each route on a selected weekday.                            |
| 2      | Stop Frequency       | Displays the number of distinct bus routes serving each stop.                                           |
| 3      | Trip Accessibility   | Displays the number of trips grouped by wheelchair accessibility status.                                 |
| 4      | Ghost Stops          | Identifies stops that are not visited by any scheduled trip.                                             |
| 5      | Fare Display         | Displays fare information, payment methods, and transfer details for each route.                         |
| 6      | Busy Stops           | Identifies stops served by every bus route in the database.                                              |
| 7      | Route Stop Similarity | Compares two routes based on their distinct stops, shared stops, and overlap percentages.                  |
| 8      | Route Map Comparison (Chart) | Plots multiple routes on a shared coordinate grid to compare their shapes.                               |
| 9      | Browse Tables        | Allows users to browse all eight database tables using pagination.                                       |
| 10     | Database Status      | Displays the number of records in each table and the total record count.                                 |
| 11 | Clear Database | Removes all records from the database. |
| 12 | Repopulate Database | Repopulates the database using the provided source files. |
| 0      | Exit                 | Terminates the application. |

**Note:** Some analytical queries may return no records depending on
the dataset. An empty result does not indicate a query failure.

## 3. How to Reproduce the Project

This section explains how to recreate the database tables, populate them with the provided source data, and run the application.

### 3.1 Creating the Database Tables

The SQL statements required to create the tables and their relationships are provided in:

`sql/create-tables.sql`

**Instructions:**

1. Connect to the university network as described in Section 2.
2. Open a Microsoft SQL Server-compatible client, such as the MSSQL extension for VS Code.
3. Connect to the server using the database connection details and credentials provided in Section 2.
4. Select the `cs3380` database.
5. Open and execute `sql/create-tables.sql`.

The script creates the eight relational tables used by TransitDB under the `alabbarb` schema, including their primary-key and foreign-key constraints.

**Important:** The tables have already been created and populated on uranium. Run the creation script only when setting up the project tables from scratch. Executing it again when the tables already exist is unnecessary and may produce errors.

### 3.2 Populating the Database

The database population code is implemented in:

`PopulateDatabase.java`

The program reads the provided Winnipeg Transit data files from the `data/` directory and inserts the records into the appropriate SQL Server tables using JDBC and database transactions.

From the root project directory, execute:

```bash
make -f makefiles/Makefile.populate run
```

**Important Notes:**
- All required database tables must exist before population.
- The source data files must be present in `data/`.
- Population can take approximately 40–60 minutes, depending on the connection and server performance.
- Do not repopulate an already populated database without first clearing its records.
- If population fails, check the error output before attempting to run it again.

**Expected Record Counts:**

| Table | Records |
|---|---:|
| Shape | 294 |
| Fare | 1 |
| Schedule | 3 |
| Stop | 3,888 |
| CoordinatePoint | 58,521 |
| Route | 72 |
| Trip | 11,537 |
| StopVisit | 483,206 |
| **Total** | **557,522** |

These are the expected record counts for the dataset provided with this project.

**Alternative Population Method:**

You can also populate the database through the application itself:

1. Run `make run` to launch TransitDB.
2. Select the **Repopulate Database** option in the main menu.

This option reuses the functionality implemented in `PopulateDatabase.java`.

The initial population command is the preferred approach when reproducing the project from scratch.

### 3.3 Running the Application

After successfully creating and populating the database tables, follow the instructions in Section 2 to launch TransitDB.

Use the **Database Status** option to verify the number of records in each table and confirm that the database is populated.

## 4. Project Structure and Architecture

TransitDB is organized into separate components for user interaction, application logic, database creation, and population.

### Main Java Files

| File                    | Responsibility                                                                     |
| ----------------------- | ---------------------------------------------------------------------------------- |
| `Main.java`             | Application entry point, menu navigation, and input validation                     |
| `ConsoleUI.java`        | Console menus, ASCII art, coloured output, and formatted query results             |
| `ConsoleLogic.java`     | SQL queries, parameter binding, database operations, and application functionality |
| `QueryResult.java`      | Stores column names and rows returned by database queries                          |
| `PopulateDatabase.java` | Reading source files and inserting records into the database                       |

### Project Directories

| Directory    | Contents                                     |
| ------------ | -------------------------------------------- |
| `config/`    | Database authentication configuration        |
| `data/`      | Winnipeg Transit source data files           |
| `lib/`       | Microsoft SQL Server JDBC drivers            |
| `makefiles/` | Additional Makefiles for database population |
| `sql/`       | Table-creation scripts and SQL queries       |

### Application Architecture

The application follows a simple three-component structure:

- **Main.java** receives and validates user input, manages menu navigation, and invokes the appropriate operations.
- **ConsoleUI.java** provides reusable methods for displaying menus, messages, ASCII art, and coloured terminal output.
- **ConsoleLogic.java** communicates with the SQL Server database through JDBC, executes analytical queries, and processes their results.

Database population is handled by `PopulateDatabase.java`, which can be executed independently.

Some functionality from `PopulateDatabase.java` is also reused within `ConsoleLogic.java` to avoid duplicating code, particularly for database repopulation.

This separation keeps the application organized and makes its components easier to maintain.

## 5. Dataset Sources and References

### Dataset

TransitDB uses public transit data provided by **Winnipeg Transit**, following the General Transit Feed Specification (GTFS).

The dataset contains information about routes, trips, stops, stop times, schedules, fares, and geographic route shapes.

**Dataset Source:**  
https://mobilitydatabase.org/feeds/gtfs/mdb-717

### ASCII Art References

The terminal interface includes ASCII art and text banners created or adapted using the following resources:

- **TAAG — Text to ASCII Art Generator:** https://patorjk.com/software/taag/
- **ASCII Art Archive:** https://www.asciiart.eu/

### Geographic Visualization References

The transit route comparison feature uses a simplified equirectangular projection with cosine correction, uniform scaling, and centering to preserve geographical proportions when plotting routes on a 2D console map.

- **Equirectangular Projection — Wikipedia:** https://en.wikipedia.org/wiki/Equirectangular_projection (Reference for the mathematical equations used in the projection implementation.)

## 6. Project Contributors

- Sheikh Adeeb
- Arqam Adiyan
- Baher Alabbar
- Harsh Kumar
- Sagar Sagar