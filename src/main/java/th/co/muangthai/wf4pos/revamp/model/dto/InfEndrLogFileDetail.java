package th.co.muangthai.wf4pos.revamp.model.dto;


import java.math.BigDecimal;

public record InfEndrLogFileDetail(
        BigDecimal endrLogDetailId,
        BigDecimal endrLogId,
        String fileName,
        String docType,
        String urlPdf,
        String policyNo,
        String clientNo,
        String clientName,
        String pdfDate,
        String effDate,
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
