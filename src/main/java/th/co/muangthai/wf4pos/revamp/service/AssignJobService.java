package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUser;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUserList;
import th.co.muangthai.wf4pos.revamp.model.dto.ConfAssignRuleUser;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.model.entity.*;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobRequest;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobResponse;
import th.co.muangthai.wf4pos.revamp.service.jpa.LogJobAssignRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.TnsWorkJobRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.*;
import th.co.muangthai.wf4pos.revamp.utils.StopwatchService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.ThaiBuddhistChronology;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class AssignJobService {

    private Logger logger = LogManager.getLogger(AssignJobService.class);

    private final CheckJobAssignListRepository checkJobAssignListRepository;
    private final LogJobAssignRepository logJobAssignRepository;
    private final TnsWorkJobRepository tnsWorkJobRepository;
    private final SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository;
    private final DocEdasRepository docEdasRepository;
    private final TrnsWorkListRepository trnsWorkListRepository;
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;
    private final AssignRoundRobinService assignRoundRobinService;
    private final AssignPoolService assignPoolService;
    private final InfEndrLogFileDetailRepository infEndrLogFileDetailRepository;

    public AssignJobService(CheckJobAssignListRepository checkJobAssignListRepository, LogJobAssignRepository logJobAssignRepository
            , TnsWorkJobRepository tnsWorkJobRepository
            , SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository
            , DocEdasRepository docEdasRepository, TrnsWorkListRepository trnsWorkListRepository
            , ConfAssignRuleUserRepository confAssignRuleUserRepository
            , AssignRoundRobinService assignRoundRobinService, AssignPoolService assignPoolService
            , InfEndrLogFileDetailRepository infEndrLogFileDetailRepository) {
        this.checkJobAssignListRepository = checkJobAssignListRepository;
        this.logJobAssignRepository = logJobAssignRepository;
        this.tnsWorkJobRepository = tnsWorkJobRepository;
        this.schInfEndrLogFileDetailRepository = schInfEndrLogFileDetailRepository;
        this.docEdasRepository = docEdasRepository;
        this.trnsWorkListRepository = trnsWorkListRepository;
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
        this.assignRoundRobinService = assignRoundRobinService;
        this.assignPoolService = assignPoolService;
        this.infEndrLogFileDetailRepository = infEndrLogFileDetailRepository;
    }

    public AssignJobResponse processAssignJob(AssignJobRequest request){

        StopwatchService stws = new StopwatchService("processAssignJob", "AssignJobService");
        stws.logStart(new Object[]{});
        AssignJobResponse response = new AssignJobResponse();

        try {
            String workJobNo = this.generateDataByPattern("yyMMddHHmmss");
            logger.info("Generated workJobNo: {}", workJobNo);

            response.setWorkJobNo(workJobNo);
            response.setJobType(request.getJobType());
            response.setJobChannel(request.getJobChannel());
            response.setMessage("Success.");

            //2.1 query ข้อมูลเพื่อตรวจสอบงานที่ต้องแจก
            List<CheckJobAssignEntity> checkJobAssignList  = checkJobAssignListRepository.findCheckJobAssign(request.getJobType());

            if(!checkJobAssignList.isEmpty()) {
                logger.info("listCheckJobAssign = {}", checkJobAssignList.size());

                //2.2 Save to log_job_assign
                List<LogJobAssignEntity> entities = checkJobAssignList.stream()
                        .map(job -> {
                            LogJobAssignEntity e = new LogJobAssignEntity();
                            e.setWorkJobNo(workJobNo);
                            e.setJobSeq(job.getJobSeq());
                            e.setAssignTypeId(job.getAssignTypeId());
                            e.setJobTypeId(job.getJobTypeId());
                            e.setTeam(job.getTeam());
                            e.setRuleId(job.getRuleId());
                            e.setRuleJobId(job.getRuleJobId());
                            e.setJobChannel(request.getJobChannel());
                            return e;
                        })
                        .toList();
                logJobAssignRepository.saveAll(entities);

                // 3.หยิบข้อมูลจาก log ที่ save เพื่อเข้าเงื่อนไขการแจกงาน
                List<LogJobAssignEntity> logJobAssignList = logJobAssignRepository.findAllByWorkJobNo(workJobNo);
                logger.info("listLogJobAssign = {}", logJobAssignList.size());
                if (!logJobAssignList.isEmpty()) {
                    for (LogJobAssignEntity jobAssign : logJobAssignList) {
                        //3.1.1 save ข้อมูลลง trns_work_job
                        TrnsWorkJobEntity trnsWorkJob = new TrnsWorkJobEntity();
                        trnsWorkJob.setWorkJobNo(workJobNo);
                        trnsWorkJob.setAssignRuleId(String.valueOf(jobAssign.getRuleId()));
                        trnsWorkJob.setRuleJobId(jobAssign.getRuleJobId());
                        trnsWorkJob.setWorkDate(Instant.now());
                        tnsWorkJobRepository.save(trnsWorkJob);


                        // (3.1.2.1) query ข้อมูล งานที่ต้องแจก ---> Query:Worklist
                        List<SchInfEndrLogFileDetailEntity> infEndrLogFileDetailList = schInfEndrLogFileDetailRepository.schInfEndrLogFileDetailList(jobAssign.getTeam(), jobAssign.getJobTypeId());
                        logger.info("listInfEndrLogFileDetail = {}", infEndrLogFileDetailList.size());
                        if (!infEndrLogFileDetailList.isEmpty()) {
                            int count = 0;
                            for (SchInfEndrLogFileDetailEntity infDetail : infEndrLogFileDetailList) {
                                count++;
                                this.saveDataTrnsWorkList(trnsWorkJob.getWorkJobId(), count, infDetail);
                                infEndrLogFileDetailRepository.updateInfEndrLogFileDetailByEndrLogDetailId(infDetail.getEndrLogDetailId(),trnsWorkJob.getWorkJobNo());

                            }
                        }

                        //(1) query ข้อมูล งานที่ต้องแจก ---> Query:AssignGroupData
                        List<WorkListByTask> listAssignGroupData = trnsWorkListRepository.findWorkListByWorkJobId(trnsWorkJob.getWorkJobId());
                        logger.info("listAssignGroupData = {}", listAssignGroupData.size());


                        //3.1.2 ถ้าเป็นการแจกงานแบบ round robin
                        if (jobAssign.getAssignTypeId().intValue() == 1 || jobAssign.getAssignTypeId().intValue() == 3) {
                            //(3.1.2.3) process เตรียมข้อมูลก่อนแจกงาน
                            //--->Query: LastCheckpoing -->หา คนที่ถูกแจกงานล่าสุด ใช้ค่า rule_user_id
                            List<ConfAssignRuleUser> listConfAssignRuleUser = confAssignRuleUserRepository.findConfAssignRuleUser(jobAssign.getRuleId());
                            logger.info("listConfAssignRuleUser = {}", listConfAssignRuleUser.size());
                            if (!listConfAssignRuleUser.isEmpty()) {
                                //--->Query: AssignUser --->หา กลุ่ม user ที่ต้องแจกงาน
                                List<AssignUser> listAssignUser = confAssignRuleUserRepository.findAssignUserByRuleId(jobAssign.getRuleId(), jobAssign.getJobTypeId(), listConfAssignRuleUser.get(0).ruleUserId());
                                logger.info("listAssignUser = {}", listAssignUser.size());

                                if (!listAssignUser.isEmpty() && !listAssignGroupData.isEmpty()) {
                                    //(3.1.2.4) process แจกงาน ใช้ข้อมูลงาน จาก Query:AssignGroupData ไล่ทีละรายการ โดยหยิบ user คนแรกที่จัดเรียงแล้วจาก Query: AssignUser ตาม user_runno
                                    Map<AssignUser, List<WorkListByTask>> result = assignRoundRobinService.assignTaskRoundRobin(listAssignGroupData, listAssignUser);

                                    result.forEach((worker, tasks) -> {
                                        //Update ConfAssignRuleUser
                                        confAssignRuleUserRepository.updateConfAssignRuleUserByRuleUserId(worker.ruleUserId());

                                        //TaskNo All for update
                                        List<String> taskNos = tasks.stream()
                                                .map(WorkListByTask::taskNo)
                                                .toList();

                                        //Update TrnsWorkList
                                        trnsWorkListRepository.updateTrnsWorkListRoundRobin(worker.userId(), taskNos);
                                        //Update InfEndrLogFileDetail
                                        infEndrLogFileDetailRepository.updateInfEndrLogFileDetailBatch(taskNos);
                                    });
                                }
                            }
                        }
                        //3.1.3 ถ้าเป็นการแจกงานแบบ pool
                        else if (jobAssign.getAssignTypeId().intValue() == 2) {
                            //หา กลุ่ม user ที่ต้องแจกงาน
                            List<AssignUserList> listAssignUserList = confAssignRuleUserRepository.findAssignUserListByRuleId(jobAssign.getRuleId(), jobAssign.getJobTypeId());
                            logger.info("listAssignUserList = {}", listAssignUserList.size());
                            if (!listAssignUserList.isEmpty()  && !listAssignGroupData.isEmpty()) {
                                Map<String, List<WorkListByTask>> result  = assignPoolService.assignTaskPool(listAssignGroupData,listAssignUserList);

                                result.forEach((worker, tasks) ->{
                                    //TaskNo All for update
                                    List<String> taskNos = tasks.stream()
                                            .map(WorkListByTask::taskNo)
                                            .toList();

                                    //Update TrnsWorkList
                                    trnsWorkListRepository.updateTrnsWorkListPool(worker, taskNos);
                                    //Update InfEndrLogFileDetail
                                    infEndrLogFileDetailRepository.updateInfEndrLogFileDetailBatch(taskNos);

                                });

                            }
                        }

                    }//end for jobAssign
                }
            }


        } catch (Exception e) {
            stws.logException(e);
            logger.error("Error in processAssignJob: {}", e.getMessage());
        }finally {
            stws.logEnd();
        }

        return response;
    }


    private void saveDataTrnsWorkList(BigDecimal workJobId, int count, SchInfEndrLogFileDetailEntity infDetail){

        try{
            LocalDateTime edasDocDate = null;
            String edasDocStatus = null;
            DocEdasEntity dataDocEdas = docEdasRepository.findByPolicyNo(infDetail.getPolicyNo());
            if (dataDocEdas != null) {
                edasDocDate = dataDocEdas.getUpdDate();
                edasDocStatus = dataDocEdas.getDocStatus();
            }
            //(3.1.2.2) save ข้อมูลที่ได้ลง trns_work_list
            TrnsWorkListEntity trnsWorkList = new TrnsWorkListEntity();
            trnsWorkList.setWorkJobId(workJobId);
            trnsWorkList.setTaskNo(this.generateDataByPattern("yyMMdd")+"_"+infDetail.getClientNo());
            trnsWorkList.setRefTaskNo(String.format("%04d", count));
            trnsWorkList.setPolicyNo(infDetail.getPolicyNo());
            trnsWorkList.setEndrCode(infDetail.getEndrCode());
            trnsWorkList.setEndrEffectiveDate(this.parseToLocalDateTime(infDetail.getEffDate()));
            trnsWorkList.setEndrCreateDate(this.parseToLocalDateTime(infDetail.getPdfDate()));
            trnsWorkList.setTeam(infDetail.getTeam());
            trnsWorkList.setJobAssignDate(null);
            trnsWorkList.setEdasDocDate(edasDocDate);
            trnsWorkList.setEdasDocStatus(edasDocStatus);
            trnsWorkList.setJobStatus("L");
            trnsWorkList.setWorkStatus(null);
            trnsWorkList.setAssigneeId(null);
            trnsWorkList.setAcquirerId(null);
            trnsWorkList.setPriority(infDetail.getPriority());
            trnsWorkList.setEndrLogDetailId(infDetail.getEndrLogDetailId());
            trnsWorkList.setEndrLogFileName(infDetail.getFileName());
            trnsWorkList.setEndrCreateBy(infDetail.getUser400());
            trnsWorkListRepository.save(trnsWorkList);


        }catch (Exception e){
            logger.error("Error in saveDataTrnsWorkList: {}", e.getMessage());
        }

    }

    /**
     * สร้างข้อมูลตามรูปแบบที่กำหนด
     *
     * @param pattern รูปแบบวันที่ เช่น "yyMMddHHmmss"
     * @return วันที่ในรูปแบบที่กำหนด
     */
    public String generateDataByPattern(String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.now().format(formatter);
    }



    /**
     * แปลงวันที่จากสตริงในรูปแบบ "yyyyMMdd" (พ.ศ.) เป็น LocalDateTime
     *
     * @param strDateTh วันที่ในรูปแบบ "yyyyMMdd" (พ.ศ.)
     * @return LocalDateTime ที่แปลงแล้ว หรือ null ถ้าข้อมูลไม่ถูกต้อง
     * @throws IllegalArgumentException ถ้ารูปแบบวันที่ไม่ถูกต้อง
     */
    public LocalDateTime parseToLocalDateTime(String strDateTh) {
        try {
            if (strDateTh == null || strDateTh.isEmpty()) {
                return null;
            }

            DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                    .appendPattern("yyyyMMdd")
                    .toFormatter()
                    .withChronology(ThaiBuddhistChronology.INSTANCE);

            LocalDate date = LocalDate.from(formatter.parse(strDateTh));
            return date.atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException( "Invalid date format, expected yyyyMMdd (B.E.) but got: " + strDateTh
            );
        }
    }









}
