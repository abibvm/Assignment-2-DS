package com.example.searchengine;

import com.opencsv.CSVWriter;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class MultithreadCrawler extends Crawler {

    private final ThreadPoolTaskExecutor executorService;
    private final Set<String> visited = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, String[]> map;
    private final AtomicInteger activeTasks = new AtomicInteger(0);
    private  boolean crawling = true;

    public MultithreadCrawler(String indexFileName) {
        super(indexFileName);
        this.executorService = new ThreadPoolTaskExecutor();
        //TODO: configure executor service
        this.executorService.setCorePoolSize(8);
        this.executorService.setMaxPoolSize(16);
        this.executorService.setQueueCapacity(2000);
        this.executorService.setThreadNamePrefix("crawler-");

        this.executorService.initialize();
        this.map = new ConcurrentHashMap<>();
    }

    public void crawl(String startUrl) {
        //TODO: start crawl
        //TODO: monitor when crawling is done
        //TODO: write lines when crawling is done
        double startTime = System.currentTimeMillis();

        // Start the first task
        submitTask(startUrl);

        // Wait until all crawling tasks finish
        while (true) {
            try {

                TimeUnit.MILLISECONDS.sleep(100);

                // stop if there are no active tasks
                if (activeTasks.get() == 0) {
                    crawling = false;
                    break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        executorService.shutdown();

        // wait for tasks that are still runnning
        try {
            executorService.getThreadPoolExecutor().awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Write results to indexfilename
        try (FileWriter fileWriter = new FileWriter(indexFileName);
             CSVWriter writer = new CSVWriter(fileWriter, ',', CSVWriter.NO_QUOTE_CHARACTER, ' ', "\r\n")) {
            for (String[] line : map.values()) {
                writer.writeNext(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        double duration = System.currentTimeMillis() - startTime;


    }

    private void submitTask(String url) {
       // prevent duplicates, submit new Runnable
        if (!visited.add(url)) return;

        activeTasks.incrementAndGet();
        executorService.submit(new CrawlerRunnable(this, url));
    }
        /*
      TODO: complete class.
      The purpose of this runnable is to do two tasks:
      1. Process the page at the given url (startUrl).
      2. Create new jobs for the hyperlinks found in the page.
      The instances of this class are used as input to the executorService.submit method.
       */

    record CrawlerRunnable(MultithreadCrawler crawler, String startUrl) implements Runnable {
        @Override
        public void run() {
            try {
                // get the url information (links and word on the page)
                List<List<String>> info = crawler.getInfo(startUrl);
                List<String> keywords = info.get(0);
                List<String> links = info.get(1);

                // Extract path
                String path = startUrl;
                int idx = path.lastIndexOf('/');
                if (idx >= 0) {
                    path = path.substring(idx);
                    if (path.isEmpty()) path = "/";
                } else {
                    path = "/" + path;
                }

                // Store the data
                String[] line = new String[]{
                        path,
                        keywords.get(0),
                        keywords.get(1),
                        keywords.get(2)
                };
                crawler.map.put(startUrl, line);

                // Submit new tasks all found links
                for (String link : links) {
                    crawler.submitTask(link);
                }

            } catch (Exception e) {
                System.err.println("Error processing URL: "  + e.getMessage());
            } finally {
                // decrement task counter when done
                crawler.activeTasks.decrementAndGet();
            }
        }
    }
}