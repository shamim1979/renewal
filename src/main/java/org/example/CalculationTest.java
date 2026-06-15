package org.example;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class CalculationTest {

    public BigDecimal calculateRenewalAmount(
            LocalDate submitDate,
            LocalDate renewalUpTo,
            LocalDate enlistedClearanceExpireDate,
            List<GeneralConfigDto> list
    ) {
        List<RenewalSlot> slots = list.stream()
                .filter(gc -> gc.getGroupBy() != null)
                .filter(gc -> !"none".equalsIgnoreCase(gc.getGroupBy()))
                .collect(Collectors.groupingBy(GeneralConfigDto::getGroupBy))
                .values()
                .stream()
                .map(this::toRenewalSlot)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(RenewalSlot::getStartDate))
                .collect(Collectors.toList());

        if (slots.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal vat = renewalVat(list);
        BigDecimal baseRenewalFeeWithVat = addVat(renewalFee(list), vat);

        List<RenewalSlot> adjustedSlots = adjustSlotYears(enlistedClearanceExpireDate, slots);

        RenewalSlot selectedSlot = adjustedSlots.stream()
                .filter(slot -> !submitDate.isBefore(slot.getStartDate())
                        && !submitDate.isAfter(slot.getEndDate()))
                .findFirst()
                .orElse(null);

        if (selectedSlot == null) {
            int renewalUpToYears = renewalUpTo.getYear() - enlistedClearanceExpireDate.getYear();
            return baseRenewalFeeWithVat.multiply(BigDecimal.valueOf(renewalUpToYears));
            //return BigDecimal.ZERO;
        }

        int renewalUpToYears = renewalUpTo.getYear() - enlistedClearanceExpireDate.getYear();

        int slotCoveredYears = selectedSlot.getStartDate().getYear()
                - enlistedClearanceExpireDate.getYear()
                + 1;

        int extraYears = Math.max(0, renewalUpToYears - slotCoveredYears);

        BigDecimal total = addVat(selectedSlot.getRenewalFee(), vat);

        total = total.add(
                baseRenewalFeeWithVat.multiply(BigDecimal.valueOf(extraYears))
        );

        return total;
    }

    private BigDecimal renewalVat(List<GeneralConfigDto> listConfig) {
        Optional<GeneralConfigDto> renewalVatConfig = listConfig.stream().filter(gc -> "renewalvat".equalsIgnoreCase(gc.getFieldName())).findFirst();
        BigDecimal renewalVat = BigDecimal.ZERO;
        if (renewalVatConfig.isPresent()) renewalVat = new BigDecimal(renewalVatConfig.get().getDefaultValue());
        return renewalVat;
    }

    private BigDecimal renewalFee(List<GeneralConfigDto> listConfig) {
        Optional<GeneralConfigDto> baseRenewalConfig = listConfig.stream().filter(gc -> "baserenewalfee".equalsIgnoreCase(gc.getFieldName())).findFirst();
        BigDecimal renewalFee = BigDecimal.ZERO;
        if (baseRenewalConfig.isPresent()) renewalFee = new BigDecimal(baseRenewalConfig.get().getDefaultValue());
        return renewalFee;
    }

    private List<RenewalSlot> adjustSlotYears(
            LocalDate enlistedClearanceExpireDate,
            List<RenewalSlot> slots
    ) {
        int yearDiff = enlistedClearanceExpireDate.getYear()
                - slots.get(0).getStartDate().getYear();

        return slots.stream()
                .map(slot -> new RenewalSlot(
                        slot.getStartDate().plusYears(yearDiff),
                        slot.getEndDate().plusYears(yearDiff),
                        slot.getRenewalFee()
                ))
                .collect(Collectors.toList());
    }

    private RenewalSlot toRenewalSlot(List<GeneralConfigDto> configs) {
        Map<String, GeneralConfigDto> configMap = configs.stream()
                .collect(Collectors.toMap(
                        gc -> gc.getFieldName().toLowerCase(),
                        gc -> gc,
                        (oldValue, newValue) -> newValue
                ));

        if (!configMap.containsKey("startdate")
                || !configMap.containsKey("enddate")
                || !configMap.containsKey("renewalfee")) {
            return null;
        }

        LocalDate startDate = DateUtils.parseDate(configMap.get("startdate").getDefaultValue());
        LocalDate endDate = DateUtils.parseDate(configMap.get("enddate").getDefaultValue());
        BigDecimal renewalFee = toBigDecimal(configMap.get("renewalfee").getDefaultValue());

        return new RenewalSlot(startDate, endDate, renewalFee);
    }

    private BigDecimal toBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(value.trim());
    }

    private BigDecimal addVat(BigDecimal amount, BigDecimal vat) {
        BigDecimal vatAmount = amount.multiply(vat)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return amount.add(vatAmount);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    private static class RenewalSlot {
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal renewalFee;
    }
}


