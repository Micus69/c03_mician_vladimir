package solid;

import transform.Col;
import transform.Point3D;

public class Pyramid extends Solid {

    public Pyramid() {

        // Vertex buffer - base vertices
        vertexBuffer.add(new Point3D(-0.5, -0.5, 0)); // 0
        vertexBuffer.add(new Point3D(0.5, -0.5, 0));  // 1
        vertexBuffer.add(new Point3D(0.5, 0.5, 0));   // 2
        vertexBuffer.add(new Point3D(-0.5, 0.5, 0));  // 3

        // Apex
        vertexBuffer.add(new Point3D(0, 0, 1));        // 4

        // Index buffer - base edges
        indexBuffer.add(0);
        indexBuffer.add(1);

        indexBuffer.add(1);
        indexBuffer.add(2);

        indexBuffer.add(2);
        indexBuffer.add(3);

        indexBuffer.add(3);
        indexBuffer.add(0);

        // Lateral edges
        indexBuffer.add(0);
        indexBuffer.add(4);

        indexBuffer.add(1);
        indexBuffer.add(4);

        indexBuffer.add(2);
        indexBuffer.add(4);

        indexBuffer.add(3);
        indexBuffer.add(4);

        // Solid color
        color = new Col(0xFF00FF);
    }
}