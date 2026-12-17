package com.ciric.bean;

public class TokenBean {
    private String pkx;
    private String pky;
    private String loginContextToken;

    public String getPkx() {
        return pkx;
    }

    public void setPkx(String pkx) {
        this.pkx = pkx;
    }

    public String getPky() {
        return pky;
    }

    public void setPky(String pky) {
        this.pky = pky;
    }

    public String getLoginContextToken() {
        return loginContextToken;
    }

    public void setLoginContextToken(String loginContextToken) {
        this.loginContextToken = loginContextToken;
    }
}
