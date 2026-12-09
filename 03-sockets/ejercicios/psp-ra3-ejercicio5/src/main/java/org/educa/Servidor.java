package org.educa;

import java.io.*;
import java.net.*;
import java.util.Random;

// Clase principal del servidor en el paquete org.educa
public class Servidor {
    // Puerto TCP donde el servidor esperará conexiones entrantes
    private static final int PUERTO = 22222;
    // Límite máximo de intentos permitidos por partida
    private static final int MAX_INTENTOS = 10;

    public static void main(String[] args) {
        // try-with-resources: asegura que el ServerSocket se cierre automáticamente al terminar
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("Servidor MasterMind iniciado en el puerto " + PUERTO + ". Esperando cliente...");

            // Bucle infinito para aceptar clientes uno tras otro cuando termine cada partida
            while (true) {
                // serverSocket.accept() bloquea la ejecución hasta que un cliente se conecta
                // También abrimos los flujos de entrada (BufferedReader) y salida (PrintWriter) del socket
                try (Socket clienteSocket = serverSocket.accept();
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(clienteSocket.getInputStream()));
                     PrintWriter salida = new PrintWriter(clienteSocket.getOutputStream(), true)) { // true = auto-flush tras cada println

                    System.out.println("Cliente conectado desde: " + clienteSocket.getInetAddress());

                    // Se genera un número secreto nuevo para cada partida/cliente
                    String numeroSecreto = generarNumeroSecreto();
                    System.out.println("[DEBUG] Número secreto generado: " + numeroSecreto);

                    int intentosRealizados = 0;
                    boolean ganado = false;

                    // Bucle principal de la partida: continúa mientras queden intentos y no haya ganado
                    while (intentosRealizados < MAX_INTENTOS && !ganado) {
                        // Lee una línea enviada por el cliente (bloquea hasta recibir salto de línea)
                        String intentoCliente = entrada.readLine();

                        // Si readLine() devuelve null, el cliente cerró la conexión inesperadamente
                        if (intentoCliente == null) {
                            break;
                        }

                        // Validación de formato: exige exactamente 4 caracteres numéricos (0-9)
                        if (!intentoCliente.matches("\\d{4}")) {
                            salida.println("ERROR: Debes enviar exactamente 4 dígitos numéricos.");
                            continue; // Vuelve al inicio del while sin sumar un intento
                        }

                        // El intento es válido: contamos el intento y evaluamos la jugada
                        intentosRealizados++;
                        String pista = evaluarIntento(numeroSecreto, intentoCliente);

                        // Comprobamos condiciones de victoria, derrota o continuación
                        if (pista.equals(numeroSecreto)) {
                            ganado = true;
                            salida.println("GANASTE|" + pista + "|¡Felicidades! Adivinaste el número en " + intentosRealizados + " intentos.");
                        } else if (intentosRealizados >= MAX_INTENTOS) {
                            salida.println("PERDISTE|" + pista + "|Se agotaron los 10 intentos. El número era: " + numeroSecreto);
                        } else {
                            int restantes = MAX_INTENTOS - intentosRealizados;
                            salida.println("SIGUE|" + pista + "|Te quedan " + restantes + " intentos.");
                        }
                    }

                    System.out.println("Partida finalizada con el cliente.\n");
                } catch (IOException e) {
                    // Captura errores de red durante la partida sin tumbar todo el servidor
                    System.out.println("Error en la comunicación con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            // Error crítico al abrir el puerto (por ejemplo, puerto ya en uso)
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }

    /**
     * Genera un número aleatorio de 4 dígitos como String (ej. "0042", "5819").
     * Se usa %04d para conservar los ceros a la izquierda y asegurar longitud 4.
     */
    private static String generarNumeroSecreto() {
        Random random = new Random();
        int numero = random.nextInt(10000); // Rango: 0 a 9999
        return String.format("%04d", numero);
    }

    /**
     * Compara el intento del cliente con el número secreto en dos pasadas:
     * - Dígito exacto en su posición -> se muestra el propio dígito.
     * - Dígito existe en el secreto pero en otra posición -> '*'
     * - Dígito no disponible en el secreto -> '_'
     */
    private static String evaluarIntento(String secreto, String intento) {
        char[] resultado = new char[4];
        // Arrays auxiliares para evitar contar dos veces el mismo dígito cuando hay repetidos
        boolean[] secretoUsado = new boolean[4];
        boolean[] intentoUsado = new boolean[4];

        // 1ª PASADA: Coincidencias exactas (mismo dígito y mismo índice)
        for (int i = 0; i < 4; i++) {
            if (intento.charAt(i) == secreto.charAt(i)) {
                resultado[i] = intento.charAt(i);
                secretoUsado[i] = true; // Marcamos la posición del secreto como ya emparejada
                intentoUsado[i] = true; // Marcamos la posición del intento como ya resuelta
            }
        }

        // 2ª PASADA: Dígitos descolocados ('*') o inexistentes ('_')
        for (int i = 0; i < 4; i++) {
            // Solo evaluamos las posiciones que no acertaron en la primera pasada
            if (!intentoUsado[i]) {
                boolean encontrado = false;

                // Buscamos si el dígito del intento aparece en alguna posición libre del secreto
                for (int j = 0; j < 4; j++) {
                    if (!secretoUsado[j] && intento.charAt(i) == secreto.charAt(j)) {
                        encontrado = true;
                        secretoUsado[j] = true; // Reservamos ese dígito del secreto para este '*'
                        break;
                    }
                }

                // Asignamos '*' si estaba en otra posición o '_' si no hay coincidencia disponible
                resultado[i] = encontrado ? '*' : '_';
            }
        }

        // Convertimos el arreglo de caracteres en la cadena de respuesta final
        return new String(resultado);
    }
}