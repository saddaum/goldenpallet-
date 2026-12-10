package com.example.goldenpalette

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

data class OutfitPreset(
    val title: String,
    val occasion: String,
    val topHex: String,
    val topName: String,
    val bottomHex: String,
    val bottomName: String,
    val accentHex: String,
    val accentName: String
)

fun detectUndertoneFromBitmap(bitmap: Bitmap): String {
    val cx = bitmap.width / 2
    val cy = bitmap.height / 2
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0
    for (dx in -4..4 step 2) {
        for (dy in -4..4 step 2) {
            val px = bitmap.getPixel(
                (cx + dx).coerceIn(0, bitmap.width - 1),
                (cy + dy).coerceIn(0, bitmap.height - 1)
            )
            rSum += android.graphics.Color.red(px)
            gSum += android.graphics.Color.green(px)
            bSum += android.graphics.Color.blue(px)
            count++
        }
    }
    val r = (rSum / count).toFloat()
    val g = (gSum / count).toFloat()
    val b = (bSum / count).toFloat()
    val warmth = (r * 0.5f + g * 0.5f) - b
    return when {
        warmth > 28f -> "Warm"
        warmth < 14f -> "Cool"
        else -> "Neutral"
    }
}

fun getWarmOutfits(): List<OutfitPreset> = listOf(
    OutfitPreset("Olive & Cream", "Casual", "#4A5D23", "Olive Green", "#EFECE6", "Warm Cream", "#8B4513", "Saddle Tan"),
    OutfitPreset("Terracotta Walk", "Casual", "#A04020", "Terracotta", "#2B2D2F", "Charcoal", "#D4AF37", "Antique Gold"),
    OutfitPreset("Mustard & Navy", "Casual", "#B8860B", "Mustard", "#1B263B", "Deep Navy", "#6F4E37", "Coffee Brown"),
    OutfitPreset("Sand & Espresso", "Casual", "#C2B280", "Warm Sand", "#3B2F2F", "Espresso", "#800020", "Burgundy"),
    OutfitPreset("Forest & Khaki", "Casual", "#2E5A36", "Forest Green", "#D8CAB8", "Khaki Chino", "#9E472A", "Rust Leather"),
    OutfitPreset("Rust & Denim", "Casual", "#8B3A2B", "Rust Red", "#243447", "Raw Denim", "#C8A951", "Brass"),

    OutfitPreset("Warm Navy Suit", "Office", "#1D2D44", "Warm Navy", "#E8E4D9", "Ivory Trouser", "#8B4513", "Cognac Belt"),
    OutfitPreset("Espresso Blazer", "Office", "#3E2723", "Espresso", "#D7CCC8", "Taupe", "#B8860B", "Gold Watch"),
    OutfitPreset("Olive Tailored", "Office", "#3B4D2B", "Dark Olive", "#262626", "Charcoal", "#A0522D", "Sienna"),
    OutfitPreset("Camel & Slate", "Office", "#A67B5B", "Camel", "#2F3640", "Slate Grey", "#5C2C16", "Chestnut"),
    OutfitPreset("Teal Executive", "Office", "#1E565C", "Warm Teal", "#EAE6DF", "Off-White", "#8D5524", "Tan Leather"),
    OutfitPreset("Maroon & Cream", "Office", "#6A1B21", "Warm Maroon", "#F2EFE9", "Cream", "#C59B27", "Gold"),

    OutfitPreset("Saffron Royal", "Ethnic", "#C66B19", "Saffron", "#F5F0E6", "Raw Silk", "#6A1B21", "Maroon Mojari"),
    OutfitPreset("Emerald Kurta", "Ethnic", "#245C36", "Warm Emerald", "#EFECE6", "Off-White", "#C59B27", "Zari Gold"),
    OutfitPreset("Rust Festive", "Ethnic", "#9A3324", "Brick Rust", "#EAE0D5", "Beige", "#4A3728", "Dark Tan"),
    OutfitPreset("Mustard Silk", "Ethnic", "#C49102", "Haldi Gold", "#222222", "Black", "#7A2021", "Crimson"),
    OutfitPreset("Teal & Ivory", "Ethnic", "#1B5E63", "Peacock Teal", "#F7F4EB", "Ivory", "#B5651D", "Copper"),
    OutfitPreset("Wine & Gold", "Ethnic", "#5E1924", "Deep Wine", "#E6DFD3", "Sand", "#D4AF37", "Gold"),

    OutfitPreset("Midnight Bronze", "Party", "#1A2238", "Midnight", "#2B2B2B", "Jet Black", "#B87333", "Bronze"),
    OutfitPreset("Burgundy Night", "Party", "#5C1625", "Burgundy", "#1F2421", "Onyx", "#D4AF37", "Gold"),
    OutfitPreset("Deep Forest", "Party", "#1B3B2B", "Pine", "#2C2C2C", "Charcoal", "#9E472A", "Cognac"),
    OutfitPreset("Chocolate Luxe", "Party", "#362218", "Dark Cocoa", "#E5DFD5", "Cream", "#C59B27", "Gold"),
    OutfitPreset("Copper & Black", "Party", "#8C3B2B", "Copper", "#181818", "Black", "#D9B382", "Champagne"),
    OutfitPreset("Indigo Evening", "Party", "#23395D", "Indigo", "#242424", "Slate", "#A0522D", "Tan")
)
fun getCoolOutfits(): List<OutfitPreset> = listOf(
    OutfitPreset("Emerald & Crisp", "Casual", "#1B6B4A", "Emerald", "#F4F6F8", "Crisp White", "#5A1832", "Oxblood"),
    OutfitPreset("Royal & Grey", "Casual", "#1D4ED8", "Royal Blue", "#4B5563", "Cool Grey", "#1F2937", "Obsidian"),
    OutfitPreset("Burgundy & Ice", "Casual", "#6D1A36", "Burgundy", "#E5E7EB", "Ice Grey", "#1E3A8A", "Cobalt"),
    OutfitPreset("Charcoal & White", "Casual", "#2D3138", "Charcoal", "#F8FAFC", "Pure White", "#7F1D1D", "Crimson"),
    OutfitPreset("Plum & Slate", "Casual", "#4C1D57", "Deep Plum", "#334155", "Slate", "#94A3B8", "Silver"),
    OutfitPreset("Cobalt & Denim", "Casual", "#1E40AF", "Cobalt", "#1E293B", "Dark Denim", "#64748B", "Steel"),

    OutfitPreset("Charcoal Suit", "Office", "#272A30", "Charcoal", "#F1F5F9", "Crisp White", "#6D1A36", "Burgundy Tie"),
    OutfitPreset("Navy & Silver", "Office", "#172554", "True Navy", "#CBD5E1", "Silver Grey", "#1E293B", "Black Leather"),
    OutfitPreset("Slate & Ice", "Office", "#334155", "Cool Slate", "#F8FAFC", "Snow White", "#1D4ED8", "Sapphire"),
    OutfitPreset("Burgundy Blazer", "Office", "#58182C", "Wine", "#374151", "Graphite", "#9CA3AF", "Platinum"),
    OutfitPreset("Pine & Grey", "Office", "#14533C", "Cool Pine", "#D1D5DB", "Ash Grey", "#111827", "Onyx"),
    OutfitPreset("Steel Blue", "Office", "#2B4C7E", "Steel Blue", "#E2E8F0", "Mist Grey", "#4C1D57", "Plum"),

    OutfitPreset("Royal Sapphire", "Ethnic", "#1E3A8A", "Sapphire", "#F8FAFC", "Pure White", "#94A3B8", "Silver"),
    OutfitPreset("Wine & Silver", "Ethnic", "#5B162C", "Cool Wine", "#E2E8F0", "Ice Silk", "#475569", "Pewter"),
    OutfitPreset("Emerald & Ash", "Ethnic", "#145A41", "Jewel Green", "#F1F5F9", "White", "#1E293B", "Charcoal"),
    OutfitPreset("Plum & White", "Ethnic", "#4A154B", "Royal Plum", "#F8FAFC", "Crisp White", "#94A3B8", "Silver"),
    OutfitPreset("Midnight & Ice", "Ethnic", "#0F172A", "Midnight", "#E2E8F0", "Silver White", "#1D4ED8", "Cobalt"),
    OutfitPreset("Berry Festive", "Ethnic", "#701A3C", "Deep Berry", "#F3F4F6", "Pearl White", "#334155", "Slate"),

    OutfitPreset("Obsidian & Ruby", "Party", "#16181D", "Obsidian", "#272A30", "Graphite", "#881337", "Ruby"),
    OutfitPreset("Sapphire Night", "Party", "#172554", "Deep Sapphire", "#1E293B", "Midnight", "#CBD5E1", "Silver"),
    OutfitPreset("Velvet Plum", "Party", "#3B0764", "Velvet Plum", "#18181B", "Jet Black", "#94A3B8", "Steel"),
    OutfitPreset("Emerald Noir", "Party", "#064E3B", "Dark Emerald", "#1F2937", "Charcoal", "#E2E8F0", "Platinum"),
    OutfitPreset("Graphite & Blue", "Party", "#27272A", "Graphite", "#111827", "Black", "#2563EB", "Electric Blue"),
    OutfitPreset("Crimson Noir", "Party", "#651024", "Cool Crimson", "#18181B", "Black", "#9CA3AF", "Silver")
)

