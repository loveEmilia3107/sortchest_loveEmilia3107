package com.plinh.baitap.inventory;

import com.plinh.baitap.Baitap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

public final class ItemStackHelper {

    private static final Comparator<ItemStack> chitietC = Comparator
            .comparing(ItemStackHelper::itemId)
            .thenComparingInt(ItemStack::getDamageValue)
            .thenComparing(ItemStackHelper::tagKey)
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

    public static final Comparator<ItemStack> danhmucC = Comparator
            .comparingInt(ItemStackHelper::categoryPriority)
            .thenComparing(ItemStackHelper::groupKey)
            .thenComparingInt(ItemStackHelper::materialPriority)
            .thenComparing(ItemStackHelper::materialKey)
            .thenComparing(chitietC);

    public static final Comparator<ItemStack> SORT_COMPARATOR = danhmucC;

    private static final List<String> MATERIAL_NAMES = List.of(
            "dark_oak", "netherite", "chainmail", "mangrove", "crimson", "warped", "spruce",
            "jungle", "acacia", "cherry", "bamboo", "birch", "stone", "wood", "oak",
            "iron", "gold", "diamond", "copper", "emerald", "lapis", "redstone",
            "quartz", "amethyst", "coal", "leather", "turtle", "bronze", "steel",
            "tin", "silver", "lead", "nickel", "uranium", "osmium"
    );

    private static final Map<String, Integer> MATERIAL_ORDER = buildMaterialOrder();

    private static final Map<String, String> CONVENTION_GROUPS = Map.of(
            "ingots", "ingot",
            "nuggets", "nugget",
            "gems", "gem",
            "dusts", "dust",
            "plates", "plate",
            "rods", "rod",
            "ores", "ore",
            "raw_materials", "raw_material",
            "storage_blocks", "storage_block",
            "seeds", "seed"
    );

    private static final List<String> REDSTONE_HINTS = List.of(
            "redstone", "repeater", "comparator", "observer", "lever", "piston",
            "daylight_detector", "tripwire", "target", "dispenser", "dropper", "hopper",
            "note_block", "jukebox", "lightning_rod", "calibrated_sculk_sensor", "sculk_sensor", "rail", "torch"
    );

    private static final List<String> NATURAL_HINTS = List.of(
            "log", "wood", "stem", "hyphae", "sapling", "leaves", "flower", "grass",
            "fern", "bush", "vine", "mushroom", "fungus", "roots", "cactus", "kelp",
            "seagrass", "coral", "dirt", "mud", "sand", "gravel", "clay", "snow",
            "ice", "moss", "ore", "raw_"
    );

    private static final List<String> MATERIAL_HINTS = List.of(
            "ingot", "nugget", "gem", "dust", "plate", "rod", "shard", "crystal",
            "chunk", "scrap", "cloth", "hide", "leather", "string", "feather", "bone",
            "pearl", "powder", "resin", "essence", "coal", "charcoal", "slime_ball",
            "honeycomb", "paper", "book"
    );

    private ItemStackHelper() {
    }

    public static Comparator<ItemStack> comparatorFor(CheDoLoc mode) {
        CheDoLoc resolvedMode = mode == null ? CheDoLoc.CATEGORY : mode;
        Baitap.thongtin("ItemStackHelper comparator mode: {}", resolvedMode.name());
        switch (resolvedMode) {
            case NAME:
                return Comparator.comparing(ItemStackHelper::displayName).thenComparing(chitietC);
            case MOD:
                return Comparator.comparing(ItemStackHelper::modId).thenComparing(ItemStackHelper::displayName).thenComparing(chitietC);
            case COUNT:
                return Comparator.comparingInt(ItemStack::getCount).reversed().thenComparing(danhmucC);
            case TAGS:
                return Comparator.comparing(ItemStackHelper::primaryTagKey).thenComparing(ItemStackHelper::displayName).thenComparing(chitietC);
            case CATEGORY:
            default:
                return danhmucC;
        }
    }

