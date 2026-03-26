package ru.samanas.university;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;
import java.util.List;

import static spark.Spark.*;

public class WalletAPI {


    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final DatabaseService dbService = new DatabaseService();

    public static void main(String[] args) {

        port(4567);

        exception(Exception.class, (e, req, res) -> {
            res.status(500);
            res.body("Error: " + e.getMessage());
        });

        get("/balance/:userId", (req, res) -> {
            int userId = Integer.parseInt(req.params(":userId"));
            double balance = dbService.getBalance(userId);

            ObjectNode response = objectMapper.createObjectNode();
            response.put("userId", userId);
            response.put("balance", balance);

            res.type("application/json");
            return objectMapper.writeValueAsString(response);
        });

        post("/deposit", (req, res) -> {
            ObjectNode request = objectMapper.readValue(req.body(), ObjectNode.class);
            int userId = request.get("userId").asInt();
            double amount = request.get("amount").asDouble();

            dbService.putMoney(userId, amount);

            ObjectNode response = objectMapper.createObjectNode();
            response.put("status", "success");
            response.put("message", "Deposited " + amount + " to user " + userId);
            response.put("newBalance", dbService.getBalance(userId));

            res.type("application/json");
            res.status(200);
            return objectMapper.writeValueAsString(response);
        });

        post("/withdraw", (req, res) -> {
            ObjectNode request = objectMapper.readValue(req.body(), ObjectNode.class);
            int userId = request.get("userId").asInt();
            double amount = request.get("amount").asDouble();

            dbService.takeMoney(userId, amount);

            ObjectNode response = objectMapper.createObjectNode();
            response.put("status", "success");
            response.put("message", "Withdrawn " + amount + " from user " + userId);
            response.put("newBalance", dbService.getBalance(userId));

            res.type("application/json");
            res.status(200);
            return objectMapper.writeValueAsString(response);
        });

        get("/operations/:userId", (req, res) -> {
            int userId = Integer.parseInt(req.params(":userId"));

            String startDateParam = req.queryParams("startDate");
            String endDateParam = req.queryParams("endDate");

            LocalDateTime startDate = null;
            LocalDateTime endDate = null;

            if (startDateParam != null && !startDateParam.isEmpty()) {
                startDate = LocalDateTime.parse(startDateParam);
            }
            if (endDateParam != null && !endDateParam.isEmpty()) {
                endDate = LocalDateTime.parse(endDateParam);
            }

            List<Operation> operations = dbService.getOperationList(userId, startDate, endDate);

            res.type("application/json");
            return objectMapper.writeValueAsString(operations);
        });

        notFound((req, res) -> {
            res.type("application/json");
            return "{\"error\": \"Route not found\"}";
        });

        System.out.println("REST API server started on http://localhost:4567");
    }
}