package com.example.skyblocklayers;

import net.minecraftforge.event.TickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;

import java.util.List;

public class WorldTickHandler {

    // stare simplă, ținută doar cât e lumea deschisă
    private static boolean initialized = false;
    private static long lastProcessedDay = -1L;
    private static int centerX;
    private static int centerZ;
    private static int baseY;
    private static int nextLayerY;
    private static int radius;

    // END PORTAL
    private static final int PORTAL_Y = 0;
    private static boolean portalGenerated = false;

    // random event
    private static final int RANDOM_EVENT_INTERVAL_TICKS = 5 * 60 * 20;   // 5 minute
    private static final int RANDOM_EVENT_DURATION_TICKS = 60 * 20;       // 1 minut
    private static long lastRandomEventGameTime = 0L;

    // HUD update (o dată pe secundă)
    private static long lastHudUpdateGameTime = 0L;

    // efecte bune
    private static final List<Holder<MobEffect>> GOOD_EFFECTS = List.of(
            MobEffects.SPEED,             // speed
            MobEffects.HASTE,             // haste
            MobEffects.STRENGTH,          // strength
            MobEffects.INSTANT_HEALTH,    // instant_health
            MobEffects.JUMP_BOOST,        // jump_boost
            MobEffects.REGENERATION,
            MobEffects.RESISTANCE,
            MobEffects.FIRE_RESISTANCE,
            MobEffects.WATER_BREATHING,
            MobEffects.INVISIBILITY,
            MobEffects.NIGHT_VISION,
            MobEffects.HEALTH_BOOST,
            MobEffects.ABSORPTION,
            MobEffects.SATURATION,
            MobEffects.LUCK,
            MobEffects.SLOW_FALLING,
            MobEffects.DOLPHINS_GRACE,
            MobEffects.HERO_OF_THE_VILLAGE
    );

    // efecte rele
    private static final List<Holder<MobEffect>> BAD_EFFECTS = List.of(
            MobEffects.SLOWNESS,
            MobEffects.MINING_FATIGUE,
            MobEffects.INSTANT_DAMAGE,
            MobEffects.NAUSEA,
            MobEffects.BLINDNESS,
            MobEffects.HUNGER,
            MobEffects.WEAKNESS,
            MobEffects.POISON,
            MobEffects.WITHER,
            MobEffects.LEVITATION,
            MobEffects.UNLUCK,
            MobEffects.DARKNESS,
            MobEffects.WIND_CHARGED,
            MobEffects.WEAVING,
            MobEffects.OOZING,
            MobEffects.INFESTED
    );

    // blocuri RARE – probabilitate mică (ex: 10%)
    private static final List<BlockState> RARE_BLOCKS = List.of(
            Blocks.DIAMOND_BLOCK.defaultBlockState(),
            Blocks.EMERALD_BLOCK.defaultBlockState(),
            Blocks.GOLD_BLOCK.defaultBlockState(),
            Blocks.IRON_BLOCK.defaultBlockState(),
            Blocks.NETHERITE_BLOCK.defaultBlockState()
    );

    // blocuri COMUNE – probabilitate mare, toate cu șanse egale între ele
    private static final List<BlockState> COMMON_BLOCKS = List.of(
            // bază / piatră
            Blocks.STONE.defaultBlockState(),
            Blocks.SMOOTH_STONE.defaultBlockState(),
            Blocks.BEDROCK.defaultBlockState(),
            Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
            Blocks.POLISHED_GRANITE.defaultBlockState(),
            Blocks.POLISHED_DIORITE.defaultBlockState(),
            Blocks.POLISHED_ANDESITE.defaultBlockState(),
            Blocks.CLAY.defaultBlockState(),
            Blocks.COAL_BLOCK.defaultBlockState(),
            Blocks.MELON.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),

