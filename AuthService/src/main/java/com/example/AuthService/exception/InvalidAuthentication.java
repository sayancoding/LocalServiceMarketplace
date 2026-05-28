package com.example.AuthService.exception;

public class InvalidAuthentication extends RuntimeException{
    public InvalidAuthentication(String msg){
        super(msg);
    }
}
