package fr.iglee42.resourcefulshulkers.shulkers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import fr.iglee42.igleelib.api.utils.ModsUtils;
import fr.iglee42.igleelib.common.init.ModBlock;
import fr.iglee42.igleelib.common.init.ModItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import static fr.iglee42.resourcefulshulkers.RSIds.MODID;
import static fr.iglee42.resourcefulshulkers.registries.RSTags.Items.*;

public enum DefaultShulkerType {

    // Overworld
    ALUMINUM("#forge:raw_materials/aluminum","BACBC9","overworld",ChatFormatting.WHITE,"#forge:storage_blocks/aluminum"),
    AMETHYST(Items.AMETHYST_SHARD,"A678F1","overworld",ChatFormatting.DARK_PURPLE),
    ANTIMATTER("#forge:pellets/antimatter","C369DA","overworld",ChatFormatting.LIGHT_PURPLE),
    //ARMADILLO(Items.ARMADILLO_SCUTE,"A06460","overworld",ChatFormatting.GOLD),
    BEE(BEE_DROPS,"F5AF23","overworld",ChatFormatting.YELLOW),
    BETTER_GOLD("#forge:ingots/better_gold","E2AF0D","overworld",ChatFormatting.GOLD,"#forge:storage_blocks/better_gold"),
    CHICKEN(CHICKEN_DROPS,"D3D3D3","overworld",ChatFormatting.WHITE),
    CLAY(Items.CLAY,"AEB4C9","overworld",ChatFormatting.GRAY),
    COAL(Items.COAL,"151515","overworld",ChatFormatting.DARK_GRAY,"minecraft:coal_block"),
    COPPER(Items.RAW_COPPER,"A75A40","overworld",ChatFormatting.GOLD,"minecraft:copper_block"),
    COW(COW_DROPS,"443626","overworld",ChatFormatting.GOLD),
    CREEPER(CREEPER_DROPS,"45C336","overworld",ChatFormatting.GREEN),
    DIRT(Items.DIRT,"926948","overworld",ChatFormatting.GOLD),
    FISH(FISH_DROPS,"CEB48F","overworld",ChatFormatting.GOLD),
    FROG(FROG_DROPS,"568022","overworld",ChatFormatting.GOLD),
    GRAVEL(Items.GRAVEL,"968E8E","overworld",ChatFormatting.GRAY),
    IRON(Items.RAW_IRON,"D1CFCF","overworld",ChatFormatting.GRAY,"minecraft:iron_block"),
    LEAD("#forge:raw_materials/lead","90A29F","overworld",ChatFormatting.GRAY,"#forge:storage_blocks/lead"),
    NICKEL("#forge:raw_materials/nickel","939A8A","overworld",ChatFormatting.YELLOW,"#forge:storage_blocks/nickel"),
    OSMIUM("#forge:raw_materials/osmium","99A3BD","overworld",ChatFormatting.AQUA,"#forge:storage_blocks/osmium"),
    PIG(Items.PORKCHOP,"EC8985","overworld",ChatFormatting.LIGHT_PURPLE),
    PLASLITHERITE("#forge:ingots/plaslitherite","454D4D","overworld",ChatFormatting.DARK_GRAY,"#forge:storage_blocks/plaslitherite"),
    RABBIT(RABBIT_DROPS,"A5764F","overworld",ChatFormatting.YELLOW),
    REFINED_REDSTONE("#forge:ingots/refined_redstone","741123","overworld",ChatFormatting.DARK_RED,"#forge:storage_blocks/refined_redstone"),
    SHEEP(SHEEP_DROPS,"EBEEEE","overworld",ChatFormatting.WHITE),
    SILVER("#forge:raw_materials/silver","ABD4D4","overworld",ChatFormatting.AQUA,"#forge:storage_blocks/silver"),
    SKELETON(SKELETON_DROPS,"A5A5A5","overworld",ChatFormatting.WHITE),
    SLIME("#forge:slimeballs","7DB770","overworld",ChatFormatting.GREEN, "minecraft:slime_block"),
    SPIDER(SPIDER_DROPS,"473E35","overworld",ChatFormatting.DARK_GRAY),
    STEEL("#forge:ingots/steel","7E7E7D","overworld",ChatFormatting.GRAY,"#forge:storage_blocks/steel"),
    STONE("#forge:stone","929192","overworld",ChatFormatting.DARK_GRAY),
    TIN("#forge:raw_materials/tin","C8CECD","overworld",ChatFormatting.WHITE,"#forge:storage_blocks/tin"),
    TURTLE(Items.SCUTE,"3B983E","overworld",ChatFormatting.GREEN),
    WARDEN(WARDEN_DROPS,"009295","overworld",ChatFormatting.DARK_AQUA),
    WOOD("#minecraft:logs","745A36","overworld",ChatFormatting.GOLD),
    ZINC("#forge:raw_materials/zinc","9B9B87","overworld",ChatFormatting.GRAY,"#forge:storage_blocks/zinc"),
    ZOMBIE(ZOMBIE_DROPS,"5A7B48","overworld",ChatFormatting.DARK_GREEN),

