package com.example.investmenttracker.api;

import com.example.investmenttracker.position.PositionService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;

public class PositionServlet extends HttpServlet {
    private final PositionController controller;

    public PositionServlet(PositionService service) {
        this.controller = new PositionController(service);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            // GET /api/positions
            String response = controller.getAllPositions();
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(response);
        } else if (pathInfo.startsWith("/type/")) {
            // GET /api/positions/type/{type}
            String type = pathInfo.substring(6);
            String response = controller.getPositionsByType(type);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(response);
        } else {
            // GET /api/positions/{id}
            String id = pathInfo.substring(1);
            String response = controller.getPosition(id);
            if (response.contains("\"status\":404")) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            } else {
                resp.setStatus(HttpServletResponse.SC_OK);
            }
            resp.getWriter().write(response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String requestBody = readRequestBody(req);
        String response = controller.createPosition(requestBody);
        
        if (response.contains("\"status\":400")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } else {
            resp.setStatus(HttpServletResponse.SC_CREATED);
        }
        resp.getWriter().write(response);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Position ID required\"}");
            return;
        }

        String id = pathInfo.substring(1);
        String requestBody = readRequestBody(req);
        String response = controller.updatePosition(id, requestBody);
        
        if (response.contains("\"status\":404")) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else if (response.contains("\"status\":400")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } else {
            resp.setStatus(HttpServletResponse.SC_OK);
        }
        resp.getWriter().write(response);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Position ID required\"}");
            return;
        }

        String id = pathInfo.substring(1);
        String response = controller.deletePosition(id);
        
        if (response.contains("\"status\":404")) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else {
            resp.setStatus(HttpServletResponse.SC_OK);
        }
        resp.getWriter().write(response);
    }

    private String readRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}

