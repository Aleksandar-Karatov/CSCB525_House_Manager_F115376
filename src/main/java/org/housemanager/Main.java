package org.housemanager;

import org.housemanager.web.WebServer;

public class Main {
    public static void main(String[] args) {
        WebServer server = new WebServer();
        server.start(8080);
    }
}
