package com.ciric.bean;

public class InputUpLoadRequest {
    private String optype;
    private String pawnids;

    private String orgId;
    private String userId;
    private String username;

    public String getOptype() {
        return optype;
    }

    public void setOptype(String optype) {
        this.optype = optype;
    }

    public String getPawnids() {
        return pawnids;
    }

    public void setPawnids(String pawnids) {
        this.pawnids = pawnids;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String toString() {
        return "optype:" + optype + " pawnids:" + pawnids + " orgId:" + orgId + " userId:" + userId + "" +
                " username:" + username;
    }
}
