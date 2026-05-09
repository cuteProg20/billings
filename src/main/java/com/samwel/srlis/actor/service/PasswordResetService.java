package com.samwel.srlis.actor.service;

import org.springframework.stereotype.Service;


public interface PasswordResetService {
    void sendResetLink(String email) throws Exception;
    void resetPassword(String token, String newPassword);
}
