package br.com.regulei.backend.menstrualrecord.service;

import br.com.regulei.backend.menstrualrecord.dto.MenstrualRecordRequestDTO;
import br.com.regulei.backend.menstrualrecord.dto.MenstrualRecordResponseDTO;
import br.com.regulei.backend.menstrualrecord.entity.MenstrualRecord;
import br.com.regulei.backend.menstrualrecord.repository.MenstrualRecordRepository;
import br.com.regulei.backend.user.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class MenstrualRecordService {
    private final MenstrualRecordRepository recordRepository;


    public MenstrualRecordService(MenstrualRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    //Validando se as datas não estão fora do escopo lógico
    private void validateRecord(Long userId, LocalDate startDate, LocalDate endDate, Long ignoreRecordId) {
        //Se a data de término for antes da data de inicio
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data de término não pode" +
                    "ser anterior à data de início.");
        }

        List<MenstrualRecord> lista = recordRepository.findAllByUserIdOrderByStartDateDesc(userId);

        for (MenstrualRecord item : lista) {
            //Se o ignoreRecord for igual a datação que a pessoa quer mudar, pula ele
            if (ignoreRecordId != null && item.getId().equals(ignoreRecordId)) {
                continue;
            }
            if (endDate == null && item.getEndDate() == null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um registro menstrual em andamento.");
            }
            LocalDate fimNovo;
            if (endDate != null) {
                fimNovo = endDate;
            } else {
                fimNovo = LocalDate.now();
            }
            LocalDate fimExistente;
            if (item.getEndDate() != null) {
                fimExistente = item.getEndDate();
            } else {
                fimExistente = LocalDate.now();
            }

            boolean temSobreposicao = !startDate.isAfter(fimExistente) && !fimNovo.isBefore(item.getStartDate());
            if (temSobreposicao) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "As datas informadas se sobrepõem a um registro existente");
            }
        }
    }
    @Transactional
    public MenstrualRecordResponseDTO create ( User user, MenstrualRecordRequestDTO dto){
        validateRecord(user.getId(), dto.getStartDate(), dto.getEndDate(), null);
        MenstrualRecord novoMenstrualRecord = new MenstrualRecord(dto.getStartDate(), dto.getEndDate(), user);
        MenstrualRecord novoMenstrualRecordSalvo = recordRepository.save(novoMenstrualRecord);
        return MenstrualRecordResponseDTO.fromEntity(novoMenstrualRecordSalvo);
    }

    @Transactional(readOnly = true)
    public List<MenstrualRecordResponseDTO> findAll( User user){
        List<MenstrualRecord> lista = recordRepository.findAllByUserIdOrderByStartDateDesc(user.getId());
        return lista.stream().map(MenstrualRecordResponseDTO::fromEntity).toList();
    }
    @Transactional
    public MenstrualRecordResponseDTO update(User user, Long id, MenstrualRecordRequestDTO dto){
        MenstrualRecord userTemp = recordRepository.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new
                ResponseStatusException(HttpStatus.NOT_FOUND, "Registro menstrual não encontrado."));

        validateRecord(user.getId(), dto.getStartDate(), dto.getEndDate(), id);
        userTemp.setStartDate(dto.getStartDate());
        userTemp.setEndDate(dto.getEndDate());

        MenstrualRecord userSalvo = recordRepository.save(userTemp);
        return MenstrualRecordResponseDTO.fromEntity(userSalvo);
    }

    @Transactional
    public void delete (User user, Long id){
        MenstrualRecord userTemp = recordRepository.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new
                ResponseStatusException(HttpStatus.NOT_FOUND, "Registro menstrual não encontrado"));
        recordRepository.delete(userTemp);
    }

}

