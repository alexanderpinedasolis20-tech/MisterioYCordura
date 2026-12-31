package com.alexander.misterioycordura.world;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

public final class HorrorStructures {
    private HorrorStructures() {}

    public static void buildStartingSet(ServerWorld w, BlockPos origin) {
        int x = origin.getX(), z = origin.getZ();
        well(w, ground(w, x + 54, z + 22));
        cabin(w, ground(w, x - 58, z + 22));
        camp(w, ground(w, x + 8, z - 62));
        tower(w, ground(w, x - 76, z - 18));
        cemetery(w, ground(w, x + 72, z - 52));
        altar(w, ground(w, x - 22, z - 82));
        church(w, ground(w, x + 98, z + 28));
        mine(w, ground(w, x - 102, z + 58));
        bunker(w, ground(w, x + 24, z + 104));
        station(w, ground(w, x - 106, z - 92));
    }

    private static BlockPos ground(ServerWorld w, int x, int z) {
        return new BlockPos(x, Math.max(5, w.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z) - 1), z);
    }

    private static void set(ServerWorld w, BlockPos p, Block b) {
        w.setBlockState(p, b.getDefaultState(), 3);
    }

    private static void box(ServerWorld w, BlockPos p, int x1, int y1, int z1,
                            int x2, int y2, int z2, Block b) {
        for (int x=x1; x<=x2; x++)
            for (int y=y1; y<=y2; y++)
                for (int z=z1; z<=z2; z++)
                    set(w, p.add(x,y,z), b);
    }

    private static void floor(ServerWorld w, BlockPos p, int rx, int rz, Block b) {
        box(w,p,-rx,0,-rz,rx,0,rz,b);
    }

    private static void shell(ServerWorld w, BlockPos p, int rx, int rz, int height, Block b) {
        for (int y=1; y<=height; y++) {
            for (int x=-rx; x<=rx; x++) {
                set(w,p.add(x,y,-rz),b); set(w,p.add(x,y,rz),b);
            }
            for (int z=-rz; z<=rz; z++) {
                set(w,p.add(-rx,y,z),b); set(w,p.add(rx,y,z),b);
            }
        }
    }

    // 1) Deep stone well with a raised rim, canopy, rope support and a shaft.
    private static void well(ServerWorld w, BlockPos p) {
        floor(w,p,6,6,Blocks.COBBLESTONE);
        for (int x=-4;x<=4;x++) for(int z=-4;z<=4;z++) {
            if(Math.abs(x)==4 || Math.abs(z)==4) {
                set(w,p.add(x,1,z),Blocks.MOSSY_COBBLESTONE);
                set(w,p.add(x,2,z),Blocks.COBBLESTONE_WALL);
            }
        }
        box(w,p,-2,-6,-2,2,-1,2,Blocks.STONE_BRICKS);
        box(w,p,-1,-5,-1,1,-1,1,Blocks.WATER);
        for(int y=3;y<=6;y++) {
            set(w,p.add(-2,y,-2),Blocks.OAK_FENCE);
            set(w,p.add(2,y,-2),Blocks.OAK_FENCE);
        }
        box(w,p,-2,7,-3,2,7,1,Blocks.SPRUCE_PLANKS);
        set(w,p.add(0,6,-1),Blocks.IRON_BARS);
        set(w,p.add(0,1,0),Blocks.BARREL);
        set(w,p.add(-5,1,0),Blocks.MOSSY_STONE_BRICKS);
        set(w,p.add(5,1,0),Blocks.MOSSY_STONE_BRICKS);
        set(w,p.add(0,2,4),Blocks.COBWEB);
    }

    // 2) Multi-room cabin: walls, windows, attic roof, chimney and interior clues.
    private static void cabin(ServerWorld w, BlockPos p) {
        floor(w,p,8,6,Blocks.SPRUCE_PLANKS);
        shell(w,p,7,5,4,Blocks.DARK_OAK_PLANKS);
        for(int y=1;y<=3;y++) {
            set(w,p.add(-7,y,-5),Blocks.SPRUCE_LOG);
            set(w,p.add(7,y,-5),Blocks.SPRUCE_LOG);
            set(w,p.add(-7,y,5),Blocks.SPRUCE_LOG);
            set(w,p.add(7,y,5),Blocks.SPRUCE_LOG);
        }
        // Front doorway and side windows.
        for(int y=1;y<=2;y++) set(w,p.add(0,y,5),Blocks.AIR);
        for(int y=2;y<=3;y++) {
            set(w,p.add(-7,y,0),Blocks.GLASS_PANE);
            set(w,p.add(7,y,0),Blocks.GLASS_PANE);
        }
        box(w,p,-8,5,-6,8,5,6,Blocks.SPRUCE_STAIRS);
        box(w,p,-6,6,-4,6,6,4,Blocks.SPRUCE_PLANKS);
        box(w,p,-4,7,-3,4,7,3,Blocks.DARK_OAK_PLANKS);
        // Interior partition creates two rooms.
        for(int z=-4;z<=3;z++) set(w,p.add(2,1,z),Blocks.DARK_OAK_PLANKS);
        set(w,p.add(2,2,0),Blocks.DARK_OAK_PLANKS);
        set(w,p.add(-4,1,-2),Blocks.FURNACE);
        set(w,p.add(-2,1,-2),Blocks.CHEST);
        set(w,p.add(4,1,2),Blocks.BOOKSHELF);
        set(w,p.add(5,1,2),Blocks.BARREL);
        set(w,p.add(-5,1,2),Blocks.COBWEB);
        box(w,p,5,1,-5,5,4,-5,Blocks.COBBLESTONE);
        set(w,p.add(5,5,-5),Blocks.CAMPFIRE);
        set(w,p.add(0,6,0),Blocks.COBWEB);
    }

    // 3) Abandoned field camp with three complete tents and a supply area.
    private static void tent(ServerWorld w, BlockPos p, Block cloth, Block floorBlock) {
        box(w,p,-2,0,-2,2,0,2,floorBlock);
        for(int x=-2;x<=2;x++) {
            int h=3-Math.abs(x);
            for(int y=1;y<=h;y++) {
                set(w,p.add(x,y,-2),cloth);
                set(w,p.add(x,y,2),cloth);
            }
        }
        for(int z=-1;z<=1;z++) {
            set(w,p.add(-2,1,z),cloth);
            set(w,p.add(2,1,z),cloth);
        }
    }
    private static void camp(ServerWorld w, BlockPos p) {
        floor(w,p,10,8,Blocks.COARSE_DIRT);
        box(w,p,-8,0,-6,8,0,6,Blocks.PODZOL);
        tent(w,p.add(-5,0,-3),Blocks.WHITE_WOOL,Blocks.SPRUCE_PLANKS);
        tent(w,p.add(5,0,-3),Blocks.GRAY_WOOL,Blocks.SPRUCE_PLANKS);
        tent(w,p.add(0,0,5),Blocks.BROWN_WOOL,Blocks.SPRUCE_PLANKS);
        set(w,p.add(0,1,0),Blocks.CAMPFIRE);
        set(w,p.add(-2,1,0),Blocks.OAK_LOG);
        set(w,p.add(2,1,0),Blocks.OAK_LOG);
        set(w,p.add(-8,1,6),Blocks.CHEST);
        set(w,p.add(8,1,6),Blocks.BARREL);
        set(w,p.add(-9,1,-6),Blocks.DEAD_BUSH);
        set(w,p.add(9,1,-6),Blocks.DEAD_BUSH);
        set(w,p.add(0,1,-7),Blocks.LANTERN);
        set(w,p.add(0,2,-7),Blocks.IRON_BARS);
        for(int x=-8;x<=8;x+=4) set(w,p.add(x,1,8),Blocks.OAK_FENCE);
    }

    // 4) Tall three-storey watchtower with floors, ladders and roof lookout.
    private static void tower(ServerWorld w, BlockPos p) {
        floor(w,p,5,5,Blocks.COBBLESTONE);
        for(int y=1;y<=15;y++) {
            for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
                if(Math.abs(x)==3 || Math.abs(z)==3) set(w,p.add(x,y,z),Blocks.STONE_BRICKS);
            }
            if(y==5 || y==10) box(w,p,-3,y,-3,3,y,3,Blocks.SPRUCE_PLANKS);
            set(w,p.add(0,y,0),Blocks.LADDER);
            if(y%5==0) set(w,p.add(2,y,-2),Blocks.TORCH);
        }
        for(int y=1;y<=3;y++) set(w,p.add(0,y,3),Blocks.AIR);
        box(w,p,-4,16,-4,4,16,4,Blocks.DARK_OAK_PLANKS);
        box(w,p,-3,17,-3,3,17,3,Blocks.SPRUCE_PLANKS);
        set(w,p.add(0,18,0),Blocks.LANTERN);
        set(w,p.add(-4,17,-4),Blocks.COBBLESTONE_WALL);
        set(w,p.add(4,17,4),Blocks.COBBLESTONE_WALL);
        set(w,p.add(0,19,0),Blocks.OAK_FENCE);
    }

    // 5) Walled graveyard with rows of graves and a walk-in stone mausoleum.
    private static void cemetery(ServerWorld w, BlockPos p) {
        floor(w,p,12,10,Blocks.GRASS_BLOCK);
        for(int x=-11;x<=11;x++) {
            set(w,p.add(x,1,-9),Blocks.STONE_BRICK_WALL);
            set(w,p.add(x,1,9),Blocks.STONE_BRICK_WALL);
        }
        for(int z=-9;z<=9;z++) {
            set(w,p.add(-11,1,z),Blocks.STONE_BRICK_WALL);
            set(w,p.add(11,1,z),Blocks.STONE_BRICK_WALL);
        }
        int[][] graves={{-7,-6},{-3,-6},{1,-6},{5,-6},{-7,0},{-3,0},{1,0},{5,0},{-7,6},{-3,6},{1,6},{5,6}};
        for(int[] g:graves) {
            set(w,p.add(g[0],1,g[1]),Blocks.COBBLESTONE);
            set(w,p.add(g[0],2,g[1]),Blocks.COBBLESTONE_WALL);
            set(w,p.add(g[0],3,g[1]),Blocks.STONE_BRICKS);
        }
        box(w,p,-3,1,-3,3,1,3,Blocks.MOSSY_STONE_BRICKS);
        shell(w,p,3,3,4,Blocks.MOSSY_STONE_BRICKS);
        for(int y=1;y<=2;y++) set(w,p.add(0,y,3),Blocks.AIR);
        box(w,p,-4,5,-4,4,5,4,Blocks.STONE_BRICK_STAIRS);
        set(w,p.add(0,2,0),Blocks.COBWEB);
        set(w,p.add(-9,2,-8),Blocks.LANTERN);
        set(w,p.add(9,2,8),Blocks.LANTERN);
    }

    // 6) Ritual platform made from concentric rings, pillars and a central dais.
    private static void altar(ServerWorld w, BlockPos p) {
        floor(w,p,8,8,Blocks.POLISHED_ANDESITE);
        for(int x=-7;x<=7;x++) for(int z=-7;z<=7;z++) {
            int d=Math.abs(x)+Math.abs(z);
            if(d>=10 && d<=12) set(w,p.add(x,1,z),Blocks.MOSSY_STONE_BRICKS);
            if(d==7) set(w,p.add(x,1,z),Blocks.RED_NETHER_BRICKS);
        }
        box(w,p,-2,1,-2,2,1,2,Blocks.OBSIDIAN);
        box(w,p,-1,2,-1,1,2,1,Blocks.NETHERRACK);
        set(w,p.add(0,3,0),Blocks.FIRE);
        int[][] pillars={{-5,0},{5,0},{0,-5},{0,5}};
        for(int[] a:pillars) {
            box(w,p,a[0],1,a[1],a[0],4,a[1],Blocks.CHISELED_STONE_BRICKS);
            set(w,p.add(a[0],5,a[1]),Blocks.REDSTONE_TORCH);
        }
        set(w,p.add(-2,2,0),Blocks.BOOKSHELF);
        set(w,p.add(2,2,0),Blocks.BARREL);
        set(w,p.add(0,1,6),Blocks.COBWEB);
    }

    // 7) Abandoned church with nave, pew rows and separate bell tower.
    private static void church(ServerWorld w, BlockPos p) {
        floor(w,p,12,8,Blocks.STONE_BRICKS);
        shell(w,p,10,6,7,Blocks.MOSSY_STONE_BRICKS);
        // Entrance arch.
        for(int y=1;y<=2;y++) set(w,p.add(0,y,6),Blocks.AIR);
        for(int x=-7;x<=7;x+=7) {
            set(w,p.add(x,3,-6),Blocks.GLASS_PANE);
            set(w,p.add(x,4,-6),Blocks.GLASS_PANE);
        }
        // Roof and central aisle.
        box(w,p,-11,8,-7,11,8,7,Blocks.DARK_OAK_PLANKS);
        box(w,p,-8,9,-5,8,9,5,Blocks.SPRUCE_PLANKS);
        for(int z=-3;z<=3;z+=2) {
            set(w,p.add(-5,1,z),Blocks.SPRUCE_STAIRS);
            set(w,p.add(5,1,z),Blocks.SPRUCE_STAIRS);
        }
        set(w,p.add(0,2,-4),Blocks.LECTERN);
        set(w,p.add(0,2,-3),Blocks.BELL);
        // Bell tower at the rear corner.
        for(int y=1;y<=14;y++) {
            for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
                if(Math.abs(x)==2 || Math.abs(z)==2) set(w,p.add(x-7,y,z-2),Blocks.STONE_BRICKS);
            }
            set(w,p.add(-7,y,-2),Blocks.LADDER);
        }
        box(w,p,-10,15,-5,-4,15,1,Blocks.STONE_BRICK_STAIRS);
        set(w,p.add(-7,14,-2),Blocks.BELL);
        set(w,p.add(0,2,0),Blocks.COBWEB);
    }

    // 8) Reinforced mine entrance and long supported tunnel into the hillside.
    private static void mine(ServerWorld w, BlockPos p) {
        floor(w,p,6,5,Blocks.GRAVEL);
        for(int y=1;y<=5;y++) {
            for(int x=-3;x<=3;x++) {
                set(w,p.add(x,y,-3),Blocks.OAK_LOG);
                set(w,p.add(x,y,3),Blocks.OAK_LOG);
            }
            set(w,p.add(-3,y,0),Blocks.OAK_LOG);
            set(w,p.add(3,y,0),Blocks.OAK_LOG);
        }
        for(int depth=1;depth<=22;depth++) {
            for(int x=-2;x<=2;x++) {
                set(w,p.add(x,-depth,-2),Blocks.STONE);
                set(w,p.add(x,-depth,2),Blocks.STONE);
            }
            set(w,p.add(-2,-depth,0),Blocks.OAK_LOG);
            set(w,p.add(2,-depth,0),Blocks.OAK_LOG);
            set(w,p.add(0,-depth,0),Blocks.RAIL);
            if(depth%5==0) set(w,p.add(0,-depth,-1),Blocks.TORCH);
        }
        set(w,p.add(-4,1,-4),Blocks.CHEST);
        set(w,p.add(4,1,-4),Blocks.BARREL);
        set(w,p.add(0,1,4),Blocks.COBWEB);
    }

    // 9) Underground bunker/lab with corridors, cells and storage rooms.
    private static void bunker(ServerWorld w, BlockPos p) {
        BlockPos q=p.down(9);
        box(w,q,-10,-1,-8,10,-1,8,Blocks.STONE_BRICKS);
        for(int y=0;y<=5;y++) {
            for(int x=-10;x<=10;x++) {
                for(int z=-8;z<=8;z++) {
                    if(Math.abs(x)==10 || Math.abs(z)==8) set(w,q.add(x,y,z),Blocks.STONE_BRICKS);
                }
            }
        }
        // Central corridor and three connected chambers.
        box(w,q,-1,0,-7,1,0,7,Blocks.STONE_BRICKS);
        for(int z=-5;z<=5;z+=5) {
            set(w,q.add(-9,2,z),Blocks.IRON_BARS);
            set(w,q.add(-9,3,z),Blocks.IRON_BARS);
        }
        set(w,q.add(-6,1,-5),Blocks.BOOKSHELF);
        set(w,q.add(-5,1,-5),Blocks.BOOKSHELF);
        set(w,q.add(6,1,-5),Blocks.BARREL);
        set(w,q.add(7,1,-5),Blocks.CHEST);
        set(w,q.add(0,1,0),Blocks.ENCHANTING_TABLE);
        set(w,q.add(0,2,0),Blocks.COBWEB);
        set(w,q.add(-8,2,6),Blocks.REDSTONE_LAMP);
        set(w,q.add(8,2,6),Blocks.REDSTONE_LAMP);
        box(w,q,-2,6,-2,2,6,2,Blocks.STONE_BRICKS);
    }

    // 10) Long railway station with roof, platform, ticket booth and abandoned cargo.
    private static void station(ServerWorld w, BlockPos p) {
        floor(w,p,13,7,Blocks.STONE_BRICKS);
        for(int x=-11;x<=11;x+=5) {
            for(int y=1;y<=5;y++) {
                set(w,p.add(x,y,-5),Blocks.COBBLESTONE_WALL);
                set(w,p.add(x,y,5),Blocks.COBBLESTONE_WALL);
            }
            box(w,p,x-2,6,-6,x+2,6,6,Blocks.SPRUCE_PLANKS);
        }
        box(w,p,-12,7,-6,12,7,6,Blocks.DARK_OAK_PLANKS);
        for(int x=-10;x<=10;x+=4) set(w,p.add(x,1,0),Blocks.RAIL);
        box(w,p,7,1,-4,10,3,-2,Blocks.STONE_BRICKS);
        set(w,p.add(8,4,-3),Blocks.GLASS_PANE);
        set(w,p.add(-9,1,-2),Blocks.BARREL);
        set(w,p.add(9,1,2),Blocks.CHEST);
        set(w,p.add(0,2,-5),Blocks.LANTERN);
        set(w,p.add(0,2,5),Blocks.LANTERN);
        set(w,p.add(0,1,6),Blocks.COBWEB);
    }
}
