package yugiApi;

public class Card {
    private String name;
    private int atk;
    private int def;
    private int level;
    private String type;
    private String attribute;
    private String imageUrl;
    private String description;

    public Card(String name, int atk, int def, int level, String type, String attribute, String imageUrl, String description) {
        this.name = name;
        this.atk = atk;
        this.def = def;
        this.level = level;
        this.type = type;
        this.attribute = attribute;
        this.imageUrl = imageUrl;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public int getAtk() {
        return atk;
    }

    public int getDef() {
        return def;
    }

    public int getLevel() {
        return level;
    }

    public String getType() {
        return type;
    }

    public String getAttribute() {
        return attribute;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name + " (ATK:" + atk + "/DEF:" + def + ")";
    }
}

