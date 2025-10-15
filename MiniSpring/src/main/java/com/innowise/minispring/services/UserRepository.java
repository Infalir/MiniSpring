package com.innowise.minispring.services;
import com.innowise.minispring.annotations.Component;
import com.innowise.minispring.interfaces.InitializingBean;

@Component
public class UserRepository implements InitializingBean {
    public String getUserName() {
        return "Ivan Ivanov";
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("UserRepository initialized and ready");
    }
}
