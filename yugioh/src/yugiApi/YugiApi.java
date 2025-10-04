package yugiApi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class YugiApi {
    // Solo obtener cartas de tipo monstruo (Normal, Effect, Ritual, Fusion)
    private static final String API_URL = "https://db.ygoprodeck.com/api/v7/cardinfo.php?type=Normal%20Monster,Effect%20Monster,Ritual%20Monster,Fusion%20Monster";
    private List<Card> allMonsters;
    private Random random;

    public YugiApi() {
        this.random = new Random();
        this.allMonsters = new ArrayList<>();
    }

    public void loadMonsters() throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder content = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }

        in.close();
        conn.disconnect();

        // Parsear JSON
        JSONObject jsonResponse = new JSONObject(content.toString());
        JSONArray data = jsonResponse.getJSONArray("data");

        for (int i = 0; i < data.length(); i++) {
            JSONObject cardJson = data.getJSONObject(i);

            // Validar que tenga ATK y DEF numéricos (no "?" o null)
            if (!cardJson.has("atk") || !cardJson.has("def")) {
                continue; // Saltar cartas sin ATK o DEF
            }

            // Verificar que sean valores numéricos
            Object atkObj = cardJson.get("atk");
            Object defObj = cardJson.get("def");
            
            if (!(atkObj instanceof Integer) || !(defObj instanceof Integer)) {
                continue; // Saltar cartas con ATK o DEF no numéricos (ej: "?")
            }

            String name = cardJson.getString("name");
            int atk = cardJson.getInt("atk");
            int def = cardJson.getInt("def");
            int level = cardJson.optInt("level", 1);
            String type = cardJson.getString("type");
            String attribute = cardJson.optString("attribute", "UNKNOWN");
            String description = cardJson.optString("desc", "");

            // Obtener URL de la imagen
            String imageUrl = "";
            if (cardJson.has("card_images")) {
                JSONArray images = cardJson.getJSONArray("card_images");
                if (images.length() > 0) {
                    imageUrl = images.getJSONObject(0).getString("image_url");
                }
            }

            // Solo agregar monstruos con valores válidos
            Card card = new Card(name, atk, def, level, type, attribute, imageUrl, description);
            allMonsters.add(card);
        }
        
        System.out.println("✅ Se cargaron " + allMonsters.size() + " cartas de monstruo válidas desde la API");
    }

    public List<Card> getRandomCards(int count) {
        List<Card> randomCards = new ArrayList<>();
        if (allMonsters.isEmpty()) {
            return randomCards;
        }

        for (int i = 0; i < count; i++) {
            int randomIndex = random.nextInt(allMonsters.size());
            randomCards.add(allMonsters.get(randomIndex));
        }

        return randomCards;
    }

    public int getTotalMonsters() {
        return allMonsters.size();
    }
}