    public static DanhMuc category(ItemStack stack) {
        if (stack.isEmpty()) {
            return DanhMuc.MISC;
        }
        if (ItemStackHelper.isRedstone(stack)) {
            return DanhMuc.REDSTONE;
        }
        if (ItemStackHelper.isPotion(stack)) {
            return DanhMuc.POTIONS;
        }
        if (ItemStackHelper.isFood(stack)) {
            return DanhMuc.FOOD;
        }
        if (ItemStackHelper.isArmor(stack)) {
            return DanhMuc.ARMOR;
        }
        if (ItemStackHelper.isWeapon(stack)) {
            return DanhMuc.WEAPONS;
        }
        if (ItemStackHelper.isTool(stack)) {
            return DanhMuc.TOOLS;
        }
        if (ItemStackHelper.isNatural(stack)) {
            return DanhMuc.NATURAL;
        }
        if (stack.getItem() instanceof BlockItem) {
            return DanhMuc.BLOCKS;
        }
        if (!ItemStackHelper.isMaterial(stack)) {
            return DanhMuc.MISC;
        }
        return DanhMuc.MATERIALS;
    }

    public static String groupKey(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        String group = ItemStackHelper.groupFromKnownTags(stack);
        if (!group.isEmpty()) {
            return group;
        }
        group = ItemStackHelper.groupFromConventionTags(stack);
        if (!group.isEmpty()) {
            return group;
        }
        group = ItemStackHelper.groupFromItemType(stack);
        if (!group.isEmpty()) {
            return group;
        }
        if (ItemStackHelper.isFood(stack)) {
            return "food";
        }
        group = ItemStackHelper.groupFromRegistryPath(ItemStackHelper.registryPath(stack));
        if (group.isEmpty()) {
            return ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        }
        return group;
    }

    public static String materialKey(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        String material = ItemStackHelper.materialFromTier(stack);
        if (!material.isEmpty()) {
            return material;
        }
        material = ItemStackHelper.materialFromArmor(stack);
        if (!material.isEmpty()) {
            return material;
        }
        material = ItemStackHelper.materialFromConventionTags(stack);
        if (material.isEmpty()) {
            return ItemStackHelper.materialFromRegistryPath(ItemStackHelper.registryPath(stack));
        }
        return material;
    }

    public static String itemId(ItemStack stack) {
        ResourceLocation loc = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return loc != null ? loc.toString() : "";
    }

    public static String modId(ItemStack stack) {
        ResourceLocation loc = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return loc != null ? loc.getNamespace() : "";
    }

    public static String registryPath(ItemStack stack) {
        ResourceLocation loc = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return loc != null ? loc.getPath() : "";
    }