            // quartz / redstone / obsidian / tnt / bricks / lumină
            Blocks.QUARTZ_BLOCK.defaultBlockState(),
            Blocks.SMOOTH_QUARTZ.defaultBlockState(),
            Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState(),
            Blocks.QUARTZ_PILLAR.defaultBlockState(),
            Blocks.REDSTONE_BLOCK.defaultBlockState(),
            Blocks.OBSIDIAN.defaultBlockState(),
            Blocks.TNT.defaultBlockState(),
            Blocks.BRICKS.defaultBlockState(),
            Blocks.GLOWSTONE.defaultBlockState(),
            Blocks.SEA_LANTERN.defaultBlockState(),

            // hay / pumpkin
            Blocks.HAY_BLOCK.defaultBlockState(),
            Blocks.CARVED_PUMPKIN.defaultBlockState(),
            Blocks.JACK_O_LANTERN.defaultBlockState(),

            // lapis / prismarine
            Blocks.LAPIS_BLOCK.defaultBlockState(),
            Blocks.PRISMARINE.defaultBlockState(),
            Blocks.DARK_PRISMARINE.defaultBlockState(),
            Blocks.PRISMARINE_BRICKS.defaultBlockState(),

            // sandstone & variante
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.CHISELED_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
            Blocks.RED_SANDSTONE.defaultBlockState(),
            Blocks.CHISELED_RED_SANDSTONE.defaultBlockState(),
            Blocks.CUT_RED_SANDSTONE.defaultBlockState(),
            Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(),

