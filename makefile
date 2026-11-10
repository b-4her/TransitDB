
JDBC = lib/mssql-jdbc-11.2.0.jre11.jar

.PHONY: build run clean

build: Main.class

Main.class: Main.java ConsoleUI.java
	javac -cp ".:$(JDBC)" Main.java ConsoleUI.java

run: build
	java -cp ".:$(JDBC)" Main

clean:
	rm -f *.class
