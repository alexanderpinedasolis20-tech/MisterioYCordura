package com.alexander.misterioycordura.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

public final class HorrorStructures {
    private HorrorStructures() { }

    public static void buildStartingSet(ServerWorld world, BlockPos origin) {
        int x = origin.getX();
        int z = origin.getZ();
        buildWell(world, surface(world, x + 72, z + 26));
        buildCabin(world, surface(world, x - 70, z + 28));
        buildCamp(world, surface(world, x + 4, z - 82));
        buildTower(world, surface(world, x - 94, z - 30));
        buildCemetery(world, surface(world, x + 88, z - 62));
        buildAltar(world, surface(world, x - 30, z - 105));
        buildChurch(world, surface(world, x + 125, z + 42));
        buildMine(world, surface(world, x - 130, z + 76));
        buildLaboratory(world, surface(world, x + 35, z + 142));
        buildStation(world, surface(world, x - 138, z - 112));
    }

    private static BlockPos surface(ServerWorld world, int x, int z) {
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z) - 1;
        return new BlockPos(x, Math.max(2, y), z);
    }

    private static void put(ServerWorld world, BlockPos p, Block block) {
        world.setBlockState(p, block.getDefaultState(), 3);
    }

    private static void put(ServerWorld world, BlockPos p, BlockState state) {
        world.setBlockState(p, state, 3);
    }

    private static void fill(ServerWorld world, BlockPos p, int x1, int y1, int z1,
                             int x2, int y2, int z2, Block block) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    put(world, p.add(x, y, z), block);
                }
            }
        }
    }

    private static void floor(ServerWorld world, BlockPos p, int radiusX, int radiusZ, Block block) {
        fill(world, p, -radiusX, 0, -radiusZ, radiusX, 0, radiusZ, block);
    }

    private static void buildWell(ServerWorld w, BlockPos p) {
        floor(w, p, 5, 5, Blocks.COBBLESTONE);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (Math.abs(x) == 4 || Math.abs(z) == 4) {
                    put(w, p.add(x, 1, z), Blocks.MOSSY_COBBLESTONE);
                    put(w, p.add(x, 2, z), Blocks.COBBLESTONE_WALL);
                }
            }
        }
        fill(w, p, -2, -4, -2, 2, -1, 2, Blocks.STONE_BRICKS);
        put(w, p.add(0, -1, 0), Blocks.WATER);
        put(w, p.add(-2, 3, -2), Blocks.OAK_FENCE);
        put(w, p.add(2, 3, -2), Blocks.OAK_FENCE);
        fill(w, p, -2, 4, -2, 2, 4, 2, Blocks.SPRUCE_PLANKS);
        put(w, p.add(0, 5, 0), Blocks.IRON_BARS);
        put(w, p.add(0, 4, 0), Blocks.BARREL);
        put(w, p.add(-5, 1, 0), Blocks.MOSSY_STONE_BRICKS);
        put(w, p.add(5, 1, 0), Blocks.MOSSY_STONE_BRICKS);
    }

    private static void buildCabin(ServerWorld w, BlockPos p) {
        floor(w, p, 7, 5, Blocks.SPRUCE_PLANKS);
        for (int y = 1; y <= 4; y++) {
            for (int x = -6; x <= 6; x++) {
                for (int z = -4; z <= 4; z++) {
                    boolean wall = Math.abs(x) == 6 || Math.abs(z) == 4;
                    boolean corner = Math.abs(x) == 6 && Math.abs(z) == 4;
                    if (corner) put(w, p.add(x, y, z), Blocks.SPRUCE_LOG);
                    else if (wall && !(z == 4 && x >= -1 && x <= 1 && y <= 2))
                        put(w, p.add(x, y, z), Blocks.DARK_OAK_PLANKS);
                }
            }
        }
        for (int x : new int[]{-4, 4}) {
            put(w, p.add(x, 2, -4), Blocks.GLASS_PANE);
            put(w, p.add(x, 3, -4), Blocks.GLASS_PANE);
        }
        fill(w, p, -7, 5, -5, 7, 5, 5, Blocks.SPRUCE_STAIRS);
        fill(w, p, -6, 6, -4, 6, 6, 4, Blocks.DARK_OAK_PLANKS);
        fill(w, p, -4, 7, -3, 4, 7, 3, Blocks.SPRUCE_PLANKS);
        put(w, p.add(5, 6, 3), Blocks.COBBLESTONE);
        put(w, p.add(5, 7, 3), Blocks.COBBLESTONE);
        put(w, p.add(5, 8, 3), Blocks.COBBLESTONE);
        put(w, p.add(-2, 1, -2), Blocks.FURNACE);
        put(w, p.add(2, 1, -2), Blocks.CHEST);
        put(w, p.add(0, 1, 2), Blocks.BOOKSHELF);
        put(w, p.add(-5, 1, 2), Blocks.BARREL);
        put(w, p.add(0, 6, 0), Blocks.COBWEB);
    }

    private static void buildCamp(ServerWorld w, BlockPos p) {
        floor(w, p, 8, 7, Blocks.COARSE_DIRT);
        fill(w, p, -7, 0, -6, 7, 0, 6, Blocks.PODZOL);
        put(w, p.add(0, 1, 0), Blocks.CAMPFIRE);
        put(w, p.add(-2, 1, -1), Blocks.OAK_LOG);
        put(w, p.add(2, 1, 1), Blocks.OAK_LOG);
        tent(w, p.add(-4, 0, -3), Blocks.WHITE_WOOL, Blocks.RED_WOOL);
        tent(w, p.add(4, 0, -3), Blocks.GRAY_WOOL, Blocks.BLACK_WOOL);
        tent(w, p.add(0, 0, 5), Blocks.BROWN_WOOL, Blocks.WHITE_WOOL);
        put(w, p.add(-6, 1, 4), Blocks.CHEST);
        put(w, p.add(6, 1, 4), Blocks.BARREL);
        put(w, p.add(-7, 1, -6), Blocks.DEAD_BUSH);
        put(w, p.add(7, 1, -6), Blocks.DEAD_BUSH);
        put(w, p.add(0, 1, -7), Blocks.LANTERN);
    }

    private static void tent(ServerWorld w, BlockPos p, Block cloth, Block trim) {
        for (int x = -2; x <= 2; x++) {
            int height = 3 - Math.abs(x);
            for (int y = 1; y <= height; y++) {
                put(w, p.add(x, y, -2), cloth);
                put(w, p.add(x, y, 2), cloth);
            }
        }
        fill(w, p, -2, 0, -2, 2, 0, 2, Blocks.SPRUCE_PLANKS);
        put(w, p.add(0, 1, -2), trim);
        put(w, p.add(0, 1, 2), trim);
    }

    private static void buildTower(ServerWorld w, BlockPos p) {
        fill(w, p, -4, 0, -4, 4, 0, 4, Blocks.COBBLESTONE);
        for (int level = 0; level <= 12; level++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    boolean edge = Math.abs(x) == 3 || Math.abs(z) == 3;
                    if (edge && level % 4 != 3)
                        put(w, p.add(x, level + 1, z), Blocks.STONE_BRICKS);
                }
            }
            if (level == 3 || level == 7 || level == 11)
                fill(w, p, -3, level + 1, -3, 3, level + 1, 3, Blocks.SPRUCE_PLANKS);
        }
        for (int y = 1; y <= 12; y++) {
            put(w, p.add(0, y, 0), Blocks.LADDER);
            if (y % 4 == 0) put(w, p.add(2, y, -2), Blocks.TORCH);
        }
        fill(w, p, -4, 14, -4, 4, 14, 4, Blocks.DARK_OAK_PLANKS);
        fill(w, p, -3, 15, -3, 3, 15, 3, Blocks.SPRUCE_PLANKS);
        put(w, p.add(0, 16, 0), Blocks.LANTERN);
        put(w, p.add(-3, 13, -3), Blocks.COBBLESTONE_WALL);
        put(w, p.add(3, 13, 3), Blocks.COBBLESTONE_WALL);
    }

    private static void buildCemetery(ServerWorld w, BlockPos p) {
        floor(w, p, 10, 9, Blocks.GRASS_BLOCK);
        for (int x = -9; x <= 9; x++) {
            put(w, p.add(x, 1, -8), Blocks.STONE_BRICK_WALL);
            put(w, p.add(x, 1, 8), Blocks.STONE_BRICK_WALL);
        }
        for (int z = -8; z <= 8; z++) {
            put(w, p.add(-9, 1, z), Blocks.STONE_BRICK_WALL);
            put(w, p.add(9, 1, z), Blocks.STONE_BRICK_WALL);
        }
        int[][] graves = {{-6,-5},{-2,-5},{2,-5},{6,-5},{-6,0},{-2,0},{2,0},{6,0},{-6,5},{-2,5},{2,5},{6,5}};
        for (int[] g : graves) {
            put(w, p.add(g[0], 1, g[1]), Blocks.COBBLESTONE);
            put(w, p.add(g[0], 2, g[1]), Blocks.COBBLESTONE_WALL);
            put(w, p.add(g[0], 3, g[1]), Blocks.STONE_BRICKS);
        }
        fill(w, p, -3, 1, -3, 3, 1, 3, Blocks.STONE_BRICKS);
        for (int y = 2; y <= 5; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (Math.abs(x) == 3 || Math.abs(z) == 3)
                        put(w, p.add(x, y, z), Blocks.MOSSY_STONE_BRICKS);
                }
            }
        }
        fill(w, p, -4, 6, -4, 4, 6, 4, Blocks.STONE_BRICK_STAIRS);
        put(w, p.add(0, 2, 0), Blocks.COBWEB);
        put(w, p.add(0, 3, 0), Blocks.COBWEB);
        for (int x = -8; x <= 8; x += 4) put(w, p.add(x, 2, -8), Blocks.LANTERN);
    }

    private static void buildAltar(ServerWorld w, BlockPos p) {
        floor(w, p, 6, 6, Blocks.POLISHED_ANDESITE);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int d = Math.abs(x) + Math.abs(z);
                if (d >= 8 && d <= 10) put(w, p.add(x, 1, z), Blocks.MOSSY_STONE_BRICKS);
                if (d == 6) put(w, p.add(x, 1, z), Blocks.RED_NETHER_BRICKS);
            }
        }
        fill(w, p, -2, 1, -2, 2, 1, 2, Blocks.OBSIDIAN);
        put(w, p.add(0, 2, 0), Blocks.NETHERRACK);
        put(w, p.add(0, 3, 0), Blocks.FIRE);
        for (int[] c : new int[][]{{-4,0},{4,0},{0,-4},{0,4}}) {
            put(w, p.add(c[0], 2, c[1]), Blocks.REDSTONE_TORCH);
            put(w, p.add(c[0], 1, c[1]), Blocks.CHISELED_STONE_BRICKS);
        }
        put(w, p.add(0, 2, -2), Blocks.BOOKSHELF);
        put(w, p.add(0, 2, 2), Blocks.BARREL);
    }

    private static void buildChurch(ServerWorld w, BlockPos p) {
        floor(w, p, 10, 7, Blocks.STONE_BRICKS);
        for (int y = 1; y <= 6; y++) {
            for (int x = -9; x <= 9; x++) {
                for (int z = -6; z <= 6; z++) {
                    if (Math.abs(x) == 9 || Math.abs(z) == 6) {
                        if (!(z == 6 && x >= -1 && x <= 1 && y <= 2))
                            put(w, p.add(x, y, z), Blocks.MOSSY_STONE_BRICKS);
                    }
                }
            }
        }
        for (int x = -6; x <= 6; x += 6) {
            put(w, p.add(x, 3, -6), Blocks.GLASS_PANE);
            put(w, p.add(x, 4, -6), Blocks.GLASS_PANE);
        }
        fill(w, p, -9, 7, -6, 9, 7, 6, Blocks.DARK_OAK_PLANKS);
        fill(w, p, -7, 8, -5, 7, 8, 5, Blocks.SPRUCE_PLANKS);
        for (int y = 1; y <= 15; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (Math.abs(x) == 3 || Math.abs(z) == 3)
                        put(w, p.add(x - 5, y, z + 1), Blocks.STONE_BRICKS);
                }
            }
        }
        fill(w, p, -9, 16, -3, -1, 16, 5, Blocks.STONE_BRICK_STAIRS);
        put(w, p.add(-5, 17, 1), Blocks.BELL);
        put(w, p.add(0, 2, -1), Blocks.LECTERN);
        for (int x = -5; x <= 5; x += 5) put(w, p.add(x, 1, 3), Blocks.BOOKSHELF);
        put(w, p.add(0, 2, 0), Blocks.COBWEB);
    }

    private static void buildMine(ServerWorld w, BlockPos p) {
        floor(w, p, 5, 5, Blocks.GRAVEL);
        for (int y = 1; y <= 5; y++) {
            for (int x = -3; x <= 3; x++) {
                put(w, p.add(x, y, -3), Blocks.OAK_LOG);
                put(w, p.add(x, y, 3), Blocks.OAK_LOG);
            }
            put(w, p.add(-3, y, 0), Blocks.OAK_LOG);
            put(w, p.add(3, y, 0), Blocks.OAK_LOG);
        }
        for (int z = -2; z <= 2; z++) {
            put(w, p.add(-3, 6, z), Blocks.OAK_LOG);
            put(w, p.add(3, 6, z), Blocks.OAK_LOG);
            put(w, p.add(0, 6, z), Blocks.OAK_PLANKS);
        }
        for (int depth = 1; depth <= 14; depth++) {
            for (int x = -2; x <= 2; x++) {
                put(w, p.add(x, -depth, -2), Blocks.STONE);
                put(w, p.add(x, -depth, 2), Blocks.STONE);
            }
            put(w, p.add(-2, -depth, 0), Blocks.OAK_LOG);
            put(w, p.add(2, -depth, 0), Blocks.OAK_LOG);
            put(w, p.add(0, -depth, 0), Blocks.RAIL);
            if (depth % 4 == 0) put(w, p.add(0, -depth, -1), Blocks.TORCH);
        }
        put(w, p.add(0, 1, 4), Blocks.COBWEB);
        put(w, p.add(-4, 1, -4), Blocks.CHEST);
    }

    private static void buildLaboratory(ServerWorld w, BlockPos p) {
        fill(w, p, -8, -5, -6, 8, -5, 6, Blocks.STONE_BRICKS);
        for (int y = -4; y <= 0; y++) {
            for (int x = -8; x <= 8; x++) {
                for (int z = -6; z <= 6; z++) {
                    if (Math.abs(x) == 8 || Math.abs(z) == 6)
                        put(w, p.add(x, y, z), Blocks.STONE_BRICKS);
                }
            }
        }
        fill(w, p, -7, 1, -5, 7, 1, 5, Blocks.DIRT);
        for (int x = -5; x <= 5; x += 5) {
            put(w, p.add(x, -2, -6), Blocks.IRON_BARS);
            put(w, p.add(x, -1, -6), Blocks.IRON_BARS);
        }
        put(w, p.add(-5, -4, -4), Blocks.BOOKSHELF);
        put(w, p.add(-4, -4, -4), Blocks.BOOKSHELF);
        put(w, p.add(4, -4, -4), Blocks.BARREL);
        put(w, p.add(5, -4, -4), Blocks.CHEST);
        put(w, p.add(0, -4, 0), Blocks.ENCHANTING_TABLE);
        put(w, p.add(0, -3, 0), Blocks.COBWEB);
        put(w, p.add(-7, -2, 5), Blocks.REDSTONE_LAMP);
        put(w, p.add(7, -2, 5), Blocks.REDSTONE_LAMP);
    }

    private static void buildStation(ServerWorld w, BlockPos p) {
        floor(w, p, 11, 5, Blocks.STONE_BRICKS);
        fill(w, p, -10, 1, -4, 10, 1, 4, Blocks.STONE);
        for (int x = -9; x <= 9; x += 6) {
            for (int y = 2; y <= 5; y++) {
                put(w, p.add(x, y, -3), Blocks.COBBLESTONE_WALL);
                put(w, p.add(x, y, 3), Blocks.COBBLESTONE_WALL);
            }
            fill(w, p, x - 2, 6, -4, x + 2, 6, 4, Blocks.SPRUCE_PLANKS);
        }
        fill(w, p, -10, 7, -4, 10, 7, 4, Blocks.DARK_OAK_PLANKS);
        for (int x = -8; x <= 8; x += 4) put(w, p.add(x, 1, 0), Blocks.RAIL);
        put(w, p.add(-8, 1, -2), Blocks.BARREL);
        put(w, p.add(8, 1, 2), Blocks.CHEST);
        put(w, p.add(0, 2, -3), Blocks.LANTERN);
        put(w, p.add(0, 2, 3), Blocks.LANTERN);
        put(w, p.add(0, 1, 4), Blocks.COBWEB);
    }
}
