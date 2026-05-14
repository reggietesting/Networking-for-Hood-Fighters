package com.example.Client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;

public class NetworkClient {
    public static PositionReplication POSITION_CLIENT;
    public static InputManager INPUT_CLIENT;
    public static StateManager STATE_CLIENT;

    public static void Connect(String host, int port, String type) throws IOException {
        Socket socket = new Socket(host, port);

        if (type.equals("PositionReplication")) {
            POSITION_CLIENT = new PositionReplication(socket);
            POSITION_CLIENT.start();
        }

        if (type.equals("InputManager")) {
            INPUT_CLIENT = new InputManager(socket);
            INPUT_CLIENT.start();
        }

        if (type.equals("StateManager")) {
            STATE_CLIENT = new StateManager(socket);
            STATE_CLIENT.start();
        }
    }

    public static void init() {
        try {
            Connect("localhost", 8080, "PositionReplication");
            Connect("localhost", 9090, "InputManager");
            Connect("localhost", 65525, "StateManager");
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}

// listens for other players pivots and sends our own pivot up
class PositionReplication extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket socket;

    public PositionReplication(Socket socket) throws IOException {
        this.socket = socket;
        outputStream = new ObjectOutputStream(socket.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(socket.getInputStream());
    }

    public void SendPivot(String pivot) {
        try {
            synchronized (outputStream) {
                outputStream.writeUnshared(pivot);
                outputStream.reset();
                outputStream.flush();
            }
        } catch (IOException e) {
            // TODO: handle exception
        }
    }

    public synchronized void run() {
        while (true) {
            try {
                Object compiler = inputStream.readObject();
            } catch (Exception e) {
                try { 
                    socket.close(); 
                } catch (IOException err) {

                }
                break;
            }
        }
    }
}

// sends our inputs up to the server
class InputManager extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket socket;

    public InputManager(Socket socket) throws IOException {
        this.socket = socket;
        outputStream = new ObjectOutputStream(socket.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(socket.getInputStream());
    }

    public void SendInput(Object input) {
        try {
            synchronized (outputStream) {
                outputStream.writeUnshared(input);
                outputStream.reset();
                outputStream.flush();
            }
        } catch (IOException e) {
            // TODO: handle exception
        }
    }

    public synchronized void run() {
        while (true) {
            try {
                inputStream.readObject();
            } catch (Exception e) {
                try { 
                    socket.close(); 
                } catch (IOException err) {

                }
                break;
            }
        }
    }
}

// listens for states from the server, the client cant tell the server states
class StateManager extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket socket;

    public StateManager(Socket socket) throws IOException {
        this.socket = socket;
        outputStream = new ObjectOutputStream(socket.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void run() {
        while (true) {
            try {
                Object state = inputStream.readObject();
            } catch (Exception e) {
                try { socket.close(); } catch (IOException err) {

                }
                break;
            }
        }
    }
}