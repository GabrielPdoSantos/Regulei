package br.com.regulei.backend.menstrualrecord.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public class MenstrualRecordRequestDTO {
    @NotNull(message = "A data de início é obrigatória")
    @PastOrPresent(message = "A data de inicio não pode ser futura")
    private LocalDate startDate;
    @PastOrPresent(message = "A data de término não pode ser futura")
    private LocalDate endDate;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
