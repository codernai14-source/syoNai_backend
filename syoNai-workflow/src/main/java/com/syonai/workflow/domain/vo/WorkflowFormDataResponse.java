package com.syonai.workflow.domain.vo;

import java.util.Map;

/**
 * 工作流表单数据响应对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
public class WorkflowFormDataResponse {
    
    /**
     * 表单数据
     */
    private Map<String, Object> formData;
    
    public WorkflowFormDataResponse() {
    }
    
    public WorkflowFormDataResponse(Map<String, Object> formData) {
        this.formData = formData;
    }
    
    public Map<String, Object> getFormData() {
        return formData;
    }
    
    public void setFormData(Map<String, Object> formData) {
        this.formData = formData;
    }
}