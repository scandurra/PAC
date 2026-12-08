# Uso: make -f build.mk test   (oppure rinomina questo file in Makefile)
# Compila ed esegue i test da terminale (alternativa a Eclipse).
#   make build    compila src e test in out/
#   make test     esegue tutti i test JUnit 4
#   make run      esegue la demo da console (tutorato3.ui.Main)
#   make clean    cancella out/
#
# Se i jar sono altrove (ad esempio su macOS):
#   make test JUNIT=/percorso/junit-4.13.2.jar HAMCREST=/percorso/hamcrest-core-1.3.jar

JUNIT    ?= /usr/share/java/junit.jar
HAMCREST ?= /usr/share/java/hamcrest-core.jar
CP        = out:$(JUNIT):$(HAMCREST)

SRC   := $(shell find src -name '*.java')
TESTS := $(shell find test -name '*.java')
TEST_CLASSES := $(shell cd test && find . -name '*Test.java' | sed 's|^\./||; s|\.java$$||; s|/|.|g')

.PHONY: build
build:
	@ mkdir -p out
	@ javac -d out -cp $(CP) $(SRC) $(TESTS)

.PHONY: test
test: build
	@ java -cp $(CP) org.junit.runner.JUnitCore $(TEST_CLASSES)

.PHONY: run
run: build
	@ java -cp out tutorato3.ui.Main

.PHONY: clean
clean:
	@ rm -rf out
