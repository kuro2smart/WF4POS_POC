package th.co.muangthai.wf4pos.revamp.model.dto;

import java.math.BigDecimal;

public record JobAssignListProjection(
        Long job_seq,
        BigDecimal assign_type_id,
        String assign_type_name,
        Integer assign_type_priority,
        Integer job_type_id,
        String job_type_code,
        String job_type,
        BigDecimal rule_id,
        String bpm_team,
        String team,
        Integer rule_priority,
        BigDecimal rule_job_id,
        Character job_active_flag

        
) {
}
