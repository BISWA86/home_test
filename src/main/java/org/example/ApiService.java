package org.example;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ApiService {


    public static final HttpClient client = HttpClient.newHttpClient();
    static ObjectMapper mapper = new ObjectMapper();
    static String endpointUrl = "https://jsonmock.hackerrank.com/api/article_users?username=coloneltcb";
    static String endpointUrl1 = "https://jsonmock.hackerrank.com/api/articles?author=coloneltcb";

    public static String hitTheEndpoint(String url) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Api Call Failed " + response.statusCode());
        }

        return response.body();
    }

    public static String urlBuilder(int currentPage) {
        String pagesEndPointUrl1 = endpointUrl1 + "&page=" + currentPage;
        return pagesEndPointUrl1;
    }

    public static String fetchAboutOfArticleUsers(String response) throws Exception {

        JsonNode rootNode = mapper.readTree(response);

        JsonNode dataArray = rootNode.path("data");
        String aboutText = dataArray.get(0).path("about").asString();

        if (aboutText == null) {
            aboutText = "Empty";
        }
        System.out.println(aboutText);
        return aboutText;
    }

    public static List<String> fetchTitleOfArticleUsers(String response) throws Exception {

        JsonNode rootNode = mapper.readTree(response);
        int pages = rootNode.path("total_pages").asInt();


        System.out.println(pages);
        List<String> titles = new ArrayList<>();

        int currentPage = 1;

        while (currentPage <= pages) {
            if (currentPage > 1) {
                String nextResp = hitTheEndpoint(urlBuilder(currentPage));
               // System.out.println(nextResp);
                rootNode = mapper.readTree(nextResp);
            }
            JsonNode dataArray = rootNode.path("data");
            for (JsonNode item : dataArray) {
                String title = item.path("title").asText(null);
                String storyTitle = item.path("story_title").asText(null);

                if (title != null && !title.isBlank()) {
                    //System.out.println(title);
                    titles.add(title);
                } else if (storyTitle != null && !storyTitle.isBlank()) {
                    //System.out.println(storyTitle);
                    titles.add(storyTitle);
                }


            }
            currentPage++;
        }

        return titles;
    }


    public static void main(String[] args) throws Exception {

        String resp = hitTheEndpoint(endpointUrl);
        String aboutText = fetchAboutOfArticleUsers(resp);
        String resp1 = hitTheEndpoint(endpointUrl1);
        List<String> history = new ArrayList<>();
        if (aboutText != null) {
            history.add(aboutText); //Skipped completely when null or empty
        }
        history.addAll(fetchTitleOfArticleUsers(resp1));
        System.out.println(history);

    }
}