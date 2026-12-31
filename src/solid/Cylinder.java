package solid;

import transform.Col;
import transform.Point3D;

public class Cylinder extends Solid {

    public Cylinder() {

        int segments = 20;
        double radius = 0.5;
        double height = 1.0;

        // Vertex buffer - bottom and top bases
        for (int j = 0; j < 2; j++) {
            for (int i = 0; i < segments; i++) {

                double angle = 2 * Math.PI * i / segments;

                double x = radius * Math.cos(angle);
                double y = radius * Math.sin(angle);
                double z = j * height;

                vertexBuffer.add(new Point3D(x, y, z));
            }
        }

        // Index buffer
        for (int i = 0; i < segments; i++) {

            int next = (i + 1) % segments;

            // Bottom base edges
            indexBuffer.add(i);
            indexBuffer.add(next);

            // Top base edges
            indexBuffer.add(i + segments);
            indexBuffer.add(next + segments);

            // Lateral edges
            indexBuffer.add(i);
            indexBuffer.add(i + segments);
        }

        // Solid color
        color = new Col(0xFF6600);
    }
}