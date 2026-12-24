package eu.cronmoth.createentityaddon.rendering.copycats.shape;

import de.bluecolored.bluemap.core.util.Direction;
import de.bluecolored.bluemap.core.world.BlockState;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class CopycatShapes {

    private CopycatShapes() {}

    private static double[] o(double x, double y, double z) { return new double[]{x, y, z}; }
    private static double[] s(double x, double y, double z) { return new double[]{x, y, z}; }
    private static double[] m(double x, double y, double z) { return new double[]{x, y, z}; }

    private static Piece p(PieceTransform t, String partKey,
                           double[] off, double[] size, double[] move,
                           Direction... cull) {
        Set<Direction> mask = cull.length == 0
                ? EnumSet.noneOf(Direction.class)
                : EnumSet.copyOf(List.of(cull));
        return Piece.of(move,
                new double[]{move[0] + size[0], move[1] + size[1], move[2] + size[2]},
                off, mask, partKey, t);
    }

    private static int yRot(String facing) {
        return switch (facing) {
            case "west" -> 90;
            case "north" -> 180;
            case "east" -> 270;
            case "up" -> -1;   // handled by callers
            case "down" -> -2; // handled by callers
            default -> 0;      // south
        };
    }

    private static boolean bool(Map<String, String> props, String key) {
        return "true".equals(props.get(key));
    }

    private static int int_(Map<String, String> props, String key, int def) {
        String v = props.get(key);
        return v != null ? Integer.parseInt(v) : def;
    }

    public static List<Piece> pieces(BlockState state) {
        Map<String, String> props = state.getProperties();
        String id = state.getFormatted();
        // Create Connected's copycats are the blocks Copycats+ took over: same names, same block
        // state properties (Create Connected migrates them 1:1 when Copycats+ is installed)
        if (id.startsWith("create_connected:") && CREATE_CONNECTED.contains(id.substring(17))) {
            id = "copycats:" + id.substring(17);
        }
        return switch (id) {
            case "copycats:copycat_block", "copycats:copycat_ghost_block" -> fullBlock();
            case "copycats:copycat_slab" -> slab(props);
            case "copycats:copycat_slice" -> slice(props);
            case "copycats:copycat_layer" -> layer(props);
            case "copycats:copycat_beam" -> beam(props);
            case "copycats:copycat_corner_slice" -> cornerSlice(props);
            case "copycats:copycat_vertical_slice" -> verticalSlice(props);
            case "copycats:copycat_half_panel" -> halfPanel(props);
            case "copycats:copycat_vertical_step" -> verticalStep(props);
            case "copycats:copycat_stairs" -> stairs(props);
            case "copycats:copycat_vertical_stairs" -> verticalStairs(props);
            case "copycats:copycat_trapdoor", "copycats:copycat_iron_trapdoor" -> trapdoor(props);
            case "copycats:copycat_door", "copycats:copycat_iron_door" -> door(props);
            case "copycats:copycat_flat_pane" -> flatPane(props);
            case "copycats:copycat_fence" -> fence(props);
            case "copycats:copycat_fence_gate" -> fenceGate(props);
            case "copycats:copycat_ladder" -> ladder(props);
            case "copycats:copycat_wooden_pressure_plate",
                 "copycats:copycat_stone_pressure_plate",
                 "copycats:copycat_light_weighted_pressure_plate",
                 "copycats:copycat_heavy_weighted_pressure_plate" -> pressurePlate(props);
            case "copycats:copycat_wooden_button", "copycats:copycat_stone_button" -> button(props);
            case "copycats:copycat_half_layer" -> halfLayer(props);
            case "copycats:copycat_stacked_half_layer" -> stackedHalfLayer(props);
            case "copycats:copycat_vertical_half_layer" -> verticalHalfLayer(props);
            case "copycats:copycat_board" -> board(props);
            case "copycats:copycat_byte" -> byteBlock(props);
            case "copycats:copycat_byte_panel" -> bytePanel(props);
            case "copycats:copycat_wall" -> wall(props);
            case "copycats:copycat_pane" -> pane(props);
            case "copycats:copycat_shaft" -> shaft(props);
            case "copycats:copycat_sliding_door" -> slidingDoor(props);
            case "copycats:copycat_folding_door" -> foldingDoor(props);
            case "copycats:copycat_fluid_pipe" -> fluidPipe(props);
            case "copycats:copycat_glass_fluid_pipe" -> glassFluidPipe(props);
            case "copycats:copycat_cogwheel" -> cogwheel(props);
            case "copycats:copycat_large_cogwheel" -> largeCogwheel(props);
            case "copycats:copycat_slope" -> slope(props);
            case "copycats:copycat_slope_layer" -> slopeLayer(props);
            case "copycats:copycat_vertical_slope" -> verticalSlope(props);
            case "create:copycat_step" -> createStep(props);
            case "create:copycat_panel" -> createPanel(props);
            default -> null;
        };
    }

    private static final Set<String> CREATE_CONNECTED = Set.of(
            "copycat_block", "copycat_slab", "copycat_beam", "copycat_vertical_step", "copycat_stairs",
            "copycat_fence", "copycat_fence_gate", "copycat_wall", "copycat_board");

    private static final List<String> HORIZONTAL = List.of("south", "west", "north", "east");
    private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH,
            W = Direction.WEST, U = Direction.UP, D = Direction.DOWN;

    private static String clockWise(String dir) {
        return switch (dir) {
            case "north" -> "east";
            case "east" -> "south";
            case "south" -> "west";
            default -> "north";
        };
    }

    private static String opposite(String dir) {
        return switch (dir) {
            case "north" -> "south";
            case "south" -> "north";
            case "east" -> "west";
            case "west" -> "east";
            case "up" -> "down";
            default -> "up";
        };
    }

    /** Cull faces: the given ones, plus each optional one whose flag is set ({@code flag, face, flag, face...}). */
    private static Direction[] cull(Direction[] always, Object... optional) {
        List<Direction> out = new ArrayList<>(List.of(always));
        for (int i = 0; i + 1 < optional.length; i += 2) {
            if ((Boolean) optional[i]) out.add((Direction) optional[i + 1]);
        }
        return out.toArray(new Direction[0]);
    }

    private static Direction[] d(Direction... faces) { return faces; }

    private static PieceTransform rotY(String dir) {
        return new PieceTransform().rotateY(yRot(dir));
    }

    // ------------------------------------------------------------------
    // Wall (port of CopycatWallModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> wall(Map<String, String> props) {
        List<Piece> out = new ArrayList<>();
        Map<String, String> sides = new java.util.HashMap<>();
        for (String dir : HORIZONTAL) sides.put(dir, props.getOrDefault(dir, "none"));

        if (bool(props, "up")) {
            for (String dir : HORIZONTAL) {
                out.add(p(rotY(dir), null, o(4, 0, 4), s(4, 16, 4), m(0, 0, 0), S, E));
            }
            for (String dir : HORIZONTAL) {
                PieceTransform t = rotY(dir);
                switch (sides.get(dir)) {
                    case "low" -> {
                        out.add(p(t, null, o(5, 0, 12), s(3, 7, 4), m(0, 0, 0), U, N, E));
                        out.add(p(t, null, o(8, 0, 12), s(3, 7, 4), m(13, 0, 0), U, N, W));
                        out.add(p(t, null, o(5, 7, 12), s(3, 7, 4), m(0, 9, 0), D, N, E));
                        out.add(p(t, null, o(8, 7, 12), s(3, 7, 4), m(13, 9, 0), D, N, W));
                    }
                    case "tall" -> {
                        out.add(p(t, null, o(5, 0, 12), s(3, 16, 4), m(0, 0, 0), N, E));
                        out.add(p(t, null, o(8, 0, 12), s(3, 16, 4), m(13, 0, 0), N, W));
                    }
                    default -> { }
                }
            }
            return out;
        }

        boolean tall = sides.containsValue("tall");

        // a straight panel without a post
        String north = sides.get("north"), south = sides.get("south"), east = sides.get("east"), west = sides.get("west");
        if (south.equals(north) && east.equals(west)
                && (north.equals("none") || east.equals("none"))
                && (!north.equals("none") || !east.equals("none"))) {
            PieceTransform t = new PieceTransform().rotateY(south.equals("none") ? 90 : 0);
            if (!tall) {
                out.add(p(t, null, o(5, 0, 0), s(3, 7, 16), m(0, 0, 0), U, E));
                out.add(p(t, null, o(8, 0, 0), s(3, 7, 16), m(13, 0, 0), U, W));
                out.add(p(t, null, o(5, 7, 0), s(3, 7, 16), m(0, 9, 0), D, E));
                out.add(p(t, null, o(8, 7, 0), s(3, 7, 16), m(13, 9, 0), D, W));
            } else {
                out.add(p(t, null, o(5, 0, 0), s(3, 16, 16), m(0, 0, 0), E));
                out.add(p(t, null, o(8, 0, 0), s(3, 16, 16), m(13, 0, 0), W));
            }
            return out;
        }

        String extendSide = null;
        long sideCount = sides.values().stream().filter(v -> !v.equals("none")).count();
        if (sideCount == 1) {
            for (String dir : HORIZONTAL) if (!sides.get(dir).equals("none")) extendSide = dir;
        } else {
            for (String dir : HORIZONTAL) {
                PieceTransform t = rotY(dir);
                if (tall) {
                    boolean cullCurrent = sides.get(opposite(dir)).equals("tall");
                    boolean cullAdjacent = sides.get(clockWise(dir)).equals("tall");
                    out.add(p(t, null, o(5, 0, 5), s(3, 16, 3), m(0, 0, 0),
                            cull(d(S, E), cullCurrent, N, cullAdjacent, W)));
                } else {
                    boolean cullCurrent = !sides.get(opposite(dir)).equals("none");
                    boolean cullAdjacent = !sides.get(clockWise(dir)).equals("none");
                    out.add(p(t, null, o(5, 0, 5), s(3, 7, 3), m(0, 0, 0),
                            cull(d(U, S, E), cullCurrent, N, cullAdjacent, W)));
                    out.add(p(t, null, o(5, 7, 5), s(3, 7, 3), m(0, 9, 0),
                            cull(d(D, S, E), cullCurrent, N, cullAdjacent, W)));
                }
            }
        }

        for (String dir : HORIZONTAL) {
            boolean extend = dir.equals(extendSide);
            boolean cullEnd = !extend;
            PieceTransform t = rotY(dir);
            int z = extend ? 5 : 11;
            int len = extend ? 11 : 5;
            switch (sides.get(dir)) {
                case "low" -> {
                    out.add(p(t, null, o(5, 0, z), s(3, 7, len), m(0, 0, 0), cull(d(U, E), cullEnd, N)));
                    out.add(p(t, null, o(8, 0, z), s(3, 7, len), m(13, 0, 0), cull(d(U, W), cullEnd, N)));
                    out.add(p(t, null, o(5, 7, z), s(3, 7, len), m(0, 9, 0), cull(d(D, E), cullEnd, N)));
                    out.add(p(t, null, o(8, 7, z), s(3, 7, len), m(13, 9, 0), cull(d(D, W), cullEnd, N)));
                }
                case "tall" -> {
                    out.add(p(t, null, o(5, 0, z), s(3, 16, len), m(0, 0, 0), cull(d(E), cullEnd, N)));
                    out.add(p(t, null, o(8, 0, z), s(3, 16, len), m(13, 0, 0), cull(d(W), cullEnd, N)));
                }
                default -> { }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Pane (port of CopycatPaneModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> pane(Map<String, String> props) {
        List<Piece> out = new ArrayList<>();
        List<String> present = new ArrayList<>();
        for (String dir : HORIZONTAL) if (bool(props, dir)) present.add(dir);
        PieceTransform id = new PieceTransform();

        if (present.size() == 2 && present.contains("north") && present.contains("south")) {
            out.add(p(id, null, o(7, 0, 0), s(1, 16, 16), m(0, 0, 0), E));
            out.add(p(id, null, o(8, 0, 0), s(1, 16, 16), m(15, 0, 0), W));
            return out;
        }
        if (present.size() == 2 && present.contains("east") && present.contains("west")) {
            out.add(p(id, null, o(0, 0, 7), s(16, 16, 1), m(0, 0, 0), S));
            out.add(p(id, null, o(0, 0, 8), s(16, 16, 1), m(0, 0, 15), N));
            return out;
        }
        if (present.size() == 1) {
            PieceTransform t = rotY(present.get(0));
            out.add(p(t, null, o(7, 0, 7), s(1, 16, 9), m(0, 0, 7), E, N));
            out.add(p(t, null, o(8, 0, 7), s(1, 16, 9), m(15, 0, 7), W, N));
            out.add(p(t, null, o(7, 0, 7), s(1, 16, 9), m(7, 0, 7), U, D, E, W, S));
            out.add(p(t, null, o(8, 0, 7), s(1, 16, 9), m(8, 0, 7), U, D, E, W, S));
            return out;
        }

        for (String dir : HORIZONTAL) {
            PieceTransform t = rotY(dir);
            out.add(p(t, null, o(7, 0, 8), s(1, 16, 1), m(0, 0, 8),
                    cull(d(S, N, E), present.contains(clockWise(dir)), W)));
            if (!present.contains(dir)) {
                out.add(p(t, null, o(7, 0, 8), s(1, 16, 1), m(7, 0, 15), N, E, W, U, D));
            }
        }
        for (String dir : present) {
            PieceTransform t = rotY(dir);
            out.add(p(t, null, o(7, 0, 9), s(1, 16, 7), m(0, 0, 9), E, N));
            out.add(p(t, null, o(8, 0, 9), s(1, 16, 7), m(15, 0, 9), W, N));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Shaft (port of CopycatShaftModelCore)
    // ------------------------------------------------------------------

    private static PieceTransform axisTransform(String axis) {
        return new PieceTransform().rotateY("x".equals(axis) ? 90 : 0).rotateX("y".equals(axis) ? 90 : 0);
    }

    private static List<Piece> shaft(Map<String, String> props) {
        PieceTransform t = axisTransform(props.getOrDefault("axis", "y"));
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(6, 6, 0), s(2, 2, 16), m(0, 0, 0), U, E).withNoNeighborCull());
        out.add(p(t, null, o(8, 6, 0), s(2, 2, 16), m(14, 0, 0), U, W).withNoNeighborCull());
        out.add(p(t, null, o(6, 8, 0), s(2, 2, 16), m(0, 14, 0), D, E).withNoNeighborCull());
        out.add(p(t, null, o(8, 8, 0), s(2, 2, 16), m(14, 14, 0), D, W).withNoNeighborCull());
        return out;
    }

    // ------------------------------------------------------------------
    // Sliding / folding door (ports of CopycatSlidingDoorModelCore and
    // CopycatFoldingDoorModelCore, static block model: not kinetic)
    // ------------------------------------------------------------------

    private static List<Piece> slidingDoor(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(4);
        if (!bool(props, "visible")) return out; // open or moving: drawn by the block entity in game
        PieceTransform t = rotY(props.getOrDefault("facing", "north"));
        boolean lower = "lower".equals(props.getOrDefault("half", "lower"));
        if (bool(props, "ct")) {
            if (lower) {
                out.add(p(t, null, o(0, 0, 0), s(16, 12, 2), m(0, 0, 0), S, U));
                out.add(p(t, null, o(0, 12, 0), s(16, 4, 2), m(0, 4, 0), S, D));
                out.add(p(t, null, o(0, 0, 2), s(16, 12, 1), m(0, 0, 15), N, U));
                out.add(p(t, null, o(0, 12, 2), s(16, 4, 1), m(0, 4, 15), N, D));
            } else {
                out.add(p(t, null, o(0, 4, 0), s(16, 12, 2), m(0, 4, 0), S, D));
                out.add(p(t, null, o(0, 0, 0), s(16, 4, 2), m(0, 8, 0), S, U));
                out.add(p(t, null, o(0, 4, 2), s(16, 12, 1), m(0, 4, 15), N, D));
                out.add(p(t, null, o(0, 0, 2), s(16, 4, 1), m(0, 8, 15), N, U));
            }
        } else {
            out.add(p(t, null, o(0, 0, 0), s(16, 16, 2), m(0, 0, 0), S));
            out.add(p(t, null, o(0, 0, 2), s(16, 16, 1), m(0, 0, 15), N));
        }
        return out;
    }

    private static List<Piece> foldingDoor(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(16);
        if (!bool(props, "visible")) return out;
        PieceTransform t = rotY(props.getOrDefault("facing", "north"));
        boolean lower = "lower".equals(props.getOrDefault("half", "lower"));
        boolean ct = bool(props, "ct");
        for (int offset : new int[]{0, 8}) {
            if (ct) {
                if (lower) {
                    out.add(p(t, null, o(offset, 0, 0), s(4, 12, 2), m(0, 0, 0), S, U, E));
                    out.add(p(t, null, o(offset + 4, 0, 0), s(4, 12, 2), m(12, 0, 0), S, U, W));
                    out.add(p(t, null, o(offset, 12, 0), s(4, 4, 2), m(0, 4, 0), S, D, E));
                    out.add(p(t, null, o(offset + 4, 12, 0), s(4, 4, 2), m(12, 4, 0), S, D, W));
                    out.add(p(t, null, o(offset, 0, 2), s(4, 12, 1), m(0, 0, 15), N, U, E));
                    out.add(p(t, null, o(offset + 4, 0, 2), s(4, 12, 1), m(12, 0, 15), N, U, W));
                    out.add(p(t, null, o(offset, 12, 2), s(4, 4, 1), m(0, 4, 15), N, D, E));
                    out.add(p(t, null, o(offset + 4, 12, 2), s(4, 4, 1), m(12, 4, 15), N, D, W));
                } else {
                    out.add(p(t, null, o(offset, 4, 0), s(4, 12, 2), m(0, 4, 0), S, D, E));
                    out.add(p(t, null, o(offset + 4, 4, 0), s(4, 12, 2), m(12, 4, 0), S, D, W));
                    out.add(p(t, null, o(offset, 0, 0), s(4, 4, 2), m(0, 8, 0), S, U, E));
                    out.add(p(t, null, o(offset + 4, 0, 0), s(4, 4, 2), m(12, 8, 0), S, U, W));
                    out.add(p(t, null, o(offset, 4, 2), s(4, 12, 1), m(0, 4, 15), N, D, E));
                    out.add(p(t, null, o(offset + 4, 4, 2), s(4, 12, 1), m(12, 4, 15), N, D, W));
                    out.add(p(t, null, o(offset, 0, 2), s(4, 4, 1), m(0, 8, 15), N, U, E));
                    out.add(p(t, null, o(offset + 4, 0, 2), s(4, 4, 1), m(12, 8, 15), N, U, W));
                }
            } else {
                out.add(p(t, null, o(offset, 0, 0), s(4, 16, 2), m(0, 0, 0), S, E));
                out.add(p(t, null, o(offset + 4, 0, 0), s(4, 16, 2), m(12, 0, 0), S, W));
                out.add(p(t, null, o(offset, 0, 2), s(4, 16, 1), m(0, 0, 15), N, E));
                out.add(p(t, null, o(offset + 4, 0, 2), s(4, 16, 1), m(12, 0, 15), N, W));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Fluid pipes (ports of CopycatFluidPipeModelCore and CopycatStraightPipeModelCore,
    // enhanced models; the bracket is not drawn)
    // ------------------------------------------------------------------

    private static final List<String> ALL_DIRECTIONS = List.of("down", "up", "north", "south", "west", "east");

    private static String axisOfDir(String dir) {
        return switch (dir) {
            case "east", "west" -> "x";
            case "up", "down" -> "y";
            default -> "z";
        };
    }

    private static boolean positiveDir(String dir) {
        return dir.equals("east") || dir.equals("up") || dir.equals("south");
    }

    private static int pipeXRot(String dir) {
        return switch (dir) {
            case "down" -> 90;
            case "south" -> 180;
            case "up" -> 270;
            default -> 0;
        };
    }

    private static int pipeZRot(String dir) {
        return switch (dir) {
            case "up" -> 90;
            case "east" -> 180;
            case "down" -> 270;
            default -> 0;
        };
    }

    private static List<Piece> fluidPipe(Map<String, String> props) {
        List<Piece> out = new ArrayList<>();
        List<String> dirs = new ArrayList<>();
        for (String dir : ALL_DIRECTIONS) if (bool(props, dir)) dirs.add(dir);

        if (dirs.size() == 2) {
            if (axisOfDir(dirs.get(0)).equals(axisOfDir(dirs.get(1)))) {
                String axis = axisOfDir(dirs.get(0));
                pipeStraightCore(out, axisTransform(axis));
            } else {
                String base = null;
                if (axisOfDir(dirs.get(0)).equals("x")) base = dirs.remove(0);
                else if (axisOfDir(dirs.get(1)).equals("x")) base = dirs.remove(1);
                if (base != null) {
                    pipeBend(out, new PieceTransform().flipX(positiveDir(base)).rotateX(pipeXRot(dirs.get(0))));
                } else {
                    if (axisOfDir(dirs.get(0)).equals("z")) base = dirs.remove(0);
                    else if (axisOfDir(dirs.get(1)).equals("z")) base = dirs.remove(1);
                    if (base != null) {
                        pipeBend(out, new PieceTransform().flipZ(positiveDir(base)).rotateZ(pipeZRot(dirs.get(0))));
                    }
                }
            }
        } else if (dirs.size() == 3) {
            boolean flipX = false, flipY = false, flipZ = false;
            for (String dir : dirs) {
                switch (axisOfDir(dir)) {
                    case "x" -> flipX = !positiveDir(dir);
                    case "y" -> flipY = !positiveDir(dir);
                    default -> flipZ = !positiveDir(dir);
                }
            }
            pipeCorner(out, flipX, flipY, flipZ);
        }
        return out;
    }

    private static void pipeStraightCore(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(4, 4, 4), s(4, 4, 8), m(0, 0, 4), E, U, N, S));
        out.add(p(t, null, o(8, 4, 4), s(4, 4, 8), m(12, 0, 4), W, U, N, S));
        out.add(p(t, null, o(4, 8, 4), s(4, 4, 8), m(0, 12, 4), E, D, N, S));
        out.add(p(t, null, o(8, 8, 4), s(4, 4, 8), m(12, 12, 4), W, D, N, S));
    }

    private static void pipeBend(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(8, 4, 4), s(4, 4, 8), m(12, 0, 8), W, U, N));
        out.add(p(t, null, o(8, 8, 4), s(4, 4, 8), m(12, 12, 8), W, D, N));
        out.add(p(t, null, o(4, 4, 8), s(4, 4, 4), m(8, 0, 12), E, W, U, N));
        out.add(p(t, null, o(4, 8, 8), s(4, 4, 4), m(8, 12, 12), E, W, D, N));
        out.add(p(t, null, o(7, 4, 4), s(1, 8, 4), m(3, 0, 8), E, W, N, S));
        out.add(p(t, null, o(5, 4, 4), s(2, 8, 2), m(1, 0, 8), E, W, N, S));
        out.add(p(t, null, o(4, 4, 6), s(3, 8, 2), m(8, 0, 2), E, W, N, S));
        out.add(p(t, null, o(4, 4, 4), s(1, 8, 2), m(8, 0, 0), E, W, N, S));
    }

    private static void pipeCorner(List<Piece> out, boolean flipX, boolean flipY, boolean flipZ) {
        PieceTransform t = new PieceTransform().flipX(flipX).flipY(flipY).flipZ(flipZ);
        out.add(p(t, null, o(4, 4, 4), s(4, 8, 4), m(0, 0, 0), E, U, S));
        out.add(p(t, null, o(4, 4, 8), s(4, 4, 4), m(0, 0, 4), E, U, N, S));
        out.add(p(t, null, o(8, 4, 4), s(4, 4, 4), m(4, 0, 0), E, W, U, S));
        pipeCornerPart(out, new PieceTransform().flipX(flipX).flipY(flipY).flipZ(flipZ));
        pipeCornerPart(out, new PieceTransform().rotateY(-90).flipZ(true).flipX(flipX).flipY(flipY).flipZ(flipZ));
        pipeCornerPart(out, new PieceTransform().rotateX(90).flipZ(true).flipX(flipX).flipY(flipY).flipZ(flipZ));
    }

    private static void pipeCornerPart(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(8, 8, 4), s(4, 1, 4), m(4, 12, 0), E, W, U, D, S));
        out.add(p(t, null, o(10, 9, 4), s(2, 2, 4), m(6, 13, 0), E, W, U, D, S));
        out.add(p(t, null, o(8, 9, 4), s(2, 3, 4), m(12, 5, 0), E, W, U, D, S));
        out.add(p(t, null, o(10, 11, 4), s(2, 1, 4), m(14, 7, 0), E, W, U, D, S));
    }

    private static List<Piece> glassFluidPipe(Map<String, String> props) {
        String axis = props.getOrDefault("axis", "y");
        int yRot = "x".equals(axis) ? 90 : 0;
        int xRot = "y".equals(axis) ? 90 : 0;
        List<Piece> out = new ArrayList<>(20);
        for (int zRot : new int[]{0, 90, 180, 270}) {
            pipeWindowCore(out, new PieceTransform().rotateZ(zRot).rotateY(yRot).rotateX(xRot));
        }
        return out;
    }

    private static void pipeWindowCore(List<Piece> out, PieceTransform t) {
        final double eps = 0.02;
        out.add(p(t, null, o(4 + eps, 4 + eps, 0), s(2, 2, 16), m(0, 0, 0), E, U, N, S));
        out.add(p(t, null, o(5, 4, 0), s(1, 1, 16), m(0, 0, 0), E, W, D, N, S));
        out.add(p(t, null, o(4, 5, 0), s(1, 1, 16), m(0, 0, 0), W, U, D, N, S));
        out.add(p(t, null, o(4 + eps, 6 + eps, 0), s(1, 4 - 2 * eps, 3), m(0, 6, 0), U, D, N));
        out.add(p(t, null, o(4 + eps, 6 + eps, 13), s(1, 4 - 2 * eps, 3), m(0, 6, 13), U, D, S));
    }

    // ------------------------------------------------------------------
    // Pipe accessories: connections, rims, drains and the casing. In game these come from
    // FluidTransportBehaviour#getRenderedRimAttachment, which looks at the neighbours. Here the
    // neighbours are only known by block state, so block entities (brackets, fluid capabilities)
    // are guessed from the block id.
    // ------------------------------------------------------------------

    private enum Attachment {
        NONE, CONNECTION, DETAILED_CONNECTION, RIM, PARTIAL_RIM, DRAIN, PARTIAL_DRAIN;

        Attachment withoutConnector() {
            return switch (this) {
                case RIM -> PARTIAL_RIM;
                case DRAIN -> PARTIAL_DRAIN;
                default -> this;
            };
        }
    }

    private static final Set<String> FLUID_HANDLERS = Set.of(
            "create:fluid_tank", "create:creative_fluid_tank", "create:basin", "create:spout",
            "create:item_drain", "create:portable_fluid_interface", "create:hose_pulley");

    private static boolean isPipe(BlockState s) {
        String id = s.getFormatted();
        return id.equals("create:fluid_pipe") || id.equals("copycats:copycat_fluid_pipe");
    }

    private static boolean isEncasedPipe(BlockState s) {
        return s.getFormatted().equals("create:encased_fluid_pipe");
    }

    private static boolean isGlassPipe(BlockState s) {
        String id = s.getFormatted();
        return id.equals("create:glass_fluid_pipe") || id.equals("copycats:copycat_glass_fluid_pipe");
    }

    private static boolean isPump(BlockState s) {
        return s.getFormatted().equals("create:mechanical_pump");
    }

    private static boolean isValve(BlockState s) {
        return s.getFormatted().equals("create:fluid_valve");
    }

    private static boolean hasFluidHandler(BlockState s) {
        String id = s.getFormatted();
        return FLUID_HANDLERS.contains(id) || id.endsWith("_tank");
    }

    private static String valveAxis(Map<String, String> props) {
        String facingAxis = axisOfDir(props.getOrDefault("facing", "north"));
        boolean alongFirst = !bool(props, "axis_along_first_coordinate");
        for (String axis : List.of("x", "y", "z")) {
            if (axis.equals(facingAxis)) continue;
            if (!alongFirst) {
                alongFirst = true;
                continue;
            }
            return axis;
        }
        return null;
    }

    /** IAxisPipe#getAxisOf */
    private static String axisPipeAxis(BlockState s) {
        Map<String, String> props = s.getProperties();
        if (isGlassPipe(s)) return props.get("axis");
        if (isValve(s)) return valveAxis(props);
        if (s.getFormatted().equals("create:smart_fluid_pipe")) {
            return "wall".equals(props.get("face")) ? "y" : axisOfDir(props.getOrDefault("facing", "north"));
        }
        return null;
    }

    /** FluidPropagator#getStraightPipeAxis */
    private static String straightPipeAxis(BlockState s) {
        Map<String, String> props = s.getProperties();
        if (isPump(s)) return axisOfDir(props.getOrDefault("facing", "north"));
        if (isGlassPipe(s)) return props.get("axis");
        if (!isPipe(s)) return null;
        String found = null;
        int connections = 0;
        for (String axis : List.of("x", "y", "z")) {
            String[] ends = switch (axis) {
                case "x" -> new String[]{"west", "east"};
                case "y" -> new String[]{"down", "up"};
                default -> new String[]{"north", "south"};
            };
            boolean a = bool(props, ends[0]), b = bool(props, ends[1]);
            if (a) connections++;
            if (b) connections++;
            if (a && b) {
                if (found != null) return null;
                found = axis;
            }
        }
        return connections == 2 ? found : null;
    }

    /** Whether the neighbour's own FluidTransportBehaviour lets fluid flow towards {@code dir}. */
    private static boolean neighbourFlowsToward(BlockState s, String dir) {
        Map<String, String> props = s.getProperties();
        if (isPipe(s) || isEncasedPipe(s)) return bool(props, dir);
        if (isPump(s)) return axisOfDir(props.getOrDefault("facing", "north")).equals(axisOfDir(dir));
        String axis = axisPipeAxis(s);
        return axis != null && axis.equals(axisOfDir(dir));
    }

    /** FluidTransportBehaviour#getRenderedRimAttachment, for a side the pipe can flow towards. */
    private static Attachment baseAttachment(BlockState other, String dir) {
        Map<String, String> props = other.getProperties();
        if (isPump(other) && opposite(dir).equals(props.get("facing"))) return Attachment.NONE;
        if (isEncasedPipe(other) && bool(props, opposite(dir))) return Attachment.RIM;
        if (hasFluidHandler(other) && !other.getFormatted().equals("create:hose_pulley")) return Attachment.DRAIN;
        return Attachment.RIM;
    }

    /** FluidPipeBlockEntity.StandardPipeFluidTransportBehaviour#getRenderedRimAttachment */
    private static Attachment pipeAttachment(BlockState state, String dir, BlockState other) {
        Map<String, String> props = state.getProperties();
        boolean open = bool(props, dir);
        Attachment attachment = open ? baseAttachment(other, dir) : Attachment.NONE;
        if (attachment == Attachment.RIM) {
            if (!isPipe(other) && !isEncasedPipe(other) && !isGlassPipe(other)
                    && neighbourFlowsToward(other, opposite(dir)))
                return Attachment.DETAILED_CONNECTION;
            // FluidPipeBlock#shouldDrawRim; a neighbouring pipe is assumed to have no bracket
            boolean drawRim = isEncasedPipe(other) || !isPipe(other);
            if (!drawRim)
                return axisOfDir(dir).equals(straightPipeAxis(state))
                        ? Attachment.CONNECTION : Attachment.DETAILED_CONNECTION;
        }
        if (attachment == Attachment.NONE && open) return Attachment.DETAILED_CONNECTION;
        return attachment;
    }

    /** StraightPipeBlockEntity.StraightPipeFluidTransportBehaviour#getRenderedRimAttachment (glass pipe) */
    private static Attachment glassPipeAttachment(BlockState state, String dir, BlockState other) {
        String axis = state.getProperties().getOrDefault("axis", "y");
        Attachment attachment = axis.equals(axisOfDir(dir)) ? baseAttachment(other, dir) : Attachment.NONE;
        if (attachment == Attachment.RIM && isPipe(other)) return Attachment.NONE;
        if (axis.equals(axisPipeAxis(other))) return Attachment.NONE;
        if (isValve(other) && axisOfDir(dir).equals(valveAxis(other.getProperties()))) return Attachment.NONE;
        return attachment.withoutConnector();
    }

    /** FluidPipeBlock#shouldDrawCasing */
    private static boolean pipeEncased(Map<String, String> props) {
        for (String axis : List.of("x", "y", "z")) {
            int connections = 0;
            for (String dir : ALL_DIRECTIONS) {
                if (!axisOfDir(dir).equals(axis) && bool(props, dir)) connections++;
            }
            if (connections > 2) return true;
        }
        return false;
    }

    /**
     * Accessory pieces of a copycat fluid pipe or glass fluid pipe.
     *
     * @param neighbour the block state next to the pipe, by direction name
     */
    public static List<Piece> pipeAccessories(BlockState state, Function<String, BlockState> neighbour) {
        String id = state.getFormatted();
        boolean glass = id.equals("copycats:copycat_glass_fluid_pipe");
        if (!glass && !id.equals("copycats:copycat_fluid_pipe")) return List.of();

        List<Piece> out = new ArrayList<>();
        for (String dir : ALL_DIRECTIONS) {
            BlockState other = neighbour.apply(dir);
            Attachment attachment = glass ? glassPipeAttachment(state, dir, other) : pipeAttachment(state, dir, other);
            PieceTransform t = "up".equals(dir) || "down".equals(dir)
                    ? new PieceTransform().rotateX("down".equals(dir) ? 90 : -90)
                    : new PieceTransform().rotateY(yRot(dir) + 180);
            switch (attachment) {
                case CONNECTION -> pipeConnection(out, t);
                case DETAILED_CONNECTION -> pipeRimConnector(out, t);
                case RIM -> { pipeRimConnector(out, t); pipeRim(out, t); }
                case PARTIAL_RIM -> pipeRim(out, t);
                case DRAIN -> { pipeRimConnector(out, t); pipeDrain(out, t); }
                case PARTIAL_DRAIN -> pipeDrain(out, t);
                default -> { }
            }
        }
        if (!glass && pipeEncased(state.getProperties())) pipeEncasing(out);
        return out;
    }

    private static void pipeRim(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(3, 3, 0), s(5, 5, 2), m(0, 0, 14), E, U));
        out.add(p(t, null, o(8, 3, 0), s(5, 5, 2), m(11, 0, 14), W, U));
        out.add(p(t, null, o(3, 8, 0), s(5, 5, 2), m(0, 11, 14), E, D));
        out.add(p(t, null, o(8, 8, 0), s(5, 5, 2), m(11, 11, 14), W, D));
    }

    private static void pipeConnection(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(4, 4, 0), s(4, 4, 4), m(0, 0, 4), E, U, S, N));
        out.add(p(t, null, o(8, 4, 0), s(4, 4, 4), m(12, 0, 4), W, U, S, N));
        out.add(p(t, null, o(4, 8, 0), s(4, 4, 4), m(0, 12, 4), E, D, S, N));
        out.add(p(t, null, o(8, 8, 0), s(4, 4, 4), m(12, 12, 4), W, D, S, N));
    }

    private static void pipeRimConnector(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(4, 4, 2), s(4, 4, 2), m(0, 0, 0), E, U, S, N));
        out.add(p(t, null, o(8, 4, 2), s(4, 4, 2), m(12, 0, 0), W, U, S, N));
        out.add(p(t, null, o(4, 8, 2), s(4, 4, 2), m(0, 12, 0), E, D, S, N));
        out.add(p(t, null, o(8, 8, 2), s(4, 4, 2), m(12, 12, 0), W, D, S, N));
        out.add(p(t, null, o(4, 4, 0), s(4, 4, 2), m(0, 0, 4), E, U, S, N));
        out.add(p(t, null, o(8, 4, 0), s(4, 4, 2), m(12, 0, 4), W, U, S, N));
        out.add(p(t, null, o(4, 8, 0), s(4, 4, 2), m(0, 12, 4), E, D, S, N));
        out.add(p(t, null, o(8, 8, 0), s(4, 4, 2), m(12, 12, 4), W, D, S, N));
    }

    private static void pipeDrain(List<Piece> out, PieceTransform t) {
        out.add(p(t, null, o(3, 3, -1), s(5, 5, 3), m(0, 0, 13), E, U));
        out.add(p(t, null, o(8, 3, -1), s(5, 5, 3), m(11, 0, 13), W, U));
        out.add(p(t, null, o(3, 8, -1), s(5, 5, 3), m(0, 11, 13), E, D));
        out.add(p(t, null, o(8, 8, -1), s(5, 5, 3), m(11, 11, 13), W, D));
        out.add(p(t, null, o(5, 5, -4), s(3, 3, 3), m(0, 0, 0), E, U));
        out.add(p(t, null, o(8, 5, -4), s(3, 3, 3), m(13, 0, 0), W, U));
        out.add(p(t, null, o(5, 8, -4), s(3, 3, 3), m(0, 13, 0), E, D));
        out.add(p(t, null, o(8, 8, -4), s(3, 3, 3), m(13, 13, 0), W, D));
    }

    private static void pipeEncasing(List<Piece> out) {
        PieceTransform t = new PieceTransform();
        out.add(p(t, null, o(3, 3, 3), s(5, 5, 5), m(0, 0, 0), E, U, S));
        out.add(p(t, null, o(8, 3, 3), s(5, 5, 5), m(11, 0, 0), W, U, S));
        out.add(p(t, null, o(3, 8, 3), s(5, 5, 5), m(0, 11, 0), E, D, S));
        out.add(p(t, null, o(8, 8, 3), s(5, 5, 5), m(11, 11, 0), W, D, S));
        out.add(p(t, null, o(3, 3, 8), s(5, 5, 5), m(0, 0, 11), E, U, N));
        out.add(p(t, null, o(8, 3, 8), s(5, 5, 5), m(11, 0, 11), W, U, N));
        out.add(p(t, null, o(3, 8, 8), s(5, 5, 5), m(0, 11, 11), E, D, N));
        out.add(p(t, null, o(8, 8, 8), s(5, 5, 5), m(11, 11, 11), W, D, N));
    }

    // ------------------------------------------------------------------
    // Cogwheels (ports of CopycatCogWheelModelCore and CopycatLargeCogWheelModelCore;
    // the special case of a cogwheel used as its own material is not drawn)
    // ------------------------------------------------------------------

    private static PieceTransform cogTransform(int rotation, String axis) {
        return new PieceTransform().rotateZ(rotation)
                .rotateY("x".equals(axis) ? 90 : 0)
                .rotateX("y".equals(axis) ? 90 : 0);
    }

    private static List<Piece> cogwheel(Map<String, String> props) {
        String axis = props.getOrDefault("axis", "y");
        List<Piece> out = new ArrayList<>(32);
        for (int i = 0; i < 4; i++) {
            PieceTransform t = cogTransform(i * 90, axis);
            out.add(p(t, null, o(4, 4, 6), s(4, 4, 2), m(0, 0, 0), E, S, U).withNoNeighborCull());
            out.add(p(t, null, o(4, 4, 8), s(4, 4, 2), m(0, 0, 14), E, N, U).withNoNeighborCull());
            out.add(p(t, null, o(2, 2, 6.55), s(6, 6, 1.45), m(0, 0, 0), E, S, U).withNoNeighborCull());
            out.add(p(t, null, o(2, 2, 8), s(6, 6, 1.45), m(0, 0, 14.55), E, N, U).withNoNeighborCull());
            for (int j = 0; j < 2; j++) {
                int gearRotation = j * 45;
                double stretch = 1 + j * 0.02;
                out.add(p(t, null, o(6.5, 0, 6.5), s(1.5, 16, 1.5), m(0, 0, 0), E, S)
                        .withScale(8, 8, 8, 1, 18 / 16.0, stretch)
                        .withRotate(8, 8, 8, 0, 0, gearRotation)
                        .withNoNeighborCull());
                out.add(p(t, null, o(6.5, 0, 8), s(1.5, 16, 1.5), m(0, 0, 14.5), E, N)
                        .withScale(8, 8, 8, 1, 18 / 16.0, stretch)
                        .withRotate(8, 8, 8, 0, 0, gearRotation)
                        .withNoNeighborCull());
            }
        }
        return out;
    }

    private static List<Piece> largeCogwheel(Map<String, String> props) {
        String axis = props.getOrDefault("axis", "y");
        List<Piece> out = new ArrayList<>(100);
        for (int i = 0; i < 4; i++) {
            PieceTransform t = cogTransform(i * 90, axis);
            out.add(p(t, null, o(1, -1, 5.975), s(7, 2, 2.025), m(0, 0, 0), E, S, U).withNoNeighborCull());
            out.add(p(t, null, o(8, -1, 5.975), s(7, 2, 2.025), m(9, 0, 0), W, S, U).withNoNeighborCull());
            out.add(p(t, null, o(1, -1, 8), s(7, 2, 2.025), m(0, 0, 13.975), E, N, U).withNoNeighborCull());
            out.add(p(t, null, o(8, -1, 8), s(7, 2, 2.025), m(9, 0, 13.975), W, N, U).withNoNeighborCull());
            out.add(p(t, null, o(1, 1, 5.975), s(7, 7, 4.05), m(3, 3, 0), E, W, U, D).withNoNeighborCull());
            out.add(p(t, null, o(-2, -2, 6.4), s(10, 10, 1.6), m(0, 0, 0), E, S, U).withNoNeighborCull());
            out.add(p(t, null, o(-2, -2, 8), s(10, 10, 1.6), m(0, 0, 14.4), E, N, U).withNoNeighborCull());
            out.add(p(t, null, o(-2, -2, 6.625), s(10, 10, 1.375), m(0, 0, 0), E, S, U)
                    .withRotate(8, 8, 8, 0, 0, 45).withNoNeighborCull());
            out.add(p(t, null, o(-2, -2, 8), s(10, 10, 1.375), m(0, 0, 14.625), E, N, U)
                    .withRotate(8, 8, 8, 0, 0, 45).withNoNeighborCull());
        }
        for (int i = 0; i < 4; i++) {
            PieceTransform t = cogTransform(i * 90, axis);
            for (int j = 0; j < 4; j++) {
                double gearRotation = j * 22.5;
                double delta = -0.025 + j * 0.025;
                out.add(p(t, null, o(6.5, -7, 6.6 + delta), s(1.5, 6, 1.5), m(0, 0, 0), E, S, U)
                        .withRotate(8, 8, 8, 0, 0, gearRotation).withNoNeighborCull());
                out.add(p(t, null, o(6.5, -7, 8 + delta), s(1.5, 6, 1.5), m(0, 0, 14.5), E, N, U)
                        .withRotate(8, 8, 8, 0, 0, gearRotation).withNoNeighborCull());
                out.add(p(t, null, o(8, -7, 6.6 + delta), s(1.5, 6, 1.5), m(14.5, 0, 0), W, S, U)
                        .withRotate(8, 8, 8, 0, 0, gearRotation).withNoNeighborCull());
                out.add(p(t, null, o(8, -7, 8 + delta), s(1.5, 6, 1.5), m(14.5, 0, 14.5), W, N, U)
                        .withRotate(8, 8, 8, 0, 0, gearRotation).withNoNeighborCull());
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Slopes (ports of CopycatSlopeModelCore, CopycatSlopeLayerModelCore and
    // CopycatVerticalSlopeModelCore, enhanced models)
    // ------------------------------------------------------------------

    private static double map(double fromStart, double fromEnd, double toStart, double toEnd, double value) {
        return toStart + (value - fromStart) / (fromEnd - fromStart) * (toEnd - toStart);
    }

    // Copycats+ draws the "enhanced" slopes by default (client config useEnhancedModels): the edges
    // get a margin of unsloped texture, and the underside is drawn as tilted strips.
    private static void assembleSlope(List<Piece> out, PieceTransform t, double minHeight, double maxHeight) {
        if (minHeight == 0) {
            triangularSlope(out, t, maxHeight, marginForHeight(maxHeight));
        } else {
            trapezoidSlope(out, t, minHeight, maxHeight, Math.min(2, marginForHeight(maxHeight)));
        }
    }

    private static double marginForHeight(double maxHeight) {
        if (maxHeight <= 2.5) return 0.5;
        if (maxHeight <= 4.5) return 1;
        if (maxHeight <= 8.5) return 2;
        return 3;
    }

    private static void triangularSlope(List<Piece> out, PieceTransform t, double maxHeight, double margin) {
        final double angleBottom = Math.toDegrees(Math.atan2(maxHeight, 16));
        final double marginAdjBottom = margin / Math.tan(Math.toRadians(angleBottom) / 2);
        final double angleTop = Math.toDegrees(Math.atan2(16, maxHeight));
        final double marginAdjTop = margin / Math.tan(Math.toRadians(angleTop) / 2);

        final double halfLength = Math.sqrt(maxHeight * maxHeight + 16 * 16) / 2;

        final double midLengthBottom = halfLength - marginAdjBottom;
        final double marginAdjExcessBottom = marginAdjBottom - Math.floor(marginAdjBottom);
        final double midLengthTop = halfLength - marginAdjTop;
        final double marginAdjExcessTop = marginAdjTop - Math.floor(marginAdjTop);

        final double alignedLengthBottom = Math.abs(Math.floor(midLengthBottom + marginAdjExcessBottom) - marginAdjExcessBottom);
        final double alignedLengthTop = Math.floor(midLengthTop + marginAdjExcessTop) - marginAdjExcessTop;

        out.add(p(t, null, o(0, 0, 0), s(16, 16, marginAdjBottom), m(0, 0, 0), U, N, S)
                .withSlope(U, (a, b) -> map(0, marginAdjBottom, 0, margin, b)));
        out.add(p(t, null, o(0, 0, marginAdjBottom), s(16, 16, 16 - margin - marginAdjBottom), m(0, 0, marginAdjBottom), U, N, S)
                .withSlope(U, (a, b) -> map(marginAdjBottom, 16 - margin, margin, maxHeight - marginAdjTop, b)));
        if (maxHeight == 16) {
            out.add(p(t, null, o(0, 0, 16 - margin), s(16, 16, margin), m(0, 0, 16 - margin), U, N)
                    .withSlope(U, (a, b) -> map(16 - margin, 16, maxHeight - marginAdjTop, maxHeight, b)));
        } else {
            out.add(p(t, null, o(0, 0, 16 - margin), s(16, maxHeight / 2, margin), m(0, 0, 16 - margin), U, N));
            out.add(p(t, null, o(0, 16 - maxHeight / 2, 16 - margin), s(16, maxHeight / 2, margin),
                    m(0, 16 - maxHeight / 2, 16 - margin), U, D, N)
                    .withScale(16, 16, 16, 1, 32 / maxHeight, 1)
                    .withSlope(U, (a, b) -> map(16 - margin, 16, 16 - marginAdjTop / maxHeight * 32, 16, b))
                    .withScale(16, 16, 16, 1, maxHeight / 32, 1)
                    .withTranslate(0, -16 + maxHeight, 0));
        }
        out.add(p(t, null, o(0, 0, 0), s(16, 16, marginAdjBottom), m(0, 0, 0), D, N, S)
                .withSlope(D, (a, b) -> map(0, marginAdjBottom, 0, margin, b))
                .withTranslate(0, -16, 0)
                .withRotate(0, 0, 0, -angleBottom, 0, 0));
        out.add(p(t, null, o(0, maxHeight - margin, 16 - alignedLengthBottom), s(16, margin, alignedLengthBottom),
                m(0, 16 - margin, marginAdjBottom), D, N, S)
                .withScale(16, maxHeight, 16, 1, 1, midLengthBottom / alignedLengthBottom)
                .withTranslate(0, 0, -halfLength)
                .withRotate(16, maxHeight, 16, -angleBottom, 0, 0));
        out.add(p(t, null, o(0, maxHeight - margin, 16 - alignedLengthTop), s(16, margin, alignedLengthTop),
                m(0, 16 - margin, 16 - marginAdjTop - alignedLengthTop), D, N, S)
                .withScale(16, maxHeight, 16, 1, 1, midLengthTop / alignedLengthTop)
                .withTranslate(0, 0, -marginAdjTop)
                .withRotate(16, maxHeight, 16, -angleBottom, 0, 0));
        out.add(p(t, null, o(0, 0, 16 - marginAdjTop), s(16, 16, marginAdjTop), m(0, 0, 16 - marginAdjTop), D, N, S)
                .withSlope(D, (a, b) -> map(16 - marginAdjTop, 16, margin, 0, b))
                .withTranslate(0, -16 + maxHeight, 0)
                .withRotate(16, maxHeight, 16, -angleBottom, 0, 0));
    }

    private static void trapezoidSlope(List<Piece> out, PieceTransform t, double minHeight, double maxHeight, double margin) {
        final double angleBottom = Math.toDegrees(Math.atan2(maxHeight - minHeight, 16)) + 90;
        final double marginAdjBottom = margin / Math.tan(Math.toRadians(angleBottom) / 2);
        final double angleTop = Math.toDegrees(Math.atan2(16, maxHeight - minHeight));
        final double marginAdjTop = margin / Math.tan(Math.toRadians(angleTop) / 2);

        final double halfLength = Math.sqrt((maxHeight - minHeight) * (maxHeight - minHeight) + 16 * 16) / 2;

        final double midLengthBottom = halfLength - marginAdjBottom;
        final double marginAdjExcessBottom = marginAdjBottom - Math.floor(marginAdjBottom);
        final double midLengthTop = halfLength - marginAdjTop;
        final double marginAdjExcessTop = marginAdjTop - Math.floor(marginAdjTop);

        final double alignedLengthBottom = Math.abs(Math.floor(midLengthBottom + marginAdjExcessBottom) - marginAdjExcessBottom);
        final double alignedLengthTop = Math.floor(midLengthTop + marginAdjExcessTop) - marginAdjExcessTop;

        if (minHeight == 16 || minHeight == 0) {
            out.add(p(t, null, o(0, 0, 0), s(16, 16, margin), m(0, 0, 0), U, S)
                    .withSlope(U, (a, b) -> map(0, margin, minHeight, minHeight - marginAdjBottom, b)));
        } else {
            out.add(p(t, null, o(0, 0, 0), s(16, minHeight / 2, margin), m(0, 0, 0), U, S));
            out.add(p(t, null, o(0, 0, 0), s(16, minHeight / 2, margin), m(0, 16 - minHeight / 2, 0), U, D, S)
                    .withScale(0, 0, 0, 1, 32 / minHeight, 1)
                    .withSlope(U, (a, b) -> map(0, margin, 16, 16 - marginAdjBottom / minHeight * 32, b))
                    .withScale(0, 0, 0, 1, minHeight / 32, 1)
                    .withTranslate(0, minHeight / 2, 0));
        }
        out.add(p(t, null, o(0, 0, margin), s(16, 16, 16 - margin * 2), m(0, 0, margin), U, N, S)
                .withSlope(U, (a, b) -> map(margin, 16 - margin, minHeight - marginAdjBottom, maxHeight - marginAdjTop, b)));
        if (maxHeight == 16 || maxHeight == 0) {
            out.add(p(t, null, o(0, 0, 16 - margin), s(16, 16, margin), m(0, 0, 16 - margin), U, N)
                    .withSlope(U, (a, b) -> map(16 - margin, 16, maxHeight - marginAdjTop, maxHeight, b)));
        } else {
            out.add(p(t, null, o(0, 0, 16 - margin), s(16, maxHeight / 2, margin), m(0, 0, 16 - margin), U, N));
            out.add(p(t, null, o(0, 16 - maxHeight / 2, 16 - margin), s(16, maxHeight / 2, margin),
                    m(0, 16 - maxHeight / 2, 16 - margin), U, D, N)
                    .withScale(16, 16, 16, 1, 32 / maxHeight, 1)
                    .withSlope(U, (a, b) -> map(16 - margin, 16, 16 - marginAdjTop / maxHeight * 32, 16, b))
                    .withScale(16, 16, 16, 1, maxHeight / 32, 1)
                    .withTranslate(0, -16 + maxHeight, 0));
        }
        out.add(p(t, null, o(0, 0, 0), s(16, 16, marginAdjBottom), m(0, 0, 0), D, N, S)
                .withSlope(D, (a, b) -> map(0, marginAdjBottom, 0, margin, b))
                .withTranslate(0, -16 + minHeight, 0)
                .withRotate(0, minHeight, 0, 90 - angleBottom, 0, 0));
        out.add(p(t, null, o(0, maxHeight - margin, 16 - alignedLengthBottom), s(16, margin, alignedLengthBottom),
                m(0, 16 - margin, marginAdjBottom), D, N, S)
                .withScale(16, maxHeight, 16, 1, 1, midLengthBottom / alignedLengthBottom)
                .withTranslate(0, 0, -halfLength)
                .withRotate(16, maxHeight, 16, 90 - angleBottom, 0, 0));
        out.add(p(t, null, o(0, maxHeight - margin, 16 - alignedLengthTop), s(16, margin, alignedLengthTop),
                m(0, 16 - margin, 16 - marginAdjTop - alignedLengthTop), D, N, S)
                .withScale(16, maxHeight, 16, 1, 1, midLengthTop / alignedLengthTop)
                .withTranslate(0, 0, -marginAdjTop)
                .withRotate(16, maxHeight, 16, 90 - angleBottom, 0, 0));
        out.add(p(t, null, o(0, 0, 16 - marginAdjTop), s(16, 16, marginAdjTop), m(0, 0, 16 - marginAdjTop), D, N, S)
                .withSlope(D, (a, b) -> map(16 - marginAdjTop, 16, margin, 0, b))
                .withTranslate(0, -16 + maxHeight, 0)
                .withRotate(16, maxHeight, 16, 90 - angleBottom, 0, 0));
    }

    private static List<Piece> slope(Map<String, String> props) {
        boolean top = "top".equals(props.getOrDefault("half", "bottom"));
        PieceTransform t = new PieceTransform().flipY(top).rotateY(yRot(props.getOrDefault("facing", "north")));
        List<Piece> out = new ArrayList<>(1);
        assembleSlope(out, t, 0, 16);
        return out;
    }

    private static List<Piece> slopeLayer(Map<String, String> props) {
        int layers = int_(props, "layers", 1);
        boolean top = "top".equals(props.getOrDefault("half", "bottom"));
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north"))).flipY(top);
        List<Piece> out = new ArrayList<>(1);
        if (layers <= 4) assembleSlope(out, t, 0, layers * 4);
        else assembleSlope(out, t, (layers - 4) * 4, 16);
        return out;
    }

    private static List<Piece> verticalSlope(Map<String, String> props) {
        PieceTransform t = new PieceTransform().rotateZ(-90).rotateY(yRot(props.getOrDefault("facing", "north")));
        List<Piece> out = new ArrayList<>(1);
        assembleSlope(out, t, 0, 16);
        return out;
    }

    // ------------------------------------------------------------------
    // full block (assembleAll)
    // ------------------------------------------------------------------

    private static List<Piece> fullBlock() {
        List<Piece> out = new ArrayList<>(1);
        out.add(p(new PieceTransform(), null, o(0, 0, 0), s(16, 16, 16), m(0, 0, 0)));
        return out;
    }

    // ------------------------------------------------------------------
    // Slab (multi-state; port of CopycatMultiSlabModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> slab(Map<String, String> props) {
        String type = props.getOrDefault("type", "bottom");
        String axis = props.getOrDefault("axis", "y");
        List<Piece> out = new ArrayList<>(2);
        if (!"top".equals(type)) addSlabHalf(out, "bottom", axis);
        if (!"bottom".equals(type)) addSlabHalf(out, "top", axis);
        return out;
    }

    private static void addSlabHalf(List<Piece> out, String partKey, String axis) {
        boolean positive = "bottom".equals(partKey);
        if (axis.equals("y")) {
            PieceTransform t = new PieceTransform().flipY(!positive);
            out.add(p(t, partKey, o(0, 0, 0), s(16, 4, 16), m(0, 0, 0), Direction.UP));
            out.add(p(t, partKey, o(0, 4, 0), s(16, 4, 16), m(0, 12, 0), Direction.DOWN));
        } else {
            int rot = axis.equals("x") ? (positive ? 270 : 90) : (positive ? 0 : 180);
            PieceTransform t = new PieceTransform().rotateY(rot);
            out.add(p(t, partKey, o(0, 0, 0), s(16, 16, 4), m(0, 0, 0), Direction.SOUTH));
            out.add(p(t, partKey, o(0, 0, 4), s(16, 16, 4), m(0, 0, 12), Direction.NORTH));
        }
    }

    // ------------------------------------------------------------------
    // Slice (single-state; port of CopycatSliceModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> slice(Map<String, String> props) {
        double l = int_(props, "layers", 1);
        boolean flipY = "top".equals(props.get("half"));
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "south"))).flipY(flipY);
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(0, 0, 16 - l), s(16, l, l), m(0, 0, 16 - l), Direction.UP, Direction.NORTH));
        out.add(p(t, null, o(0, l, 16 - l), s(16, l, l), m(0, 16 - l, 16 - l), Direction.DOWN, Direction.NORTH));
        out.add(p(t, null, o(0, 0, 16 - 2 * l), s(16, l, l), m(0, 0, 0), Direction.UP, Direction.SOUTH));
        out.add(p(t, null, o(0, l, 16 - 2 * l), s(16, l, l), m(0, 16 - l, 0), Direction.DOWN, Direction.SOUTH));
        return out;
    }

    // ------------------------------------------------------------------
    // Layer (port of CopycatLayerModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> layer(Map<String, String> props) {
        double l = int_(props, "layers", 1);
        String facing = props.getOrDefault("facing", "up");
        List<Piece> out = new ArrayList<>(2);
        if (facing.equals("up") || facing.equals("down")) {
            PieceTransform t = new PieceTransform().flipY(facing.equals("up"));
            out.add(p(t, null, o(0, 0, 0), s(16, l, 16), m(0, 0, 0), Direction.UP));
            out.add(p(t, null, o(0, l, 0), s(16, l, 16), m(0, 16 - l, 0), Direction.DOWN));
        } else {
            PieceTransform t = new PieceTransform().rotateY(yRot(facing));
            out.add(p(t, null, o(0, 0, 0), s(16, 16, l), m(0, 0, 0), Direction.SOUTH));
            out.add(p(t, null, o(0, 0, l), s(16, 16, l), m(0, 0, 16 - l), Direction.NORTH));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Beam (port of CopycatBeamModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> beam(Map<String, String> props) {
        String axis = props.getOrDefault("axis", "y");
        PieceTransform t = new PieceTransform();
        if (axis.equals("y")) t.rotateX(90);
        else if (axis.equals("x")) t.rotateY(90);
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(4, 4, 0), s(4, 4, 16), m(0, 0, 0), Direction.UP, Direction.EAST));
        out.add(p(t, null, o(8, 4, 0), s(4, 4, 16), m(12, 0, 0), Direction.UP, Direction.WEST));
        out.add(p(t, null, o(4, 8, 0), s(4, 4, 16), m(0, 12, 0), Direction.DOWN, Direction.EAST));
        out.add(p(t, null, o(8, 8, 0), s(4, 4, 16), m(12, 12, 0), Direction.DOWN, Direction.WEST));
        return out;
    }

    // ------------------------------------------------------------------
    // Corner slice (port of CopycatCornerSliceModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> cornerSlice(Map<String, String> props) {
        double l = int_(props, "layers", 1);
        boolean flipY = "top".equals(props.get("half"));
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "south"))).flipY(flipY);
        List<Piece> out = new ArrayList<>(8);
        out.add(p(t, null, o(16 - l, 0, 16 - l), s(l, l, l), m(16 - l, 0, 16 - l), Direction.UP, Direction.NORTH, Direction.WEST));
        out.add(p(t, null, o(16 - 2 * l, 0, 16 - l), s(l, l, l), m(0, 0, 16 - l), Direction.UP, Direction.NORTH, Direction.EAST));
        out.add(p(t, null, o(16 - l, 0, 16 - 2 * l), s(l, l, l), m(16 - l, 0, 0), Direction.UP, Direction.SOUTH, Direction.WEST));
        out.add(p(t, null, o(16 - 2 * l, 0, 16 - 2 * l), s(l, l, l), m(0, 0, 0), Direction.UP, Direction.SOUTH, Direction.EAST));
        out.add(p(t, null, o(16 - l, l, 16 - l), s(l, l, l), m(16 - l, 16 - l, 16 - l), Direction.DOWN, Direction.NORTH, Direction.WEST));
        out.add(p(t, null, o(16 - 2 * l, l, 16 - l), s(l, l, l), m(0, 16 - l, 16 - l), Direction.DOWN, Direction.NORTH, Direction.EAST));
        out.add(p(t, null, o(16 - l, l, 16 - 2 * l), s(l, l, l), m(16 - l, 16 - l, 0), Direction.DOWN, Direction.SOUTH, Direction.WEST));
        out.add(p(t, null, o(16 - 2 * l, l, 16 - 2 * l), s(l, l, l), m(0, 16 - l, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
        return out;
    }

    // ------------------------------------------------------------------
    // Vertical slice (port of CopycatVerticalSliceModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> verticalSlice(Map<String, String> props) {
        double l = int_(props, "layers", 1);
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "south")));
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(16 - l, 0, 16 - l), s(l, 16, l), m(16 - l, 0, 16 - l), Direction.WEST, Direction.NORTH));
        out.add(p(t, null, o(16 - l, 0, 16 - 2 * l), s(l, 16, l), m(16 - l, 0, 0), Direction.WEST, Direction.SOUTH));
        out.add(p(t, null, o(16 - 2 * l, 0, 16 - l), s(l, 16, l), m(0, 0, 16 - l), Direction.EAST, Direction.NORTH));
        out.add(p(t, null, o(16 - 2 * l, 0, 16 - 2 * l), s(l, 16, l), m(0, 0, 0), Direction.EAST, Direction.SOUTH));
        return out;
    }

    // ------------------------------------------------------------------
    // Half panel (port of CopycatHalfPanelModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> halfPanel(Map<String, String> props) {
        String facing = props.getOrDefault("facing", "north");
        String offset = props.getOrDefault("offset", "north");
        List<Piece> out = new ArrayList<>(4);
        if (facing.equals("up") || facing.equals("down")) {
            PieceTransform t = new PieceTransform().rotateY(yRot(offset)).flipY(facing.equals("up"));
            out.add(p(t, null, o(0, 0, 12), s(16, 1, 4), m(0, 0, 12), Direction.UP, Direction.NORTH));
            out.add(p(t, null, o(0, 0, 8), s(16, 1, 4), m(0, 0, 0), Direction.UP, Direction.SOUTH));
            out.add(p(t, null, o(0, 1, 12), s(16, 2, 4), m(0, 14, 12), Direction.DOWN, Direction.NORTH));
            out.add(p(t, null, o(0, 1, 8), s(16, 2, 4), m(0, 14, 0), Direction.DOWN, Direction.SOUTH));
        } else if (axisOf(offset).equals(axisOf(facing))) {
            boolean flipY = positive(offset);
            PieceTransform t = new PieceTransform().rotateY(yRot(facing)).flipY(flipY);
            out.add(p(t, null, o(0, 0, 15), s(16, 4, 1), m(0, 0, 15), Direction.UP, Direction.NORTH));
            out.add(p(t, null, o(0, 4, 15), s(16, 4, 1), m(0, 12, 15), Direction.DOWN, Direction.NORTH));
            out.add(p(t, null, o(0, 0, 13), s(16, 4, 2), m(0, 0, 0), Direction.UP, Direction.SOUTH));
            out.add(p(t, null, o(0, 4, 13), s(16, 4, 2), m(0, 12, 0), Direction.DOWN, Direction.SOUTH));
        } else {
            boolean left = offset.equals(clockwiseCounterclockwise(facing, false));
            int leftOffset = left ? 8 : 0;
            PieceTransform t = new PieceTransform().rotateY(yRot(facing));
            out.add(p(t, null, o(leftOffset, 0, 15), s(4, 16, 1), m(0, 0, 15), Direction.EAST, Direction.NORTH));
            out.add(p(t, null, o(4 + leftOffset, 0, 15), s(4, 16, 1), m(12, 0, 15), Direction.WEST, Direction.NORTH));
            out.add(p(t, null, o(leftOffset, 0, 13), s(4, 16, 2), m(0, 0, 0), Direction.EAST, Direction.SOUTH));
            out.add(p(t, null, o(4 + leftOffset, 0, 13), s(4, 16, 2), m(12, 0, 0), Direction.WEST, Direction.SOUTH));
        }
        return out;
    }

    /** whether a direction string points to the positive axis side */
    private static boolean positive(String dir) {
        return dir.equals("up") || dir.equals("south") || dir.equals("east");
    }

    private static String axisOf(String dir) {
        return switch (dir) {
            case "up", "down" -> "y";
            case "north", "south" -> "z";
            default -> "x";
        };
    }

    /** the counter-clockwise (left) horizontal neighbor of a direction */
    private static String clockwiseCounterclockwise(String facing, boolean clockWise) {
        List<String> ring = List.of("north", "east", "south", "west");
        int idx = ring.indexOf(facing);
        if (idx < 0) return facing;
        return ring.get(Math.floorMod(idx + (clockWise ? 1 : 3), 4));
    }

    // ------------------------------------------------------------------
    // Vertical step (port of CopycatVerticalStepModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> verticalStep(Map<String, String> props) {
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north")));
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(8, 0, 8), s(4, 16, 4), m(0, 0, 0), Direction.EAST, Direction.SOUTH));
        out.add(p(t, null, o(12, 0, 8), s(4, 16, 4), m(12, 0, 0), Direction.WEST, Direction.SOUTH));
        out.add(p(t, null, o(8, 0, 12), s(4, 16, 4), m(0, 0, 12), Direction.EAST, Direction.NORTH));
        out.add(p(t, null, o(12, 0, 12), s(4, 16, 4), m(12, 0, 12), Direction.WEST, Direction.NORTH));
        return out;
    }

    // ------------------------------------------------------------------
    // Stairs (simple variants; port of CopycatStairsModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> stairs(Map<String, String> props) {
        int rot = yRot(props.getOrDefault("facing", "north"));
        boolean top = "top".equals(props.get("half"));
        String shape = props.getOrDefault("shape", "straight");
        boolean flipX = shape.equals("inner_right") || shape.equals("outer_right");
        List<Piece> out = new ArrayList<>(10);
        switch (shape) {
            case "straight" -> assembleStairsStraight(out, new PieceTransform().rotateY(rot).flipY(top), null);
            case "inner_left", "inner_right" -> assembleStairsInnerLeft(out,
                    new PieceTransform().flipX(flipX).rotateY(rot).flipY(top), null);
            default -> assembleStairsOuterLeft(out,
                    new PieceTransform().flipX(flipX).rotateY(rot).flipY(top), null);
        }
        return out;
    }

    private static void assembleStairsStraight(List<Piece> out, PieceTransform t, String partKey) {
        out.add(p(t, partKey, o(0, 0, 0), s(16, 4, 8), m(0, 0, 0), Direction.UP, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 4, 0), s(16, 4, 8), m(0, 12, 0), Direction.DOWN, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 0, 8), s(16, 8, 8), m(0, 0, 8), Direction.UP, Direction.NORTH));
        out.add(p(t, partKey, o(0, 8, 8), s(16, 8, 4), m(0, 8, 0), Direction.DOWN, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 8, 12), s(16, 8, 4), m(0, 8, 12), Direction.DOWN, Direction.NORTH));
    }

    private static void assembleStairsInnerLeft(List<Piece> out, PieceTransform t, String partKey) {
        out.add(p(t, partKey, o(0, 0, 0), s(8, 4, 8), m(0, 0, 0), Direction.UP, Direction.SOUTH, Direction.EAST));
        out.add(p(t, partKey, o(0, 4, 0), s(8, 4, 8), m(0, 12, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
        out.add(p(t, partKey, o(0, 0, 8), s(16, 8, 8), m(0, 0, 8), Direction.UP, Direction.NORTH));
        out.add(p(t, partKey, o(8, 8, 8), s(8, 8, 8), m(8, 8, 8), Direction.DOWN, Direction.NORTH, Direction.WEST));
        out.add(p(t, partKey, o(0, 8, 12), s(8, 8, 4), m(0, 8, 12), Direction.DOWN, Direction.NORTH, Direction.EAST));
        out.add(p(t, partKey, o(0, 8, 8), s(8, 8, 4), m(0, 8, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
        out.add(p(t, partKey, o(12, 8, 0), s(4, 8, 8), m(12, 8, 0), Direction.DOWN, Direction.SOUTH, Direction.WEST));
        out.add(p(t, partKey, o(8, 8, 0), s(4, 8, 8), m(0, 8, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
        out.add(p(t, partKey, o(8, 0, 0), s(8, 8, 8), m(8, 0, 0), Direction.UP, Direction.SOUTH, Direction.WEST));
    }

    private static void assembleStairsOuterLeft(List<Piece> out, PieceTransform t, String partKey) {
        out.add(p(t, partKey, o(0, 0, 0), s(8, 4, 16), m(0, 0, 0), Direction.UP, Direction.EAST));
        out.add(p(t, partKey, o(0, 4, 0), s(8, 4, 16), m(0, 12, 0), Direction.DOWN, Direction.EAST));
        out.add(p(t, partKey, o(8, 0, 0), s(8, 4, 8), m(8, 0, 0), Direction.UP, Direction.SOUTH, Direction.WEST));
        out.add(p(t, partKey, o(8, 4, 0), s(8, 4, 8), m(8, 12, 0), Direction.DOWN, Direction.SOUTH, Direction.WEST));
        out.add(p(t, partKey, o(8, 0, 8), s(8, 8, 8), m(8, 0, 8), Direction.UP, Direction.NORTH, Direction.WEST));
        out.add(p(t, partKey, o(12, 8, 12), s(4, 8, 4), m(12, 8, 12), Direction.DOWN, Direction.NORTH, Direction.WEST));
        out.add(p(t, partKey, o(8, 8, 12), s(4, 8, 4), m(0, 8, 12), Direction.DOWN, Direction.NORTH, Direction.EAST));
        out.add(p(t, partKey, o(12, 8, 8), s(4, 8, 4), m(12, 8, 0), Direction.DOWN, Direction.SOUTH, Direction.WEST));
        out.add(p(t, partKey, o(8, 8, 8), s(4, 8, 4), m(0, 8, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
    }

    // ------------------------------------------------------------------
    // Vertical stairs (port of CopycatVerticalStairsModelCore, simple variants)
    // ------------------------------------------------------------------

    private static List<Piece> verticalStairs(Map<String, String> props) {
        int rot = yRot(props.getOrDefault("facing", "north"));
        String shape = props.getOrDefault("shape", "straight");
        boolean right = "right".equals(props.getOrDefault("side", "left"));
        List<Piece> out = new ArrayList<>(10);
        switch (shape) {
            case "straight" -> assembleStairsStraight(out,
                    new PieceTransform().rotateX(90).rotateZ(90).flipX(right).rotateY(rot), null);
            case "inner_top", "inner_bottom" -> assembleStairsInnerLeft(out,
                    new PieceTransform().rotateX(90).rotateZ(90).flipX(right).flipY(shape.endsWith("top")).rotateY(rot), null);
            default -> assembleStairsOuterLeft(out,
                    new PieceTransform().rotateX(90).rotateZ(90).flipX(right).flipY(shape.endsWith("top")).rotateY(rot), null);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Trapdoor (port of CopycatTrapdoorModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> trapdoor(Map<String, String> props) {
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north")))
                .flipY("top".equals(props.get("half")));
        boolean open = bool(props, "open");
        List<Piece> out = new ArrayList<>(2);
        if (!open) {
            out.add(p(t, null, o(0, 0, 0), s(16, 1, 16), m(0, 0, 0), Direction.UP));
            out.add(p(t, null, o(0, 1, 0), s(16, 2, 16), m(0, 14, 0), Direction.DOWN));
        } else {
            out.add(p(t, null, o(0, 0, 0), s(16, 16, 1), m(0, 0, 0), Direction.SOUTH));
            out.add(p(t, null, o(0, 0, 1), s(16, 16, 2), m(0, 0, 14), Direction.NORTH));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Door (WithoutCT variant of CopycatDoorModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> door(Map<String, String> props) {
        int rot = yRot(props.getOrDefault("facing", "north"));
        boolean rightHinge = "right".equals(props.get("hinge"));
        boolean open = bool(props, "open");
        PieceTransform t = new PieceTransform();
        if (open && !rightHinge) t.flipX(true);
        t.rotateY(rot);
        List<Piece> out = new ArrayList<>(2);
        if (!open) {
            out.add(p(t, null, o(0, 0, 0), s(16, 16, 2), m(0, 0, 0), Direction.SOUTH));
            out.add(p(t, null, o(0, 0, 2), s(16, 16, 1), m(0, 0, 15), Direction.NORTH));
        } else {
            out.add(p(t, null, o(0, 0, 0), s(2, 16, 16), m(0, 0, 0), Direction.EAST));
            out.add(p(t, null, o(2, 0, 0), s(1, 16, 16), m(15, 0, 0), Direction.WEST));
        }
        // the door spans the full block; the upper half uses the same geometry
        return out;
    }

    // ------------------------------------------------------------------
    // Flat pane (port of CopycatFlatPaneModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> flatPane(Map<String, String> props) {
        String axis = props.getOrDefault("axis", "y");
        PieceTransform t = new PieceTransform()
                .rotateX(axis.equals("z") ? 90 : 0)
                .rotateZ(axis.equals("x") ? 90 : 0);
        List<Piece> out = new ArrayList<>(2);
        out.add(p(t, null, o(0, 7, 0), s(16, 1, 16), m(0, 0, 0), Direction.UP));
        out.add(p(t, null, o(0, 8, 0), s(16, 1, 16), m(0, 0, 0), Direction.DOWN));
        return out;
    }

    // ------------------------------------------------------------------
    // Fence (port of CopycatFenceModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> fence(Map<String, String> props) {
        List<Piece> out = new ArrayList<>();
        // post: four 2x2 pillars forming the 4x4 center post
        for (String dir : List.of("north", "east", "south", "west")) {
            PieceTransform t = new PieceTransform().rotateY(yRot(dir));
            out.add(p(t, null, o(6, 0, 6), s(2, 16, 2), m(0, 0, 0), Direction.SOUTH, Direction.EAST));
        }
        // arms toward connected sides
        for (String dir : List.of("north", "east", "south", "west")) {
            if (!bool(props, dir)) continue;
            PieceTransform t = new PieceTransform().rotateY(yRot(dir));
            out.add(p(t, null, o(7, 6, 10), s(1, 1, 6), m(0, 0, 0), Direction.UP, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(8, 6, 10), s(1, 1, 6), m(15, 0, 0), Direction.UP, Direction.NORTH, Direction.WEST));
            out.add(p(t, null, o(7, 7, 10), s(1, 2, 6), m(0, 14, 0), Direction.DOWN, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(8, 7, 10), s(1, 2, 6), m(15, 14, 0), Direction.DOWN, Direction.NORTH, Direction.WEST));
            out.add(p(t, null, o(7, 12, 10), s(1, 1, 6), m(0, 0, 0), Direction.UP, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(8, 12, 10), s(1, 1, 6), m(15, 0, 0), Direction.UP, Direction.NORTH, Direction.WEST));
            out.add(p(t, null, o(7, 13, 10), s(1, 2, 6), m(0, 14, 0), Direction.DOWN, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(8, 13, 10), s(1, 2, 6), m(15, 14, 0), Direction.DOWN, Direction.NORTH, Direction.WEST));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Fence gate (port of CopycatFenceGateModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> fenceGate(Map<String, String> props) {
        int wallOffset = bool(props, "in_wall") ? -3 : 0;
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north")));
        List<Piece> out = new ArrayList<>();
        for (boolean eastSide : List.of(false, true)) {
            int offsetX = eastSide ? 14 : 0;
            out.add(p(t, null, o(offsetX, 5 + wallOffset, 7), s(1, 6, 1), m(0, 0, 0), Direction.UP, Direction.SOUTH, Direction.EAST));
            out.add(p(t, null, o(offsetX + 1, 5 + wallOffset, 7), s(1, 6, 1), m(15, 0, 0), Direction.UP, Direction.SOUTH, Direction.WEST));
            out.add(p(t, null, o(offsetX, 5 + wallOffset, 8), s(1, 6, 1), m(0, 0, 15), Direction.UP, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(offsetX + 1, 5 + wallOffset, 8), s(1, 6, 1), m(15, 0, 15), Direction.UP, Direction.NORTH, Direction.WEST));
            out.add(p(t, null, o(offsetX, 11 + wallOffset, 7), s(1, 5, 1), m(0, 11, 0), Direction.DOWN, Direction.SOUTH, Direction.EAST));
            out.add(p(t, null, o(offsetX + 1, 11 + wallOffset, 7), s(1, 5, 1), m(15, 11, 0), Direction.DOWN, Direction.SOUTH, Direction.WEST));
            out.add(p(t, null, o(offsetX, 11 + wallOffset, 8), s(1, 5, 1), m(0, 11, 15), Direction.DOWN, Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(offsetX + 1, 11 + wallOffset, 8), s(1, 5, 1), m(15, 11, 15), Direction.DOWN, Direction.NORTH, Direction.WEST));
        }
        if (bool(props, "open")) {
            for (boolean eastDoor : List.of(false, true)) {
                for (boolean eastSide : List.of(false, true)) {
                    int offsetX = (eastDoor ? 14 : 0) + (eastSide ? 1 : 0);
                    Direction sideCull = eastSide ? Direction.WEST : Direction.EAST;
                    out.add(p(t, null, o(offsetX, 12 + wallOffset, 9), s(1, 3, 6), m(eastSide ? 15 : 0, 13, 10), Direction.NORTH, sideCull));
                    out.add(p(t, null, o(offsetX, 9 + wallOffset, 13), s(1, 3, 2), m(eastSide ? 15 : 0, 7, 14), Direction.UP, Direction.DOWN, sideCull));
                    out.add(p(t, null, o(offsetX, 6 + wallOffset, 9), s(1, 3, 6), m(eastSide ? 15 : 0, 0, 10), Direction.NORTH, sideCull));
                }
            }
        } else {
            for (boolean southSide : List.of(false, true)) {
                PieceTransform t2 = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north")) + (southSide ? 180 : 0));
                // right half of the closed door (material strips x[0,6] / x[0,2])
                out.add(p(t2, null, o(8, 12 + wallOffset, 7), s(6, 3, 1), m(0, 13, 0), Direction.SOUTH, Direction.EAST, Direction.WEST));
                out.add(p(t2, null, o(8, 9 + wallOffset, 7), s(2, 3, 1), m(0, 7, 0), Direction.UP, Direction.DOWN, Direction.SOUTH, Direction.WEST));
                out.add(p(t2, null, o(8, 6 + wallOffset, 7), s(6, 3, 1), m(0, 0, 0), Direction.SOUTH, Direction.EAST, Direction.WEST));
                // left half of the closed door (material strips x[10,16] / x[14,16])
                out.add(p(t2, null, o(2, 12 + wallOffset, 7), s(6, 3, 1), m(10, 13, 0), Direction.SOUTH, Direction.EAST, Direction.WEST));
                out.add(p(t2, null, o(6, 9 + wallOffset, 7), s(2, 3, 1), m(14, 7, 0), Direction.UP, Direction.DOWN, Direction.SOUTH, Direction.EAST));
                out.add(p(t2, null, o(2, 6 + wallOffset, 7), s(6, 3, 1), m(10, 0, 0), Direction.SOUTH, Direction.EAST, Direction.WEST));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Ladder (multi-state; port of CopycatMultiLadderModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> ladder(Map<String, String> props) {
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "north")));
        List<Piece> out = new ArrayList<>(6);
        if (bool(props, "rails")) {
            out.add(p(t, "rails", o(2, 0, 0), s(2, 16, 1), m(0, 0, 0)));
            out.add(p(t, "rails", o(12, 0, 0), s(2, 16, 1), m(14, 0, 0)));
        }
        if (bool(props, "steps")) {
            out.add(p(t, "steps", o(1, 1, 0.1), s(14, 2, 0.8), m(0, 0, 0)));
            out.add(p(t, "steps", o(1, 5, 0.1), s(14, 2, 0.8), m(0, 0, 0)));
            out.add(p(t, "steps", o(1, 9, 0.1), s(14, 2, 0.8), m(0, 0, 0)));
            out.add(p(t, "steps", o(1, 13, 0.1), s(14, 2, 0.8), m(0, 0, 0)));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Pressure plates (port of CopycatPressurePlateModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> pressurePlate(Map<String, String> props) {
        boolean powered = bool(props, "powered") || int_(props, "power", 0) > 0;
        double h = powered ? 0.5 : 1.0;
        List<Piece> out = new ArrayList<>(4);
        PieceTransform t = new PieceTransform();
        out.add(p(t, null, o(1, 0, 1), s(7, h, 7), m(0, 0, 0), Direction.SOUTH, Direction.EAST));
        out.add(p(t, null, o(8, 0, 8), s(7, h, 7), m(9, 0, 9), Direction.NORTH, Direction.WEST));
        out.add(p(t, null, o(8, 0, 1), s(7, h, 7), m(9, 0, 0), Direction.WEST, Direction.SOUTH));
        out.add(p(t, null, o(1, 0, 8), s(7, h, 7), m(0, 0, 9), Direction.NORTH, Direction.EAST));
        return out;
    }

    // ------------------------------------------------------------------
    // Buttons (port of CopycatButtonModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> button(Map<String, String> props) {
        String face = props.getOrDefault("face", "wall");
        int rot = yRot(props.getOrDefault("facing", "north"));
        boolean pressed = bool(props, "powered");
        List<Piece> out = new ArrayList<>(8);
        if (face.equals("wall")) {
            PieceTransform t = new PieceTransform().rotateY(rot);
            out.add(p(t, null, o(5, 6, pressed ? 0 : 1), s(3, 2, 1), m(1, 1, 1), Direction.UP, Direction.EAST));
            out.add(p(t, null, o(5, 8, pressed ? 0 : 1), s(3, 2, 1), m(1, 13, 1), Direction.DOWN, Direction.EAST));
            out.add(p(t, null, o(8, 8, pressed ? 0 : 1), s(3, 2, 1), m(12, 13, 1), Direction.DOWN, Direction.WEST));
            out.add(p(t, null, o(8, 6, pressed ? 0 : 1), s(3, 2, 1), m(12, 1, 1), Direction.UP, Direction.WEST));
            if (!pressed) {
                out.add(p(t, null, o(5, 6, 0), s(3, 2, 1), m(0, 0, 0), Direction.SOUTH, Direction.UP, Direction.EAST));
                out.add(p(t, null, o(5, 8, 0), s(3, 2, 1), m(0, 14, 0), Direction.SOUTH, Direction.DOWN, Direction.EAST));
                out.add(p(t, null, o(8, 8, 0), s(3, 2, 1), m(13, 14, 0), Direction.SOUTH, Direction.DOWN, Direction.WEST));
                out.add(p(t, null, o(8, 6, 0), s(3, 2, 1), m(13, 0, 0), Direction.SOUTH, Direction.UP, Direction.WEST));
            }
        } else {
            PieceTransform t = new PieceTransform().rotateY(rot).flipY(!face.equals("floor"));
            double y = pressed ? 0 : 1;
            out.add(p(t, null, o(5, y, 6), s(3, 1, 2), m(1, 0, 1), Direction.SOUTH, Direction.EAST));
            out.add(p(t, null, o(5, y, 8), s(3, 1, 2), m(1, 0, 13), Direction.NORTH, Direction.EAST));
            out.add(p(t, null, o(8, y, 6), s(3, 1, 2), m(12, 0, 1), Direction.SOUTH, Direction.WEST));
            out.add(p(t, null, o(8, y, 8), s(3, 1, 2), m(12, 0, 13), Direction.NORTH, Direction.WEST));
            if (!pressed) {
                out.add(p(t, null, o(5, 0, 6), s(3, 1, 2), m(0, 0, 0), Direction.UP, Direction.SOUTH, Direction.EAST));
                out.add(p(t, null, o(5, 0, 8), s(3, 1, 2), m(0, 0, 14), Direction.UP, Direction.NORTH, Direction.EAST));
                out.add(p(t, null, o(8, 0, 6), s(3, 1, 2), m(13, 0, 0), Direction.UP, Direction.SOUTH, Direction.WEST));
                out.add(p(t, null, o(8, 0, 8), s(3, 1, 2), m(13, 0, 14), Direction.UP, Direction.NORTH, Direction.WEST));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Half layer (multi-state; port of CopycatMultiHalfLayerModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> halfLayer(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(8);
        boolean flipY = "top".equals(props.get("half"));
        int rot = props.getOrDefault("axis", "x").equals("x") ? 0 : 90;
        addHalfLayerPart(out, props, "negative_layers", rot, flipY);
        addHalfLayerPart(out, props, "positive_layers", rot, flipY);
        return out;
    }

    private static void addHalfLayerPart(List<Piece> out, Map<String, String> props,
                                         String partKey, int rot, boolean flipY) {
        int layer = int_(props, partKey, 0);
        if (layer == 0) return;
        boolean positive = partKey.equals("positive_layers");
        PieceTransform t = new PieceTransform().rotateY(rot + (positive ? 180 : 0)).flipY(flipY);
        double l = layer;
        out.add(p(t, partKey, o(0, 0, 0), s(4, l, 16), m(0, 0, 0), Direction.EAST, Direction.UP));
        out.add(p(t, partKey, o(0, l, 0), s(4, l, 16), m(0, 16 - l, 0), Direction.EAST, Direction.DOWN));
        out.add(p(t, partKey, o(4, 0, 0), s(4, l, 16), m(12, 0, 0), Direction.WEST, Direction.UP));
        out.add(p(t, partKey, o(4, l, 0), s(4, l, 16), m(12, 16 - l, 0), Direction.WEST, Direction.DOWN));
    }

    // ------------------------------------------------------------------
    // Stacked half layer (multi-state; port of CopycatStackedMultiHalfLayerModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> stackedHalfLayer(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(8);
        int rot = yRot(props.getOrDefault("facing", "north"));
        addStackedHalfLayerPart(out, props, "negative_layers", rot);
        addStackedHalfLayerPart(out, props, "positive_layers", rot);
        return out;
    }

    private static void addStackedHalfLayerPart(List<Piece> out, Map<String, String> props,
                                                String partKey, int rot) {
        int layer = int_(props, partKey, 0);
        if (layer == 0) return;
        boolean positive = partKey.equals("positive_layers");
        PieceTransform t = new PieceTransform().flipY(positive).rotateY(rot + 180);
        double l = layer;
        out.add(p(t, partKey, o(0, 0, 0), s(16, 4, l), m(0, 0, 0), Direction.UP, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 0, l), s(16, 4, l), m(0, 0, 16 - l), Direction.UP, Direction.NORTH));
        out.add(p(t, partKey, o(0, 4, 0), s(16, 4, l), m(0, 12, 0), Direction.DOWN, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 4, l), s(16, 4, l), m(0, 12, 16 - l), Direction.DOWN, Direction.NORTH));
    }

    // ------------------------------------------------------------------
    // Vertical half layer (multi-state; port of CopycatVerticalMultiHalfLayerModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> verticalHalfLayer(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(8);
        int rot = yRot(props.getOrDefault("facing", "north"));
        addVerticalHalfLayerPart(out, props, "negative_layers", rot);
        addVerticalHalfLayerPart(out, props, "positive_layers", rot);
        return out;
    }

    private static void addVerticalHalfLayerPart(List<Piece> out, Map<String, String> props,
                                                 String partKey, int rot) {
        int layer = int_(props, partKey, 0);
        if (layer == 0) return;
        boolean positive = partKey.equals("positive_layers");
        PieceTransform t = new PieceTransform().flipX(!positive).rotateY(rot + 180);
        double l = layer;
        out.add(p(t, partKey, o(0, 0, 0), s(4, 16, l), m(0, 0, 0), Direction.EAST, Direction.SOUTH));
        out.add(p(t, partKey, o(0, 0, l), s(4, 16, l), m(0, 0, 16 - l), Direction.EAST, Direction.NORTH));
        out.add(p(t, partKey, o(4, 0, 0), s(4, 16, l), m(12, 0, 0), Direction.WEST, Direction.SOUTH));
        out.add(p(t, partKey, o(4, 0, l), s(4, 16, l), m(12, 0, 16 - l), Direction.WEST, Direction.NORTH));
    }

    // ------------------------------------------------------------------
    // Board (multi-state; port of CopycatMultiBoardModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> board(Map<String, String> props) {
        List<Piece> out = new ArrayList<>(6);
        for (String dir : List.of("north", "south", "east", "west", "up", "down")) {
            if (!bool(props, dir)) continue;
            if (dir.equals("up") || dir.equals("down")) {
                PieceTransform t = new PieceTransform().flipY(dir.equals("up"));
                Set<Direction> cull = EnumSet.noneOf(Direction.class);
                if (bool(props, "north")) cull.add(Direction.NORTH);
                if (bool(props, "south")) cull.add(Direction.SOUTH);
                if (bool(props, "east")) cull.add(Direction.EAST);
                if (bool(props, "west")) cull.add(Direction.WEST);
                out.add(p(t, dir, o(0, 0, 0), s(16, 1, 16), m(0, 0, 0), cull.toArray(new Direction[0])));
            } else {
                PieceTransform t = new PieceTransform().rotateY(yRot(dir) + 180);
                String right = clockwiseCounterclockwise(dir, true);
                String left = clockwiseCounterclockwise(dir, false);
                Set<Direction> cull = EnumSet.noneOf(Direction.class);
                if (bool(props, "up")) cull.add(Direction.UP);
                if (bool(props, "down")) cull.add(Direction.DOWN);
                if (bool(props, right)) cull.add(Direction.EAST);
                if (bool(props, left)) cull.add(Direction.WEST);
                out.add(p(t, dir, o(0, 0, 0), s(16, 16, 1), m(0, 0, 0), cull.toArray(new Direction[0])));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Byte (multi-state; port of CopycatMultiByteModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> byteBlock(Map<String, String> props) {
        List<Piece> out = new ArrayList<>();
        // key -> [x, y, z] octant; x=east, y=top, z=south
        Map<String, double[]> octants = Map.of(
                "bottom_northwest", new double[]{0, 0, 0},
                "bottom_northeast", new double[]{1, 0, 0},
                "bottom_southwest", new double[]{0, 0, 1},
                "bottom_southeast", new double[]{1, 0, 1},
                "top_northwest", new double[]{0, 1, 0},
                "top_northeast", new double[]{1, 1, 0},
                "top_southwest", new double[]{0, 1, 1},
                "top_southeast", new double[]{1, 1, 1});
        for (var entry : octants.entrySet()) {
            if (!bool(props, entry.getKey())) continue;
            double ox = entry.getValue()[0] * 8;
            double oy = entry.getValue()[1] * 8;
            double oz = entry.getValue()[2] * 8;
            PieceTransform t = new PieceTransform();
            out.add(p(t, entry.getKey(), o(ox, oy, oz), s(4, 4, 4), m(0, 0, 0), Direction.UP, Direction.EAST, Direction.SOUTH));
            out.add(p(t, entry.getKey(), o(ox + 4, oy, oz), s(4, 4, 4), m(12, 0, 0), Direction.UP, Direction.WEST, Direction.SOUTH));
            out.add(p(t, entry.getKey(), o(ox, oy, oz + 4), s(4, 4, 4), m(0, 0, 12), Direction.UP, Direction.EAST, Direction.NORTH));
            out.add(p(t, entry.getKey(), o(ox + 4, oy, oz + 4), s(4, 4, 4), m(12, 0, 12), Direction.UP, Direction.WEST, Direction.NORTH));
            out.add(p(t, entry.getKey(), o(ox, oy + 4, oz), s(4, 4, 4), m(0, 12, 0), Direction.DOWN, Direction.EAST, Direction.SOUTH));
            out.add(p(t, entry.getKey(), o(ox + 4, oy + 4, oz), s(4, 4, 4), m(12, 12, 0), Direction.DOWN, Direction.WEST, Direction.SOUTH));
            out.add(p(t, entry.getKey(), o(ox, oy + 4, oz + 4), s(4, 4, 4), m(0, 12, 12), Direction.DOWN, Direction.EAST, Direction.NORTH));
            out.add(p(t, entry.getKey(), o(ox + 4, oy + 4, oz + 4), s(4, 4, 4), m(12, 12, 12), Direction.DOWN, Direction.WEST, Direction.NORTH));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Byte panel (multi-state; port of CopycatMultiBytePanelModelCore)
    // ------------------------------------------------------------------

    private static List<Piece> bytePanel(Map<String, String> props) {
        String facing = props.getOrDefault("facing", "down");
        List<Piece> out = new ArrayList<>();
        for (String key : List.of("bottom_left", "bottom_right", "top_left", "top_right")) {
            if (!bool(props, key)) continue;
            int i = key.equals("bottom_left") || key.equals("top_left") ? 1 : 0;
            int j = key.equals("top_left") || key.equals("top_right") ? 1 : 0;
            if (facing.equals("north") || facing.equals("east") || facing.equals("south") || facing.equals("west")) {
                PieceTransform t = new PieceTransform().rotateY(yRot(facing));
                out.add(p(t, key, o(i * 8, j * 8, 13), s(4, 4, 2), m(0, 0, 0), Direction.UP, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, j * 8, 13), s(4, 4, 2), m(12, 0, 0), Direction.UP, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, j * 8 + 4, 13), s(4, 4, 2), m(0, 12, 0), Direction.DOWN, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, j * 8 + 4, 13), s(4, 4, 2), m(12, 12, 0), Direction.DOWN, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, j * 8, 15), s(4, 4, 1), m(0, 0, 15), Direction.UP, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, j * 8, 15), s(4, 4, 1), m(12, 0, 15), Direction.UP, Direction.WEST, Direction.NORTH));
                out.add(p(t, key, o(i * 8, j * 8 + 4, 15), s(4, 4, 1), m(0, 12, 15), Direction.DOWN, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, j * 8 + 4, 15), s(4, 4, 1), m(12, 12, 15), Direction.DOWN, Direction.WEST, Direction.NORTH));
            } else if (facing.equals("down")) {
                PieceTransform t = new PieceTransform();
                out.add(p(t, key, o(i * 8, 0, j * 8), s(4, 2, 4), m(0, 0, 0), Direction.UP, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, 0, j * 8), s(4, 2, 4), m(12, 0, 0), Direction.UP, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, 0, j * 8 + 4), s(4, 2, 4), m(0, 0, 12), Direction.UP, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, 0, j * 8 + 4), s(4, 2, 4), m(12, 0, 12), Direction.UP, Direction.WEST, Direction.NORTH));
                out.add(p(t, key, o(i * 8, 2, j * 8), s(4, 1, 4), m(0, 0, 0), Direction.DOWN, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, 2, j * 8), s(4, 1, 4), m(12, 0, 0), Direction.DOWN, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, 2, j * 8 + 4), s(4, 1, 4), m(0, 0, 12), Direction.DOWN, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, 2, j * 8 + 4), s(4, 1, 4), m(12, 0, 12), Direction.DOWN, Direction.WEST, Direction.NORTH));
            } else { // up
                PieceTransform t = new PieceTransform();
                out.add(p(t, key, o(i * 8, 13, 8 - j * 8), s(4, 2, 4), m(0, 0, 0), Direction.UP, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, 13, 8 - j * 8), s(4, 2, 4), m(12, 0, 0), Direction.UP, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, 13, 8 - j * 8 + 4), s(4, 2, 4), m(0, 0, 12), Direction.UP, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, 13, 8 - j * 8 + 4), s(4, 2, 4), m(12, 0, 12), Direction.UP, Direction.WEST, Direction.NORTH));
                out.add(p(t, key, o(i * 8, 15, 8 - j * 8), s(4, 1, 4), m(0, 0, 0), Direction.DOWN, Direction.EAST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8 + 4, 15, 8 - j * 8), s(4, 1, 4), m(12, 0, 0), Direction.DOWN, Direction.WEST, Direction.SOUTH));
                out.add(p(t, key, o(i * 8, 15, 8 - j * 8 + 4), s(4, 1, 4), m(0, 0, 12), Direction.DOWN, Direction.EAST, Direction.NORTH));
                out.add(p(t, key, o(i * 8 + 4, 15, 8 - j * 8 + 4), s(4, 1, 4), m(12, 0, 12), Direction.DOWN, Direction.WEST, Direction.NORTH));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Create native copycat step (port of CopycatStepModel, facing=south/half=bottom canonical)
    // ------------------------------------------------------------------

    private static List<Piece> createStep(Map<String, String> props) {
        PieceTransform t = new PieceTransform().rotateY(yRot(props.getOrDefault("facing", "south")))
                .flipY("top".equals(props.get("half")));
        List<Piece> out = new ArrayList<>(4);
        out.add(p(t, null, o(0, 0, 12), s(16, 4, 4), m(0, 0, 12), Direction.NORTH, Direction.UP));
        // back, upper: select y[12,16] z[12,16], moved down to y[4,8]
        out.add(p(t, null, o(0, 4, 12), s(16, 4, 4), m(0, 12, 12), Direction.NORTH, Direction.DOWN));
        // front, lower: select y[0,4] z[0,4], moved forward to z[8,12]
        out.add(p(t, null, o(0, 0, 8), s(16, 4, 4), m(0, 0, 0), Direction.SOUTH, Direction.UP));
        // front, upper: select y[12,16] z[0,4], moved to y[4,8] z[8,12]
        out.add(p(t, null, o(0, 4, 8), s(16, 4, 4), m(0, 12, 0), Direction.SOUTH, Direction.DOWN));
        return out;
    }

    // ------------------------------------------------------------------
    // Create native copycat panel (port of CopycatPanelModel, facing=up canonical)
    // ------------------------------------------------------------------

    private static List<Piece> createPanel(Map<String, String> props) {
        String facing = props.getOrDefault("facing", "up");
        PieceTransform t = new PieceTransform();
        switch (facing) {
            case "down" -> t.flipY(true);
            case "north" -> t.rotateX(90);
            case "south" -> t.rotateX(270);
            case "east" -> t.rotateZ(90);
            case "west" -> t.rotateZ(270);
            default -> { } // up: identity
        }
        List<Piece> out = new ArrayList<>(2);
        // front: 1px plate at the facing-opposite side (material's bottom strip);
        // back: the material's top 2px strip moved down behind it (texture slice)
        out.add(p(t, null, o(0, 0, 0), s(16, 1, 16), m(0, 0, 0), Direction.UP));
        out.add(p(t, null, o(0, 1, 0), s(16, 2, 16), m(0, 14, 0), Direction.DOWN));
        return out;
    }
}
