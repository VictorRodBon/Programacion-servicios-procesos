package org.educa;

import java.io.*;
import java.net.*;
import java.util.Scanner;

// Clase principal del cliente en el paquete org.educa
public class Cliente {
    // Dirección del servidor ("localhost" si corre en la misma máquina) y puerto acordado
    private static final String HOST = "localhost";
    private static final int PUERTO = 22222;

    public static void main(String[] args) {
        // try-with-resources: cierra automáticamente el socket, los flujos y el Scanner al salir
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            // Instrucciones iniciales para el jugador
            System.out.println("=== BIENVENIDO A MASTERMIND ===");
            System.out.println("Adivina el número secreto de 4 dígitos. Tienes 10 intentos.");
            System.out.println("Leyenda: [Número] = Posición correcta | [*] = Posición incorrecta | [_] = No está\n");

            boolean juegoTerminado = false;

            // Bucle de turnos hasta ganar, perder o desconectarse
            while (!juegoTerminado) {
                System.out.print("Introduce tu número de 4 dígitos: ");
                // trim() elimina espacios accidentales al inicio o al final
                String intento = scanner.nextLine().trim();

                // Envía el intento al servidor acompañado de un salto de línea
                salida.println(intento);

                // Espera y lee la respuesta del servidor
                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor cerró la conexión.");
                    break;
                }

                // Si el servidor devolvió un mensaje de validación, lo mostramos y repetimos turno
                if (respuesta.startsWith("ERROR:")) {
                    System.out.println(respuesta + "\n");
                    continue;
                }

                // Separamos la respuesta por '|' usando "\\|" (en regex '|' es carácter especial)
                // Formato esperado: ESTADO|PISTA|MENSAJE
                String[] partes = respuesta.split("\\|");
                String estado = partes[0];
                String pista = partes[1];
                String mensaje = partes[2];

                // Mostramos la pista visual y el mensaje del servidor
                System.out.println("Resultado: " + pista + " -> " + mensaje + "\n");

                // Si el estado indica fin de partida, rompemos el bucle
                if (estado.equals("GANASTE") || estado.equals("PERDISTE")) {
                    juegoTerminado = true;
                }
            }

        } catch (UnknownHostException e) {
            // El nombre de host o IP no pudo resolverse
            System.err.println("No se encuentra el host: " + HOST);
        } catch (IOException e) {
            // Servidor apagado, puerto cerrado o corte de red
            System.err.println("Error de conexión con el servidor: " + e.getMessage());
        }
    }
}