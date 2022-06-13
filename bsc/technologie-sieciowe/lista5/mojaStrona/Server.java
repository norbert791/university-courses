package mojaStrona;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class Server {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/main", new MainSite());
        server.createContext("/krypto", new Krypto());
        server.createContext("/aisd", new Aisd());
        server.createContext("/metaheury", new Metaheury());
        server.createContext("/kodowanie", new Kodowanie());
        server.createContext("/ts", new Technologie());
        server.setExecutor(null); // creates a default executor
        server.start();
    }

    static class MainSite implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("main.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class Krypto implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("krypto.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class Aisd implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("aisd.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class Metaheury implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("metaheury.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class Kodowanie implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("kodowanie.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class Technologie implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = Files.readString(Paths.get("ts.html"), StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

}