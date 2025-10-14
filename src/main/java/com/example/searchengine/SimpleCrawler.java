package com.example.searchengine;

import com.opencsv.CSVWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.*;
import java.util.*;

public class SimpleCrawler extends Crawler {

    Logger logger = LogManager.getLogger();


    protected SimpleCrawler(String indexFileName) {
        super(indexFileName);
    }

    public void crawl(String startUrl){

        try {
            long start = System.currentTimeMillis();
            Set<String[]> lines = explore(startUrl, new HashSet<>(), new HashSet<>());
            FileWriter fileWriter = new FileWriter(indexFileName);
            CSVWriter writer = new CSVWriter(fileWriter,',', CSVWriter.NO_QUOTE_CHARACTER,' ',"\r\n");
            for (String[] line : lines) {
                writer.writeNext(line);
            }
            fileWriter.flush();
            fileWriter.close();

            long time = System.currentTimeMillis()-start;

            long duration = time; //TODO: Update value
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

        // check if url has been visited, add to visited if not.
        if (visited.contains(startUrl)) {
            return lines;
        }
        visited.add(startUrl);

        try {
            // getInfo request, extract links and word on page
            List<List<String>> info = getInfo(startUrl);
            List<String> keywords = info.get(0);
            List<String> hyperlinks = info.get(1);

            // make one row/line out of the links and words for the index.csv
            String[] row = new String[4];
            row[0] = startUrl.substring(startUrl.lastIndexOf("/")); // or just startUrl if full URL needed
            for (int i = 0; i < 3; i++) {
                row[i + 1] = (keywords.size() > i) ? keywords.get(i) : "";
            }
            lines.add(row);

            // Recursively follow hyperlinks
            for (String nextUrl : hyperlinks) {
                if (!visited.contains(nextUrl)) {
                    explore(nextUrl, lines, visited);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lines;
    }

}
