package solid;

import transform.Mat4;
import transform.Mat4Scale;

public class Gizmo {

    private final Solid axisX = new AxisX();
    private final Solid axisY = new AxisY();
    private final Solid axisZ = new AxisZ();

    public void setModel(Mat4 model) {

        Mat4 gizmoModel = new Mat4Scale(0.5).mul(model);

        axisX.setModel(gizmoModel);
        axisY.setModel(gizmoModel);
        axisZ.setModel(gizmoModel);
    }

    public Solid getAxisX() {
        return axisX;
    }

    public Solid getAxisY() {
        return axisY;
    }

    public Solid getAxisZ() {
        return axisZ;
    }
}