    // Sky
    AMETHYST_BRONZE("#forge:ingots/amethyst_bronze","B16AAD","sky",ChatFormatting.LIGHT_PURPLE,"#forge:storage_blocks/amethyst_bronze"),
    AQUAMARINE("#forge:gems/aquamarine","3A7A99","sky",ChatFormatting.DARK_AQUA,"#forge:storage_blocks/aquamarine"),
    ARCANE_CRYSTAL("#forge:gems/arcane_crystal","728B95","sky",ChatFormatting.LIGHT_PURPLE,"#forge:storage_blocks/arcane_crystal"),
    BRASS("#forge:ingots/brass","EEC168","sky",ChatFormatting.GOLD,"#forge:storage_blocks/brass"),
    //BREEZE(Items.BREEZE_ROD,"958DD3","sky",ChatFormatting.AQUA),
    BRONZE("#forge:ingots/bronze","E98C54","sky",ChatFormatting.GOLD,"#forge:storage_blocks/bronze"),
    CERTUS_QUARTZ("#forge:gems/certus_quartz","9CD3FF","sky",ChatFormatting.AQUA,"#forge:storage_blocks/certus_quartz"),
    CONSTANTAN("#forge:ingots/constantan","974F40","sky",ChatFormatting.GOLD,"#forge:storage_blocks/constantan"),
    DEMONITE("#forge:raw_materials/hellforged","68A19B","sky",ChatFormatting.DARK_AQUA,"#forge:storage_blocks/hellforged"),
    DYE("#forge:dyes","FFFFFF","sky",ChatFormatting.WHITE),
    ELECTRUM("#forge:ingots/electrum","E2BB75","sky",ChatFormatting.YELLOW,"#forge:storage_blocks/electrum"),
    EVOKER(Items.TOTEM_OF_UNDYING,"1E1F24","sky",ChatFormatting.GRAY),
    FLUIX("#forge:gems/fluix","463D79","sky",ChatFormatting.DARK_PURPLE,"#forge:storage_blocks/fluix"),
    FLORITE("#forge:gems/florite","BCD2C7","sky",ChatFormatting.WHITE,"#forge:storage_blocks/florite"),
    GUARDIAN(GUARDIAN_DROPS,"529983","sky",ChatFormatting.AQUA),
    KNIGHTMETAL("#forge:ingots/knightmetal","8E948B","sky",ChatFormatting.GRAY,"#forge:storage_blocks/knightmetal"),
    KNIGHTSLIME("#forge:ingots/knightslime","202D5A","sky",ChatFormatting.DARK_PURPLE,"#forge:storage_blocks/knightslime"),
    LAPIS(Items.LAPIS_LAZULI,"193D7C","sky",ChatFormatting.DARK_BLUE,"minecraft:lapis_block"),
    PHANTOM(Items.PHANTOM_MEMBRANE,"495997","sky",ChatFormatting.DARK_BLUE),
    PIG_IRON("#forge:ingots/pig_iron","C87D82","sky",ChatFormatting.LIGHT_PURPLE,"#forge:storage_blocks/pig_iron"),
    QUEENS_SLIME("#forge:ingots/queens_slime","38661A","sky",ChatFormatting.DARK_GREEN,"#forge:storage_blocks/queens_slime"),
    REDSTONE(Items.REDSTONE,"941400","sky",ChatFormatting.DARK_RED,"minecraft:redstone_block"),
    ROSE_GOLD("#forge:ingots/rose_gold","DBA392","sky",ChatFormatting.LIGHT_PURPLE,"#forge:storage_blocks/rose_gold"),
    SLIMESTEEL("#forge:ingots/slimesteel","89DADB","sky",ChatFormatting.AQUA,"#forge:storage_blocks/slimesteel"),
    STELLARITE("forbidden_arcanus:stellarite_piece","54544B","sky",ChatFormatting.GRAY,"forbidden_arcanus:stellarite_block"),
    URANIUM("#forge:raw_materials/uranium","73B275","sky",ChatFormatting.GREEN,"#forge:storage_blocks/uranium"),
    XP(XP_DROPS,"419760","sky",ChatFormatting.GREEN),

