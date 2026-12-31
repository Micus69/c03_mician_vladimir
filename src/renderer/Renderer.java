package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transform.*;

import java.awt.geom.Line2D;

public class Renderer {

    private int width;
    private int height;

    private LineRasterizer lineRasterizer;

    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height,
                    LineRasterizer lineRasterizer,
                    Mat4 view, Mat4 proj) {

        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    // Render solid with original color
    public void render(Solid solid) {
        render(solid, solid.getColor());
    }

    // Render solid with selected color
    public void render(Solid solid, Col color) {

        lineRasterizer.setColor(color);

        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {

            int indexA = solid.getIndexBuffer().get(i);
            int indexB = solid.getIndexBuffer().get(i + 1);

            Point3D pointA = solid.getVertexBuffer().get(indexA);
            Point3D pointB = solid.getVertexBuffer().get(indexB);

            renderLine(pointA, pointB, solid.getModel());
        }
    }

    // Render cubic curve
    public void renderCubic(Cubic cubic, Solid solid, Col color) {

        lineRasterizer.setColor(color);

        int segments = 50;

        Point3D pointA = cubic.compute(0);

        for (int i = 1; i <= segments; i++) {

            double t = (double) i / segments;

            Point3D pointB = cubic.compute(t);

            renderLine(pointA, pointB, solid.getModel());

            pointA = pointB;
        }
    }

    // Render a single 3D line
    private void renderLine(Point3D pointA, Point3D pointB, Mat4 model) {

        // Model space -> World space
        pointA = pointA.mul(model);
        pointB = pointB.mul(model);

        // World space -> View space
        pointA = pointA.mul(view);
        pointB = pointB.mul(view);

        // View space -> Clip space
        pointA = pointA.mul(proj);
        pointB = pointB.mul(proj);

        // MVP
        // pointA = pointA.mul(model).mul(view).mul(proj);
        // pointB = pointB.mul(model).mul(view).mul(proj);

        // Strict clipping
        if (!isInside(pointA) || !isInside(pointB)) {
            return;
        }

        // Dehomogenization
        Vec3D vecA = pointA.mul(1.0 / pointA.getW()).ignoreW();
        Vec3D vecB = pointB.mul(1.0 / pointB.getW()).ignoreW();

        // Transformation to screen coordinates
        vecA = transformToWindow(vecA);
        vecB = transformToWindow(vecB);

        // Line rasterization
        lineRasterizer.rasterize(
                (int) Math.round(vecA.getX()),
                (int) Math.round(vecA.getY()),
                (int) Math.round(vecB.getX()),
                (int) Math.round(vecB.getY())
        );
    }

    // Check whether a point is inside the clipping volume
    private boolean isInside(Point3D point) {

        double x = point.getX();
        double y = point.getY();
        double z = point.getZ();
        double w = point.getW();

        return w > 0
                && x >= -w && x <= w
                && y >= -w && y <= w
                && z >= 0 && z <= w;
    }

    // Normalized coordinates -> Screen coordinates
    public Vec3D transformToWindow(Vec3D vec) {

        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D(
                        (width - 1) / 2.0,
                        (height - 1) / 2.0,
                        1
                ));
    }

    // Calculate distance between mouse and solid
    public double getDistanceToSolid(Solid solid, int mouseX, int mouseY) {

        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {

            int indexA = solid.getIndexBuffer().get(i);
            int indexB = solid.getIndexBuffer().get(i + 1);

            Point3D pointA = solid.getVertexBuffer().get(indexA);
            Point3D pointB = solid.getVertexBuffer().get(indexB);

            // Model, view and projection transformation
            pointA = pointA.mul(solid.getModel()).mul(view).mul(proj);
            pointB = pointB.mul(solid.getModel()).mul(view).mul(proj);

            // Clipping
            if (!isInside(pointA) || !isInside(pointB)) {
                continue;
            }

            // Dehomogenization
            Vec3D vecA = pointA.mul(1.0 / pointA.getW()).ignoreW();
            Vec3D vecB = pointB.mul(1.0 / pointB.getW()).ignoreW();

            // Screen coordinates
            vecA = transformToWindow(vecA);
            vecB = transformToWindow(vecB);

            // Distance between mouse and line segment
            double distance = Line2D.ptSegDist(
                    vecA.getX(),
                    vecA.getY(),
                    vecB.getX(),
                    vecB.getY(),
                    mouseX,
                    mouseY
            );

            minDistance = Math.min(minDistance, distance);
        }

        return minDistance;
    }

    // Set line rasterizer
    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    // Set view matrix
    public void setView(Mat4 view) {
        this.view = view;
    }

    // Set projection matrix
    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}