            // snow / glass / stone bricks
            Blocks.SNOW_BLOCK.defaultBlockState(),
            Blocks.GLASS.defaultBlockState(),
            Blocks.STONE_BRICKS.defaultBlockState(),
            Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),
            Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
            Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),

            // terracotta / sponge / end / purpur
            Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.SPONGE.defaultBlockState(),
            Blocks.END_STONE_BRICKS.defaultBlockState(),
            Blocks.PURPUR_BLOCK.defaultBlockState(),
            Blocks.PURPUR_PILLAR.defaultBlockState(),

            // nether etc.
            Blocks.MAGMA_BLOCK.defaultBlockState(),
            Blocks.NETHER_WART_BLOCK.defaultBlockState(),
            Blocks.RED_NETHER_BRICKS.defaultBlockState(),
            Blocks.BONE_BLOCK.defaultBlockState(),
            Blocks.DRIED_KELP_BLOCK.defaultBlockState(),

            // gheață / honey
            Blocks.PACKED_ICE.defaultBlockState(),
            Blocks.BLUE_ICE.defaultBlockState(),
            Blocks.HONEY_BLOCK.defaultBlockState(),
            Blocks.HONEYCOMB_BLOCK.defaultBlockState(),

            // netherite block E SCOS – îl ai doar în RARE_BLOCKS
            Blocks.CRYING_OBSIDIAN.defaultBlockState(),
            Blocks.POLISHED_BASALT.defaultBlockState(),
            Blocks.SMOOTH_BASALT.defaultBlockState(),
            Blocks.CRACKED_NETHER_BRICKS.defaultBlockState(),
            Blocks.CHISELED_NETHER_BRICKS.defaultBlockState(),
            Blocks.QUARTZ_BRICKS.defaultBlockState(),

            // blackstone
            Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
            Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(),
            Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
            Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),

            // amethyst / glass
            Blocks.AMETHYST_BLOCK.defaultBlockState(),
            Blocks.TINTED_GLASS.defaultBlockState(),

            // copper & dripstone
            Blocks.COPPER_BLOCK.defaultBlockState(),
            Blocks.DRIPSTONE_BLOCK.defaultBlockState(),
            Blocks.CUT_COPPER.defaultBlockState(),
            Blocks.EXPOSED_CUT_COPPER.defaultBlockState(),
            Blocks.WEATHERED_CUT_COPPER.defaultBlockState(),
            Blocks.OXIDIZED_CUT_COPPER.defaultBlockState(),
            Blocks.WAXED_COPPER_BLOCK.defaultBlockState(),
            Blocks.WAXED_EXPOSED_COPPER.defaultBlockState(),
            Blocks.WAXED_WEATHERED_COPPER.defaultBlockState(),
            Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState(),
            Blocks.WAXED_CUT_COPPER.defaultBlockState(),
            Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState(),
            Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(),
            Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState(),

            // deepslate & raw blocks
            Blocks.DEEPSLATE.defaultBlockState(),
            Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
            Blocks.CHISELED_DEEPSLATE.defaultBlockState(),
            Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
            Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),
            Blocks.DEEPSLATE_TILES.defaultBlockState(),
            Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(),
            Blocks.RAW_IRON_BLOCK.defaultBlockState(),
            Blocks.RAW_COPPER_BLOCK.defaultBlockState(),
            Blocks.RAW_GOLD_BLOCK.defaultBlockState(),

            // mud / bamboo / tuff
            Blocks.PACKED_MUD.defaultBlockState(),
            Blocks.MUD_BRICKS.defaultBlockState(),
            Blocks.MUDDY_MANGROVE_ROOTS.defaultBlockState(),
            Blocks.BAMBOO_BLOCK.defaultBlockState(),
            Blocks.BAMBOO_MOSAIC.defaultBlockState(),
            Blocks.CHISELED_TUFF.defaultBlockState(),
            Blocks.POLISHED_TUFF.defaultBlockState(),
            Blocks.TUFF_BRICKS.defaultBlockState(),
            Blocks.CHISELED_TUFF_BRICKS.defaultBlockState(),

            // copper decorativ
            Blocks.CHISELED_COPPER.defaultBlockState(),
            Blocks.COPPER_GRATE.defaultBlockState(),
            Blocks.EXPOSED_CHISELED_COPPER.defaultBlockState(),
            Blocks.EXPOSED_COPPER_GRATE.defaultBlockState(),
            Blocks.WEATHERED_CHISELED_COPPER.defaultBlockState(),
            Blocks.WEATHERED_COPPER_GRATE.defaultBlockState(),
            Blocks.OXIDIZED_CHISELED_COPPER.defaultBlockState(),
            Blocks.OXIDIZED_COPPER_GRATE.defaultBlockState(),
            Blocks.WAXED_CHISELED_COPPER.defaultBlockState(),
            Blocks.WAXED_COPPER_GRATE.defaultBlockState(),
            Blocks.WAXED_EXPOSED_CHISELED_COPPER.defaultBlockState(),
            Blocks.WAXED_EXPOSED_COPPER_GRATE.defaultBlockState(),
            Blocks.WAXED_WEATHERED_CHISELED_COPPER.defaultBlockState(),
            Blocks.WAXED_WEATHERED_COPPER_GRATE.defaultBlockState(),
            Blocks.WAXED_OXIDIZED_CHISELED_COPPER.defaultBlockState(),
            Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState(),

            // copper bulb
            Blocks.COPPER_BULB.defaultBlockState(),
            Blocks.EXPOSED_COPPER_BULB.defaultBlockState(),
            Blocks.WEATHERED_COPPER_BULB.defaultBlockState(),
            Blocks.OXIDIZED_COPPER_BULB.defaultBlockState(),
            Blocks.WAXED_COPPER_BULB.defaultBlockState(),
            Blocks.WAXED_EXPOSED_COPPER_BULB.defaultBlockState(),
            Blocks.WAXED_WEATHERED_COPPER_BULB.defaultBlockState(),
            Blocks.WAXED_OXIDIZED_COPPER_BULB.defaultBlockState(),

            // blocuri din update 1.21
            Blocks.RESIN_BLOCK.defaultBlockState(),
            Blocks.CREAKING_HEART.defaultBlockState(),
            Blocks.RESIN_BRICKS.defaultBlockState(),
            Blocks.CHISELED_RESIN_BRICKS.defaultBlockState(),
            Blocks.DRIED_GHAST.defaultBlockState(),

            // bookshelf
            Blocks.BOOKSHELF.defaultBlockState(),
            Blocks.CHISELED_BOOKSHELF.defaultBlockState(),

            // WOOL
            Blocks.WHITE_WOOL.defaultBlockState(),
            Blocks.ORANGE_WOOL.defaultBlockState(),
            Blocks.MAGENTA_WOOL.defaultBlockState(),
            Blocks.LIGHT_BLUE_WOOL.defaultBlockState(),
            Blocks.YELLOW_WOOL.defaultBlockState(),
            Blocks.LIME_WOOL.defaultBlockState(),
            Blocks.PINK_WOOL.defaultBlockState(),
            Blocks.GRAY_WOOL.defaultBlockState(),
            Blocks.LIGHT_GRAY_WOOL.defaultBlockState(),
            Blocks.CYAN_WOOL.defaultBlockState(),
            Blocks.PURPLE_WOOL.defaultBlockState(),
            Blocks.BLUE_WOOL.defaultBlockState(),
            Blocks.BROWN_WOOL.defaultBlockState(),
            Blocks.GREEN_WOOL.defaultBlockState(),
            Blocks.RED_WOOL.defaultBlockState(),
            Blocks.BLACK_WOOL.defaultBlockState(),

            // wood with bark / hyphae
            Blocks.OAK_WOOD.defaultBlockState(),
            Blocks.SPRUCE_WOOD.defaultBlockState(),
            Blocks.BIRCH_WOOD.defaultBlockState(),
            Blocks.JUNGLE_WOOD.defaultBlockState(),
            Blocks.ACACIA_WOOD.defaultBlockState(),
            Blocks.DARK_OAK_WOOD.defaultBlockState(),
            Blocks.CRIMSON_HYPHAE.defaultBlockState(),
            Blocks.WARPED_HYPHAE.defaultBlockState(),
            Blocks.MANGROVE_WOOD.defaultBlockState(),
            Blocks.CHERRY_WOOD.defaultBlockState(),
            Blocks.PALE_OAK_WOOD.defaultBlockState(),

            // stained glass
            Blocks.WHITE_STAINED_GLASS.defaultBlockState(),
            Blocks.ORANGE_STAINED_GLASS.defaultBlockState(),
            Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(),
            Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(),
            Blocks.LIME_STAINED_GLASS.defaultBlockState(),
            Blocks.YELLOW_STAINED_GLASS.defaultBlockState(),
            Blocks.PINK_STAINED_GLASS.defaultBlockState(),
            Blocks.GRAY_STAINED_GLASS.defaultBlockState(),
            Blocks.LIGHT_GRAY_STAINED_GLASS.defaultBlockState(),
            Blocks.CYAN_STAINED_GLASS.defaultBlockState(),
            Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),
            Blocks.BROWN_STAINED_GLASS.defaultBlockState(),
            Blocks.BLUE_STAINED_GLASS.defaultBlockState(),
            Blocks.GREEN_STAINED_GLASS.defaultBlockState(),
            Blocks.RED_STAINED_GLASS.defaultBlockState(),
            Blocks.BLACK_STAINED_GLASS.defaultBlockState(),

            // terracotta
            Blocks.WHITE_TERRACOTTA.defaultBlockState(),
            Blocks.ORANGE_TERRACOTTA.defaultBlockState(),
            Blocks.MAGENTA_TERRACOTTA.defaultBlockState(),
            Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(),
            Blocks.YELLOW_TERRACOTTA.defaultBlockState(),
            Blocks.LIME_TERRACOTTA.defaultBlockState(),
            Blocks.PINK_TERRACOTTA.defaultBlockState(),
            Blocks.GRAY_TERRACOTTA.defaultBlockState(),
            Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(),
            Blocks.CYAN_TERRACOTTA.defaultBlockState(),
            Blocks.PURPLE_TERRACOTTA.defaultBlockState(),
            Blocks.BLUE_TERRACOTTA.defaultBlockState(),
            Blocks.BROWN_TERRACOTTA.defaultBlockState(),
            Blocks.GREEN_TERRACOTTA.defaultBlockState(),
            Blocks.RED_TERRACOTTA.defaultBlockState(),
            Blocks.BLACK_TERRACOTTA.defaultBlockState(),

            // concrete powder
            Blocks.WHITE_CONCRETE_POWDER.defaultBlockState(),
            Blocks.ORANGE_CONCRETE_POWDER.defaultBlockState(),
            Blocks.MAGENTA_CONCRETE_POWDER.defaultBlockState(),
            Blocks.LIGHT_BLUE_CONCRETE_POWDER.defaultBlockState(),
            Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState(),
            Blocks.LIME_CONCRETE_POWDER.defaultBlockState(),
            Blocks.PINK_CONCRETE_POWDER.defaultBlockState(),
            Blocks.GRAY_CONCRETE_POWDER.defaultBlockState(),
            Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState(),
            Blocks.CYAN_CONCRETE_POWDER.defaultBlockState(),
            Blocks.PURPLE_CONCRETE_POWDER.defaultBlockState(),
            Blocks.BLUE_CONCRETE_POWDER.defaultBlockState(),
            Blocks.BROWN_CONCRETE_POWDER.defaultBlockState(),
            Blocks.GREEN_CONCRETE_POWDER.defaultBlockState(),
            Blocks.RED_CONCRETE_POWDER.defaultBlockState(),
            Blocks.BLACK_CONCRETE_POWDER.defaultBlockState(),

            // concrete
            Blocks.WHITE_CONCRETE.defaultBlockState(),
            Blocks.ORANGE_CONCRETE.defaultBlockState(),
            Blocks.MAGENTA_CONCRETE.defaultBlockState(),
            Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(),
            Blocks.YELLOW_CONCRETE.defaultBlockState(),
            Blocks.LIME_CONCRETE.defaultBlockState(),
            Blocks.PINK_CONCRETE.defaultBlockState(),
            Blocks.GRAY_CONCRETE.defaultBlockState(),
            Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),
            Blocks.CYAN_CONCRETE.defaultBlockState(),
            Blocks.PURPLE_CONCRETE.defaultBlockState(),
            Blocks.BLUE_CONCRETE.defaultBlockState(),
            Blocks.BROWN_CONCRETE.defaultBlockState(),
            Blocks.GREEN_CONCRETE.defaultBlockState(),
            Blocks.RED_CONCRETE.defaultBlockState(),
            Blocks.BLACK_CONCRETE.defaultBlockState()
    );

    private static void initIfNeeded() {
        if (initialized) return;

        // coordonatele insulei tale
        centerX = 7;
        centerZ = 7;
        baseY = 122;
        nextLayerY = baseY - 1; // primul strat la 121
        radius = 14;            // cât de lat e „disc-ul” sub insulă

        initialized = true;
    }

    // listener pentru event-ul de tick pe level
    public static void onWorldTick(TickEvent.LevelTickEvent.Post event) {
        Level level = event.level();

        // doar pe server, doar overworld
        if (level.isClientSide()) return;
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!serverLevel.dimension().equals(Level.OVERWORLD)) return;

        initIfNeeded();

        handleRandomLuckEvent(serverLevel);
        updateRandomEventHud(serverLevel);

        long day = serverLevel.getDayTime() / 24000L;
        if (day <= lastProcessedDay) return;

        // dacă am ajuns la Y <= PORTAL_Y și portalul nu există, îl generăm
        if (!portalGenerated && nextLayerY <= PORTAL_Y) {
            generateEndPortal(serverLevel);
            portalGenerated = true;
            // oprim orice alte layere sub portal
            nextLayerY = PORTAL_Y - 1;
        } else {
            generateLayer(serverLevel);
        }

        lastProcessedDay = day;
    }

    private static void generateLayer(ServerLevel level) {
        // nu mai generăm sub portal sau sub minimul world-ului
        if (nextLayerY <= PORTAL_Y || nextLayerY <= level.getMinY()) {
            return;
        }

        BlockState chosenBlock = getRandomLayerBlock(level);

        int cx = centerX;
        int cz = centerZ;
        int y = nextLayerY;
        int r = radius;

        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                int dx = x - cx;
                int dz = z - cz;
                if (dx * dx + dz * dz <= r * r) { // disc
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.isEmptyBlock(pos) || level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, chosenBlock, 3);
                    }
                }
            }
        }

        nextLayerY -= 1;
    }

    private static void generateEndPortal(ServerLevel level) {
        int cx = centerX;
        int cz = centerZ;
        int yPortal = PORTAL_Y;

        // platformă de obsidian 5x5 sub portal
        for (int x = cx - 2; x <= cx + 2; x++) {
            for (int z = cz - 2; z <= cz + 2; z++) {
                BlockPos basePos = new BlockPos(x, yPortal - 1, z);
                level.setBlock(basePos, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
        }

        // 3x3 END_PORTAL în mijloc
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                BlockPos portalPos = new BlockPos(x, yPortal, z);
                level.setBlock(portalPos, Blocks.END_PORTAL.defaultBlockState(), 3);
            }
        }
    }

    private static BlockState getRandomLayerBlock(ServerLevel level) {
        double roll = level.random.nextDouble();

        // 10% șansă bloc rar = JACKPOT
        if (roll < 0.10) {
            int idx = level.random.nextInt(RARE_BLOCKS.size());
            BlockState state = RARE_BLOCKS.get(idx);

            String layerName = state.getBlock().getName().getString();
            // mesaj în chat pentru toți jucătorii
            for (ServerPlayer player : level.players()) {
                player.sendSystemMessage(
                        Component.literal("Felicitari! Ai avut noroc de jackpot, layerul va fi " + layerName)
                );
            }

            return state;
        } else {
            int idx = level.random.nextInt(COMMON_BLOCKS.size());
            return COMMON_BLOCKS.get(idx);
        }
    }


    private static void handleRandomLuckEvent(ServerLevel serverLevel) {
        long gameTime = serverLevel.getGameTime();
        if (gameTime - lastRandomEventGameTime < RANDOM_EVENT_INTERVAL_TICKS) {
            return; // nu a trecut încă cele 5 minute
        }
        lastRandomEventGameTime = gameTime;

        RandomSource random = serverLevel.getRandom();

        // 50% șansă noroc bun / 50% noroc rău
        boolean good = random.nextBoolean();
        List<Holder<MobEffect>> pool = good ? GOOD_EFFECTS : BAD_EFFECTS;

        // alege efect random din lista bună / rea
        Holder<MobEffect> effect = pool.get(random.nextInt(pool.size()));

        // level 1–255 pentru bune, 1–10 pentru rele
        int maxLevel = good ? 255 : 10;
        int level = 1 + random.nextInt(maxLevel); // 1..maxLevel
        int amplifier = level - 1;                // în Minecraft, 0 = level I

        int duration = RANDOM_EVENT_DURATION_TICKS; // 1 minut

        for (ServerPlayer player : serverLevel.players()) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier));
        }
    }

    private static void updateRandomEventHud(ServerLevel level) {
        long gameTime = level.getGameTime();

        // update o dată pe secundă
        if (gameTime - lastHudUpdateGameTime < 20) {
            return;
        }
        lastHudUpdateGameTime = gameTime;

        long ticksSinceLast = gameTime - lastRandomEventGameTime;
        if (ticksSinceLast < 0) ticksSinceLast = 0;

        long ticksToNext = RANDOM_EVENT_INTERVAL_TICKS - ticksSinceLast;
        if (ticksToNext < 0) ticksToNext = 0;

        long seconds = ticksToNext / 20;
        long minutes = seconds / 60;
        long remSec = seconds % 60;

        Component msg = Component.literal(
                String.format("Timp ramas pana la urmatorul eveniment: %02d:%02d", minutes, remSec)
        );

        for (ServerPlayer player : level.players()) {
            // true = action bar (deasupra hotbar-ului), nu în chat
            player.displayClientMessage(msg, true);
        }
    }
}