    // Nether
    BASALT(Items.BASALT,"4F4B4F","nether",ChatFormatting.DARK_GRAY),
    BLACKSTONE(Items.BLACKSTONE,"312C36","nether",ChatFormatting.DARK_GRAY),
    BLAZE(Items.BLAZE_ROD,"FFD528","nether",ChatFormatting.GOLD),
    BLAZUM(ModItem.BLAZUM_INGOT.getId().toString(),"E5892D","nether",ChatFormatting.GOLD, ModBlock.BLAZUM_BLOCK.getId().toString()),
    CINDERSLIME("#forge:ingots/cinderslime","EA5C35","nether",ChatFormatting.RED,"#forge:storage_blocks/cinderslime"),
    COBALT("#forge:raw_materials/cobalt","2376DD","nether",ChatFormatting.BLUE,"#forge:storage_blocks/cobalt"),
    DERIUM(ModItem.DERIUM_INGOT.getId().toString(),"771B89","nether",ChatFormatting.DARK_PURPLE, ModBlock.DERIUM_BLOCK.getId().toString()),
    GHAST(Items.GHAST_TEAR,"E5E4E4","nether",ChatFormatting.WHITE),
    GOLD(Items.RAW_GOLD,"FEE048","nether",ChatFormatting.YELLOW, "minecraft:gold_block"),
    HEPATIZON("#forge:ingots/hepatizon","523B5D","nether",ChatFormatting.DARK_PURPLE,"#forge:storage_blocks/hepatizon"),
    LAVIUM(ModItem.LAVIUM_INGOT.getId().toString(),"E53D2D","nether",ChatFormatting.RED, ModBlock.LAVIUM_BLOCK.getId().toString()),
    MAGMA_CUBE(Items.MAGMA_CREAM,"591600","nether",ChatFormatting.GOLD, "minecraft:magma_block"),
    MANYULLYN("#forge:ingots/manyullyn","7D4EB7","nether",ChatFormatting.LIGHT_PURPLE, "#forge:storage_blocks/manyullyn"),
    MODIUM(ModItem.MODIUM_INGOT.getId().toString(),"2D3CE5","nether",ChatFormatting.BLUE, ModBlock.MODIUM_BLOCK.getId().toString()),
    NETHERITE(Items.NETHERITE_SCRAP,"3B393B","nether",ChatFormatting.DARK_GRAY, "minecraft:netherite_ingot"),
    NETHERRACK(Items.NETHERRACK,"723232","nether",ChatFormatting.RED),
    OBSIDIAN(OBSIDIAN_DROPS,"100C1C","nether",ChatFormatting.DARK_GRAY),
    QUARTZ(Items.QUARTZ,"DDD4C6","nether",ChatFormatting.WHITE,"minecraft:quartz_block"),
    REFINED_GLOWSTONE("#forge:ingots/refined_glowstone","EDBB18","nether",ChatFormatting.GOLD,"#forge:storage_blocks/refined_glowstone"),
    WITHER(WITHER_DROPS,"282828","nether",ChatFormatting.DARK_GRAY, "minecraft:nether_star"),

