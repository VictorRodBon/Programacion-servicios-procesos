package org.educa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    public static void main(String[] args) {
        ServerSocket ss = null;
        try {
            System.out.println("servidor");
            ss = new ServerSocket(22222);

            while(true){
                Socket cliente = ss.accept();
                System.out.println("conexión establecida");
                try {
                    BufferedReader br = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                    String texto1 = br.readLine();
                    String texto2 = br.readLine();

                    System.out.println(texto1 + " " + texto2);

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
