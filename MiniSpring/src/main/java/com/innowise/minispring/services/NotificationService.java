package com.innowise.minispring.services;

import com.innowise.minispring.annotations.*;
import com.innowise.minispring.interfaces.*;

@Component
@Scope("prototype")
public class NotificationService implements InitializingBean {

    @Autowired
    private MessageService messageService;

    public void sendNotification(String message) {
        messageService.sendMessage("Notification: " + message);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("NotificationService prototype instance created");
    }
}
