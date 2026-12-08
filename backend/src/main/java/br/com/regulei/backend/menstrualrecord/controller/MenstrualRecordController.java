package br.com.regulei.backend.menstrualrecord.controller;

import br.com.regulei.backend.menstrualrecord.dto.MenstrualRecordRequestDTO;
import br.com.regulei.backend.menstrualrecord.entity.MenstrualRecord;
import br.com.regulei.backend.menstrualrecord.service.MenstrualRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menstrual-records")
public class MenstrualRecordController {
    MenstrualRecordService menstrualRecordService;

    public MenstrualRecordController(MenstrualRecordService menstrualRecordService) {
        this.menstrualRecordService = menstrualRecordService;
    }


    @PostMapping("/api/v1/menstrual-records")
    public ResponseEntity<MenstrualRecord> create (MenstrualRecordRequestDTO dto){

    }

    @GetMapping("/api/v1/menstrual-records")
    public List<ResponseEntity<MenstrualRecord>> findAll (MenstrualRecordRequestDTO dto){

    }
    @PutMapping("/api/v1/menstrual-records/{id}")
    public ResponseEntity<MenstrualRecord> update (MenstrualRecordRequestDTO dto){

    }
    @DeleteMapping("/api/v1/menstrual-records/{id}")
    public ResponseEntity<MenstrualRecord> delete (MenstrualRecordRequestDTO dto){

    }
}
