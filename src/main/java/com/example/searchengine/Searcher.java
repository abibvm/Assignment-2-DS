package com.example.searchengine;

import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;


@Component
public class Searcher {

    private final String baseUrlWithoutSlash = "https://api.interactions.ics.unisg.ch/hypermedia-environment";

    private final Logger logger = LoggerFactory.getLogger(Searcher.class);

    /**
     *
     * @param keyword to search
     * @param invertedIndexFileName the file where the search is performed.
     * @return the list of urls o
     */
    public List<String> search(String keyword, String invertedIndexFileName)  {
        long duration =0;
        long startTime = System.currentTimeMillis();
        List<String> urls = new ArrayList<>();

        // read inverted index file
        try {
            CSVReader reader = new CSVReader(new FileReader(invertedIndexFileName));
            List<String[]> lines = reader.readAll();


            for (String[] row : lines) {
                //TODO: update the value in the code

                String word = row[0].trim();
                // check if the searched keyowrd is in the line
                if (word.equals(keyword)) {
                    for (int x = 1; x < row.length; x++) {
                        String wholePath = "https://api.interactions.ics.unisg.ch/hypermedia-environment" + row[x];
                        urls.add(wholePath);
                    }


                }
            }
            reader.close();
        }catch(Exception e){
            logger.error(e.getMessage());

        }

        //TODO: Update the list urls to contain all urls whose page contains the keyword.

        long endTime = System.currentTimeMillis();
        duration = endTime-startTime;
        logger.info("duration searcher using inverted index: {}", duration);
        return urls;
    }


}
