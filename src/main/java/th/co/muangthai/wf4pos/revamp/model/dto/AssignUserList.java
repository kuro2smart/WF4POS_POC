package th.co.muangthai.wf4pos.revamp.model.dto;



public record AssignUserList(
        Integer  userRunno,
        String userid // <— เก็บเป็น comma-separated string
) {

}
