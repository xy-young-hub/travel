package com.resterant.travel.ai.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.security.ProtectionDomain;

/**
 * agent 服务返回的结构。
 * Python 侧返回：is_interrupt / answer / user_money / user_site，
 * threadId 由 Java 侧回填后返回给前端，供追问时复用。
 */
public class AgentResponse {

    /** Python 不返回该字段，由 AiService 填充 */
    @JsonProperty("threadId")
    private String threadId;

    @JsonProperty("is_interrupt")
    private Boolean interrupt;

    @JsonProperty("answer")
    private String answer;
    @JsonProperty("chatId")
    private Long chatId;

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    /** 旅游城市，Python 侧字段名为 user_site */
    @JsonProperty("user_site")
    private String userSite;

    /** 旅游预算（元），Python 侧字段名为 user_money */
    @JsonProperty("user_money")
    private BigDecimal userMoney;

    public String getThreadId() { return threadId; }
    public void setThreadId(String threadId) { this.threadId = threadId; }

    public Boolean getInterrupt() { return interrupt; }
    public void setInterrupt(Boolean interrupt) { this.interrupt = interrupt; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getUserSite() { return userSite; }
    public void setUserSite(String userSite) { this.userSite = userSite; }

    public BigDecimal getUserMoney() { return userMoney; }
    public void setUserMoney(BigDecimal userMoney) { this.userMoney = userMoney; }
}
