package com.suriya.pcpartspickerapp.utils;

import com.suriya.pcpartspickerapp.model.Product;
import com.suriya.pcpartspickerapp.repository.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AmazonAsinMapper {

    public static class AmazonInfo {
        public String url;
        public String asin;

        public AmazonInfo(String url, String asin) {
            this.url = url;
            this.asin = asin;
        }
    }

    private static final Map<String, AmazonInfo> infoMap = new HashMap<>();
    private static boolean isLoaded = false;

    /**
     * Loads mappings from Firestore using ProductRepository.
     * This avoids hardcoding mappings in the app.
     */
    public static void loadFromFirestore(Runnable onComplete) {
        new ProductRepository().getAllProducts(new ProductRepository.OnProductsFetchedListener() {
            @Override
            public void onSuccess(List<Product> products) {
                synchronized (infoMap) {
                    infoMap.clear();
                    for (Product p : products) {
                        if (p.getName() != null && p.getAsin() != null) {
                            infoMap.put(p.getName(), new AmazonInfo(p.getAmazonUrl(), p.getAsin()));
                        }
                    }
                    isLoaded = true;
                }
                if (onComplete != null) onComplete.run();
            }

            @Override
            public void onError(Exception e) {
                // If failed, we might want to log or retry
                if (onComplete != null) onComplete.run();
            }
        });
    }

    public static AmazonInfo getInfo(String name) {
        synchronized (infoMap) {
            return infoMap.get(name);
        }
    }

    public static boolean isLoaded() {
        return isLoaded;
    }
}
