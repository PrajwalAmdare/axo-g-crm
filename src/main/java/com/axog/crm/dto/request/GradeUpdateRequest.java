package com.axog.crm.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;
import javax.validation.constraints.*;

@Data
public class GradeUpdateRequest {

    @Min(value = 0, message = "Grade min is 0")
    @Max(value = 5, message = "Grade max is 5")
    private Integer grade;

    @Size(max = 20, message = "Grade label must be at most 20 characters")
    private String gradeLabel;

    private String reason; // logged to audit

    @JsonSetter("grade")
    public void setGrade(Object val) {
        if (val == null) {
            this.grade = null;
            return;
        }
        if (val instanceof Number) {
            this.grade = ((Number) val).intValue();
            return;
        }
        String str = val.toString().trim();
        if (str.isEmpty()) {
            this.grade = null;
            return;
        }
        try {
            this.grade = Integer.parseInt(str);
        } catch (NumberFormatException e) {
            this.gradeLabel = str;
            this.grade = mapLabelToStars(str);
        }
    }

    public static int mapLabelToStars(String label) {
        if (label == null) return 0;
        switch (label.trim().toUpperCase()) {
            case "A+":
            case "A":
                return 5;
            case "B+":
            case "B":
                return 4;
            case "C+++":
                return 3;
            case "C++":
                return 2;
            case "C+":
            case "C":
                return 1;
            case "D":
            default:
                return 0;
        }
    }
}
