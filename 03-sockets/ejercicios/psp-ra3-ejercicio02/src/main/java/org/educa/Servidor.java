package org.educa;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    public static void main(String[] args) {
        ServerSocket ss = null;
        try {
            System.out.println("soy el servidor");
            ss = new ServerSocket(22222);

            while(true){
                Socket cliente = ss.accept();
                System.out.println("conexión establecida");
                DataInputStream dis;
                try {
                    dis = new DataInputStream(cliente.getInputStream());

                    int num1 = dis.readInt();
                    int num2 = dis.readInt();

                    int suma = num1+num2;

                    DataOutputStream dos = new DataOutputStream(cliente.getOutputStream());
                    dos.writeInt(suma);
                    dos.flush();
                    dos.close();
                    dis.close();

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}