package com.example.data

import com.example.R
import com.example.model.GroceryCategory
import com.example.model.GroceryProduct

object GroceryCatalog {
    val deliverySlots = listOf(
        "Today, 2:00 - 4:00 PM",
        "Today, 5:00 - 7:00 PM",
        "Tomorrow, 9:00 - 11:00 AM",
        "Tomorrow, 1:00 - 3:00 PM"
    )

    val products: List<GroceryProduct> = listOf(
        // Produce
        GroceryProduct(
            id = "prod_avocado",
            name = "Organic Hass Avocados",
            category = GroceryCategory.PRODUCE,
            unit = "Bag of 3",
            priceCents = 499,
            originalPriceCents = 599,
            badge = "Save $1",
            origin = "San Diego Farms, CA",
            description = "Creamy, buttery Hass avocados hand-picked at peak oil content for toast, salads, and fresh guacamole.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_tomatoes",
            name = "Heirloom Cherry Tomatoes",
            category = GroceryCategory.PRODUCE,
            unit = "12 oz vine",
            priceCents = 399,
            badge = "Peak Season",
            origin = "Willow Creek Greenhouse",
            description = "Sun-ripened vine-on tomatoes bursting with sweet garden flavor. Ideal for roasting or tossing raw with basil.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_blueberries",
            name = "Wild Mountain Blueberries",
            category = GroceryCategory.PRODUCE,
            unit = "1 pint",
            priceCents = 549,
            origin = "Willamette Valley, OR",
            description = "Plump, antioxidant-rich blueberries picked early morning and chilled within two hours of harvest.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_kale",
            name = "Crisp Tuscan Kale",
            category = GroceryCategory.PRODUCE,
            unit = "1 bunch",
            priceCents = 299,
            origin = "Salinas Valley, CA",
            description = "Deep green, tender Lacinato kale leaves washed and bundled fresh. Wonderful massaged in lemon dressing or sauteed.",
            rating = 4.7,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_carrots",
            name = "Rainbow Baby Carrots",
            category = GroceryCategory.PRODUCE,
            unit = "1 lb bunch",
            priceCents = 349,
            origin = "Riverbend Organics",
            description = "Sweet, crunchy heritage carrots with feathery green tops intact. Roast with honey and thyme for an easy side.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_oranges",
            name = "Navel Oranges",
            category = GroceryCategory.PRODUCE,
            unit = "2 lb bag",
            priceCents = 449,
            originalPriceCents = 529,
            badge = "Deal",
            origin = "Ojai Groves, CA",
            description = "Easy-peel, seedless sweet oranges loaded with bright citrus juice. Great for breakfast or afternoon snacks.",
            rating = 4.7,
            organic = false,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),

        // Dairy
        GroceryProduct(
            id = "prod_milk",
            name = "Pasture-Raised Whole Milk",
            category = GroceryCategory.DAIRY,
            unit = "64 fl oz glass",
            priceCents = 599,
            badge = "Bestseller",
            origin = "Cloverleaf Creamery",
            description = "Rich, non-homogenized whole milk from grass-fed cows bottled in reusable returnable glass.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_eggs",
            name = "Free-Range Brown Eggs",
            category = GroceryCategory.DAIRY,
            unit = "1 dozen large",
            priceCents = 649,
            origin = "Meadowbrook Coop",
            description = "Vibrant amber-yolked eggs from hens foraging on open clover pastures year-round.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_butter",
            name = "Cultured Sea Salt Butter",
            category = GroceryCategory.DAIRY,
            unit = "8 oz block",
            priceCents = 529,
            origin = "Alder Creek Dairy",
            description = "Small-batch slow-churned European-style butter finished with flaky Pacific sea salt.",
            rating = 4.8,
            organic = false,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_yogurt",
            name = "Greek Whole Milk Yogurt",
            category = GroceryCategory.DAIRY,
            unit = "32 oz tub",
            priceCents = 579,
            origin = "Straus Creamery",
            description = "Thick, velvety strained Greek yogurt with live active cultures and zero added sugars.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),

        // Bakery
        GroceryProduct(
            id = "prod_sourdough",
            name = "Country Sourdough Boule",
            category = GroceryCategory.BAKERY,
            unit = "24 oz loaf",
            priceCents = 699,
            badge = "Baked Today",
            origin = "Hearth & Mill Bakery",
            description = "36-hour naturally leavened loaf with a crackling blistered crust and chewy, open crumb.",
            rating = 5.0,
            organic = true,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_croissants",
            name = "All-Butter Croissants",
            category = GroceryCategory.BAKERY,
            unit = "Pack of 4",
            priceCents = 749,
            origin = "Hearth & Mill Bakery",
            description = "Flaky, laminated golden pastries baked fresh every morning with cultured Normandy-style butter.",
            rating = 4.9,
            organic = false,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_bagels",
            name = "Sesame Sourdough Bagels",
            category = GroceryCategory.BAKERY,
            unit = "Pack of 6",
            priceCents = 599,
            origin = "Corner Hearth",
            description = "Kettle-boiled, hearth-baked sourdough bagels crusted generously with toasted white sesame seeds.",
            rating = 4.7,
            organic = false,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),
        GroceryProduct(
            id = "prod_focaccia",
            name = "Rosemary Olive Oil Focaccia",
            category = GroceryCategory.BAKERY,
            unit = "16 oz tray",
            priceCents = 649,
            originalPriceCents = 749,
            badge = "Save $1",
            origin = "Hearth & Mill Bakery",
            description = "Dimpled, pillowy Italian flatbread soaked in cold-pressed olive oil and topped with sea salt and rosemary.",
            rating = 4.8,
            organic = false,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),

        // Pantry
        GroceryProduct(
            id = "prod_olive_oil",
            name = "Cold-Pressed Olive Oil",
            category = GroceryCategory.PANTRY,
            unit = "500 ml bottle",
            priceCents = 1499,
            badge = "Single Estate",
            origin = "Sonoma Groves, CA",
            description = "Peppery, bright first-harvest extra virgin olive oil bottled in UV-protective glass for finishing and cooking.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_honey",
            name = "Raw Wildflower Honey",
            category = GroceryCategory.PANTRY,
            unit = "12 oz jar",
            priceCents = 899,
            origin = "Cedar Hill Apiary",
            description = "Unfiltered, unheated golden blossom honey harvested from small-scale wildflower hives.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_pasta",
            name = "Bronze-Cut Spaghetti",
            category = GroceryCategory.PANTRY,
            unit = "1 lb pack",
            priceCents = 379,
            origin = "Gragnano, Italy",
            description = "Slow-dried durum wheat semolina pasta extruded through bronze dies so sauces cling to every strand.",
            rating = 4.8,
            organic = false,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_oats",
            name = "Organic Rolled Oats",
            category = GroceryCategory.PANTRY,
            unit = "24 oz pouch",
            priceCents = 429,
            origin = "Bob's Valley Mill",
            description = "Hearty whole-grain steamed oats perfect for warm morning porridge, granola, or overnight oats.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),

        // Beverages
        GroceryProduct(
            id = "prod_cold_brew",
            name = "House Cold Brew Coffee",
            category = GroceryCategory.BEVERAGES,
            unit = "32 fl oz bottle",
            priceCents = 649,
            badge = "Local Roaster",
            origin = "Stump Roasters",
            description = "Smooth, chocolatey 18-hour steeped cold brew crafted from single-origin washed Ethiopian beans.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_oj",
            name = "Fresh Valencia Orange Juice",
            category = GroceryCategory.BEVERAGES,
            unit = "32 fl oz bottle",
            priceCents = 599,
            origin = "Ojai Groves, CA",
            description = "100% cold-pressed sweet Valencia oranges with light pulp. Never from concentrate or pasteurized.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_produce_1798629643088
        ),
        GroceryProduct(
            id = "prod_oat_milk",
            name = "Barista Oat Milk",
            category = GroceryCategory.BEVERAGES,
            unit = "32 fl oz carton",
            priceCents = 449,
            origin = "Pure Grain Foods",
            description = "Creamy, frothing plant-based oat milk crafted with simple organic ingredients for lattes and cereal.",
            rating = 4.7,
            organic = true,
            imageRes = R.drawable.img_cat_dairy_bakery_1798629641387
        ),

        // Snacks
        GroceryProduct(
            id = "prod_almonds",
            name = "Roasted Sea Salt Almonds",
            category = GroceryCategory.SNACKS,
            unit = "10 oz pouch",
            priceCents = 699,
            origin = "Central Valley, CA",
            description = "Crunchy dry-roasted whole almonds lightly dusted with fine sea salt for effortless everyday snacking.",
            rating = 4.8,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_chocolate",
            name = "72% Dark Chocolate Bar",
            category = GroceryCategory.SNACKS,
            unit = "3 oz bar",
            priceCents = 449,
            badge = "Fair Trade",
            origin = "Single-Origin Peru",
            description = "Velvety stone-ground dark chocolate with delicate notes of toasted hazelnut and dried cherry.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        ),
        GroceryProduct(
            id = "prod_granola",
            name = "Maple Pecan Granola",
            category = GroceryCategory.SNACKS,
            unit = "12 oz bag",
            priceCents = 629,
            originalPriceCents = 729,
            badge = "Save $1",
            origin = "Vermont Hearth",
            description = "Crunchy baked clusters of organic oats, toasted pecans, pure maple syrup, and a whisper of cinnamon.",
            rating = 4.9,
            organic = true,
            imageRes = R.drawable.img_cat_pantry_essentials_1798629642922
        )
    )

    private val byId = products.associateBy { it.id }

    fun findById(id: String): GroceryProduct? = byId[id]

    fun findMatchingCatalogProduct(query: String): GroceryProduct? {
        val trimmed = query.trim().lowercase()
        if (trimmed.length < 3) return null
        return products.firstOrNull { product ->
            val pName = product.name.lowercase()
            pName.contains(trimmed) || trimmed.split(" ").any { word ->
                word.length >= 4 && pName.contains(word)
            }
        }
    }
}
