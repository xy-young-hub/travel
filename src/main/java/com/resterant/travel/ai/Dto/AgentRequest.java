package com.resterant.travel.ai.Dto;

public class AgentRequest {
    private String threadId;
    private String userPlan;

    public String getThreadId() { return threadId; }
    public void setThreadId(String threadId) { this.threadId = threadId; }

    public String getUserPlan() { return userPlan; }
    public void setUserPlan(String userPlan) { this.userPlan = userPlan; }
}