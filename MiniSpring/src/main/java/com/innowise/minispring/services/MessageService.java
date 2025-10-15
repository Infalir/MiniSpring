package com.innowise.minispring.services;

import com.innowise.minispring.annotations.*;
import com.innowise.minispring.interfaces.*;

@Component
@Scope("singleton")
public class MessageService implements InitializingBean {

    @Autowired
    private UserRepository userRepository;

    public void sendMessage(String message) {
        String userName = userRepository.getUserName();
        System.out.println("Sending message to " + userName + ": " + message);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("MessageService dependencies injected and ready");
    }
}
