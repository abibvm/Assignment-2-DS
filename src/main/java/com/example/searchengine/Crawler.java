package com.example.searchengine;

import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;


public abstract class Crawler {

     final String indexFileName;

    private String baseUrl = "https://api.interactions.ics.unisg.ch/hypermedia-environment/";

    protected final Logger logger = LoggerFactory.getLogger(Crawler.class);

    /**
     *
     * @param indexFileName the name of the file that is used as index.
     */
    protected Crawler(String indexFileName) {
        this.indexFileName = indexFileName;
    }

    /**
     *
     * @param url the url where the crawling starts
     */
    public abstract void crawl(String url);


    /**
     *
     * @param urlString
     * @return A list containing two sublists: the first one is the list of keywords present the Web page and the second one is a list of hyperlinks present in the Web page.
     */
    public List<List<String>> getInfo(String urlString){

        List<String> keywords = new ArrayList<>();
        List<String> hyperlinks = new ArrayList<>();
        List<List<String>> returnList = new ArrayList<>();
        String html = "";

        // http client, request html body of url
        try {
            OkHttpClient client = new OkHttpClient.Builder()
                    .callTimeout(Duration.ofSeconds(15))
                    .build();

            Request request = new Request.Builder()
                    .url(urlString)
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    html = response.body().string();
                }
            }

            // parse html body into document
            Document d = Jsoup.parse(html, urlString);

            // extract all the text of the html body (document)
            Elements elements = d.select("p");
            for (Element el : elements) {
                if (keywords.size() == 3) break;
                String term = el.text().trim().toLowerCase();
                if (!term.isEmpty()) keywords.add(term);
            }



            // extract all the links of the html body (document)
            Elements links = d.select("a[href]");
            for (Element a : links) {
                String href = a.attr("abs:href");
                if (href != null) {
                    hyperlinks.add(href);
                }
            }

        } catch (Exception e){
            logger.error(e.getMessage());
        }
        returnList.add(keywords);
        returnList.add(hyperlinks);
        return returnList;
    }

}
