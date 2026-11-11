
JDBC = lib/mssql-jdbc-11.2.0.jre11.jar

SOURCES = Main.java ConsoleUI.java ConsoleLogic.java PopulateDatabase.java

.PHONY: build run clean

build: Main.class

Main.class: $(SOURCES)
	javac -cp ".:$(JDBC)" $(SOURCES)

run: build
	java -cp ".:$(JDBC)" Main

clean:
	rm -f *.class

