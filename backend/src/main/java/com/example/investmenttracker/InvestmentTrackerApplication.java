package com.example.investmenttracker;

import com.example.investmenttracker.api.PositionServlet;
import com.example.investmenttracker.api.PriceServlet;
import com.example.investmenttracker.position.PositionRepository;
import com.example.investmenttracker.position.PositionService;
import com.example.investmenttracker.polygon.PolygonPriceService;
import okhttp3.OkHttpClient;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import java.sql.Connection;

public class InvestmentTrackerApplication {
    public static void main(String[] args) throws Exception {
        // Load .env file if it exists
        EnvLoader.loadEnvFile();
        
        // Try environment variable first, then system property (from .env file)
        String polygonApiKey = System.getenv("POLYGON_API_KEY");
        if (polygonApiKey == null || polygonApiKey.isEmpty()) {
            polygonApiKey = System.getProperty("POLYGON_API_KEY");
        }
        
        if (polygonApiKey == null || polygonApiKey.isEmpty()) {
            System.err.println("WARNING: POLYGON_API_KEY not found in environment or .env file. Price API will not work.");
            System.err.println("Set it with: export POLYGON_API_KEY=your_key");
            System.err.println("Or create a .env file in the backend directory with: POLYGON_API_KEY=your_key");
            polygonApiKey = ""; // Empty string will cause API calls to fail gracefully
        } else {
            System.out.println("Polygon API key loaded successfully");
        }

        Connection connection = Database.getConnection();
        PositionRepository repository = new PositionRepository(connection);
        PositionService service = new PositionService(repository);

        OkHttpClient httpClient = new OkHttpClient();
        PolygonPriceService priceService = new PolygonPriceService(polygonApiKey, httpClient);

        Server server = new Server(8080);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        context.addServlet(new ServletHolder(new HealthServlet()), "/health");
        context.addServlet(new ServletHolder(new PositionServlet(service)), "/api/positions/*");
        context.addServlet(new ServletHolder(new PriceServlet(priceService)), "/api/prices/*");

        server.start();
        server.join();
    }
}
