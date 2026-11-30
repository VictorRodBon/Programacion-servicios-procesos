package org.educa;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class Cliente {
    public static void main(String[] args) {
        try {
            System.out.println("soy el cliente");
            Socket s = new Socket("127.0.0.1", 22222);

            PrintWriter pw = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));

            pw.println("Hola");
            pw.println("mundo");
            pw.flush();

            pw.close();
            s.close();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}