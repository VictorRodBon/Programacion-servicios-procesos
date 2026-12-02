package org.educa;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    private static final int MAX_INTENTOS = 5;

    public static void main(String[] args) {
        System.out.println("soy el cliente");

        try (Scanner sc = new Scanner(System.in);
             Socket s = new Socket("127.0.0.1", 22222);
             DataOutputStream dos = new DataOutputStream(s.getOutputStream());
             DataInputStream dis = new DataInputStream(s.getInputStream())) {

            for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
                System.out.println("Introduce un número (intento " + intento + "/" + MAX_INTENTOS + "):");
                int numero = sc.nextInt();

                dos.writeInt(numero);
                dos.flush();

                boolean continuar = dis.readBoolean();
                if (!continuar) {
                    System.out.println("Fin de la partida.");
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error de conexión con el servidor", e);
        }
    }
}