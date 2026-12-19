/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.pkgclass;

/**
 *
 * @author Zhel
 */
public class ResistorNetwork {
 public static final String SERIES = "SERIES";
    public static final String PARALLEL = "PARALLEL";

    // 1. Private encapsulated attributes
    private double[] resistors;     // resistor bank in Ohms
    private double sourceVoltage;   // DC source in Volts
    private String mode;            // SERIES or PARALLEL

    // 2. Constructors
    // Default constructor: 3 x 1 kOhm in series on a 5 V source
    public ResistorNetwork() {
        this(5.0, SERIES, new double[]{1000.0, 1000.0, 1000.0});
    }

    // Parameterized constructor: routes everything through validated setters
    public ResistorNetwork(double sourceVoltage, String mode, double[] resistors) {
        setSourceVoltage(sourceVoltage);
        setMode(mode);
        setResistors(resistors);
    }

    // 3. Validated mutators (Setters)
    public void setSourceVoltage(double sourceVoltage) {
        if (Double.isNaN(sourceVoltage) || Double.isInfinite(sourceVoltage) || sourceVoltage < 0) {
            System.out.println("Error: Source voltage cannot be negative or invalid. Defaulting to 5.0 V.");
            this.sourceVoltage = 5.0;
        } else {
            this.sourceVoltage = sourceVoltage;
        }
    }

    public void setMode(String mode) {
        if (mode != null && mode.equalsIgnoreCase(SERIES)) {
            this.mode = SERIES;
        } else if (mode != null && mode.equalsIgnoreCase(PARALLEL)) {
            this.mode = PARALLEL;
        } else {
            System.out.println("Error: Mode must be SERIES or PARALLEL. Defaulting to SERIES.");
            this.mode = SERIES;
        }
    }

    // Replaces the whole bank. Rejects null/empty arrays and any value <= 0.
    public void setResistors(double[] resistors) {
        if (resistors == null || resistors.length == 0) {
            System.out.println("Error: Resistor bank cannot be empty. Defaulting to 3 x 1000 Ohms.");
            this.resistors = new double[]{1000.0, 1000.0, 1000.0};
            return;
        }
        double[] copy = new double[resistors.length];
        for (int i = 0; i < resistors.length; i++) {
            if (Double.isNaN(resistors[i]) || Double.isInfinite(resistors[i]) || resistors[i] <= 0) {
                System.out.println("Error: R" + (i + 1) + " must be positive. Defaulting to 1000 Ohms.");
                copy[i] = 1000.0;
            } else {
                copy[i] = resistors[i];
            }
        }
        this.resistors = copy; // defensive copy keeps the array encapsulated
    }

    // Replaces one resistor (index is 0-based)
    public void setResistor(int index, double value) {
        if (index < 0 || index >= resistors.length) {
            System.out.println("Error: Resistor index out of range (1 to " + resistors.length + ").");
            return;
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            System.out.println("Error: Resistance must be positive. R" + (index + 1) + " unchanged.");
            return;
        }
        resistors[index] = value;
    }

    // 4. Accessors (Getters)
    public double getSourceVoltage() {
        return sourceVoltage;
    }

    public String getMode() {
        return mode;
    }

    public int getResistorCount() {
        return resistors.length;
    }

    public double getResistor(int index) {
        if (index < 0 || index >= resistors.length) {
            System.out.println("Error: Resistor index out of range (1 to " + resistors.length + ").");
            return 0.0;
        }
        return resistors[index];
    }

    public double[] getResistors() {
        return resistors.clone(); // return a copy, never the private array
    }

    // 5. Behavioral & computational methods

    // Method 1: Equivalent resistance Req (series: sum, parallel: 1 / sum(1/R))
    public double getEquivalentResistance() {
        if (mode.equals(SERIES)) {
            double sum = 0.0;
            for (double r : resistors) {
                sum += r;
            }
            return sum;
        }
        double inverseSum = 0.0;
        for (double r : resistors) {
            inverseSum += 1.0 / r;
        }
        return 1.0 / inverseSum;
    }

    // Method 2: Total source current I = V / Req
    public double getTotalCurrent() {
        return sourceVoltage / getEquivalentResistance();
    }

    // Method 3: Voltage drop across resistor i
    //   Series:   Vi = I * Ri      Parallel: Vi = Vs
    public double getVoltageDrop(int index) {
        if (index < 0 || index >= resistors.length) {
            System.out.println("Error: Resistor index out of range (1 to " + resistors.length + ").");
            return 0.0;
        }
        if (mode.equals(SERIES)) {
            return getTotalCurrent() * resistors[index];
        }
        return sourceVoltage;
    }

    // Method 4: Branch (resistor) current Ii
    //   Series: Ii = I      Parallel: Ii = Vs / Ri
    public double getBranchCurrent(int index) {
        if (index < 0 || index >= resistors.length) {
            System.out.println("Error: Resistor index out of range (1 to " + resistors.length + ").");
            return 0.0;
        }
        if (mode.equals(SERIES)) {
            return getTotalCurrent();
        }
        return sourceVoltage / resistors[index];
    }

    // Method 5: Power dissipated in resistor i, Pi = Vi * Ii
    public double getPower(int index) {
        return getVoltageDrop(index) * getBranchCurrent(index);
    }

    // Method 6: Total power delivered by the source, P = Vs * I
    public double getTotalPower() {
        return sourceVoltage * getTotalCurrent();
    }

    // Method 7: Largest power rating needed (index of the hottest resistor)
    public int getHottestResistorIndex() {
        int best = 0;
        for (int i = 1; i < resistors.length; i++) {
            if (getPower(i) > getPower(best)) {
                best = i;
            }
        }
        return best;
    }

    // Method 8: Check for the engineering self-test (KVL for series, KCL for parallel)
    //   Series:   sum of voltage drops == Vs
    //   Parallel: sum of branch currents == total current
    public boolean verifyConservation() {
        double tolerance = 1e-9;
        double sum = 0.0;
        if (mode.equals(SERIES)) {
            for (int i = 0; i < resistors.length; i++) {
                sum += getVoltageDrop(i);
            }
            return Math.abs(sum - sourceVoltage) <= tolerance * Math.max(1.0, sourceVoltage);
        }
        for (int i = 0; i < resistors.length; i++) {
            sum += getBranchCurrent(i);
        }
        double total = getTotalCurrent();
        return Math.abs(sum - total) <= tolerance * Math.max(1.0, total);
    }

    // Method 9: Equivalent resistance if the SAME bank were wired the other way
    public double getEquivalentResistanceIfOtherMode() {
        ResistorNetwork other = new ResistorNetwork(sourceVoltage,
                mode.equals(SERIES) ? PARALLEL : SERIES, resistors);
        return other.getEquivalentResistance();
    }
}
