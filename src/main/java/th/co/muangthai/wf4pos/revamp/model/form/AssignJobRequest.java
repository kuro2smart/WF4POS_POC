package th.co.muangthai.wf4pos.revamp.model.form;

public class AssignJobRequest {

    private String jobType;
    private String jobChannel;

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getJobChannel() {
        return jobChannel;
    }

    public void setJobChannel(String jobChannel) {
        this.jobChannel = jobChannel;
    }
}
