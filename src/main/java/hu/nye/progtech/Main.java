package hu.nye.progtech;

import hu.nye.progtech.logic.MenuController;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(
                System.in,
                StandardCharsets.UTF_8
        )) {
            MenuController menu = new MenuController();
            menu.start(scanner);
        }
    }
}