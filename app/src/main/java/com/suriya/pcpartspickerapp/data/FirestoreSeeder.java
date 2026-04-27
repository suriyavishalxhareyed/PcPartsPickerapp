package com.suriya.pcpartspickerapp.data;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.suriya.pcpartspickerapp.model.Product;

import java.util.ArrayList;
import java.util.List;

public class FirestoreSeeder {
    private static final String TAG = "FirestoreSeeder";

    public static void seedProducts() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<Product> products = getInitialProducts();

        for (Product p : products) {
            String docId = p.getCategory().replace(" ", "_").toLowerCase() + "_" + p.getAsin();
            
            // 🔥 Check if exists first to avoid duplicates
            db.collection("pc_parts").document(docId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (!documentSnapshot.exists()) {
                            db.collection("pc_parts").document(docId).set(p)
                                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Added product: " + p.getName()))
                                    .addOnFailureListener(e -> Log.e(TAG, "Error adding product", e));
                        } else {
                            Log.d(TAG, "Product already exists: " + p.getName());
                        }
                    });
        }
    }

    private static List<Product> getInitialProducts() {
        List<Product> list = new ArrayList<>();
        String dummyImg = "https://via.placeholder.com/150";

        // --- CPUs ---
        // Intel Core i9-13900K — Amazon India ASIN
        list.add(new Product(null, "CPUs", "Intel Core i9-13900K", 42000, dummyImg,
                "https://www.amazon.in/dp/B0BCF54SR1", 4.8, "B0BCF54SR1"));

        // AMD Ryzen 7 7800X3D — Amazon India ASIN
        list.add(new Product(null, "CPUs", "AMD Ryzen 7 7800X3D", 29000, dummyImg,
                "https://www.amazon.in/dp/B0BTZB7F88", 4.9, "B0BTZB7F88"));

        // Intel Core i5-13600K
        list.add(new Product(null, "CPUs", "Intel Core i5-13600K", 22000, dummyImg,
                "https://www.amazon.in/dp/B0BCF4V2MC", 4.7, "B0BCF4V2MC"));

        // AMD Ryzen 5 7600X
        list.add(new Product(null, "CPUs", "AMD Ryzen 5 7600X", 16000, dummyImg,
                "https://www.amazon.in/dp/B0BBJDS62N", 4.6, "B0BBJDS62N"));

        // --- GPUs ---
        // Nvidia RTX 4060
        list.add(new Product(null, "GPUs", "Nvidia GeForce RTX 4060", 30000, dummyImg,
                "https://www.amazon.in/dp/B0C9QVPXDN", 4.7, "B0C9QVPXDN"));

        // Nvidia RTX 4070
        list.add(new Product(null, "GPUs", "Nvidia GeForce RTX 4070", 55000, dummyImg,
                "https://www.amazon.in/dp/B0BWXQCWFD", 4.8, "B0BWXQCWFD"));

        // AMD Radeon RX 7600
        list.add(new Product(null, "GPUs", "AMD Radeon RX 7600", 26000, dummyImg,
                "https://www.amazon.in/dp/B0C42Y6Q13", 4.5, "B0C42Y6Q13"));

        // --- RAM ---
        // Corsair Vengeance DDR5 32GB
        list.add(new Product(null, "RAM", "Corsair Vengeance RGB 32GB DDR5 6000MHz", 11000, dummyImg,
                "https://www.amazon.in/dp/B09NCNF2ZQ", 4.8, "B09NCNF2ZQ"));

        // G.Skill Trident Z5 32GB
        list.add(new Product(null, "RAM", "G.Skill Trident Z5 RGB 32GB DDR5 6000MHz", 13500, dummyImg,
                "https://www.amazon.in/dp/B09XM7XHZS", 4.9, "B09XM7XHZS"));

        // Kingston Fury Beast DDR4 16GB
        list.add(new Product(null, "RAM", "Kingston Fury Beast DDR4 16GB 3200MHz", 4000, dummyImg,
                "https://www.amazon.in/dp/B09HSSDKYX", 4.6, "B09HSSDKYX"));

        // --- Monitors ---
        // LG UltraGear 27-inch QHD
        list.add(new Product(null, "Monitor", "LG UltraGear 27\" QHD 144Hz IPS", 24000, dummyImg,
                "https://www.amazon.in/dp/B09LQHQB9Z", 4.8, "B09LQHQB9Z"));

        // BenQ GW2790Q
        list.add(new Product(null, "Monitor", "BenQ GW2790Q 27\" QHD IPS", 14990, dummyImg,
                "https://www.amazon.in/dp/B0BPTZH3WH", 4.5, "B0BPTZH3WH"));

        // --- Mouse ---
        // Logitech G502 Hero
        list.add(new Product(null, "Mouse", "Logitech G502 Hero Wired Gaming Mouse", 3900, dummyImg,
                "https://www.amazon.in/dp/B07GBZ4Q68", 4.7, "B07GBZ4Q68"));

        // Razer DeathAdder V2
        list.add(new Product(null, "Mouse", "Razer DeathAdder V2 Gaming Mouse", 4500, dummyImg,
                "https://www.amazon.in/dp/B082G5SPR5", 4.6, "B082G5SPR5"));

        // --- Keyboard ---
        list.add(new Product(null, "Keyboard", "Keychron K2 Mechanical", 8999, dummyImg,
                "https://www.amazon.in/dp/B07Y9YWTQS", 4.8, "B07Y9YWTQS"));

        list.add(new Product(null, "Keyboard", "Logitech G413", 6999, dummyImg,
                "https://www.amazon.in/dp/B06XTMX9S9", 4.7, "B06XTMX9S9"));

        // --- Monitors ---
        list.add(new Product(null, "Monitor", "LG Ultragear 27\" Full HD", 14326, dummyImg,
                "https://www.amazon.in/dp/B0C8V2Y3F7", 4.6, "B0C8V2Y3F7"));

        list.add(new Product(null, "Monitor", "Samsung Odyssey G5 32\"", 24499, dummyImg,
                "https://www.amazon.in/dp/B08TX5V367", 4.7, "B08TX5V367"));

        // --- Computer Case ---
        // Corsair 4000D Airflow
        list.add(new Product(null, "Computer Case", "Corsair 4000D Airflow Mid-Tower", 7500, dummyImg,
                "https://www.amazon.in/dp/B08C7BGV3D", 4.8, "B08C7BGV3D"));

        // NZXT H510
        list.add(new Product(null, "Computer Case", "NZXT H510 Compact ATX Mid-Tower", 6500, dummyImg,
                "https://www.amazon.in/dp/B07TC76671", 4.6, "B07TC76671"));

        // --- SSDs ---
        list.add(new Product(null, "SSDs", "Samsung 970 EVO Plus 500GB", 4500, dummyImg,
                "https://www.amazon.in/dp/B07MFBLN7K", 4.8, "B07MFBLN7K"));

        list.add(new Product(null, "SSDs", "Samsung 980 PRO 1TB", 9500, dummyImg,
                "https://www.amazon.in/dp/B08GLX7TNT", 4.8, "B08GLX7TNT"));

        list.add(new Product(null, "SSDs", "WD Blue SN570 1TB", 5200, dummyImg,
                "https://www.amazon.in/dp/B09HKDQ1RN", 4.7, "B09HKDQ1RN"));

        list.add(new Product(null, "SSDs", "Crucial P3 Plus 1TB", 5500, dummyImg,
                "https://www.amazon.in/dp/B0B25NXWC7", 4.6, "B0B25NXWC7"));

        list.add(new Product(null, "SSDs", "Kingston NV2 500GB", 3800, dummyImg,
                "https://www.amazon.in/dp/B0BBWJH1P8", 4.5, "B0BBWJH1P8"));

        // --- Mouse ---
        list.add(new Product(null, "Mouse", "Logitech G304 Wireless", 2499, dummyImg,
                "https://www.amazon.in/dp/B07G98H6M6", 4.7, "B07G98H6M6"));
        
        list.add(new Product(null, "Mouse", "Logitech MX Master 3S", 9999, dummyImg,
                "https://www.amazon.in/dp/B0B11S7H6M", 4.8, "B0B11S7H6M"));

        list.add(new Product(null, "Mouse", "Razer DeathAdder Essential", 1799, dummyImg,
                "https://www.amazon.in/dp/B094PS5RZQ", 4.6, "B094PS5RZQ"));

        // --- Motherboards ---
        // ASUS ROG Strix Z790-E
        list.add(new Product(null, "Motherboards", "ASUS ROG Strix Z790-E Gaming WiFi", 48000, dummyImg,
                "https://www.amazon.in/dp/B0BHMRL7K6", 4.8, "B0BHMRL7K6"));

        // MSI MAG B650 Tomahawk
        list.add(new Product(null, "Motherboards", "MSI MAG B650 Tomahawk WiFi", 22000, dummyImg,
                "https://www.amazon.in/dp/B0BDS8TCF7", 4.7, "B0BDS8TCF7"));

        return list;
    }
}

