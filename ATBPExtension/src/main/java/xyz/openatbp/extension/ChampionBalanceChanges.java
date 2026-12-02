package xyz.openatbp.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class ChampionBalanceChanges {
    private ChampionBalanceChanges() {}

    public static void apply(Map<String, JsonNode> definitions) {
        setStat(definitions, "gunter", "health", 375);
        setStat(definitions, "gunter", "armor", 7);
        setStat(definitions, "gunter", "attackDamagePerLevel", 5);
        setStat(definitions, "gunter", "armorPerLevel", 1);
        setOrAddStat(definitions, "gunter", "armorPenetrationPerLevel", 1);
        setOrAddStat(definitions, "gunter", "spellPenetrationPerLevel", 1);
        setCooldown(definitions, "gunter", 1, 10000);

        addAttackDamageRatio(definitions, "billy", 1, 1);
        addAttackDamageRatio(definitions, "billy", 2, 1);
        setCooldown(definitions, "billy", 2, 12000);
        setDamage(definitions, "billy", 3, 150, 0.5);

        setCooldown(definitions, "bmo", 1, 14000);
        setSpellNumber(definitions, "bmo", 4, "spellDuration", 2000);

        setStat(definitions, "flame", "spellDamage", 40);
        setStat(definitions, "flame", "attackRange", 5.5);
        setStat(definitions, "flame", "armor", 5);
        setStat(definitions, "flame", "spellResist", 5);
        setStat(definitions, "flame", "speed", 2.7);
        setStat(definitions, "flame", "health", 350);
        setDamage(definitions, "flame", 1, null, 1.25);
        setDamage(definitions, "flame", 2, 35, 0.3);
        setSpellNumber(definitions, "flame", 2, "spellDuration", 2000);
        setCooldown(definitions, "flame", 3, 67000);
        setCooldown(definitions, "flame", 4, 18000);
        setDamage(definitions, "flame", 4, 20, 0.3);

        setStat(definitions, "fionna", "armor", 10);
        setStat(definitions, "fionna", "spellResist", 10);
        setStat(definitions, "fionna", "spellDamage", 40);
        setSpellNumber(definitions, "fionna", 1, "spellDuration", 3000);
        setCooldown(definitions, "fionna", 3, 70000);

        setStat(definitions, "cinnamonbun", "speed", 2.85);
        setStat(definitions, "cinnamonbun", "attackRange", 2);
        addAttackDamageRatio(definitions, "cinnamonbun", 1, 1);
        setCooldown(definitions, "cinnamonbun", 2, 12000);
        setDamage(definitions, "cinnamonbun", 2, 20, 0.4);
        setDamage(definitions, "cinnamonbun", 3, 35, 0.5);
        setCooldown(definitions, "cinnamonbun", 3, 65000);

        setStat(definitions, "choosegoose", "speed", 2.9);
        setDamage(definitions, "choosegoose", 1, 10, 0.4);
        setDamage(definitions, "choosegoose", 2, 35, 0.6);
        setDamage(definitions, "choosegoose", 3, null, 1.0);

        setCooldown(definitions, "finn", 2, 14000);

        setCooldown(definitions, "iceking", 2, 18000);

        setCooldown(definitions, "lich", 1, 16000);
        setCooldown(definitions, "lich", 3, 80000);

        setCooldown(definitions, "lsp", 2, 16000);

        setCooldown(definitions, "marceline", 2, 15000);
        setCooldown(definitions, "marceline", 3, 26000);

        setCooldown(definitions, "peppermintbutler", 1, 20000);
        setCooldown(definitions, "peppermintbutler", 3, 57000);

        setCooldown(definitions, "princessbubblegum", 1, 14000);
    }

    private static void setStat(
            Map<String, JsonNode> definitions, String champion, String stat, int value) {
        for (ObjectNode stats : statNodes(definitions, champion)) setNumber(stats, stat, value);
    }

    private static void setStat(
            Map<String, JsonNode> definitions, String champion, String stat, double value) {
        for (ObjectNode stats : statNodes(definitions, champion)) setNumber(stats, stat, value);
    }

    private static void setOrAddStat(
            Map<String, JsonNode> definitions, String champion, String stat, int value) {
        for (ObjectNode stats : statNodes(definitions, champion)) stats.put(stat, value);
    }

    private static void setCooldown(
            Map<String, JsonNode> definitions, String champion, int ability, int cooldown) {
        setSpellNumber(definitions, champion, ability, "spellCoolDown", cooldown);
    }

    private static void setDamage(
            Map<String, JsonNode> definitions,
            String champion,
            int ability,
            Integer damage,
            Double ratio) {
        for (ObjectNode spell : spellNodes(definitions, champion, ability)) {
            if (damage != null) setNumber(spell, "damage", damage);
            if (ratio != null) setNumber(spell, "damageRatio", ratio);
        }
    }

    private static void addAttackDamageRatio(
            Map<String, JsonNode> definitions, String champion, int ability, double ratio) {
        for (ObjectNode spell : spellNodes(definitions, champion, ability)) {
            spell.put("attackDamageRatio", ratio);
        }
    }

    private static void setSpellNumber(
            Map<String, JsonNode> definitions,
            String champion,
            int ability,
            String stat,
            int value) {
        for (ObjectNode spell : spellNodes(definitions, champion, ability)) {
            setNumber(spell, stat, value);
        }
    }

    private static List<ObjectNode> statNodes(Map<String, JsonNode> definitions, String champion) {
        List<ObjectNode> nodes = new ArrayList<>();
        for (ObjectNode actorData : actorDataNodes(definitions, champion)) {
            nodes.add(objectNode(actorData.path("actorStats"), champion + " actorStats"));
        }
        return nodes;
    }

    private static List<ObjectNode> spellNodes(
            Map<String, JsonNode> definitions, String champion, int ability) {
        List<ObjectNode> nodes = new ArrayList<>();
        for (ObjectNode actorData : actorDataNodes(definitions, champion)) {
            nodes.add(objectNode(actorData.path("spell" + ability), champion + " spell" + ability));
        }
        return nodes;
    }

    private static List<ObjectNode> actorDataNodes(
            Map<String, JsonNode> definitions, String champion) {
        List<ObjectNode> nodes = new ArrayList<>();
        for (JsonNode definition : definitions.values()) {
            JsonNode actorData = definition.path("MonoBehaviours").path("ActorData");
            if (actorData.path("actorType").asText().equals("CHAMPION")
                    && actorData.path("actorName").asText().equals(champion)) {
                nodes.add(objectNode(actorData, champion + " ActorData"));
            }
        }
        if (nodes.isEmpty()) {
            throw new IllegalStateException("Missing champion definition: " + champion);
        }
        return nodes;
    }

    private static ObjectNode objectNode(JsonNode node, String path) {
        if (!(node instanceof ObjectNode)) {
            throw new IllegalStateException("Missing champion definition node: " + path);
        }
        return (ObjectNode) node;
    }

    private static void setNumber(ObjectNode node, String field, int value) {
        requireField(node, field);
        node.put(field, value);
    }

    private static void setNumber(ObjectNode node, String field, double value) {
        requireField(node, field);
        node.put(field, value);
    }

    private static void requireField(ObjectNode node, String field) {
        if (!node.has(field)) {
            throw new IllegalStateException(
                    "Missing balance field in champion definition: " + field);
        }
    }
}
