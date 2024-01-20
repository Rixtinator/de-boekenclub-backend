package com.boekenclub.boekenclub.controllers.payload;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserInfoResponse {

    private String username;

    public UserInfoResponse(String username) {
        this.username = username;
    }
}
