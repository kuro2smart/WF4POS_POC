package th.co.muangthai.wf4pos.revamp.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public final class ErrorForm { // Use final for immutability
    private String message;
    private String field;
}