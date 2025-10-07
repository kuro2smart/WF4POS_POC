package th.co.muangthai.wf4pos.revamp.model.dto;


import java.math.BigDecimal;

public record AssignUser(
        Long  userRunno,
        String userId,
        BigDecimal ruleUserId
) {

}
