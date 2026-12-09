package org.educa;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

public class Servidor {
    private static final int MAX_INTENTOS = 5;

    public static void main(String[] args) {
        Random random = new Random();
        System.out.println("servidor");

        try (ServerSocket ss = new ServerSocket(22222)) {
            while (true) {
                try (Socket cliente = ss.accept();
                     DataInputStream dis = new DataInputStream(cliente.getInputStream());
                     DataOutputStream dos = new DataOutputStream(cliente.getOutputStream())) {

                    int secreto = random.nextInt(10) + 1;
                    System.out.println("conexión establecida (secreto: " + secreto + ")");

                    for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
                        int num = dis.readInt();
                        boolean acertado = (num == secreto);
                        boolean quedanIntentos = !acertado && (intento < MAX_INTENTOS);

                        dos.writeBoolean(quedanIntentos);
                        dos.flush();

                        if (acertado || !quedanIntentos) {
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Error en la comunicación con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al iniciar el servidor", e);
        }
    }
}