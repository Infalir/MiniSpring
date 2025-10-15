package com.innowise.minispring;

import com.innowise.minispring.application.MiniApplicationContext;
import com.innowise.minispring.services.MessageService;
import com.innowise.minispring.services.NotificationService;

public class Main {
    public static void main(String[] args) {
        MiniApplicationContext context = new MiniApplicationContext("com.innowise.minispring");
        MessageService messageService = context.getBean(MessageService.class);
        messageService.sendMessage("Hello from the application");

        NotificationService notification1 = context.getBean(NotificationService.class);
        NotificationService notification2 = context.getBean(NotificationService.class);
        notification1.sendNotification("First notification");
        notification2.sendNotification("Second notification");
        System.out.println("Are notification instances the same? " + (notification1 == notification2));

        System.out.println("\nAll stored beans in context:");
        context.getAllBeans().forEach((class1, bean) -> {
            System.out.println(class1.getSimpleName() + ": " + bean);
        });
    }
}