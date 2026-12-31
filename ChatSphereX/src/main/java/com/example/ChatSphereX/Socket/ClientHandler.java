package com.example.ChatSphereX.Socket;

import com.example.ChatSphereX.Service.MessageService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler extends Thread
{
    private Socket socket;
    private MessageService messageService;
    private PrintWriter output;
    private String username;
    public ClientHandler(Socket socket,MessageService messageService)
    {
        this.socket = socket;
        this.messageService = messageService;
    }

    public void run()
    {
        try
        {
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(),true);

            username = input.readLine();
            System.out.println(username +" Connected");
            ChatServer.broadcast(username+" joined the chat");
            ChatServer.updateOnlineUsers();
            String message;
            while((message = input.readLine())!=null)
            {
                if(message.equalsIgnoreCase("bye"))
                {
                    break;
                }

                if(message.equalsIgnoreCase("/users"))
                {
                    sendMessage(ChatServer.getOnlineUsers());
                    continue;
                }

                if(message.startsWith("/msg"))
                {
                    String[] parts = message.split(" ",3);

                    if(parts.length ==3)
                    {
                        String rname = parts[1];
                        String rmsg = parts[2];

                        ClientHandler receiver = ChatServer.getClientByUsername(rname);

                        if(receiver != null)
                        {
                            messageService.saveMessage(username,rname,rmsg);
                            receiver.sendMessage("["+getTime() +"] "+"[Private] "+username+": "+rmsg);
                            sendMessage("["+getTime() +"] " +"[Private] You: "+rmsg);
                        }
                        else
                        {
                            sendMessage("User not found!");
                        }
                    }
                    else
                    {
                        sendMessage("Usage : /msg username message");
                    }
                    continue;
                }

                System.out.println(username + " Says "+message);
                messageService.saveMessage(username,"ALL",message);
                ChatServer.broadcast("["+getTime() +"] "+username +" : "+message);

            }

           socket.close();
        }
        catch(Exception eobj)
        {
            System.out.println(eobj);
        }
        finally {
            ChatServer.clients.remove(this);

            ChatServer.broadcast(username +" left the chat");
            ChatServer.updateOnlineUsers();
            try{
                socket.close();
            }
            catch(Exception e)
            {
                System.out.println(e);
            }
        }
    }

    public String getTime()
    {
        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return time.format(formatter);
    }
    public void sendMessage(String message)
    {
        output.println(message);
    }

    public String getUsername()
    {
        return username;
    }
}
