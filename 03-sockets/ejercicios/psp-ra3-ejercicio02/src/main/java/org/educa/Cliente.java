package org.educa;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

public class Cliente {
    public static void main(String[] args) {
        try {
            System.out.println("cliente");
            Socket s = new Socket("127.0.0.1", 22222);
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeInt(3);
            dos.writeInt(5);

            DataInputStream dis = new DataInputStream(s.getInputStream());
            System.out.println(dis.readInt());

            dos.close();
            dis.close();
            s.close();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
