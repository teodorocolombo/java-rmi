package br.edu.utfpr;

import java.util.Scanner;

public class InputReader {

    private final Scanner scanner;

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public char readLaunchType() {
        System.out.print("Select the type of launch: S - server, C - client: ");
        return scanner.nextLine().trim().toUpperCase().charAt(0);
    }

    public char readOperation() {
        System.out.print("Enter operation (C, R, U, D): ");
        return scanner.nextLine().trim().toUpperCase().charAt(0);
    }

    public String readProductName() {
        System.out.print("Enter product name: ");
        return scanner.nextLine().trim();
    }

    public float readFloat(String prompt) {
        System.out.printf("Enter %s: ", prompt);
        while (!scanner.hasNextFloat()) {
            System.out.printf("Invalid input. Please enter a number for %s: ", prompt);
            scanner.next();
        }
        float value = scanner.nextFloat();
        scanner.nextLine();
        return value;
    }
}