package br.com.regulei.backend.menstrualrecord.dto;

import br.com.regulei.backend.menstrualrecord.entity.MenstrualRecord;

import java.time.LocalDate;

public class MenstrualRecordResponseDTO {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;

    public MenstrualRecordResponseDTO() {
    }

    public MenstrualRecordResponseDTO(Long id, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
    }


    public static MenstrualRecordResponseDTO fromEntity(MenstrualRecord record){
        return new MenstrualRecordResponseDTO(
                record.getId(),
                record.getStartDate(),
                record.getEndDate()
        );
    }





    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }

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
