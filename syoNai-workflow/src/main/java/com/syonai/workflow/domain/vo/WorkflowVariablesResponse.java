package com.syonai.workflow.domain.vo;

import java.util.Map;

/**
 * 工作流变量响应对象
 *
 * @author syoNai
 * @since 2024-01-01
 */
public class WorkflowVariablesResponse {
    
    /**
     * 变量数据
     */
    private Map<String, Object> variables;
    
    public WorkflowVariablesResponse() {
    }
    
    public WorkflowVariablesResponse(Map<String, Object> variables) {
        this.variables = variables;
    }
    
    public Map<String, Object> getVariables() {
        return variables;
    }
    
    public void setVariables(Map<String, Object> variables) {
        this.variables = variables;
    }
}