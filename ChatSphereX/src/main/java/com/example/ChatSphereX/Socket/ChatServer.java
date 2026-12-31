package com.example.ChatSphereX.Socket;
import com.example.ChatSphereX.Service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ChatServer implements CommandLineRunner
{
    @Autowired
    private MessageService messageService;

    public static List<ClientHandler> clients = new CopyOnWriteArrayList<>();
  public void stratServer() throws Exception
  {
      ServerSocket serverSocket = new ServerSocket(5100);

      System.out.println("ChatServer Started...");

      while(true)
      {
          Socket clientSocket = serverSocket.accept();
//          System.out.println("Client connected");

          ClientHandler clientHandler = new ClientHandler(clientSocket,messageService);

          clients.add(clientHandler);

          clientHandler.start();
      }
  }

  public void run(String... args) throws Exception
  {
      Thread thread = new Thread(()->
      {
          try
          {
              stratServer();
          }
          catch(Exception e)
          {
              System.out.println(e);
          }
      });
      thread.start();
  }
  public static ClientHandler getClientByUsername(String username)
  {
      for(ClientHandler client : clients)
      {
          if(client.getUsername().equalsIgnoreCase(username))
          {
              return client;
          }
      }
      return null;
  }
  public static void broadcast(String message)
  {
      for(ClientHandler client : clients)
      {
          client.sendMessage(message);
      }
  }

  public static String getOnlineUsers()
  {
      String users = "Online Users : ";

      for(ClientHandler client : clients)
      {
          users = users + client.getUsername() + ", ";
      }
      return users;
  }
    public static void updateOnlineUsers()
    {
        broadcast(getOnlineUsers());
    }
}
