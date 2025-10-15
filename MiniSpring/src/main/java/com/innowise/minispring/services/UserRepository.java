package com.innowise.minispring.services;
import com.innowise.minispring.annotations.Component;

@Component
public class UserRepository {
    public String getUserName() {
        return "Ivan Ivanov";
    }

    public void init() {
        System.out.println("UserRepository initialized");
    }
}
