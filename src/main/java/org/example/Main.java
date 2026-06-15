package org.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        List<GeneralConfigDto> list = getData();
        Calculation calculation = new Calculation();
        CalculationTest calculationTest = new CalculationTest();
        LocalDate submitDate =
                LocalDate.now()
                        .plusYears(0)
                        .withMonth(6)
                        .withDayOfMonth(12);


        LocalDate enlistedClearanceExpireDate =
                LocalDate.now()
                        .plusYears(3)
                        .withDayOfMonth(30);
        LocalDate renewalUpTo =
                LocalDate.now()
                        .plusYears(5)
                        .withMonth(6)
                        .withDayOfMonth(30);
        //BigDecimal amount = calculation.calculateRenewalAmount(submitDate, renewalUpTo, enlistedClearanceExpireDate, list);
        BigDecimal amount = calculationTest.calculateRenewalAmount(submitDate, renewalUpTo, enlistedClearanceExpireDate, list);
        System.err.println("submitDate: " + submitDate);
        System.err.println("Current Enlistment Validity:  " + enlistedClearanceExpireDate);
        System.err.println("New Enlistment Validity: " + renewalUpTo);
        System.err.println("amount: "+ amount.toString());
    }

    public static List<GeneralConfigDto> getData() throws IOException {
        DataReader dataReader = new DataReader();
        return dataReader.readData();
    }
}