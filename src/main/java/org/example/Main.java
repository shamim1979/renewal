package org.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        List<GeneralConfigDto> list = getData();
        Calculation calculation = new Calculation();
        LocalDate submitDate = LocalDate.now();
        LocalDate enlistedClearanceExpireDate = LocalDate.now().minusYears(3);
        LocalDate renewUpto = LocalDate.now().plusYears(2);
        BigDecimal vat = BigDecimal.valueOf(15);
        BigDecimal amount = calculation.calculateRenewalAmount(submitDate, enlistedClearanceExpireDate, vat, list);
        System.out.printf(amount.toString());
    }

    public static List<GeneralConfigDto> getData() throws IOException {
        DataReader dataReader = new DataReader();
        return dataReader.readData();
    }
}