    // End
    DIAMOND(Items.DIAMOND,"4BEDE6","end",ChatFormatting.AQUA,"minecraft:diamond_block"),
    EMERALD(Items.EMERALD,"17DD62","end",ChatFormatting.GREEN,"minecraft:emerald_block"),
    END_STONE(Items.END_STONE,"EAF2B0","end",ChatFormatting.YELLOW),
    ENDER_DRAGON(ENDER_DRAGON_DROPS,"320538","end",ChatFormatting.DARK_GRAY),
    ENDERMAN(Items.ENDER_PEARL,"0B0B0B","end",ChatFormatting.DARK_GRAY),
    PEARLESCENT("#forge:ingots/pearlescent","CF62C7","end",ChatFormatting.LIGHT_PURPLE, "#forge:storage_blocks/pearlescent"),
    PRISMALITE("#forge:gems/prismalite","A490E2","end",ChatFormatting.LIGHT_PURPLE, "#forge:storage_blocks/prismalite"),
    REFINED_OBSIDIAN("#forge:ingots/refined_obsidian","44345A","end",ChatFormatting.DARK_PURPLE, "#forge:storage_blocks/refined_obsidian"),
    //SHULKER(Items.SHULKER_SHELL_/_CHORUS_FRUIT,"","end",ChatFormatting.DARK_PURPLE),


    ;

    private final String item, color,type;
    private final @Nullable String craftingItem;
    private final ChatFormatting nameColor;

    DefaultShulkerType(String item, String color, String type, ChatFormatting nameColor, @Nullable String craftingItem) {
        this.item = item;
        this.color = color;
        this.type = type;
        this.craftingItem = craftingItem;
        this.nameColor = nameColor;
    }
    DefaultShulkerType(String item, String color, String type, ChatFormatting nameColor) {
        this(item, color, type, nameColor, null);
    }
    DefaultShulkerType(TagKey<Item> item, String color, String type, ChatFormatting nameColor) {
        this("#"+ item.location(), color, type, nameColor, null);
    }
    DefaultShulkerType(Item item, String color, String type, ChatFormatting nameColor) {
        this(BuiltInRegistries.ITEM.getKey(item).toString(), color, type, nameColor, null);
    }

    DefaultShulkerType(TagKey<Item> item, String color, String type, ChatFormatting nameColor, String craftingItem) {
        this("#"+ item.location(), color, type, nameColor, craftingItem);
    }
    DefaultShulkerType(Item item, String color, String type, ChatFormatting nameColor, String craftingItem) {
        this(BuiltInRegistries.ITEM.getKey(item).toString(), color, type, nameColor, craftingItem);
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String toJson(){
        JsonObject obj = new JsonObject();
        obj.addProperty("id",MODID + ":"+name().toLowerCase(Locale.ROOT));
        obj.addProperty("name", "§"+nameColor.getChar()+ModsUtils.getUpperName(name().toLowerCase(Locale.ROOT),"_"));
        obj.addProperty("item",item);
        obj.addProperty("color","#"+color);
        obj.addProperty("type",MODID + ":"+ type);
        if (craftingItem != null)
            obj.addProperty("crafting_item",craftingItem);
        return GSON.toJson(obj);
    }

}
