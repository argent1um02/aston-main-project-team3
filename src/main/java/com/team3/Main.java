package com.team3;

import com.team3.app.ConsoleMenu;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, Path.of("output.txt")).start();
        }
    }
}
