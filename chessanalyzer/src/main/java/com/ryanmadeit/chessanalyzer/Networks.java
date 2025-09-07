package com.ryanmadeit.chessanalyzer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.cdimascio.dotenv.Dotenv;

public class Networks {
    HttpClient client;
    HttpRequest request;
    HttpResponse<String> response;
    private final Dotenv dotenv = Dotenv.configure()
                                    .filename(".env") // custom file name
                                    .load();
    private final String API_KEY = dotenv.get("API_KEY");
    private final String BASE_URL_BOT = dotenv.get("BASE_URL");
   

    public Integer getResponse() {
        try {
             client = HttpClient.newBuilder()
                                          .version(HttpClient.Version.HTTP_1_1)
                                          .followRedirects(HttpClient.Redirect.NORMAL)
                                          .connectTimeout(Duration.ofSeconds(30))
                                          .build();
//
             request = HttpRequest.newBuilder()
                                             .uri(URI.create("https://api.chess.com/pub/"))
                                             .GET()
                                             .build();

             response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            String code = json.has("code") ? json.get("code").getAsString() : "not found";
            
            int Str_code =Integer.parseInt(code);

            return Str_code;  // ✅ returns the actual JSON/text response

        } catch (Exception e) {
            e.printStackTrace();
            return null;  // ✅ return null if request fails
        }
    }
    
    public String getMoves(String player, int year, int month){

        try {
            String url = String.format("https://api.chess.com/pub/player/%s/games/%d/%02d",
                                   player, year, month);
            client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                                          .followRedirects(HttpClient.Redirect.NORMAL)
                                          .connectTimeout(Duration.ofSeconds(30))
                                          .build();
            request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

            response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray games = obj.getAsJsonArray("games");
            if (games != null && games.size() > 0) {
            JsonObject lastGame = games.get(games.size() - 1).getAsJsonObject();
            String pgn = lastGame.get("pgn").getAsString();
            //filtered data:
            Data_Assigner filter= new Data_Assigner();
            pgn=filter.filter_Data(pgn);
            return pgn;

        } else {
            System.out.println("No games found in this month.");
            return null;
        }
                
        } catch (Exception e) {
                return "Error fetching moves";
        }
        
    }
    public String botAnalyser(String prompt){

    try {
        client = HttpClient.newBuilder()
                                          .version(HttpClient.Version.HTTP_1_1)
                                          .followRedirects(HttpClient.Redirect.NORMAL)
                                          .connectTimeout(Duration.ofSeconds(30))
                                          .build();

        // JSON body for chat completion
        String safePrompt = escapeJson(prompt);
        String requestBody = """
        {
        "model": "gpt-4o-mini",
        "messages": [
            {"role": "system", "content": "You are a helpful chess analysis assistant. Provide one great and one bad move done by both, the White and Black."},
            {"role": "user", "content": "%s"}
        ]
        }
        """.formatted(safePrompt);

        request = HttpRequest.newBuilder()
                             .uri(URI.create(BASE_URL_BOT + "chat/completions"))
                             .header("Content-Type", "application/json")
                             .header("Authorization", "Bearer " + API_KEY)
                             .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                             .build();

        response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Raw bot response:\n" + response.body());//temp
        // Parse the response
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray choices = json.getAsJsonArray("choices");

        if (choices != null && choices.size() > 0) {
            JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            return message.get("content").getAsString();
        }

        return "No response from ChatGPT.";
    }
    catch (Exception e) {
        e.printStackTrace();
        return "Error contacting bot";
    }
    }
    private String escapeJson(String text) {
    return text.replace("\\", "\\\\")
               .replace("\"", "\\\"")
               .replace("\n", "\\n")
               .replace("\r", "");
}
}