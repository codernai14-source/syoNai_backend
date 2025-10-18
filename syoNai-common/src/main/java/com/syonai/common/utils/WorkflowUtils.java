package com.syonai.common.utils;

import com.syonai.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 工作流工具类
 * 通过Feign客户端调用workflow模块接口
 *
 * @author syoNai
 * @since 2024-01-01
 */
public class WorkflowUtils {
    
    private static WorkflowFeignClient workflowFeignClient;
    
    /**
     * 设置工作流Feign客户端
     */
    public static void setWorkflowFeignClient(WorkflowFeignClient client) {
        WorkflowUtils.workflowFeignClient = client;
    }
    
    /**
     * 提交审批
     *
     * @param processKey 流程定义键
     * @param businessKey 业务键
     * @param variables 流程变量
     * @return 流程实例ID
     */
    public static R<String> submitForApproval(String processKey, String businessKey, Map<String, Object> variables) {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.submitForApproval(processKey, businessKey, variables);
    }

    /**
     * 审批通过
     *
     * @param taskId 任务ID
     * @param variables 流程变量
     */
    public static R<Void> approveTask(String taskId, Map<String, Object> variables) {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.approveTask(taskId, variables);
    }

    /**
     * 审批驳回
     *
     * @param taskId 任务ID
     * @param comment 驳回原因
     */
    public static R<Void> rejectTask(String taskId, String comment) {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.rejectTask(taskId, comment);
    }

    /**
     * 撤回审批
     *
     * @param processInstanceId 流程实例ID
     */
    public static R<Void> withdrawTask(String processInstanceId) {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.withdrawTask(processInstanceId);
    }

    /**
     * 获取当前用户待办任务
     *
     * @return 任务列表
     */
    public static R<Object> getPendingTasks() {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.getPendingTasks();
    }

    /**
     * 获取当前用户已办任务
     *
     * @return 任务列表
     */
    public static R<Object> getCompletedTasks() {
        if (workflowFeignClient == null) {
            return R.fail("工作流服务未初始化");
        }
        return workflowFeignClient.getCompletedTasks();
    }
    
    /**
     * 工作流Feign客户端接口
     */
    @FeignClient(name = "syoNai-workflow", contextId = "workflowFeignClient")
    public interface WorkflowFeignClient {
        
        @PostMapping("/workflow/api/submit")
        R<String> submitForApproval(@RequestParam("processKey") String processKey, 
                                   @RequestParam("businessKey") String businessKey,
                                   @RequestBody Map<String, Object> variables);
        
        @PostMapping("/workflow/api/approve")
        R<Void> approveTask(@RequestParam("taskId") String taskId,
                           @RequestBody Map<String, Object> variables);
        
        @PostMapping("/workflow/api/reject")
        R<Void> rejectTask(@RequestParam("taskId") String taskId,
                          @RequestParam("comment") String comment);
        
        @PostMapping("/workflow/api/withdraw")
        R<Void> withdrawTask(@RequestParam("processInstanceId") String processInstanceId);
        
        @GetMapping("/workflow/api/pendingTasks")
        R<Object> getPendingTasks();
        
        @GetMapping("/workflow/api/completedTasks")
        R<Object> getCompletedTasks();
    }
}