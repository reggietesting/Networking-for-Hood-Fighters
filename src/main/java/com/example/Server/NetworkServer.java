package com.example.Server;

import java.util.*;

import com.example.Shared.ReplicatorCompiler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;

public class NetworkServer<T> extends Thread {
    public static ServerSocket UNIVERSAL_SOCKET;
    public static ArrayList<PositionReplication> REPLICATING_CLIENTS;
    public static ArrayList<InputManager> INPUT_MANAGERS;
    public static ArrayList<StateManager> STATE_MANAGERS;

    public static void Connect(int port, String type) throws IOException {
        Thread connectionThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                while (true) {
                    Socket newPlayer = serverSocket.accept();
                    String playerAddress = newPlayer.getInetAddress().toString();
                    // add this player to the main player table if the address is not found

                    if (!Game.PLAYER_MAP.containsKey(playerAddress)) {
                        Game.addPlayer(playerAddress);
                    }

                    if (type.equals("PositionReplication")) {
                        PositionReplication playerClient = new PositionReplication(newPlayer);
                        synchronized (REPLICATING_CLIENTS) {
                            REPLICATING_CLIENTS.add(playerClient);
                        }
                        playerClient.start();
                    }

                    if (type.equals("InputManager")) {
                        InputManager playerClient = new InputManager(newPlayer);
                        synchronized (INPUT_MANAGERS) {
                            INPUT_MANAGERS.add(playerClient);
                        }
                        playerClient.start();
                    }

                    if (type.equals("StateManager")) {
                        StateManager playerClient = new StateManager(newPlayer);
                        synchronized (STATE_MANAGERS) {
                            STATE_MANAGERS.add(playerClient);
                        }
                        playerClient.start();
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        connectionThread.start();
    }

    public static void init() {
        try {
            // UNIVERSAL_SOCKET = new ServerSocket(8080);
            REPLICATING_CLIENTS = new ArrayList<PositionReplication>();
            INPUT_MANAGERS = new ArrayList<InputManager>();
            STATE_MANAGERS = new ArrayList<StateManager>();

            Connect(8080, "PositionReplication");
            Connect(9090, "InputManager");
            Connect(65525, "StateManager");
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}

// replicates client pivot to every other client
// amen amen amen amen amen amen amen amen amen

// replicates states to the client, the client cant tell the server states
class StateManager extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket client;
    String address;
    String ID;

    public StateManager(Socket client) throws IOException {
        this.client = client;
        this.address = client.getInetAddress().toString();
        outputStream = new ObjectOutputStream(client.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(client.getInputStream());
        ID = UUID.randomUUID().toString();
    }

    public ObjectOutputStream getOutputStream() {
        return this.outputStream;
    }

    public synchronized void run() {
        while (true) {
            try {
                inputStream.readObject();
            } catch (Exception e) {
                synchronized (NetworkServer.STATE_MANAGERS) {
                    NetworkServer.STATE_MANAGERS.remove(this);
                }
                synchronized (Game.PLAYER_MAP) {
                    Game.PLAYER_MAP.remove(address);
                }
                try {
                    client.close();
                } catch (IOException err) {
                }
                break;
            }
        }
    }
}

class PositionReplication extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket client;
    String address;
    String ID;
    ReplicatorCompiler compiler;

    public PositionReplication(Socket client) throws IOException {
        this.client = client;
        this.address = client.getInetAddress().toString();
        outputStream = new ObjectOutputStream(client.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(client.getInputStream());

        ID = UUID.randomUUID().toString();
        compiler = new ReplicatorCompiler(ID);
    }

    public ObjectOutputStream getOutputStream() {
        return this.outputStream;
    }

    public synchronized void run() {
        while (true) {
            // i don't know what we are going to encode pivots in
            try {
                String result = (String) inputStream.readObject();
                compiler.SetPivot(result);

                synchronized (NetworkServer.REPLICATING_CLIENTS) {
                    for (int i = 0; i < NetworkServer.REPLICATING_CLIENTS.size(); i++) {
                        PositionReplication otherClient = NetworkServer.REPLICATING_CLIENTS.get(i);

                        if (otherClient.equals(this)) {
                            continue;
                        }

                        ObjectOutputStream out = otherClient.getOutputStream();

                        out.writeUnshared(compiler);
                        out.reset();
                        out.flush();
                    }
                }

            } catch (Exception e) {
                NetworkServer.REPLICATING_CLIENTS.remove(this);
                Game.PLAYER_MAP.remove(address);

                try {
                    client.close();
                } catch (IOException err) {

                }
                break;
            }
        }
    }
}

class InputManager extends Thread {
    ObjectInputStream inputStream;
    ObjectOutputStream outputStream;
    Socket client;
    String address;
    String ID;

    public InputManager(Socket client) throws IOException {
        this.client = client;
        this.address = client.getInetAddress().toString();
        outputStream = new ObjectOutputStream(client.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(client.getInputStream());
        ID = UUID.randomUUID().toString();
    }

    public synchronized void run() {
        while (true) {
            try {
                inputStream.readObject(); // nothing to do with it yet so
            } catch (Exception e) {
                NetworkServer.INPUT_MANAGERS.remove(this);
                Game.PLAYER_MAP.remove(address);
                try {
                    client.close();
                } catch (IOException err) {

                }
                break;
            }
        }
    }
}