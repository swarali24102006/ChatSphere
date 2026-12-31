package com.example.ChatSphereX.Controller;

import com.example.ChatSphereX.Entity.Message;
import com.example.ChatSphereX.Service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController
{
    @Autowired
    private MessageService messageService;

    @GetMapping("/{user1}/{user2}")
    public List<Message> getConversation(@PathVariable String user1,@PathVariable String user2)
    {
        return messageService.getConversation(user1,user2);



    }
}
