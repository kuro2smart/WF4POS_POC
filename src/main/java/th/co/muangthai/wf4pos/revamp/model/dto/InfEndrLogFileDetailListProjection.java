package th.co.muangthai.wf4pos.revamp.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InfEndrLogFileDetailListProjection(
            BigDecimal endrLogDetailId,
            BigDecimal endrLogId,
            String fileName,
            String docType,
            String urlPdf,
            String policyNo,
            String clientNo,
            String clientName,
            LocalDateTime pdfDate,
            LocalDateTime effDate,
            String endrCode,
            String team,
            String birthDate,
            String pdfrec,
            String user400,
            String validateFlag,
            String wfFlag,
            String endrDesc,
            String flag,
            BigDecimal priority,
            BigDecimal jobTypeId
) {

}
