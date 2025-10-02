package th.co.muangthai.wf4pos.revamp.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WorkListProjection(
        BigDecimal workListId,
        BigDecimal workJobId,
        String taskNo,
        String refTaskNo,
        String policyNo,
        String endrCode,
        LocalDateTime endrEffectiveDate,
        LocalDateTime endrCreateDate,
        String team,
        LocalDateTime jobAssignDate,
        LocalDateTime edasDocDate,
        String edasDocStatus,
        String jobStatus,
        String workStatus,
        String assigneeId,
        String acquirerId,
        BigDecimal priority,
        BigDecimal endrLogDetailId,
        String endrLogFileName,
        String endrCreateBy,
        String endrDesc,
        String flag,
        BigDecimal jobTypeId,
        BigDecimal endrLogId,
        String fileName,
        String docType,
        String urlPdf,
        String clientNo,
        String clientName,
        String pdfDate,
        String effDate,
        String birthDate,
        String pdfrec,
        String user400,
        String validateFlag,
        String wfFlag,
        LocalDateTime createDate,
        String createBy
) {

}
