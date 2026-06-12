package org.example;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Calculation {

    public BigDecimal calculateRenewalAmount(
            LocalDate submitDate,
            LocalDate enlistedClearanceExpireDate,
            BigDecimal globalVat,
            List<GeneralConfigDto> list
    ) {
        List<RenewalSlot> originalSlots = list.stream()
                .filter(gc -> gc.getGroupBy() != null)
                .filter(gc -> !"none".equalsIgnoreCase(gc.getGroupBy()))
                .collect(Collectors.groupingBy(GeneralConfigDto::getGroupBy))
                .values()
                .stream()
                .map(this::toRenewalSlot)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(RenewalSlot::getStartDate))
                .collect(Collectors.toList());

        if (originalSlots.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<RenewalSlot> adjustedSlots = adjustSlotYears(enlistedClearanceExpireDate, originalSlots);
        RenewalSlot lastSlot = adjustedSlots.get(adjustedSlots.size() - 1);

        for (RenewalSlot slot : adjustedSlots) {
            if (DateUtils.isBetween(submitDate, slot.startDate, slot.getEndDate())) {
                return addVat(slot.getRenewalFee(), globalVat);
            }
        }

        if (enlistedClearanceExpireDate.getYear() < submitDate.getYear()) {
            return addVat(lastSlot.getRenewalFee(), globalVat);
        }

        if (submitDate.isAfter(lastSlot.getStartDate())) {
            return addVat(lastSlot.getRenewalFee(), globalVat);
        }

        return BigDecimal.ZERO;
    }

    private List<RenewalSlot> adjustSlotYears(LocalDate enlistedClearanceExpireDate, List<RenewalSlot> slots) {
        int numYears = enlistedClearanceExpireDate.getYear() - slots.get(0).startDate.getYear();

        for (RenewalSlot slot : slots) {
            slot.setStartDate(slot.getStartDate().plusYears(numYears));
            slot.setEndDate(slot.getEndDate().plusYears(numYears));
        }
        return slots;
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


