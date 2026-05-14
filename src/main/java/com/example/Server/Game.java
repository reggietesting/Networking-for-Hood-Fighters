package com.example.Server;
import java.util.*;
import javax.swing.text.Position;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;


public class Game {
    public static HashMap<String, Player> PLAYER_MAP = new HashMap<>();

    public static void addPlayer(String address) {
       // PLAYER_MAP.set();
       Player player = new Player(address);
       System.out.println("i am the one");
       PLAYER_MAP.put(address, player);
    }

    public static void init() {
        NetworkServer.init();
    }

    public static void main (String[] args) {
        init();
    }
}
