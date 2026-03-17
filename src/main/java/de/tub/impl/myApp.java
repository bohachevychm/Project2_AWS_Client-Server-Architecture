package de.tub.impl;

public class myApp {
    public static void main(String[] args) throws Exception {
    ReadBooksServer server = new ReadBooksServer();
    ReadBooksClient client = new ReadBooksClient();
    server.start();

    Thread.sleep(1000);

    client.start();

    }
}
