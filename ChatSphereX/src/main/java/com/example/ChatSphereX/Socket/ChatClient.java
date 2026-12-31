package com.example.ChatSphereX.Socket;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient
{
    public static void main(String A[]) throws Exception
    {
        Socket socket = new Socket("localhost",5100);

        System.out.println("Connected to chat server");

        PrintWriter output = new PrintWriter(socket.getOutputStream(),true);

        Scanner sobj = new Scanner(System.in);
        System.out.println("Enter your username : ");
        String username = sobj.nextLine();
        output.println(username);

        BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        Thread receiver = new Thread(()->{
            try
            {
                String message;

                while((message = input.readLine())!=null)
                {
                    System.out.println(message);
                }
            }
            catch(Exception e)
            {
                System.out.println(e);
            }
        });

        receiver.start();

        sobj = new Scanner(System.in);
        while(true)
        {
            System.out.println("You : ");
             String message = sobj.nextLine();

             output.println(message);

             if(message.equalsIgnoreCase("bye"))
             {
                 break;
             }

        }
        socket.close();
    }
}
