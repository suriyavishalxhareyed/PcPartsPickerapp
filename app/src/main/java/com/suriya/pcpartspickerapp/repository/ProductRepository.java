package com.suriya.pcpartspickerapp.repository;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.suriya.pcpartspickerapp.api.PriceResponse;
import com.suriya.pcpartspickerapp.api.PricingApiService;
import com.suriya.pcpartspickerapp.api.RetrofitClient;
import com.suriya.pcpartspickerapp.api.SearchResponse;
import com.suriya.pcpartspickerapp.model.Product;
import com.suriya.pcpartspickerapp.model.RealmProductCache;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmResults;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {
    private static final String TAG = "ProductRepository";
    private final FirebaseFirestore db;
    private final CollectionReference productsRef;

    public interface OnProductsFetchedListener {
        void onSuccess(List<Product> products);
        void onError(Exception e);
    }

    public interface OnPriceFetchedListener {
        void onSuccess(int priceInRupees);
        void onError(String errorMessage);
    }

    public ProductRepository() {
        db = FirebaseFirestore.getInstance();
        productsRef = db.collection("pc_parts");
    }

    /**
     * Fetches the live price of a product from RapidAPI's Real-Time Amazon Data API
     * using the product's stored ASIN. The price is returned via callback.
     *
     * @param product  The product whose ASIN will be used for the API call
     * @param listener Callback for success (int price in ₹) or error
     */
    public void fetchLivePrice(Product product, OnPriceFetchedListener listener) {
        if (product.getAsin() == null || product.getAsin().isEmpty()) {
            listener.onError("No ASIN available for: " + product.getName());
            return;
        }

        PricingApiService service = RetrofitClient.getApiService();
        Call<PriceResponse> call = service.getLivePrice(
                RetrofitClient.RAPIDAPI_KEY,
                RetrofitClient.RAPIDAPI_HOST,
                product.getAsin(),
                RetrofitClient.COUNTRY,
                "10",   // limit: fetch top 10 offers
                "1"     // page: first page
        );

        call.enqueue(new Callback<PriceResponse>() {
            @Override
            public void onResponse(Call<PriceResponse> call, Response<PriceResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PriceResponse body = response.body();
                    if (body.getData() != null) {
                        int price = body.getData().getLowestPriceInt();
                        if (price > 0) {
                            listener.onSuccess(price);
                        } else {
                            listener.onError("Price unavailable or could not be parsed.");
                        }
                    } else {
                        listener.onError("API returned empty data.");
                    }
                } else {
                    listener.onError("API error: HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<PriceResponse> call, Throwable t) {
                Log.e(TAG, "fetchLivePrice failed", t);
                listener.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void getProductsByCategory(String category, OnProductsFetchedListener listener) {
        productsRef.whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Product p = document.toObject(Product.class);
                        p.setId(document.getId());
                        products.add(p);
                    }
                    listener.onSuccess(products);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching products", e);
                    listener.onError(e);
                });
    }

    public void searchProducts(String queryStr, OnProductsFetchedListener listener) {
        String query = queryStr.toLowerCase();
        productsRef.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> results = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Product p = document.toObject(Product.class);
                        p.setId(document.getId());
                        if (p.getName().toLowerCase().contains(query) || p.getCategory().toLowerCase().contains(query)) {
                            results.add(p);
                        }
                    }
                    listener.onSuccess(results);
                })
                .addOnFailureListener(listener::onError);
    }

    public void getAllProducts(OnProductsFetchedListener listener) {
        productsRef.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Product p = document.toObject(Product.class);
                        p.setId(document.getId());
                        products.add(p);
                    }
                    listener.onSuccess(products);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching all products", e);
                    listener.onError(e);
                });
    }

    /**
     * Clears the Realm cache manually.
     */
    public void clearCache() {
        try (Realm realm = Realm.getDefaultInstance()) {
            realm.executeTransaction(r -> r.delete(RealmProductCache.class));
            Log.d(TAG, "Realm product cache cleared.");
        } catch (Exception e) {
            Log.e(TAG, "Failed to clear Realm cache", e);
        }
    }

    /** Cache TTL: 1 hour in milliseconds */
    private static final long CACHE_TTL_MS = 60 * 60 * 1000L;

    /**
     * Fetches products for a given category from Amazon via the /search endpoint.
     * Results are cached in MongoDB Realm for 1 hour to conserve API quota.
     *
     * @param category    Display category name (e.g. "CPUs")
     * @param searchQuery Amazon search keyword (e.g. "desktop cpu processor")
     * @param listener    Callback
     */
    public void fetchProductsFromAmazon(String category, String searchQuery, OnProductsFetchedListener listener) {
        // 1. Check Realm cache first
        try (Realm realm = Realm.getDefaultInstance()) {
            RealmResults<RealmProductCache> cached = realm.where(RealmProductCache.class)
                    .equalTo("category", category)
                    .findAll();

            if (!cached.isEmpty()) {
                long oldest = Long.MAX_VALUE;
                for (RealmProductCache c : cached) {
                    if (c.getFetchedAt() < oldest) oldest = c.getFetchedAt();
                }
                boolean isFresh = (System.currentTimeMillis() - oldest) < CACHE_TTL_MS;
                if (isFresh) {
                    // Serve from cache
                    List<Product> products = new ArrayList<>();
                    for (RealmProductCache c : cached) {
                        products.add(new Product(null, c.getCategory(), c.getName(),
                                c.getPriceInr(), c.getImageUrl(),
                                c.getAmazonUrl(),
                                c.getRating(), c.getAsin()));
                    }
                    Log.d(TAG, "Serving " + products.size() + " products from Realm cache for: " + category);
                    listener.onSuccess(products);
                    return;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Realm cache read failed, fetching from API", e);
        }

        // 2. Cache is stale or empty — call RapidAPI
        RetrofitClient.getApiService().searchProducts(
                RetrofitClient.RAPIDAPI_KEY,
                RetrofitClient.RAPIDAPI_HOST,
                searchQuery,
                "1",
                RetrofitClient.COUNTRY
        ).enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (!response.isSuccessful()) {
                    String errorMsg = "API error: HTTP " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " - " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {}
                    Log.e(TAG, errorMsg);
                    listener.onError(new Exception(errorMsg));
                    return;
                }
                
                if (response.body() == null
                        || response.body().getData() == null
                        || response.body().getData().getProducts() == null) {
                    listener.onError(new Exception("API returned empty data"));
                    return;
                }

                List<SearchResponse.SearchProduct> apiProducts = response.body().getData().getProducts();
                final List<Product> products = new ArrayList<>();

                // 3. Build product list from API results
                for (SearchResponse.SearchProduct sp : apiProducts) {
                    if (sp.getAsin() == null) continue;

                    int priceInr = sp.getPriceInr();
                    
                    // 🔥 CRITICAL: Filter out unavailable parts (no price or explicit "out of stock")
                    if (priceInr <= 0) {
                        Log.d(TAG, "Skipping unavailable product: " + sp.getProductTitle());
                        continue;
                    }

                    // Also filter by title keywords for availability if necessary
                    String titleLower = sp.getProductTitle().toLowerCase();
                    if (titleLower.contains("currently unavailable") || titleLower.contains("out of stock")) {
                        Log.d(TAG, "Skipping out of stock product: " + sp.getProductTitle());
                        continue;
                    }

                    // 🔥 Filter out Laptops/Notebooks
                    if (titleLower.contains("laptop") || titleLower.contains("notebook")) {
                        Log.d(TAG, "Skipping laptop/notebook: " + sp.getProductTitle());
                        continue;
                    }

                    String amazonUrl = sp.getProductUrl() != null
                            ? sp.getProductUrl()
                            : "https://www.amazon.com/dp/" + sp.getAsin();

                    products.add(new Product(null, category, sp.getProductTitle(),
                            priceInr, sp.getProductPhoto(),
                            amazonUrl,
                            sp.getStarRating(), sp.getAsin()));
                }

                // 4. Cache results to Realm in a single transaction
                if (!products.isEmpty()) {
                    try (Realm realm = Realm.getDefaultInstance()) {
                        realm.executeTransaction(r -> {
                            // Clear old entries for this category first
                            r.where(RealmProductCache.class)
                                    .equalTo("category", category)
                                    .findAll().deleteAllFromRealm();

                            // Insert all new entries
                            for (Product p : products) {
                                RealmProductCache rpc = r.createObject(
                                        RealmProductCache.class, p.getAsin());
                                rpc.setName(p.getName());
                                rpc.setPriceInr(p.getPrice());
                                rpc.setImageUrl(p.getImageUrl());
                                rpc.setAmazonUrl(p.getAmazonUrl());
                                rpc.setRating(p.getRating());
                                rpc.setCategory(category);
                                rpc.setFetchedAt(System.currentTimeMillis());
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "Realm write failed — products still returned in memory", e);
                    }
                }

                Log.d(TAG, "Fetched " + products.size() + " products from Amazon for: " + category);
                listener.onSuccess(products);
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                Log.e(TAG, "Amazon search failed", t);
                listener.onError(new Exception("Network error: " + t.getMessage()));
            }
        });
    }
}

