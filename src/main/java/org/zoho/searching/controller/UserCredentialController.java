package org.zoho.searching.controller;

import org.mindrot.jbcrypt.BCrypt;

import java.util.UUID;

public class UserCredentialController {
    private static UserCredentialController userCredentialController;
    private UserCredentialController(){

    }
    public static UserCredentialController getInstance(){
        if(userCredentialController == null){
            userCredentialController = new UserCredentialController();
        }
        return userCredentialController;
    }
    public boolean isMatchPassword(String userPassword, String hashPassword){
        return BCrypt.checkpw(userPassword, hashPassword);
    }
    public String hashPassword(String password){
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
    public String getUserId(){
        return "USR_"+ UUID.randomUUID().toString().toUpperCase().substring(0,6);
    }

    public boolean checkPasswordStrength(String newPassword) {
        return newPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$");
    }
}
