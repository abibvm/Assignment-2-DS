package com.example.searchengine;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.*;
@Component
public class IndexInverter {

    protected final Logger logger = LoggerFactory.getLogger(IndexInverter.class);

    public void invertIndex(String indexFileName, String invertedIndexFileName){
        try {
            CSVReader csvReader = new CSVReader(new FileReader(indexFileName));
            List<String[]> csvLines = csvReader.readAll();
            Set<String[]> lines = new HashSet<>();
            FileWriter f = new FileWriter(invertedIndexFileName);
            Map<String,List<String>> inverted = new HashMap<>();

            // extract words and url from each line
            for(String[] row : csvLines){
                String url = row[0].trim();
                List<String> words = Arrays.asList(row).subList(1, 4);
                // check if word already in inverted map, if not add it. Add url to the map
                for(String word: words){
                    if(!inverted.containsKey(word)){
                        inverted.put(word, new ArrayList<>());
                    }
                    inverted.get(word).add(url);
                }
            }
            // build line for inverted.csv and add to lines
            for(Map.Entry<String, List<String>> entry: inverted.entrySet()){
                String word = entry.getKey();
                List<String> urls = entry.getValue();

                String[] row = new String[urls.size() + 1];
                row[0] = word;
                for (int i = 0; i < urls.size(); i++) {
                    row[i + 1] = urls.get(i);
                }

                lines.add(row);
            }
            //TODO: define lines to contain the lines that should be printed to inverted_index.csv o
            CSVWriter writer = new CSVWriter(f,',', CSVWriter.NO_QUOTE_CHARACTER,' ',"\r\n");
            for (String[] line : lines) {
                writer.writeNext(line);
            }
            f.flush();
            f.close();

        } catch (Exception e){
            logger.error(e.getMessage());
        }

    }

}
