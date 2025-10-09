package th.co.muangthai.wf4pos.revamp.model.dto;

import java.math.BigDecimal;

public record MstDataConfigDto(
        BigDecimal  dataId,
        String dataValue
) {

}