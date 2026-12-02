package org.educa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
                    /*String[] textos = new String[2];
                    textos[0] = br.readLine();
                    textos[1] = br.readLine();

                    Arrays.sort(textos);

                    System.out.println(textos[0] + " " + textos[1]);*/

                    String texto1 = br.readLine();
                    String texto2 = br.readLine();

                    int resultado = texto1.compareTo(texto2);

                    if (resultado < 0) {
                        System.out.println(texto1 + " " + texto2);
                    } else if (resultado > 0) {
                        System.out.println(texto2 + " " + texto1);
                    } else {
                        System.out.println(texto1 + " " + texto2);
                    }

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
