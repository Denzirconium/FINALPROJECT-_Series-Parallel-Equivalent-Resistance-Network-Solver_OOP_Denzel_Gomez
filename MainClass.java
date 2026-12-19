/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package main.pkgclass;

import java.util.Scanner;

/**
 *
 * @author Zhel
 */
public class MainClass {

     private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(" Series & Parallel Equivalent Resistance Network Solver ");

        ResistorNetwork net = buildNetwork();
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println(" ==MENU== ");
            System.out.println("1. Show equivalent resistance and totals");
            System.out.println("2. Show branch current / voltage drop breakdown");
            System.out.println("3. Sweep source voltage (table)");
            System.out.println("4. Sweep one resistor's value (table)");
            System.out.println("5. Edit one resistor");
            System.out.println("6. Change source voltage");
            System.out.println("7. Switch SERIES <-> PARALLEL");
            System.out.println("8. Build a new network");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1:
                    showSummary(net);
                    break;
                case 2:
                    showBreakdown(net);
                    break;
                case 3:
                    sweepVoltage(net);
                    break;
                case 4:
                    sweepResistor(net);
                    break;
                case 5:
                    int idx = readInt("Which resistor number (1-" + net.getResistorCount() + ")? ");
                    net.setResistor(idx - 1, readDouble("New value (Ohms): "));
                    break;
                case 6:
                    net.setSourceVoltage(readDouble("New source voltage (V): "));
                    break;
                case 7:
                    net.setMode(net.getMode().equals(ResistorNetwork.SERIES)
                            ? ResistorNetwork.PARALLEL : ResistorNetwork.SERIES);
                    System.out.println("Mode is now " + net.getMode() + ".");
                    break;
                case 8:
                    net = buildNetwork();
                    break;
                case 0:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Enter a number from the menu.");
            }
        }
    }

    // Network creation 
    private static ResistorNetwork buildNetwork() {
        System.out.print("Connection type (SERIES or PARALLEL): ");
        String mode = sc.nextLine().trim();
        double vs = readDouble("Source voltage (V): ");
        int n = readInt("Number of resistors: ");
        while (n < 1 || n > 20) {
            System.out.println("Error: Enter between 1 and 20 resistors.");
            n = readInt("Number of resistors: ");
        }
        double[] bank = new double[n];
        for (int i = 0; i < n; i++) {
            bank[i] = readDouble("R" + (i + 1) + " (Ohms): ");
        }
        return new ResistorNetwork(vs, mode, bank);
    }

    //  Output screens 
    private static void showSummary(ResistorNetwork net) {
        System.out.println();
        System.out.println("Mode                 : " + net.getMode());
        System.out.printf("Source voltage       : %.3f V%n", net.getSourceVoltage());
        System.out.printf("Equivalent Req       : %.3f Ohms%n", net.getEquivalentResistance());
        System.out.printf("Total current        : %.6f A (%.3f mA)%n",
                net.getTotalCurrent(), net.getTotalCurrent() * 1000);
        System.out.printf("Total power          : %.6f W%n", net.getTotalPower());
        System.out.printf("Hottest resistor     : R%d (%.6f W)%n",
                net.getHottestResistorIndex() + 1, net.getPower(net.getHottestResistorIndex()));
        System.out.printf("Req if wired %-8s: %.3f Ohms%n",
                net.getMode().equals(ResistorNetwork.SERIES) ? "PARALLEL" : "SERIES",
                net.getEquivalentResistanceIfOtherMode());
        System.out.println("KVL/KCL check        : " + (net.verifyConservation() ? "PASS" : "FAIL"));
    }

    private static void showBreakdown(ResistorNetwork net) {
        System.out.println();
        System.out.println("Mode: " + net.getMode() + "   Vs = " + net.getSourceVoltage() + " V");
        System.out.printf("%-6s %14s %14s %16s %14s%n",
                "Res", "R (Ohms)", "V drop (V)", "Current (mA)", "Power (mW)");
        for (int i = 0; i < net.getResistorCount(); i++) {
            System.out.printf("R%-5d %14.3f %14.4f %16.4f %14.4f%n",
                    i + 1,
                    net.getResistor(i),
                    net.getVoltageDrop(i),
                    net.getBranchCurrent(i) * 1000,
                    net.getPower(i) * 1000);
        }
        System.out.printf("%-6s %14.3f %14.4f %16.4f %14.4f%n",
                "TOTAL", net.getEquivalentResistance(), net.getSourceVoltage(),
                net.getTotalCurrent() * 1000, net.getTotalPower() * 1000);
    }

    // ---------- Parametric sweeps ----------
    // Sweep 1: source voltage array against the current network
    private static void sweepVoltage(ResistorNetwork net) {
        double start = readDouble("Start voltage (V): ");
        double stop = readDouble("Stop voltage (V): ");
        int steps = readInt("Number of steps: ");
        if (steps < 1 || stop < start) {
            System.out.println("Error: Need steps >= 1 and stop >= start.");
            return;
        }

        double[] volts = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            volts[i] = start + (stop - start) * i / steps;
        }

        ResistorNetwork temp = new ResistorNetwork(net.getSourceVoltage(), net.getMode(), net.getResistors());
        System.out.println();
        System.out.println("Req = " + String.format("%.3f", temp.getEquivalentResistance()) + " Ohms (" + temp.getMode() + ")");
        System.out.printf("%12s %16s %14s%n", "Vs (V)", "I total (mA)", "P total (mW)");
  
        for (double v : volts) {
            temp.setSourceVoltage(v);
            System.out.printf("%12.3f %16.4f %14.4f%n",
                    v, temp.getTotalCurrent() * 1000, temp.getTotalPower() * 1000);
        }
    }

    // Sweep 2: vary one resistor, watch Req and current respond
    private static void sweepResistor(ResistorNetwork net) {
        int idx = readInt("Which resistor to sweep (1-" + net.getResistorCount() + ")? ") - 1;
        if (idx < 0 || idx >= net.getResistorCount()) {
            System.out.println("Error: Resistor number out of range.");
            return;
        }
        double start = readDouble("Start value (Ohms): ");
        double stop = readDouble("Stop value (Ohms): ");
        int steps = readInt("Number of steps: ");
        if (start <= 0 || stop < start || steps < 1) {
            System.out.println("Error: Need start > 0, stop >= start, and steps >= 1.");
            return;
        }

        double[] values = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            values[i] = start + (stop - start) * i / steps;
        }

        ResistorNetwork temp = new ResistorNetwork(net.getSourceVoltage(), net.getMode(), net.getResistors());
        System.out.println();
        System.out.println("Sweeping R" + (idx + 1) + " (" + temp.getMode() + ", Vs = " + temp.getSourceVoltage() + " V)");
        System.out.printf("%14s %16s %16s %14s%n", "R" + (idx + 1) + " (Ohms)", "Req (Ohms)", "I total (mA)", "V on R (V)");
        for (double r : values) {
            temp.setResistor(idx, r);
            System.out.printf("%14.3f %16.3f %16.4f %14.4f%n",
                    r, temp.getEquivalentResistance(), temp.getTotalCurrent() * 1000, temp.getVoltageDrop(idx));
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a whole number.");
            }
        }
    }
}