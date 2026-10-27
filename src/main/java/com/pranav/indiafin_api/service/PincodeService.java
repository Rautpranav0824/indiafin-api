package com.pranav.indiafin_api.service;

import com.pranav.indiafin_api.model.PostOffice;
import jakarta.annotation.PostConstruct;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class PincodeService {

    // Rough bounding box for India, Andaman & Nicobar and Lakshadweep included.
    private static final double MIN_LAT = 6, MAX_LAT = 38, MIN_LON = 68, MAX_LON = 98;

    private final Map<String, List<PostOffice>> byPincode = new HashMap<>();

    @PostConstruct
    public void peek() throws IOException{
        System.out.println(">>> PincodeService is running");

        ClassPathResource path = new ClassPathResource("/data/pincodes.csv");
        BufferedReader reader = new BufferedReader(new InputStreamReader(path.getInputStream()));

        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get()
                .parse(reader);

        int totalRecords = 0;
        int withoutCoordinates = 0;

        for(CSVRecord row : parser){
            Double lat = parseCoordinate(row.get("latitude"));
            Double lon = parseCoordinate(row.get("longitude"));
            if (!isPlausibleIndiaCoordinate(lat, lon)) {
                lat = null;
                lon = null;
                withoutCoordinates++;
            }
            totalRecords++;

            PostOffice postOffice = new PostOffice(
                    row.get("officename"),
                    row.get("pincode"),
                    row.get("officetype"),
                    "Delivery".equals(row.get("delivery")),
                    row.get("district"),
                    row.get("statename"),
                    lat,
                    lon
            );
            byPincode.computeIfAbsent(postOffice.pincode(), key -> new ArrayList<>()).add(postOffice);
        }

        parser.close();

        System.out.println("Unique pincodes: " + byPincode.size());
        System.out.println("Records loaded: " + totalRecords + ", without usable coordinates: " + withoutCoordinates);
    }

    public Optional<List<PostOffice>> find(String pincode) {
        return Optional.ofNullable(byPincode.get(pincode));
    }

    private Double parseCoordinate(String value) {
        if (value == null || value.isBlank() || value.equals("NA")) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Both values must be present and inside India's bounding box (also rejects NaN).
    static boolean isPlausibleIndiaCoordinate(Double lat, Double lon) {
        return lat != null && lon != null
                && lat >= MIN_LAT && lat <= MAX_LAT
                && lon >= MIN_LON && lon <= MAX_LON;
    }
}
