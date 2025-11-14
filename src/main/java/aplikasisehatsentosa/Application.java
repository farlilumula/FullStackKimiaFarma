package aplikasisehatsentosa;

import aplikasisehatsentosa.controller.ObatController;
import aplikasisehatsentosa.controller.PasienController;
import aplikasisehatsentosa.util.HttpUtil;
import aplikasisehatsentosa.web.ObatHandler;
import aplikasisehatsentosa.web.PasienHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Application {
    public static void main(String[] args) throws IOException {
        ObatController obatController = new ObatController();
        PasienController pasienController = new PasienController();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", ex -> {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                HttpUtil.addCors(ex.getResponseHeaders());
                ex.sendResponseHeaders(204, -1);
                ex.close();
                return;
            }
            if ("/".equals(ex.getRequestURI().getPath())) {
                HttpUtil.sendText(ex, 200, "Apotek Sehat Sentosa (PostgreSQL) running. See /obat or /pasien");
            } else {
                ex.sendResponseHeaders(404, -1);
            }
            ex.close();
        });

        server.createContext("/obat", new ObatHandler(obatController));
        server.createContext("/pasien", new PasienHandler(pasienController));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        System.out.println("Server started at http://localhost:8080");
        server.start();
    }
}
