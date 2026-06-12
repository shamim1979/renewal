package org.example;

import lombok.Data;

@Data
public class GeneralConfigDto {
    private String purpose;
    private String labelName;
    private String fieldName;
    private String fieldType;
    private String fieldValue;
    private String groupBy;
    private String defaultValue;
    private String dbFieldName;
    private Boolean isAdminAccessOnly;
    private Boolean required;
}
