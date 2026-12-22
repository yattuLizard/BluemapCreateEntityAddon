package eu.cronmoth.createentityaddon.rendering.copycats.shape;

import de.bluecolored.bluemap.core.util.Direction;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

public record Piece(
        double[] cropMin,
        double[] cropMax,
        double[] move,
        Set<Direction> culledMaterialFaces,
        String partKey,
        PieceTransform transform,
        List<QuadOp> quadOps,
        boolean noNeighborCull
) {

    /**
     * A port of one of Copycats+' quad transforms, applied to the cropped quads in the piece's
     * local frame (block units), in order. Only {@link Slope} updates the UVs (the mod wraps its
     * slopes in {@code updateUV(...)}); the others move the vertices and keep the UVs.
     */
    public sealed interface QuadOp permits Slope, Scale, Translate, Rotate {
        void apply(double[] v);

        default boolean updatesUV() { return false; }
    }

    /**
     * {@code updateUV(slope(face, func))}: moves each vertex along the face's axis.
     *
     * @param face the local face whose vertices keep height 1; the opposite face keeps height 0
     * @param func (a, b) in px of the two other local axes (Y: x, z; X: y, z; Z: x, y) to the new
     *             height in px, like the mod's {@code slope(face, func)} helper
     */
    public record Slope(Direction face, DoubleBinaryOperator func) implements QuadOp {
        // like the mod: keep a sliver of height so the UVs do not lose precision
        private static final double EPSILON = 0.02 / 16;

        @Override
        public void apply(double[] v) {
            int axis = switch (face) { case EAST, WEST -> 0; case UP, DOWN -> 1; default -> 2; };
            int aAxis = axis == 0 ? 1 : 0;
            int bAxis = axis == 2 ? 1 : 2;
            double height = func.applyAsDouble(v[aAxis] * 16, v[bAxis] * 16) / 16;
            if (Math.abs(height) < EPSILON) height = EPSILON;
            boolean positive = face == Direction.UP || face == Direction.EAST || face == Direction.SOUTH;
            v[axis] = positive ? v[axis] * height : 1 - height * (1 - v[axis]);
        }

        @Override
        public boolean updatesUV() { return true; }
    }

    /** {@code scale(pivot, scale)}, pivot in block units. */
    public record Scale(double px, double py, double pz, double sx, double sy, double sz) implements QuadOp {
        @Override
        public void apply(double[] v) {
            v[0] = (v[0] - px) * sx + px;
            v[1] = (v[1] - py) * sy + py;
            v[2] = (v[2] - pz) * sz + pz;
        }
    }

    /** {@code translate(x, y, z)}, in block units. */
    public record Translate(double x, double y, double z) implements QuadOp {
        @Override
        public void apply(double[] v) {
            v[0] += x;
            v[1] += y;
            v[2] += z;
        }
    }

    /** {@code rotate(pivot, angle)}: degrees around X, then Y, then Z (MutableVec3.rotate), pivot in block units. */
    public record Rotate(double px, double py, double pz, double ax, double ay, double az) implements QuadOp {
        @Override
        public void apply(double[] v) {
            double x = v[0] - px, y = v[1] - py, z = v[2] - pz;
            if (ax != 0) {
                double sin = Math.sin(Math.toRadians(ax)), cos = Math.cos(Math.toRadians(ax));
                double ny = y * cos - z * sin, nz = z * cos + y * sin;
                y = ny; z = nz;
            }
            if (ay != 0) {
                double sin = Math.sin(Math.toRadians(ay)), cos = Math.cos(Math.toRadians(ay));
                double nx = x * cos + z * sin, nz = z * cos - x * sin;
                x = nx; z = nz;
            }
            if (az != 0) {
                double sin = Math.sin(Math.toRadians(az)), cos = Math.cos(Math.toRadians(az));
                double nx = x * cos - y * sin, ny = y * cos + x * sin;
                x = nx; y = ny;
            }
            v[0] = x + px;
            v[1] = y + py;
            v[2] = z + pz;
        }
    }

    private Piece with(QuadOp op) {
        List<QuadOp> all = new ArrayList<>(quadOps);
        all.add(op);
        return new Piece(cropMin, cropMax, move, culledMaterialFaces, partKey, transform, List.copyOf(all), noNeighborCull);
    }

    /** {@code updateUV(slope(face, func))}, see {@link Slope}. */
    public Piece withSlope(Direction face, DoubleBinaryOperator func) {
        return with(new Slope(face, func));
    }

    /** {@code scale(pivot(px...), scale(s...))}, pivot in px. */
    public Piece withScale(double px, double py, double pz, double sx, double sy, double sz) {
        return with(new Scale(px / 16, py / 16, pz / 16, sx, sy, sz));
    }

    /** {@code translate(x, y, z)}, in px. */
    public Piece withTranslate(double x, double y, double z) {
        return with(new Translate(x / 16, y / 16, z / 16));
    }

    /** {@code rotate(pivot(px...), angle(a...))}, pivot in px, angles in degrees. */
    public Piece withRotate(double px, double py, double pz, double ax, double ay, double az) {
        return with(new Rotate(px / 16, py / 16, pz / 16, ax, ay, az));
    }

    /** The same piece, with faces on the block boundary never culled by neighbours (the mod's {@code noCull()}). */
    public Piece withNoNeighborCull() {
        return new Piece(cropMin, cropMax, move, culledMaterialFaces, partKey, transform, quadOps, true);
    }

    /**
     * Builds the resolved piece from the local recipe values (pixels).
     *
     * @param selectMin crop region min in the local frame (px)
     * @param selectMax crop region max in the local frame (px)
     * @param offset    where the crop region min is placed in the local frame (px)
     * @param cull      material faces skipped by this piece (local frame)
     */
    public static Piece of(
            double[] selectMin, double[] selectMax, double[] offset,
            Set<Direction> cull, String partKey, PieceTransform transform
    ) {
        double[] raw = transform.applyBoxRaw(
                selectMin[0] / 16, selectMin[1] / 16, selectMin[2] / 16,
                selectMax[0] / 16, selectMax[1] / 16, selectMax[2] / 16);

        // the AABB handed to the crop step is normalized (Minecraft AABB constructor sorts min/max)
        double[] cropMin = new double[3];
        double[] cropMax = new double[3];
        for (int i = 0; i < 3; i++) {
            cropMin[i] = Math.min(raw[i], raw[i + 3]);
            cropMax[i] = Math.max(raw[i], raw[i + 3]);
        }

        double[] offsetPoint = transform.applyPoint(offset[0] / 16, offset[1] / 16, offset[2] / 16);
        double[] move = new double[3];
        for (int i = 0; i < 3; i++) {
            // the mod subtracts the RAW (possibly inverted) min - essential quirk, see PieceTransform
            move[i] = offsetPoint[i] - raw[i];
        }

        Set<Direction> culled = EnumSet.noneOf(Direction.class);
        for (Direction dir : cull) culled.add(transform.applyDirection(dir));

        return new Piece(cropMin, cropMax, move, culled, partKey, transform, List.of(), false);
    }
}
