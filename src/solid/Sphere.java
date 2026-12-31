package solid;

import transform.Col;
import transform.Point3D;

public class Sphere extends Solid {

    public Sphere() {

        int stacks = 12;
        int slices = 20;
        double radius = 0.6;

        // Vertex buffer
        for (int i = 0; i <= stacks; i++) {

            double phi = -Math.PI / 2 + Math.PI * i / stacks;

            for (int j = 0; j < slices; j++) {

                double theta = 2 * Math.PI * j / slices;

                double x = radius * Math.cos(phi) * Math.cos(theta);
                double y = radius * Math.cos(phi) * Math.sin(theta);
                double z = radius * Math.sin(phi);

                vertexBuffer.add(new Point3D(x, y, z));
            }
        }

        // Index buffer
        for (int i = 0; i <= stacks; i++) {
            for (int j = 0; j < slices; j++) {

                int current = i * slices + j;
                int next = i * slices + (j + 1) % slices;

                // Horizontal edges - parallels
                if (i > 0 && i < stacks) {
                    indexBuffer.add(current);
                    indexBuffer.add(next);
                }

                // Vertical edges - meridians
                if (i < stacks) {
                    indexBuffer.add(current);
                    indexBuffer.add(current + slices);
                }
            }
        }

        // Solid color
        color = new Col(0x00BFFF);
    }
}