package com.suriya.pcpartspickerapp.ai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.BuildConfig;
import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.cart.CartItem;
import com.suriya.pcpartspickerapp.model.Product;
import com.suriya.pcpartspickerapp.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AiAssistantActivity extends AppCompatActivity {

    private static final String HF_TOKEN = BuildConfig.HF_TOKEN;
    private static final String HF_MODEL = "meta-llama/Llama-3.1-8B-Instruct";
    
    // 🔥 Verified Hugging Face Router URL
    private static final String HF_ROUTER_URL = "https://router.huggingface.co/";

    private RecyclerView rvChat;
    private EditText etMessage;
    private ImageButton btnSend;
    private ProgressBar progressBar;

    private List<ChatMessage> messagesList;
    private ChatAdapter chatAdapter;
    private Handler mainHandler;

    private String databaseContext = "";
    private final List<Product> brainProducts = new ArrayList<>();
    private HuggingFaceApiService hfService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        Toolbar toolbar = findViewById(R.id.toolbarAi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI Build Advisor");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressBarAi);

        messagesList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messagesList);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(chatAdapter);

        mainHandler = new Handler(Looper.getMainLooper());

        // Initialize with the Router URL
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(HF_ROUTER_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        hfService = retrofit.create(HuggingFaceApiService.class);

        fetchDatabaseForAI();

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                sendMessage(text);
            }
        });
    }

    private void fetchDatabaseForAI() {
        progressBar.setVisibility(View.VISIBLE);
        ProductRepository repo = new ProductRepository();
        
        // 🔥 Now fetching live data for multiple categories to populate AI "Brain"
        String[] categories = {"CPUs", "GPUs", "RAM", "SSDs", "Motherboards", "Monitor", "Mouse", "Keyboard", "Computer Case"};
        brainProducts.clear();
        
        final int[] categoriesLoaded = {0};
        
        for (String cat : categories) {
            String query = cat;
            if (cat.equals("CPUs")) query = "desktop processor intel amd";
            else if (cat.equals("GPUs")) query = "gaming graphics card nvidia amd";
            
            repo.fetchProductsFromAmazon(cat, query, new ProductRepository.OnProductsFetchedListener() {
                @Override
                public void onSuccess(List<Product> products) {
                    synchronized (brainProducts) {
                        brainProducts.addAll(products);
                    }
                    checkAllCategories(categoriesLoaded, categories.length);
                }

                @Override
                public void onError(Exception e) {
                    checkAllCategories(categoriesLoaded, categories.length);
                }
            });
        }
    }

    private void checkAllCategories(int[] counter, int total) {
        counter[0]++;
        if (counter[0] == total) {
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                StringBuilder sb = new StringBuilder();
                // 📉 Optimization: Limit products in AI context to avoid "context_length_exceeded"
                // We'll take up to 6 products per category to stay under the 8192 token limit.
                java.util.Map<String, Integer> catCount = new java.util.HashMap<>();
                for (Product p : brainProducts) {
                    String cat = p.getCategory();
                    int count = catCount.getOrDefault(cat, 0);
                    if (count < 6) {
                        sb.append("- ").append(p.getName())
                          .append(" (₹").append(p.getPrice())
                          .append(", ASIN: ").append(p.getAsin()).append(")\n");
                        catCount.put(cat, count + 1);
                    }
                }
                databaseContext = sb.toString();
                addMessage("Hello! I've fetched live Amazon prices for "
                        + brainProducts.size() + " components. How can I help you build your PC today?",
                        false, null);
            });
        }
    }

    private void sendMessage(String userText) {
        addMessage(userText, true, null);
        etMessage.setText("");
        progressBar.setVisibility(View.VISIBLE);

        String inventoryContext = databaseContext.isEmpty() ? "No stock." : databaseContext;

        StringBuilder cartContext = new StringBuilder();
        List<CartItem> cart = CartItem.getCart();
        if (cart.isEmpty()) {
            cartContext.append("Cart is empty.");
        } else {
            cartContext.append("Cart: ");
            for (CartItem c : cart) {
                cartContext.append(c.getQuantity()).append("x ").append(c.getItemName()).append(", ");
            }
        }

        // 🧠 CLEAN MESSAGES FORMAT (No more weird tags!)
        List<ChatRequest.Message> messages = new ArrayList<>();
        
        // 1. System Role (The logic)
        String systemContent = "You are your helper in pcpartspicking, a friendly and expert PC build assistant.\n" +
                "CRITICAL INSTRUCTIONS:\n" +
                "1. ONLY recommend products from the INVENTORY list below. Do NOT use outside knowledge.\n" +
                "2. When you recommend a part, you MUST append the tag: [ADD_TO_CART: ASIN].\n" +
                "3. If a part is not in the INVENTORY, say you don't have it.\n" +
                "4. Be friendly and concise.\n\n" +
                "INVENTORY:\n" + inventoryContext + "\n" +
                "USER CART: " + cartContext.toString();
        messages.add(new ChatRequest.Message("system", systemContent));

        // 2. Add last 4 messages for context (Reduced from 6 to save tokens)
        int start = Math.max(0, messagesList.size() - 4);
        boolean firstUserMessageFound = false;
        for (int i = start; i < messagesList.size(); i++) {
            ChatMessage m = messagesList.get(i);
            
            // Skip leading assistant messages until we find the first user message
            if (!firstUserMessageFound && !m.isUser()) {
                continue;
            }
            firstUserMessageFound = true;
            
            messages.add(new ChatRequest.Message(m.isUser() ? "user" : "assistant", m.getText()));
        }

        ChatRequest request = new ChatRequest(HF_MODEL, messages);

        hfService.chatCompletion("Bearer " + HF_TOKEN, request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null) {
                        String aiResponse = response.body().getContent();
                        Product recommendedProduct = null;
                        
                        if (aiResponse.contains("ADD_TO_CART")) {
                            recommendedProduct = findProductInBrain(aiResponse);
                            
                            // 🤖 ROBUST PARSER: Finds tags like [ADD_TO_CART: ASIN] or [ADD_TO_CART:ASIN]
                            String responseUpper = aiResponse.toUpperCase();
                            int searchIndex = 0;
                            while ((searchIndex = responseUpper.indexOf("ADD_TO_CART", searchIndex)) != -1) {
                                int openBracket = aiResponse.lastIndexOf("[", searchIndex);
                                int closeBracket = aiResponse.indexOf("]", searchIndex);
                                
                                if (closeBracket != -1) {
                                    // Extract the segment between the tag and the bracket
                                    String segment = aiResponse.substring(searchIndex, closeBracket);
                                    // Extract the ASIN (everything after the colon)
                                    String asin = "";
                                    if (segment.contains(":")) {
                                        asin = segment.substring(segment.indexOf(":") + 1).trim();
                                        // 🛡️ REMOVE NON-ALPHANUMERIC (in case AI adds punctuation)
                                        asin = asin.replaceAll("[^a-zA-Z0-9]", "");
                                    }
                                    
                                    if (!asin.isEmpty()) {
                                        Log.d("AiAssistant", "Parsed ASIN from AI: '" + asin + "'");
                                        boolean found = false;
                                        if (brainProducts != null) {
                                            for (Product p : brainProducts) {
                                                if (p.getAsin() != null && p.getAsin().equalsIgnoreCase(asin)) {
                                                    Log.d("AiAssistant", "Match found! Adding to cart: " + p.getName() + " (ASIN: " + p.getAsin() + ")");
                                                    CartItem.add(p.getName(), String.valueOf(p.getPrice()), 1, p.getAmazonUrl(), p.getAsin());
                                                    Toast.makeText(AiAssistantActivity.this, "Added: " + p.getName(), Toast.LENGTH_SHORT).show();
                                                    found = true;
                                                    break;
                                                }
                                            }
                                            
                                            // Fallback: If ASIN match failed, try matching the exact name ONLY if recommendedProduct is still null
                                            if (!found && recommendedProduct == null) {
                                                for (Product p : brainProducts) {
                                                    if (aiResponse.contains(p.getName())) {
                                                        Log.d("AiAssistant", "Fallback match found by name! Adding: " + p.getName());
                                                        CartItem.add(p.getName(), String.valueOf(p.getPrice()), 1, p.getAmazonUrl(), p.getAsin());
                                                        Toast.makeText(AiAssistantActivity.this, "Added: " + p.getName(), Toast.LENGTH_SHORT).show();
                                                        found = true;
                                                        break;
                                                    }
                                                }
                                            }
                                        } else {
                                            Log.w("AiAssistant", "brainProducts is null, cannot match ASIN");
                                        }
                                    }
                                    searchIndex = closeBracket;
                                } else {
                                    searchIndex += 11;
                                }
                            }
                        }

                        addMessage(aiResponse.trim(), false, recommendedProduct);

                    } else if (response.code() == 429) {
                        addMessage("The AI is currently receiving too many requests. Please wait a few seconds and try again.", false, null);
                    } else {
                        // 🔍 IMPROVED ERROR LOGGING: Get the actual message from the server
                        String errorMsg = "API Error: " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                String body = response.errorBody().string();
                                Log.e("AiAssistant", "Server Error Body: " + body);
                                // If the error body is JSON, we can try to extract the message, but for now just show it
                                errorMsg += " - " + body;
                            }
                        } catch (Exception e) {
                            Log.e("AiAssistant", "Failed to read error body", e);
                        }
                        addMessage(errorMsg + ". Please try again later.", false, null);
                    }
                });
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    addMessage("Network error: " + t.getMessage(), false, null);
                });
            }
        });
    }

    private Product findProductInBrain(String response) {
        int start = response.indexOf("[ADD_TO_CART:");
        int end = response.indexOf("]", start);
        if (start != -1 && end != -1) {
            String asin = response.substring(start + 13, end).trim();
            return findProductByAsin(asin);
        }
        return null;
    }

    private Product findProductByAsin(String asin) {
        if (brainProducts != null) {
            for (Product p : brainProducts) {
                if (p.getAsin() != null && p.getAsin().equalsIgnoreCase(asin)) return p;
            }
        }
        return null;
    }


    private void addMessage(String text, boolean isUser, Product product) {
        messagesList.add(new ChatMessage(text, isUser, product));
        chatAdapter.notifyItemInserted(messagesList.size() - 1);
        rvChat.scrollToPosition(messagesList.size() - 1);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
