package com.example.searchengine;

import com.opencsv.CSVWriter;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.*;
import java.util.*;

public class SimpleCrawler extends Crawler {

    Logger logger = LogManager.getLogger();


    protected SimpleCrawler(String indexFileName) {
        super(indexFileName);
    }

    public void crawl(String startUrl){
        try {
            long startTime = System.currentTimeMillis();
            Set<String[]> lines = explore(startUrl, new HashSet<>(), new HashSet<>());
            FileWriter fileWriter = new FileWriter(indexFileName);
            CSVWriter writer = new CSVWriter(fileWriter,',', CSVWriter.NO_QUOTE_CHARACTER,' ',"\r\n");
            for (String[] line : lines) {
                writer.writeNext(line);
            }
            fileWriter.flush();
            fileWriter.close();
            long duration = 0; //TODO: Update value
            logger.info("duration simple crawler: {}", duration);
        } catch (Exception e){
            logger.error(e.getMessage());
        }

    }

    /**
     *
     * @param startUrl the url where the crawling operation starts
     * @param lines stores the lines to print on the index file
     * @param visited stores the urls that the program has already visited
     * @return the set of lines to print on the index file o
     */
    public Set<String[]> explore(String startUrl, Set<String[]> lines, Set<String> visited){
        //TODO: complete the exploration program. Note: This function is recursive. It updates the set of lines. The visited set should also be updated. It uses the getInfo method of the Crawler class.
        if (visited.contains(startUrl)) {
            return lines;
        }
        visited.add(startUrl);
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(startUrl).build();

        try(Response response = client.newCall(request).execute()){

            String html = response.body().string();
            Document doc = Jsoup.parse(html,startUrl);
            String content = doc.select("p").text();
            String[] words = content.trim().split("\\s+");
            String[] row = new String[4];
            row[0]=startUrl.substring(startUrl.lastIndexOf("/"));
            row[1] = words[0] ;
            row[2] =  words[1] ;
            row[3] =  words[2];
            lines.add(row);


            Elements nextLinks = doc.select("a[href]");

            for (Element link : nextLinks){
                String nextUrl = link.absUrl("href");
                if (!visited.contains(nextUrl)) {
                    explore(nextUrl, lines, visited);
                }
            }


        }catch(IOException e){
            e.printStackTrace();

        }



        return lines;



    }

}
