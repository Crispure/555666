package com.hotelshare.service;

public interface CreditService {
    
    int CREDIT_THRESHOLD = 60;
    int DEFAULT_CREDIT = 80;
    int MAX_CREDIT = 100;
    int MIN_CREDIT = 0;
    
    int getUserCreditScore(Integer userId);
    
    boolean updateUserCredit(Integer userId, CreditAction action);
    
    boolean updateUserCredit(Integer userId, int delta);
    
    boolean isUserEligibleForMatching(Integer userId);
    
    enum CreditAction {
        COMPLETE_MATCH(5, "完成拼房"),
        CANCEL_MATCH(-5, "取消拼房"),
        POSITIVE_REVIEW(3, "获得好评"),
        NEGATIVE_REVIEW(-5, "获得差评"),
        VERIFIED_REPORT(-20, "被核实违规举报"),
        REPORT_ACCEPTED(5, "举报被采纳"),
        TIMELY_RESPONSE(2, "及时响应"),
        NO_SHOW(-15, "爽约"),
        VERIFIED_SOCIAL_AUTH(5, "完成社交认证");
        
        private final int delta;
        private final String description;
        
        CreditAction(int delta, String description) {
            this.delta = delta;
            this.description = description;
        }
        
        public int getDelta() {
            return delta;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
