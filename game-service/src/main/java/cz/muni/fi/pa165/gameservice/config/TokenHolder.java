package cz.muni.fi.pa165.gameservice.config;

import org.springframework.stereotype.Component;

@Component
public class TokenHolder {

    private volatile String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
