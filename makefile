
JDBC = lib/mssql-jdbc-11.2.0.jre11.jar

SOURCES = Main.java ConsoleUI.java ConsoleLogic.java PopulateDatabase.java QueryResult.java

.PHONY: build run clean

build: Main.class

Main.class: $(SOURCES)
	javac -cp ".:$(JDBC)" $(SOURCES)

run: build
	java -cp ".:$(JDBC)" Main

clean:
	rm -f *.class



# For windows, comment out the above lines and uncomment the following lines:


# JDBC = lib/mssql-jdbc-11.2.0.jre11.jar

# SOURCES = Main.java ConsoleUI.java ConsoleLogic.java PopulateDatabase.java QueryResult.java

# .PHONY: build run clean

# build: Main.class

# Main.class: $(SOURCES)
# 	javac -encoding UTF-8 -cp ".;$(JDBC)" $(SOURCES)

# run: build
# 	java -cp ".;$(JDBC)" Main

# clean:
# 	del /Q *.class
