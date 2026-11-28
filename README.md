# Player - Java Media Player

A desktop media player with a graphical interface, built in Java using Swing and the vlcj library (a Java wrapper for VLC).

## Features
- Play video and audio files
- (Edit this list to match your app: play/pause, stop, volume, seek bar, playlist, etc.)

## Requirements
- Java JDK 17 or newer
- 64-bit [VLC media player](https://www.videolan.org/vlc/) installed (vlcj needs VLC's native libraries)
- Libraries (place in a `library` folder next to the jar):
  - vlcj 4.8.3
  - vlcj-natives 4.8.3
  - jna 5.14.0
  - jna-platform 5.14.0
  - slf4j-api 2.0.3

## How to Compile and Run

Compile:
    javac -cp "library/*" Player.java

Run:
    java -cp ".;library/*" Player

## Executable
A Windows executable (`Player.exe`) is available in zip format. Extract the zip and double-click `Player.exe`. 64-bit VLC must be installed.

## Project Files
- `Player.java` - main source code
- `MANIFEST.MF` - jar manifest (Main-Class and Class-Path)

