# Makefile Nangor Blast: pembungkus perintah Gradle wrapper.
# Di Windows perintah selalu dijalankan lewat cmd.exe agar hasilnya sama
# dari terminal mana pun (cmd, PowerShell, atau Git Bash).

ifeq ($(OS),Windows_NT)
    SHELL      := cmd.exe
    GRADLEW    := .\gradlew.bat
    RUN_SCRIPT := build\install\nangor-blast\bin\nangor-blast.bat
else
    GRADLEW    := ./gradlew
    RUN_SCRIPT := build/install/nangor-blast/bin/nangor-blast
endif

.PHONY: all compile build run clean

all: build

compile:
	$(GRADLEW) compileJava

build:
	$(GRADLEW) build

run:
	$(GRADLEW) installDist
	$(RUN_SCRIPT)

clean:
	$(GRADLEW) clean
