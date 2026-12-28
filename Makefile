.PHONY: run compile build

CLASSPATH_FILE := target/classpath.txt
STAMP := target/.compiled

run: compile
		_JAVA_AWT_WM_NONREPARENTING=1 java -cp "target/classes:$$(cat $(CLASSPATH_FILE))" com.example.testgame.Main

compile:
		@mkdir -p target/classes
		@if [ ! -f $(CLASSPATH_FILE) ] || [ pom.xml -nt $(CLASSPATH_FILE) ]; then \
			mvn -q dependency:build-classpath -Dmdep.outputFile=$(CLASSPATH_FILE); \
		fi
		@if [ -f $(STAMP) ] \
			&& [ -z "$$(find src/main/java -name '*.java' -newer $(STAMP))" ] \
			&& [ -z "$$(find $$(tr ':' ' ' < $(CLASSPATH_FILE)) -newer $(STAMP) 2>/dev/null)" ]; then \
			echo "Nothing to compile - all classes are up to date."; \
		else \
			find src/main/java -name '*.java' | sort > target/sources.txt; \
			javac -proc:none -J-XX:TieredStopAtLevel=1 -d target/classes -cp "$$(cat $(CLASSPATH_FILE))" @target/sources.txt && \
			touch $(STAMP); \
		fi
		@cp -ru src/main/resources/. target/classes/

build:
		cd ~/dev/speler && mvn install