fun getNeutralOutfits(): List<OutfitPreset> = listOf(
    OutfitPreset("Sage & Off-White", "Casual", "#4D6B53", "Sage Green", "#F3F1EC", "Off-White", "#7C4D34", "Cognac"),
    OutfitPreset("Teal & Taupe", "Casual", "#1F5E63", "Deep Teal", "#D6CFC7", "Soft Taupe", "#2C2C2C", "Charcoal"),
    OutfitPreset("Slate & Sand", "Casual", "#3B4D61", "Slate Blue", "#EAE5DC", "Sand", "#6E352C", "Chestnut"),
    OutfitPreset("Dusty Rose", "Casual", "#8E4A50", "Dusty Rose", "#2B2D2F", "Charcoal", "#C8B8A6", "Stone"),
    OutfitPreset("Navy & Stone", "Casual", "#1E324A", "Classic Navy", "#E5E0D8", "Stone", "#8B5A2B", "Walnut"),
    OutfitPreset("Charcoal & Sage", "Casual", "#323639", "Charcoal", "#D8E0D9", "Pale Sage", "#5C3A21", "Espresso"),

    OutfitPreset("Slate Executive", "Office", "#2F4156", "Slate Navy", "#F2EFE9", "Alabaster", "#7C4D34", "Cognac"),
    OutfitPreset("Taupe & Black", "Office", "#6E6359", "Warm Taupe", "#1E1E1E", "Jet Black", "#A89F91", "Brushed Steel"),
    OutfitPreset("Deep Teal Suit", "Office", "#184E54", "Teal", "#E6E2DA", "Off-White", "#5C3A21", "Walnut"),
    OutfitPreset("Sage Blazer", "Office", "#465E4C", "Muted Sage", "#2A2D30", "Charcoal", "#8C583A", "Tan"),
    OutfitPreset("Navy & Grey", "Office", "#1B2E46", "Navy", "#D1D5DB", "Dove Grey", "#6A2E35", "Bordeaux"),
    OutfitPreset("Graphite Minimal", "Office", "#2C3034", "Graphite", "#F5F5F4", "Warm White", "#78553A", "Leather"),

    OutfitPreset("Jade & Ivory", "Ethnic", "#2A6356", "Jade Green", "#F5F2EB", "Ivory", "#9E7B3C", "Muted Gold"),
    OutfitPreset("Dusty Plum", "Ethnic", "#5B3246", "Dusty Plum", "#EFECE6", "Cream", "#7C4D34", "Tan"),
    OutfitPreset("Peacock & Sand", "Ethnic", "#1B525E", "Peacock", "#E8E1D5", "Sand", "#8C6239", "Bronze"),
    OutfitPreset("Sage Festive", "Ethnic", "#4E6E58", "Festive Sage", "#F7F5F0", "Off-White", "#6A2E35", "Maroon"),
    OutfitPreset("Indigo & Cream", "Ethnic", "#253B56", "Muted Indigo", "#F3EFE6", "Cream", "#9E7B3C", "Antique Gold"),
    OutfitPreset("Rosewood Kurta", "Ethnic", "#6E353B", "Rosewood", "#EAE5DC", "Alabaster", "#4A3C31", "Espresso"),

    OutfitPreset("Teal Noir", "Party", "#143D42", "Dark Teal", "#1C1C1E", "Black", "#9E7B3C", "Champagne"),
    OutfitPreset("Bordeaux Night", "Party", "#541E2B", "Bordeaux", "#232528", "Charcoal", "#A89F91", "Steel"),
    OutfitPreset("Midnight Sage", "Party", "#263B30", "Deep Sage", "#18181B", "Onyx", "#8C583A", "Cognac"),
    OutfitPreset("Slate & Black", "Party", "#293845", "Dark Slate", "#141414", "Black", "#C8B8A6", "Stone"),
    OutfitPreset("Espresso Noir", "Party", "#362822", "Espresso", "#1E1E1E", "Black", "#B08D57", "Muted Gold"),
    OutfitPreset("Indigo Dusk", "Party", "#1D2D44", "Dusk Indigo", "#262626", "Graphite", "#7C4D34", "Tan")
)

fun getCuratedOutfits(undertone: String, occasion: String): List<OutfitPreset> {
    val list = when (undertone) {
        "Warm" -> getWarmOutfits()
        "Cool" -> getCoolOutfits()
        else -> getNeutralOutfits()
    }
    return list.filter { it.occasion == occasion }
}
