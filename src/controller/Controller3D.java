package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;
    private boolean perspective = true;

    private int lastMouseX;
    private int lastMouseY;
    private boolean rotatingCamera = false;

    private Timer animationTimer;

    private double rotationSpeed = 30.0;
    private long lastAnimationTime;

    private Renderer renderer;
    private Solid axisX, axisY, axisZ, pyramid, sphere, cylinder;

    private boolean localTransform = true;

    private final List<Solid> solids = new ArrayList<>();

    private Gizmo gizmo;
    private Solid activeSolid;
    private int activeIndex = 0;

    private Cubic bezier;
    private Cubic ferguson;
    private Cubic coons;
    private int activeCubic = 0;

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerGraphics(panel.getRaster());

        this.camera = new Camera()
                .withPosition(new Vec3D(1.5, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-22))
                .withFirstPerson(true);

        this.proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        pyramid = new Pyramid();
        pyramid.setModel(new Mat4Transl(2, 0, 0));
        sphere = new Sphere();
        sphere.setModel(new Mat4Transl(0, 4, 0));
        cylinder = new Cylinder();
        cylinder.setModel(new Mat4Transl(2, 4, 0));

        // Cubic control points
        Point3D p1 = pyramid.getVertexBuffer().get(0);
        Point3D p2 = new Point3D(-0.5, 0, 1.5);
        Point3D p3 = new Point3D(0.5, 0, 1.5);
        Point3D p4 = pyramid.getVertexBuffer().get(2);

        // Bezier cubic
        bezier = new Cubic(
                Cubic.BEZIER,
                p1, p2, p3, p4
        );

        // Ferguson cubic
        ferguson = new Cubic(
                Cubic.FERGUSON,
                p1, p4,
                new Point3D(0, 2, 4, 0),
                new Point3D(0, -2, -4, 0)
        );

        // Coons cubic
        Point3D c1 = p1.mul(6)
                .add(p2.mul(-4))
                .add(p3.mul(-1));

        Point3D c4 = p4.mul(6)
                .add(p2.mul(-1))
                .add(p3.mul(-4));

        coons = new Cubic(
                Cubic.COONS,
                c1, p2, p3, c4
        );

        solids.add(pyramid);
        solids.add(sphere);
        solids.add(cylinder);

        gizmo = new Gizmo();

        activeSolid = solids.get(activeIndex);

        initAnimation();
        initListeners();
        drawScene();
    }

    private void initListeners() {

        panel.addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                // Camera movement
                if (e.getKeyCode() == KeyEvent.VK_W)
                    camera = camera.forward(0.5);

                if (e.getKeyCode() == KeyEvent.VK_A)
                    camera = camera.left(0.5);

                if (e.getKeyCode() == KeyEvent.VK_S)
                    camera = camera.backward(0.5);

                if (e.getKeyCode() == KeyEvent.VK_D)
                    camera = camera.right(0.5);

                if (e.getKeyCode() == KeyEvent.VK_SHIFT)
                    camera = camera.up(0.5);

                if (e.getKeyCode() == KeyEvent.VK_CONTROL)
                    camera = camera.down(0.5);

                // Camera rotation
                if (e.getKeyCode() == KeyEvent.VK_Q)
                    camera = camera.addAzimuth(Math.toRadians(5));

                if (e.getKeyCode() == KeyEvent.VK_E)
                    camera = camera.addAzimuth(Math.toRadians(-5));

                // Local / global transformation
                if (e.getKeyCode() == KeyEvent.VK_L)
                    localTransform = !localTransform;

                // Switching projection
                if (e.getKeyCode() == KeyEvent.VK_P) {

                    perspective = !perspective;
                    updateProjection();
                }

                // Object translation
                if (e.getKeyCode() == KeyEvent.VK_UP)
                    transformObject(activeSolid,
                            new Mat4Transl(0, 0, 0.1));

                if (e.getKeyCode() == KeyEvent.VK_DOWN)
                    transformObject(activeSolid,
                            new Mat4Transl(0, 0, -0.1));

                // Object rotation
                if (e.getKeyCode() == KeyEvent.VK_LEFT)
                    transformObject(activeSolid,
                            new Mat4RotZ(Math.toRadians(5)));

                if (e.getKeyCode() == KeyEvent.VK_RIGHT)
                    transformObject(activeSolid,
                            new Mat4RotZ(Math.toRadians(-5)));

                // Object scale
                if (e.getKeyCode() == KeyEvent.VK_ADD)
                    transformObject(activeSolid,
                            new Mat4Scale(1.1));

                if (e.getKeyCode() == KeyEvent.VK_SUBTRACT)
                    transformObject(activeSolid,
                            new Mat4Scale(1.0 / 1.1));

                // Active solid selection
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {

                    activeIndex = (activeIndex + 1) % solids.size();
                    activeSolid = solids.get(activeIndex);
                }

                // Animation ON/OFF
                if (e.getKeyCode() == KeyEvent.VK_T) {

                    if (animationTimer.isRunning()) {

                        animationTimer.stop();

                    } else {

                        lastAnimationTime = System.nanoTime();
                        animationTimer.start();
                    }
                }

                // Cubic selection
                if (e.getKeyCode() == KeyEvent.VK_1)
                    activeCubic = 1;

                if (e.getKeyCode() == KeyEvent.VK_2)
                    activeCubic = 2;

                if (e.getKeyCode() == KeyEvent.VK_3)
                    activeCubic = 3;

                if (e.getKeyCode() == KeyEvent.VK_4)
                    activeCubic = 4;

                // Update camera view
                renderer.setView(camera.getViewMatrix());

                drawScene();
            }
        });

        // Mouse buttons
        panel.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                // Left mouse button - select solid
                if (e.getButton() == MouseEvent.BUTTON1) {

                    selectSolid(e.getX(), e.getY());
                }

                // Right mouse button - start camera rotation
                if (e.getButton() == MouseEvent.BUTTON3) {

                    rotatingCamera = true;

                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                // Stop camera rotation
                if (e.getButton() == MouseEvent.BUTTON3) {

                    rotatingCamera = false;
                }
            }
        });

        // Mouse movement
        panel.addMouseMotionListener(new MouseAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {

                if (rotatingCamera) {

                    // Calculate mouse position difference
                    int dx = e.getX() - lastMouseX;
                    int dy = e.getY() - lastMouseY;

                    // Camera sensitivity
                    double sensitivity = 0.005;

                    // Camera rotation
                    camera = camera.addAzimuth(-dx * sensitivity);
                    camera = camera.addZenith(-dy * sensitivity);

                    // Store current mouse position
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();

                    // Update camera view
                    renderer.setView(camera.getViewMatrix());

                    drawScene();
                }
            }
        });
    }

    private void drawScene() {

        panel.getRaster().clear();

        // Global axes
        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        // Render all solids
        for (Solid solid : solids) {

            if (solid == activeSolid) {
                renderer.render(solid, new Col(0xFFFF00));
            } else {
                renderer.render(solid);
            }
        }

        // Cubic selection
        switch (activeCubic) {
            case 1:
                renderer.renderCubic(
                        bezier, activeSolid, new Col(0xFF0000));
                break;

            case 2:
                renderer.renderCubic(
                        ferguson, activeSolid, new Col(0x00FF00));
                break;

            case 3:
                renderer.renderCubic(
                        coons, activeSolid, new Col(0x0000FF));
                break;
            case 4:
                break;
        }

        // Active solid gizmo
        if (activeSolid != null) {

            double offsetZ = (activeSolid == sphere) ? 0.0 : 0.5;

            gizmo.setModel(
                    new Mat4Transl(0, 0, offsetZ)
                            .mul(activeSolid.getModel())
            );

            renderer.render(gizmo.getAxisX());
            renderer.render(gizmo.getAxisY());
            renderer.render(gizmo.getAxisZ());
        }

        panel.repaint();
    }

    private void transformObject(Solid solid, Mat4 transformation) {

        Mat4 model = solid.getModel();

        if (localTransform) {
            model = transformation.mul(model);
        } else {
            model = model.mul(transformation);
        }

        solid.setModel(model);
    }

    private void initAnimation() {

        animationTimer = new Timer(16, e -> {

            long currentTime = System.nanoTime();

            double deltaTime =
                    (currentTime - lastAnimationTime) / 1_000_000_000.0;

            lastAnimationTime = currentTime;

            if (activeSolid != null) {

                double angle = Math.toRadians(rotationSpeed * deltaTime);

                transformObject(activeSolid, new Mat4RotZ(angle));

                drawScene();
            }
        });
    }

    private void updateProjection() {

        double width = panel.getRaster().getWidth();
        double height = panel.getRaster().getHeight();

        if (perspective) {

            // Perspective projection
            proj = new Mat4PerspRH(
                    Math.toRadians(90),
                    height / width,
                    0.1,
                    100
            );

        } else {

            // Orthographic projection
            proj = new Mat4OrthoRH(
                    6.0 * width / height,
                    6.0,
                    0.1,
                    100
            );
        }

        renderer.setProj(proj);
    }

    private void selectSolid(int mouseX, int mouseY) {

        double minDistance = 8.0;
        int selectedIndex = -1;

        for (int i = 0; i < solids.size(); i++) {

            Solid solid = solids.get(i);

            double distance = renderer.getDistanceToSolid(
                    solid, mouseX, mouseY
            );

            if (distance < minDistance) {

                minDistance = distance;
                selectedIndex = i;
            }
        }

        // Set selected solid
        if (selectedIndex != -1) {

            activeIndex = selectedIndex;
            activeSolid = solids.get(activeIndex);
        }

        drawScene();
    }
}