    public static String displayName(ItemStack stack) {
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT);
    }

    public static String primaryTagKey(ItemStack stack) {
        return stack.getTags()
                .map(tag -> tag.location().toString())
                .sorted()
                .findFirst()
                .orElse("");
    }

    public static String tagKey(ItemStack stack) {
        return stack.getTag() == null ? "" : stack.getTag().toString();
    }

    public static boolean exactMatch(ItemStack left, ItemStack right) {
        if (!left.isEmpty() && !right.isEmpty()) {
            return ItemStackHelper.sameMergeGroup(left, right) && left.getCount() == right.getCount();
        }
        return left.isEmpty() && right.isEmpty();
    }

    public static boolean sameMergeGroup(ItemStack left, ItemStack right) {
        if (!left.isEmpty() && !right.isEmpty()) {
            if(left.getItem()!=right.getItem() || left.getDamageValue() != right.getDamageValue()){
                return false;
            }
            boolean tagRong1 = !left.hasTag() || left.getTag().isEmpty();
            boolean tagRong2 = !right.hasTag() || right.getTag().isEmpty();

            if(tagRong2 && tagRong1){
                return true;
            } return ItemStack.tagMatches(left, right);
        } return left.isEmpty() && right.isEmpty();
    }

    public static boolean sameItemId(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty()) {
            return false;
        }
        return ItemStackHelper.itemId(left).equals(ItemStackHelper.itemId(right));
    }

    public static boolean canCombineInto(ItemStack target, ItemStack moving) {
        if (target.isEmpty() || moving.isEmpty()) {
            return false;
        }
        if (ItemStackHelper.sameMergeGroup(target, moving)) {
            return target.getCount() < target.getMaxStackSize();
        }
        return false;
    }

    public static ItemStack copy(ItemStack stack) {
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
    }

    public static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(ItemStackHelper.copy(stack));
        }
        return copies;
    }

    private static int categoryPriority(ItemStack stack) {
        return ItemStackHelper.category(stack).uutien();
    }

    private static int materialPriority(ItemStack stack) {
        String material = ItemStackHelper.materialKey(stack);
        return MATERIAL_ORDER.getOrDefault(material, Integer.MAX_VALUE);
    }

    private static boolean isRedstone(ItemStack stack) {
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        for (String hint : REDSTONE_HINTS) {
            if (ItemStackHelper.containsToken(path, hint)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPotion(ItemStack stack) {
        String path = ItemStackHelper.registryPath(stack);
        return stack.getItem() instanceof PotionItem || path.contains("potion") || path.contains("brew");
    }

    private static boolean isFood(ItemStack stack) {
        return stack.getItem().isEdible() || stack.is(ItemTags.PIGLIN_FOOD) || ItemStackHelper.registryPath(stack).contains("stew");
    }

    private static boolean isArmor(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem) {
            return true;
        }
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        return ItemStackHelper.containsToken(path, "helmet")
                || ItemStackHelper.containsToken(path, "chestplate")
                || ItemStackHelper.containsToken(path, "leggings")
                || ItemStackHelper.containsToken(path, "boots");
    }

    private static boolean isWeapon(ItemStack stack) {
        if (stack.is(ItemTags.ARROWS)) return true;
        Item item = stack.getItem();
        if (item instanceof SwordItem || item instanceof BowItem || item instanceof CrossbowItem || item instanceof TridentItem || item instanceof ArrowItem) {
            return true;
        }
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        return ItemStackHelper.containsToken(path, "sword")
                || ItemStackHelper.containsToken(path, "crossbow")
                || ItemStackHelper.containsToken(path, "longbow")
                || ItemStackHelper.containsToken(path, "bow")
                || ItemStackHelper.containsToken(path, "trident")
                || ItemStackHelper.containsToken(path, "arrow")
                || ItemStackHelper.containsToken(path, "bolt");
    }

    private static boolean isTool(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof PickaxeItem || item instanceof AxeItem || item instanceof ShovelItem
                || item instanceof HoeItem || item instanceof FishingRodItem || item instanceof ShearsItem
                || item instanceof FlintAndSteelItem || item instanceof ShieldItem) {
            return true;
        }
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        return ItemStackHelper.containsToken(path, "pickaxe")
                || ItemStackHelper.containsToken(path, "axe")
                || ItemStackHelper.containsToken(path, "shovel")
                || ItemStackHelper.containsToken(path, "spade")
                || ItemStackHelper.containsToken(path, "hoe")
                || ItemStackHelper.containsToken(path, "hammer")
                || ItemStackHelper.containsToken(path, "wrench")
                || ItemStackHelper.containsToken(path, "shears")
                || ItemStackHelper.containsToken(path, "shield");
    }

    private static boolean isNatural(ItemStack stack) {
        if (ItemStackHelper.isAnyTag(stack, ItemTags.LOGS, ItemTags.PLANKS, ItemTags.LEAVES, ItemTags.SAPLINGS, ItemTags.FLOWERS, ItemTags.SAND, ItemTags.DIRT, ItemTags.STONE_BRICKS)) {
            return true;
        }
        if (ItemStackHelper.hasConventionTagPrefix(stack, "ores", "raw_materials")) {
            return true;
        }
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        for (String hint : NATURAL_HINTS) {
            if (hint.endsWith("_") ? path.startsWith(hint) : ItemStackHelper.containsToken(path, hint)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMaterial(ItemStack stack) {
        if (ItemStackHelper.hasConventionTagPrefix(stack, "ingots", "nuggets", "gems", "dusts", "plates", "rods", "raw_materials")) {
            return true;
        }
        if (stack.is(ItemTags.COALS)) {
            return true;
        }
        String path = ItemStackHelper.cleanKey(ItemStackHelper.registryPath(stack));
        for (String hint : MATERIAL_HINTS) {
            if (ItemStackHelper.containsToken(path, hint)) {
                return true;
            }
        }
        return false;
    }

    @SafeVarargs
    private static boolean isAnyTag(ItemStack stack, TagKey<Item>... tags) {
        for (TagKey<Item> tag : tags) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasConventionTagPrefix(ItemStack stack, String... prefixes) {
        for (TagKey<Item> tag : stack.getTags().toList()) {
            String path = ItemStackHelper.normalizeTagPath(tag.location().getPath());
            for (String prefix : prefixes) {
                if (path.equals(prefix) || path.startsWith(prefix + "/") || path.startsWith(prefix + "_")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String groupFromKnownTags(ItemStack stack) {
        if (stack.is(ItemTags.PLANKS)) return "planks";
        if (stack.is(ItemTags.LOGS)) return "logs";
        if (stack.is(ItemTags.WOOL)) return "wool";
        if (stack.is(ItemTags.CARPETS)) return "carpet";
        if (stack.is(ItemTags.SLABS)) return "slab";
        if (stack.is(ItemTags.STAIRS)) return "stairs";
        if (stack.is(ItemTags.FENCES)) return "fence";
        if (stack.is(ItemTags.DOORS)) return "door";
        if (stack.is(ItemTags.TRAPDOORS)) return "trapdoor";
        if (stack.is(ItemTags.BUTTONS)) return "button";
        if (stack.is(ItemTags.SAPLINGS)) return "sapling";
        if (stack.is(ItemTags.LEAVES)) return "leaves";
        if (stack.is(ItemTags.FLOWERS)) return "flower";
        if (stack.is(ItemTags.SAND)) return "sand";
        if (stack.is(ItemTags.DIRT)) return "dirt";
        if (stack.is(ItemTags.COALS)) return "coal";
        if (stack.is(ItemTags.ARROWS)) return "arrow";
        if (stack.is(ItemTags.BOATS)) return "boat";
        if (stack.is(ItemTags.SIGNS)) return "sign";
        if (stack.is(ItemTags.RAILS)) return "rail";
        if (stack.is(ItemTags.BEDS)) return "bed";
        if (stack.is(ItemTags.BANNERS)) return "banner";
        if (stack.is(ItemTags.CANDLES)) return "candle";
        if (stack.is(ItemTags.PIGLIN_FOOD)) return "food";
        return "";
    }

    private static String groupFromConventionTags(ItemStack stack) {
        String bestGroup = "";
        int bestLength = Integer.MAX_VALUE;
        for (TagKey<Item> tag : stack.getTags().toList()) {
            String group = ItemStackHelper.groupFromConventionTagPath(ItemStackHelper.normalizeTagPath(tag.location().getPath()));
            if (!group.isEmpty() && group.length() < bestLength) {
                bestGroup = group;
                bestLength = group.length();
            }
        }
        return bestGroup;
    }

    private static String groupFromConventionTagPath(String path) {
        for (Map.Entry<String, String> entry : CONVENTION_GROUPS.entrySet()) {
            String prefix = entry.getKey();
            if (path.equals(prefix) || path.startsWith(prefix + "/") || path.startsWith(prefix + "_")) {
                return entry.getValue();
            }
        }
        return "";
    }

    private static String groupFromItemType(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof PickaxeItem) return "pickaxe";
        if (item instanceof AxeItem) return "axe";
        if (item instanceof ShovelItem) return "shovel";
        if (item instanceof HoeItem) return "hoe";
        if (item instanceof SwordItem) return "sword";
        if (item instanceof ArmorItem armorItem) {
            switch (armorItem.getSlot()) {
                case HEAD: return "helmet";
                case CHEST: return "chestplate";
                case LEGS: return "leggings";
                case FEET: return "boots";
                default: return "";
            }
        }
        if (item instanceof BowItem) return "bow";
        if (item instanceof CrossbowItem) return "crossbow";
        if (item instanceof TridentItem) return "trident";
        if (item instanceof ShieldItem) return "shield";
        if (item instanceof FishingRodItem) return "fishing_rod";
        if (item instanceof ShearsItem) return "shears";
        if (item instanceof FlintAndSteelItem) return "flint_and_steel";
        if (item instanceof PotionItem) return "potion";
        return "";
    }

    private static String groupFromRegistryPath(String path) {
        String cleaned = ItemStackHelper.cleanKey(path);
        if (ItemStackHelper.containsToken(cleaned, "pickaxe")) return "pickaxe";
        if (ItemStackHelper.containsToken(cleaned, "shovel") || ItemStackHelper.containsToken(cleaned, "spade")) return "shovel";
        if (ItemStackHelper.containsToken(cleaned, "sword")) return "sword";
        if (ItemStackHelper.containsToken(cleaned, "crossbow")) return "crossbow";
        if (ItemStackHelper.containsToken(cleaned, "bow")) return "bow";
        if (ItemStackHelper.containsToken(cleaned, "helmet")) return "helmet";
        if (ItemStackHelper.containsToken(cleaned, "chestplate")) return "chestplate";
        if (ItemStackHelper.containsToken(cleaned, "leggings")) return "leggings";
        if (ItemStackHelper.containsToken(cleaned, "boots")) return "boots";
        if (ItemStackHelper.containsToken(cleaned, "axe")) return "axe";
        if (ItemStackHelper.containsToken(cleaned, "hoe")) return "hoe";
        if (ItemStackHelper.containsToken(cleaned, "ingot")) return "ingot";
        if (ItemStackHelper.containsToken(cleaned, "nugget")) return "nugget";
        if (ItemStackHelper.containsToken(cleaned, "gem")) return "gem";
        if (ItemStackHelper.containsToken(cleaned, "dust")) return "dust";
        if (ItemStackHelper.containsToken(cleaned, "plate")) return "plate";
        if (ItemStackHelper.containsToken(cleaned, "rod")) return "rod";
        if (ItemStackHelper.containsToken(cleaned, "ore")) return "ore";
        if (ItemStackHelper.containsToken(cleaned, "planks")) return "planks";
        if (ItemStackHelper.containsToken(cleaned, "log") || ItemStackHelper.containsToken(cleaned, "wood") || ItemStackHelper.containsToken(cleaned, "stem") || ItemStackHelper.containsToken(cleaned, "hyphae")) return "logs";
        if (ItemStackHelper.containsToken(cleaned, "slab")) return "slab";
        if (ItemStackHelper.containsToken(cleaned, "stairs")) return "stairs";
        if (ItemStackHelper.containsToken(cleaned, "wall")) return "wall";
        if (ItemStackHelper.containsToken(cleaned, "fence_gate")) return "fence_gate";
        if (ItemStackHelper.containsToken(cleaned, "fence")) return "fence";
        if (ItemStackHelper.containsToken(cleaned, "trapdoor")) return "trapdoor";
        if (ItemStackHelper.containsToken(cleaned, "door")) return "door";
        if (ItemStackHelper.containsToken(cleaned, "button")) return "button";
        if (ItemStackHelper.containsToken(cleaned, "sapling")) return "sapling";
        if (ItemStackHelper.containsToken(cleaned, "leaves")) return "leaves";
        if (ItemStackHelper.containsToken(cleaned, "flower")) return "flower";
        if (ItemStackHelper.containsToken(cleaned, "boat")) return "boat";
        if (ItemStackHelper.containsToken(cleaned, "sign")) return "sign";
        if (ItemStackHelper.containsToken(cleaned, "banner")) return "banner";
        if (ItemStackHelper.containsToken(cleaned, "bed")) return "bed";
        if (ItemStackHelper.containsToken(cleaned, "rail")) return "rail";
        if (ItemStackHelper.containsToken(cleaned, "potion")) return "potion";
        if (cleaned.startsWith("raw_")) return "raw_material";
        return "";
    }

    private static String materialFromTier(ItemStack stack) {
        Item item = stack.getItem();
        if (!(item instanceof TieredItem tieredItem)) {
            return "";
        }
        Tier tier = tieredItem.getTier();
        if (tier == Tiers.WOOD) return "wood";
        if (tier == Tiers.STONE) return "stone";
        if (tier == Tiers.IRON) return "iron";
        if (tier == Tiers.GOLD) return "gold";
        if (tier == Tiers.DIAMOND) return "diamond";
        if (tier == Tiers.NETHERITE) return "netherite";
        if (tier instanceof Enum<?> tierEnum) {
            return ItemStackHelper.cleanKey(tierEnum.name());
        }
        return "";
    }

    private static String materialFromArmor(ItemStack stack) {
        Item item = stack.getItem();
        if (!(item instanceof ArmorItem armorItem)) {
            return "";
        }
        return ItemStackHelper.extractMaterialName(armorItem.getMaterial().getName());
    }

    private static String materialFromConventionTags(ItemStack stack) {
        for (TagKey<Item> tag : stack.getTags().toList()) {
            String material = ItemStackHelper.materialFromConventionTagPath(ItemStackHelper.normalizeTagPath(tag.location().getPath()));
            if (!material.isEmpty()) {
                return material;
            }
        }
        return "";
    }

    private static String materialFromConventionTagPath(String path) {
        for (String prefix : CONVENTION_GROUPS.keySet()) {
            if (path.startsWith(prefix + "/")) {
                return ItemStackHelper.cleanKey(path.substring(prefix.length() + 1));
            }
        }
        if (path.endsWith("_logs")) {
            return ItemStackHelper.cleanKey(path.substring(0, path.length() - "_logs".length()));
        }
        if (path.endsWith("_stems")) {
            return ItemStackHelper.cleanKey(path.substring(0, path.length() - "_stems".length()));
        }
        if (path.endsWith("_ores")) {
            return ItemStackHelper.cleanKey(path.substring(0, path.length() - "_ores".length()));
        }
        return "";
    }

    private static String materialFromRegistryPath(String path) {
        String cleaned = ItemStackHelper.cleanKey(path);
        for (String name : MATERIAL_NAMES) {
            if (ItemStackHelper.containsToken(cleaned, name)) {
                return name;
            }
        }
        return "";
    }

    private static String extractMaterialName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        int index = name.indexOf(':');
        if (index != -1) {
            name = name.substring(index + 1);
        }
        return ItemStackHelper.cleanKey(name);
    }

    private static String normalizeTagPath(String path) {
        return path.toLowerCase(Locale.ROOT).replace('\\', '/');
    }

    private static String cleanKey(String key) {
        if (key == null) {
            return "";
        }
        return key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
    }

    private static boolean containsToken(String text, String token) {
        if (text.equalsIgnoreCase(token)) {
            return true;
        }
        String[] tokens = text.split("_");
        for (String t : tokens) {
            if (t.equalsIgnoreCase(token)) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, Integer> buildMaterialOrder() {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < MATERIAL_NAMES.size(); i++) {
            map.put(MATERIAL_NAMES.get(i), i);
        }
        return map;
    }
    public static void mergeStacks(List<ItemStack> items) {
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack1 = items.get(i);
            if (stack1.isEmpty() || stack1.getCount() >= stack1.getMaxStackSize() || stack1.isDamaged()) {
                continue;
            }

            for (int j = i + 1; j < items.size(); j++) {
                ItemStack stack2 = items.get(j);
                if (stack2.isEmpty() || stack2.isDamaged()) continue;

                if (sameMergeGroup(stack1, stack2)) {
                    int spaceLeft = stack1.getMaxStackSize() - stack1.getCount();
                    int transfer = Math.min(spaceLeft, stack2.getCount());

                    stack1.grow(transfer);
                    stack2.shrink(transfer);

                    if (stack2.isEmpty()) {
                        items.set(j, ItemStack.EMPTY);
                    }

                    if (stack1.getCount() >= stack1.getMaxStackSize()) {
                        break;
                    }
                }
            }
        }
    }
    public static void sort(List<ItemStack> items, CheDoLoc mode) {
        // Bước 1: Gộp các stack lẻ giống nhau trước
        mergeStacks(items);

        // Bước 2: Dùng Comparator tương ứng với Chế Độ Lọc để xếp
        Comparator<ItemStack> comparator = comparatorFor(mode);

        // Mẹo: Đẩy toàn bộ ô RỖNG (ItemStack.EMPTY) xuống cuối rương
        Comparator<ItemStack> nullSafeComparator = (s1, s2) -> {
            if (s1.isEmpty() && s2.isEmpty()) return 0;
            if (s1.isEmpty()) return 1;
            if (s2.isEmpty()) return -1;
            return comparator.compare(s1, s2);
        };

        items.sort(nullSafeComparator);
    }

    // Overload hàm sort mặc định dùng CATEGORY nếu không truyền mode
    public static void sort(List<ItemStack> items) {
        sort(items, CheDoLoc.CATEGORY);
    }
}