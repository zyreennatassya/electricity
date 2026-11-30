package com.example.electricity;

public class BillCalculator {

    public static double calculateTotalCharges(int units) {
        double total = 0;
        int remaining = units;

        int block1 = Math.min(remaining, 200);
        total += block1 * 0.218;
        remaining -= block1;

        int block2 = Math.min(remaining, 100);
        total += block2 * 0.334;
        remaining -= block2;

        int block3 = Math.min(remaining, 300);
        total += block3 * 0.516;
        remaining -= block3;

        total += remaining * 0.546;

        return total;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100);
    }
}
